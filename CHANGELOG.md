# Changelog

## 1.1.9
- Removed the visible repository URL subtitle on the About Author row in `SettingsPage` while keeping the tap-to-open GitHub confirmation dialog.
- Replaced invalid `COUITheme.textStyles.titleL/titleM/titleS` references with valid COUI 2.1.0 `headlineM/headlineXS/buttonM` styles.
- Fixed `pageScope` declaration order before `SideEffect` in `HomePage` and appended `.toList()` to filter chains.
- Extracted `COUITheme.colorScheme.isDark` out of `SideEffect` into `@Composable` scope in `KeyVaultApp`.
- Converted 24 `quadraticTo` calls in `NavIcons.SettingsFilled` to mathematically equivalent cubic Bezier `curveTo` calls.

## 1.1.8
- Changed application ID, namespace, and Kotlin package structure from `com.keyvault.app` to `com.cipher.coui`.

## 1.1.7
- Localized the author name in `SettingsPage` About section (`Wuwei` in English, `無未` in Chinese).
- Turned the author row into an `ArrowPreference` displaying `https://github.com/Wuweio/Cipher-COUI` with a `CouiBlurredDialog` confirmation before opening the repository in the browser.

## 1.1.6
- Kept `CouiTopBarStyle.Large` during edit mode on `HomePage` so "Selected N" starts at the large title position and shrinks on scroll, with the Select All button aligned to it and lerping smoothly up into the collapsed bar.
- Updated `ic_launcher_foreground.xml` to match `LockPage`'s `CipherAppIconBadge` proportions without the extra inner squircle ring.
- Rebuilt `NavIcons.SettingsFilled` as a 6-tooth ColorOS gear matching `COUIIcons.Settings` in size and center `(12, 12)`.
- Updated the bottom note in `SettingsPage` to remind users to back up before uninstalling.
- Removed unused string keys (`csv_warning`, `disabled`), unused imports (`CardListGroup`, `Spacer`, `height`), and obsolete `HomeEditBarState` fields (`allSelected`, `onToggleSelectAll`).

## 1.1.5
- Unified the master password `TextField` on `LockPage` to use `TextFieldMode.Line` and the built-in COUI `showPasswordToggle = true`, matching all other password inputs across the app.

## 1.1.4
- Switched edit-toolbar category icon from `COUIIcons.FolderFill` to `COUIIcons.Folder` to match the outlined style of `Sort`, `Delete`, and `Back`.
- Switched `HomePage` top bar to `CouiTopBarStyle.Small` during edit mode so the "Selected N" title and top-bar Select All button align on the exact same horizontal row.
- Added long-press on any Home category chip to open Category Management (`CategoriesPage`).
- Removed the plaintext CSV warning subtitle under "Export data" in `SettingsPage`.

## 1.1.3
- Redesigned `LockPage` with the Cipher squircle app icon badge, a COUI squircle button for toggling password visibility, and a cohesive COUI capsule button for biometric unlock inside the credential card.
- Replaced the bottom edit toolbar's "Select all" item with "Category" (`BatchCategoryDialog` to move selected passwords into any category or Uncategorized), and moved "Select all / Deselect all" to the top bar with new `SelectAllOutlined` / `SelectAllFilled` icons.
- Fixed drag-to-reorder failing to move by computing drag deltas in absolute window coordinates (`LayoutCoordinates.localToWindow`) instead of local handle coordinates that shifted with `Card.translationY`, and keeping `Modifier.springChain` stable on `LazyColumn` throughout the gesture.

## 1.1.2
- Fixed drag-to-reorder handle not dragging by replacing `detectDragGestures` with immediate `awaitEachGesture` / `awaitFirstDown` event consumption on `ReorderGripHandle` (setting `draggingId` on touch-down before `LazyColumn` scroll can intercept) and disabling `Card` click handling during `reorderMode`.
- Added double-tap to scroll back to top on Home (both double-tapping the Home top bar and double-tapping the Home bottom navigation tab).
