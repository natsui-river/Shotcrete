# Shotcrete

A lightweight SpigotMC plugin that allows players to place sand and gravel in mid-air. When enabled, these blocks ignore gravity and remain stationary even when surrounding blocks are destroyed.

## **Sand & Gravel Stabilization**

* **Gravity Protection:** When a player with the feature enabled places sand or gravel, the block is temporarily protected internally, disabling its gravity.
* **Chain Propagation:** The protection isn't limited to newly placed blocks. If a player with the feature enabled destroys a block adjacent to any sand or gravel, the plugin automatically detects and protects the remaining blocks, preventing a collapse. This ensures that even pre-existing structures remain suspended when their support is removed.
* **Piston Compatibility:** Protected blocks can be pushed or pulled by pistons just like normal blocks. The anti-gravity protection stays active even after the block has been moved to its new position.
* **Protection Lifetime:** A player's protection is removed when they disable the feature or log out, and when the server restarts.
* **Normal Mode:** Disables gravity for **Sand, Suspicious Sand, Red Sand, Gravel,** and **Suspicious Gravel.**
* **Advanced Mode:** In addition to Normal Mode, gravity is disabled for **Anvils, Dragon Eggs, Concrete Powder,** and **Scaffolding.**

## **Multilingual Support**

* **Supports 37 languages:** 日本語 (`ja`), English (`en`), 简体中文 (`zh`), 한국어 (`ko`), Español (`es`), Português (`pt`), Русский (`ru`), Deutsch (`de`), Français (`fr`), 繁體中文 (`zh_tw`), Svenska (`sv`), Dansk (`da`), Norsk (`no`), Suomi (`fi`), Íslenska (`is`), Nederlands (`nl`), Gaeilge (`ga`), Italiano (`it`), Ελληνικά (`el`), Malti (`mt`), Polski (`pl`), Čeština (`cs`), Slovenčina (`sk`), Magyar (`hu`), Română (`ro`), Български (`bg`), Українська (`uk`), Eesti (`et`), Latviešu (`lv`), Lietuvių (`lt`), Hrvatski (`hr`), Slovenščina (`sl`), Српски (`sr`), Türkçe (`tr`), Tiếng Việt (`vi`), ไทย (`th`), Bahasa Indonesia (`id`)
* The system automatically detects the player's Minecraft client language and displays messages in the corresponding language.
* For unsupported languages, the server's default language will be used. You can configure this in `config.yml` under the language setting (setting it to `auto` will automatically detect the language based on the server's OS).
* To set Norwegian as the server language, keep the quotes: `language: "no"`. Without them, YAML reads `no` as `false`.
* Language files are created only for the languages actually used. You can edit them, or add your own `messages_<code>.yml`.
* When the plugin is updated, new messages are added to your language files while your customized messages are kept.
* Players can also manually set their language using the `/shotcrete lang` command. These individual settings will persist even after a server restart.

## **Commands**

* `/shotcrete` – Toggles the stabilization feature on/off (Normal Mode).
* `/shotcrete advanced` – Toggles the stabilization feature on/off (Advanced Mode).
* `/shotcrete on [player]` – Enables Normal Mode.
* `/shotcrete advanced <player>` – Enables Advanced Mode for the specified player.
* `/shotcrete off [player]` – Disables the feature and removes that player's protection.
* `/shotcrete lang` – Displays the current language setting, its source (manual/automatic), and the available languages.
* `/shotcrete lang <code>` – Changes your language (e.g. `ja`, `en`, `zh_tw`; see the list under Multilingual Support, or use a custom one).
* `/shotcrete lang reset` – Clears the manual language setting and reverts to automatic detection.
* `/shotcrete reload` – Reloads `config.yml` and the language files. Nothing changes if one of them cannot be read. Can also be used from the console.

The console and command blocks can use `on`, `off`, and `advanced` by specifying a player. Selectors such as `@p` are supported.

## **Permissions**

* `shotcrete.use` – Allows using `/shotcrete` (everyone by default).
* `shotcrete.admin` – Allows using `reload` (OP by default).
* `shotcrete.others` – Allows changing other players' settings (OP by default).

## **Developer API**

* Get `ShotcreteAPI` from Bukkit's ServicesManager to change a player's mode, or to protect and unprotect blocks.
* Protection added through the API stays after players log out. It is removed when the server restarts or the owning plugin is disabled.
* Cancel `ShotcreteProtectEvent` to stop a block from being protected.

## **License**

This plugin is licensed under the MIT License.
