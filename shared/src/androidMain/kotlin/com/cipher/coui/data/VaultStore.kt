package com.cipher.coui.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream
import java.io.OutputStreamWriter
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.security.KeyStore
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

@Serializable
data class VaultEntry(
    val id: String,
    val title: String,
    val username: String = "",
    val password: String,
    val website: String = "",
    val note: String = "",
    val category: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val deletedAt: Long? = null,
)

@Serializable
data class VaultData(
    val entries: List<VaultEntry> = emptyList(),
    val categories: List<String> = emptyList(),
)

@Serializable
private data class EncryptedBackupEnvelope(
    val format: String,
    val kdf: String,
    val iterations: Int,
    val salt: String,
    val iv: String,
    val ciphertext: String,
)

object VaultStore {
    private const val PREF_FILE = "key_vault_secure"
    private const val DATA_KEY = "vault_ciphertext"
    private const val DATA_IV = "vault_iv"
    private const val MASTER_SALT = "master_salt"
    private const val MASTER_HASH = "master_hash"
    private const val KEY_ALIAS = "keyvault_aes_gcm_v1"
    private const val ITERATIONS = 210_000
    private val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }
    private lateinit var appContext: Context
    private val random = SecureRandom()

    fun initialize(context: Context) { appContext = context.applicationContext }

    private val prefs get() = appContext.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)

    fun load(): VaultData {
        val encoded = prefs.getString(DATA_KEY, null) ?: return VaultData()
        val ivEncoded = prefs.getString(DATA_IV, null)
            ?: error("本地密码库数据不完整，缺少加密参数。请勿清除应用数据。")
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateAesKey(), GCMParameterSpec(128, Base64.decode(ivEncoded, Base64.NO_WRAP)))
        val plain = cipher.doFinal(Base64.decode(encoded, Base64.NO_WRAP))
        return json.decodeFromString<VaultData>(plain.toString(Charsets.UTF_8))
    }

    fun save(data: VaultData) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateAesKey())
        val encrypted = cipher.doFinal(json.encodeToString(VaultData.serializer(), data).toByteArray(Charsets.UTF_8))
        prefs.edit()
            .putString(DATA_KEY, Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .putString(DATA_IV, Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .apply()
    }

    private fun getOrCreateAesKey(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = javax.crypto.KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
        return generator.generateKey()
    }

    fun hasMasterPassword(): Boolean {
        val salt = prefs.getString(MASTER_SALT, null)
        val hash = prefs.getString(MASTER_HASH, null)
        return !salt.isNullOrBlank() && !hash.isNullOrBlank()
    }

    /** Persist the verifier before the settings sheet is dismissed, so a fast process restart
     * cannot leave a half-written master-password state. The raw password is always cleared. */
    fun setMasterPassword(password: CharArray) {
        try {
            require(password.size >= 4) { "主密码至少需要 4 位。" }
            val salt = ByteArray(16).also(random::nextBytes)
            val hash = deriveMasterHash(password, salt)
            val saved = prefs.edit()
                .putString(MASTER_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
                .putString(MASTER_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
                .commit()
            check(saved) { "主密码保存失败，请重试。" }
        } finally {
            password.fill('\u0000')
        }
    }

    fun verifyMasterPassword(password: CharArray): Boolean {
        return try {
            val saltText = prefs.getString(MASTER_SALT, null) ?: return false
            val hashText = prefs.getString(MASTER_HASH, null) ?: return false
            val salt = Base64.decode(saltText, Base64.NO_WRAP)
            val expected = Base64.decode(hashText, Base64.NO_WRAP)
            if (salt.size != 16 || expected.size != 32) return false
            val actual = deriveMasterHash(password, salt)
            java.security.MessageDigest.isEqual(expected, actual)
        } catch (_: Exception) {
            false
        } finally {
            password.fill('\u0000')
        }
    }

    fun clearMasterPassword() {
        check(prefs.edit().remove(MASTER_SALT).remove(MASTER_HASH).commit()) { "主密码设置更新失败。" }
    }

    private fun deriveMasterHash(password: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password, salt, ITERATIONS, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally { spec.clearPassword() }
    }

    fun getBool(key: String, default: Boolean = false) = prefs.getBoolean(key, default)
    fun setBool(key: String, value: Boolean) { prefs.edit().putBoolean(key, value).apply() }
    fun getString(key: String, default: String) = prefs.getString(key, default) ?: default
    fun setString(key: String, value: String) { prefs.edit().putString(key, value).apply() }


    fun exportEncrypted(data: VaultData, password: CharArray, output: OutputStream) {
        val keyBytes = ByteArray(32)
        try {
            require(password.size >= 4) { "备份密码至少需要 4 位。" }
            val salt = ByteArray(16).also(random::nextBytes)
            val derived = deriveMasterHash(password, salt)
            derived.copyInto(keyBytes)
            derived.fill(0)

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(keyBytes, "AES"))
            val plain = json.encodeToString(VaultData.serializer(), data).toByteArray(Charsets.UTF_8)
            val encrypted = cipher.doFinal(plain)
            val envelope = EncryptedBackupEnvelope(
                format = "cipher-backup-v1",
                kdf = "PBKDF2-HMAC-SHA256",
                iterations = ITERATIONS,
                salt = Base64.encodeToString(salt, Base64.NO_WRAP),
                iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP),
                ciphertext = Base64.encodeToString(encrypted, Base64.NO_WRAP),
            )
            OutputStreamWriter(output, Charsets.UTF_8).use { writer ->
                writer.write(json.encodeToString(EncryptedBackupEnvelope.serializer(), envelope))
                writer.flush()
            }
        } finally {
            password.fill('\u0000')
            keyBytes.fill(0)
        }
    }

    fun importEncrypted(input: InputStream, password: CharArray, existing: VaultData): Pair<VaultData, Int> {
        val keyBytes = ByteArray(32)
        try {
            val raw = input.readBytes().toString(Charsets.UTF_8)
            require(raw.isNotBlank()) { "备份文件为空。" }
            val envelope = runCatching { json.decodeFromString<EncryptedBackupEnvelope>(raw) }
                .getOrElse { throw IllegalArgumentException("无法识别的加密备份文件格式。") }
            require(envelope.format == "cipher-backup-v1") { "不支持的加密备份版本。" }
            val salt = Base64.decode(envelope.salt, Base64.NO_WRAP)
            val iv = Base64.decode(envelope.iv, Base64.NO_WRAP)
            val ciphertext = Base64.decode(envelope.ciphertext, Base64.NO_WRAP)
            val spec = PBEKeySpec(password, salt, envelope.iterations.coerceIn(10_000, 1_000_000), 256)
            val derived = try {
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            } finally { spec.clearPassword() }
            derived.copyInto(keyBytes)
            derived.fill(0)

            val plain = try {
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(128, iv))
                cipher.doFinal(ciphertext)
            } catch (_: Exception) {
                throw IllegalArgumentException("备份密码错误或文件已损坏。")
            }
            val decoded = json.decodeFromString<VaultData>(plain.toString(Charsets.UTF_8))
            val existingIds = existing.entries.mapTo(HashSet()) { it.id }
            val importedEntries = decoded.entries.map { entry ->
                if (entry.id in existingIds) entry.copy(id = java.util.UUID.randomUUID().toString()) else entry
            }
            val mergedCategories = (existing.categories + decoded.categories)
                .filter { it.isNotBlank() }
                .distinct()
            val merged = VaultData(
                entries = existing.entries + importedEntries,
                categories = mergedCategories,
            )
            return merged to importedEntries.size
        } finally {
            password.fill('\u0000')
            keyBytes.fill(0)
        }
    }

    fun exportCsv(data: VaultData, output: OutputStream) {
        OutputStreamWriter(output, Charsets.UTF_8).use { writer ->
            // UTF-8 BOM makes Chinese text display correctly in common desktop spreadsheet apps.
            writer.write("\uFEFF")
            writer.write("title,username,password,website,category,note,createdAt,updatedAt\r\n")
            data.entries.filter { it.deletedAt == null }.forEach { entry ->
                val values = listOf(
                    entry.title,
                    entry.username,
                    entry.password,
                    entry.website,
                    entry.category,
                    entry.note,
                    entry.createdAt.toString(),
                    entry.updatedAt.toString(),
                )
                writer.write(values.joinToString(",") { csvCell(it) })
                writer.write("\r\n")
            }
            writer.flush()
        }
    }

    /**
     * Imports common password-manager CSV exports.
     * Supports UTF-8/UTF-8 BOM, UTF-16LE/BE, GB18030, comma/semicolon/tab/pipe separators,
     * localized Chinese headers, and common aliases used by Chrome, Bitwarden, LastPass,
     * 1Password and KeePass exports.
     */
    fun importCsv(input: InputStream, existing: VaultData): VaultData {
        val bytes = input.readBytes()
        require(bytes.isNotEmpty()) { "CSV 文件为空。" }
        val text = decodeCsv(bytes)
            .removePrefix("\uFEFF")
            .removePrefix("\u0000")
            .let { content ->
                val firstLine = content.lineSequence().firstOrNull().orEmpty().trim()
                if (firstLine.startsWith("sep=", ignoreCase = true)) {
                    val lineBreak = content.indexOfFirst { it == '\n' || it == '\r' }
                    if (lineBreak >= 0) content.drop(lineBreak + 1).dropWhile { it == '\n' || it == '\r' } else ""
                } else content
            }
        require(text.isNotBlank()) { "CSV 文件没有可读取的内容。" }

        val delimiter = detectDelimiter(text)
        val rows = parseCsv(text, delimiter).filter { row -> row.any { it.isNotBlank() } }
        require(rows.isNotEmpty()) { "CSV 文件没有可读取的记录。" }

        val titleAliases = setOf(
            "title", "name", "item", "itemname", "sitename", "label", "recordname", "entryname",
            "accountname", "credentialname", "service", "名称", "名稱", "标题", "標題", "项目", "項目",
            "记录名称", "紀錄名稱", "登录名称", "登入名稱", "网站名称", "網站名稱",
        )
        val usernameAliases = setOf(
            "username", "user", "loginusername", "loginname", "loginid", "login", "account", "accountid",
            "userid", "userlogin", "useraccount", "email", "emailaddress", "账号", "帳號", "帐号", "賬號",
            "用户名", "使用者名稱", "電子郵件", "邮箱", "郵箱", "用户", "使用者",
        )
        val passwordAliases = setOf(
            "password", "passwd", "pwd", "pw", "pass", "passcode", "passwort", "motdepasse",
            "contraseña", "senha", "loginpassword", "passwordvalue", "secret", "secretkey", "passphrase",
            "пароль", "密码", "密碼", "登录密码", "登入密碼", "口令", "密钥", "密鑰",
        )
        val websiteAliases = setOf(
            "url", "uri", "website", "web", "site", "loginuri", "loginurl", "address", "loginaddress",
            "webaddress", "网址", "網址", "网站", "網站", "链接", "連結", "登录网址", "登入網址",
        )
        val categoryAliases = setOf(
            "category", "folder", "group", "grouping", "tag", "tags", "分类", "分類", "分组", "分組", "文件夹", "資料夾", "标签", "標籤",
        )
        val noteAliases = setOf(
            "note", "notes", "extra", "comments", "comment", "memo", "remarks", "备注", "備註", "说明", "說明", "描述",
        )
        val passwordHeaderAliases = setOf(
            "password", "passwd", "pwd", "pw", "pass", "passcode", "passwort", "motdepasse",
            "contraseña", "senha", "loginpassword", "passwordvalue", "пароль", "密码", "密碼",
            "登录密码", "登入密碼", "口令", "密钥", "密鑰",
        )
        val weakerPasswordHeaderAliases = setOf("secret", "secretkey", "passphrase")
        val headerRowIndex = rows.take(20).indexOfFirst { row ->
            val passwordColumn = findHeaderIndex(row, passwordHeaderAliases, "password", "passwd", "pwd", "pass", "密码", "密碼")
            val weakPasswordColumn = findHeaderIndex(row, weakerPasswordHeaderAliases)
            val titleColumn = findHeaderIndex(row, titleAliases)
            val usernameColumn = findHeaderIndex(row, usernameAliases, "username", "user", "loginname", "email", "账号", "帳號")
            val websiteColumn = findHeaderIndex(row, websiteAliases, "url", "website", "网址", "網址")
            val recognizedFields = listOf(
                titleColumn, usernameColumn, passwordColumn, websiteColumn,
                findHeaderIndex(row, categoryAliases, "category", "folder", "group", "分类", "分類"),
                findHeaderIndex(row, noteAliases, "note", "notes", "备注", "備註"),
            ).filter { it >= 0 }.distinct().size
            val strongHeader = passwordColumn >= 0 && (recognizedFields >= 2 || row.size == 1)
            val weakHeader = weakPasswordColumn >= 0 && (titleColumn >= 0 || usernameColumn >= 0 || websiteColumn >= 0)
            strongHeader || weakHeader
        }

        val dataRows: List<List<String>>
        val titleIndex: Int
        val usernameIndex: Int
        val passwordIndex: Int
        val websiteIndex: Int
        val categoryIndex: Int
        val noteIndex: Int

        if (headerRowIndex >= 0) {
            val header = rows[headerRowIndex]
            dataRows = rows.drop(headerRowIndex + 1)
            titleIndex = findHeaderIndex(header, titleAliases)
            usernameIndex = findHeaderIndex(header, usernameAliases, "username", "user", "loginname", "email", "账号", "帳號")
            passwordIndex = findHeaderIndex(header, passwordAliases, "password", "passwd", "pwd", "pass", "密码", "密碼")
            websiteIndex = findHeaderIndex(header, websiteAliases, "url", "website", "网址", "網址")
            categoryIndex = findHeaderIndex(header, categoryAliases, "category", "folder", "group", "分类", "分類")
            noteIndex = findHeaderIndex(header, noteAliases, "note", "notes", "备注", "備註")
            require(passwordIndex >= 0) {
                "已识别到 CSV 表头，但未找到密码列。请检查是否包含 password、pwd、passwd 或‘密码’列。"
            }
        } else {
            dataRows = rows
            val widest = dataRows.maxOfOrNull { it.size } ?: 0
            require(widest >= 2) { "无法识别 CSV 格式。请至少提供名称和密码两列，或使用带表头的 CSV。" }
            titleIndex = 0
            usernameIndex = if (widest >= 3) 1 else -1
            passwordIndex = if (widest >= 3) 2 else 1
            websiteIndex = if (widest >= 4) 3 else -1
            categoryIndex = -1
            noteIndex = if (widest >= 5) 4 else -1
        }

        val imported = dataRows.mapIndexedNotNull { rowNumber, row ->
            val password = row.getOrNull(passwordIndex).orEmpty()
            if (password.isEmpty()) return@mapIndexedNotNull null

            val website = row.getOrNull(websiteIndex).orEmpty().trim()
            val username = row.getOrNull(usernameIndex).orEmpty().trim()
            val category = row.getOrNull(categoryIndex).orEmpty().trim()
            val titleFromFile = row.getOrNull(titleIndex).orEmpty().trim()
            val title = titleFromFile.ifBlank {
                website.ifBlank { username.ifBlank { "Imported password ${rowNumber + 1}" } }
            }
            VaultEntry(
                id = java.util.UUID.randomUUID().toString(),
                title = title,
                username = username,
                password = password,
                website = website,
                note = row.getOrNull(noteIndex).orEmpty(),
                category = category,
            )
        }
        require(imported.isNotEmpty()) {
            "没有导入任何记录。请确认 CSV 中存在非空密码，并检查列名或列顺序。"
        }
        val discoveredCustomCategories = imported
            .map { it.category }
            .filter { it.isNotBlank() }
            .distinct()
        val mergedCategories = (existing.categories + discoveredCustomCategories).distinct()
        return VaultData(
            entries = existing.entries + imported,
            categories = mergedCategories,
        )
    }

    private fun decodeCsv(bytes: ByteArray): String {
        val utf16LeBom = bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()
        val utf16BeBom = bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()
        if (utf16LeBom) return String(bytes, 2, bytes.size - 2, Charsets.UTF_16LE)
        if (utf16BeBom) return String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE)
        if (bytes.size >= 8) {
            val evenZeros = bytes.indices.count { it % 2 == 0 && bytes[it] == 0.toByte() }
            val oddZeros = bytes.indices.count { it % 2 == 1 && bytes[it] == 0.toByte() }
            val half = bytes.size / 2
            if (oddZeros > half / 3 && oddZeros > evenZeros * 2) return String(bytes, Charsets.UTF_16LE)
            if (evenZeros > half / 3 && evenZeros > oddZeros * 2) return String(bytes, Charsets.UTF_16BE)
        }
        val utf8Bytes = if (bytes.size >= 3 && bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte()) {
            bytes.copyOfRange(3, bytes.size)
        } else bytes
        return try {
            Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(utf8Bytes))
                .toString()
        } catch (_: Exception) {
            Charset.forName("GB18030").decode(ByteBuffer.wrap(utf8Bytes)).toString()
        }
    }

    private fun normalizeHeader(value: String): String = value
        .removePrefix("\uFEFF")
        .trim()
        .lowercase(Locale.ROOT)
        .filter { it.isLetterOrDigit() }

    private fun findHeaderIndex(header: List<String>, aliases: Set<String>, vararg fuzzyAliases: String): Int {
        val normalizedAliases = aliases.map(::normalizeHeader).toSet()
        val exact = header.indexOfFirst { normalizeHeader(it) in normalizedAliases }
        if (exact >= 0) return exact
        val fuzzy = fuzzyAliases.map(::normalizeHeader).filter { it.isNotEmpty() }
        return header.indexOfFirst { cell ->
            val key = normalizeHeader(cell)
            key.isNotEmpty() && fuzzy.any { key.contains(it) }
        }
    }

    private fun detectDelimiter(text: String): Char {
        val candidates = listOf(',', ';', '\t', '|')
        val counts = candidates.associateWith { delimiter ->
            var quoted = false
            var count = 0
            var index = 0
            while (index < text.length) {
                val char = text[index]
                if (char == '"') {
                    if (quoted && index + 1 < text.length && text[index + 1] == '"') index++
                    else quoted = !quoted
                } else if (!quoted && (char == '\n' || char == '\r')) {
                    break
                } else if (!quoted && char == delimiter) {
                    count++
                }
                index++
            }
            count
        }
        return candidates.maxByOrNull { counts[it] ?: 0 }?.takeIf { (counts[it] ?: 0) > 0 } ?: ','
    }

    private fun csvCell(value: String): String = "\"${value.replace("\"", "\"\"")}\""

    private fun parseCsv(text: String, delimiter: Char): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val row = mutableListOf<String>()
        val cell = StringBuilder()
        var quoted = false
        var index = 0
        while (index < text.length) {
            val char = text[index]
            if (quoted) {
                when {
                    char == '"' && index + 1 < text.length && text[index + 1] == '"' -> {
                        cell.append('"')
                        index++
                    }
                    char == '"' -> quoted = false
                    else -> cell.append(char)
                }
            } else {
                when (char) {
                    '"' -> if (cell.isEmpty()) quoted = true else cell.append(char)
                    delimiter -> {
                        row += cell.toString()
                        cell.clear()
                    }
                    '\n' -> {
                        row += cell.toString().trimEnd('\r')
                        rows += row.toList()
                        row.clear()
                        cell.clear()
                    }
                    '\r' -> {
                        if (index + 1 >= text.length || text[index + 1] != '\n') {
                            row += cell.toString()
                            rows += row.toList()
                            row.clear()
                            cell.clear()
                        }
                    }
                    else -> cell.append(char)
                }
            }
            index++
        }
        if (cell.isNotEmpty() || row.isNotEmpty()) {
            row += cell.toString()
            rows += row.toList()
        }
        return rows
    }
}
