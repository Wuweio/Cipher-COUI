# Cipher · 基于 COUI 2.1.0 的本地加密密码管理器

> 当前源码版本：**1.1.9** ｜ 最低支持 **Android 13（API 33）** ｜ 应用 ID `com.cipher.coui`

Cipher 是一款纯本地的 Android 加密密码管理器，基于 **COUI 2.1.0 / COUI-Kit** 组件库（Compose）构建。所有数据仅存储在设备本地，无任何网络上传或账号体系。作者：[Wuweio](https://github.com/Wuweio)。

## 核心功能

- **首页**：COUI 顶部搜索、分类与密码卡片列表；长按进入多选，支持批量移入回收站、批量移动分类；拖动排序模式；点按条目打开 COUI 底部详情/编辑弹层；双击顶栏或底部导航标签回到顶部。
- **生成**：4–20 位密码长度滑块、强度提示、重新生成/复制，以及大写、小写、数字、符号、允许重复字符开关。
- **设置**：跟随系统/浅色/深色主题、主密码、生物识别解锁、禁止截图与录屏、简体中文/繁体中文/English、回收站、CSV 导入/导出。
- **CSV 兼容性**：支持 UTF-8 / UTF-8 BOM、UTF-16 LE/BE（含或不含 BOM）、GB18030；支持逗号、分号、Tab、竖线分隔及带引号字段和多行备注；识别中英文及常见密码管理器列名。导入为追加合并，不清空原密码库。

## 安全架构

- **AES-256-GCM + Android Keystore**：密码库序列化后使用 AES-256-GCM 加密，密钥生成与保管由 Android Keystore 负责，不落盘明文。
- **主密码 PBKDF2-HMAC-SHA256**：仅保存带随机盐的校验值（210,000 次迭代），不保存明文；哈希校验在 IO 线程执行，避免阻塞 UI。
- **生物识别**：AndroidX `BiometricPrompt` 的 `BIOMETRIC_STRONG` 级别。
- **隐私防护**：`FLAG_SECURE` 阻止截图与录屏；关闭 Android 应用备份，避免备份与 Keystore 密钥不匹配。

**安全边界**：主密码负责应用访问验证；密码库由 Android Keystore 密钥加密，两者是独立的密钥派生流程。已 Root 或被恶意控制的系统不属于本应用能够完全防御的威胁模型。请勿把明文 CSV 留在共享目录或网盘中。

## 环境要求

- Android Studio / Gradle，JDK **21**
- Android SDK Platform **37**、Build Tools **37.0.0**
- Gradle Wrapper **9.6.1**、Kotlin **2.4.10**、AGP **9.3.1**
- 首次构建需联网，从 Maven Central 下载 COUI 2.1.0 与 AndroidX 依赖

## 本地构建

1. 克隆或下载本仓库。
2. 在 Android Studio 中打开项目根目录（即本 README 所在目录）。
3. 等待 Gradle Sync 完成。
4. 选择 `app` 运行配置，或在项目根目录执行：

```bash
./gradlew :app:assembleDebug
```

Windows PowerShell：

```powershell
.\gradlew.bat :app:assembleDebug
```

## 目录结构

```text
app/                 Android application、Manifest、MainActivity
shared/              COUI 页面、导航、密码库与加密实现
  src/androidMain/   Android 实现与 Compose UI
build.gradle.kts     根构建脚本
gradle/              Version Catalog（libs.versions.toml）、Gradle Wrapper
```

## COUI 依赖

`coui-ui`、`coui-preference`、`coui-icons`、`coui-blur`、`coui-nav`、`coui-squircle`（均为 2.1.0，来自 Maven Central）。

## 许可

COUI 项目及本项目中基于其示例/技能参考整理的辅助文件按原项目 Apache-2.0 许可使用，见 `LICENSE-COUI-APACHE-2.0` 与 `THIRD_PARTY_NOTICES.md`。
