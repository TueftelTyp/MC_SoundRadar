# SoundRadar v1.5
Client-side spatial sound HUD for Minecraft 26.3 (Fabric). Press R to toggle; rebind it in Controls. Configure in Mod Menu or `config/soundradar.json`. Only spatial sounds with active client audio channels are shown. Nearby player-sound filtering is approximate, not source-entity identification. Rear and below directions share some screen space. Pixel icons are drawn directly in the HUD.

## Build
Install JDK 25 and run `build.bat` (downloads Gradle if required). Output: `build/libs/SoundRadar-1.5.jar`. Install Fabric API alongside the mod; Mod Menu is optional. Source review and resource checks completed; a full Java 25 Fabric build and in-game test are still required. The GitHub contact URLs are proposed repository URLs, not verified existing pages; change them in `src/main/resources/fabric.mod.json` if necessary.

## Version 1.1
- Transparent, multicolor entity icons selected from sound IDs. Unknown sounds use a neutral speaker icon.
- Separate settings page: separate splash, swimming, slime squish/jump and footstep filters. Existing configurations keep all four enabled by default.
- Sound ID allow/block lists support `*` wildcards (e.g. `minecraft:entity.*.splash`).

## Version 1.2
- Removed the downward V marker; elevation still affects icon placement.
- New configurations default to disabled and a 16-block radius (the usual vanilla sound attenuation distance). Existing saved settings are preserved.
- Sound event filters are on page 7; blocked and allowed IDs are on the final page.

## Version 1.4
- Preserved custom Mod Menu icon and synchronized version metadata.
- Skip sound tracking while disabled; clear markers on toggle-off.
- Normalize empty sound filters and null category entries; save configuration via temporary file.
- Adaptive settings panel spacing and fixed category order.
- Keep distance labels within the HUD.

## Sound catalog
Open the catalog from settings page 7. Search, expand groups and scroll with the mouse wheel. Group switches affect all registered events in that group, including hidden search results. Changes are saved with the main settings Save button. `disabledSounds` stores exact sound IDs; existing category, special, whitelist and blacklist filters still apply independently. Group classification is heuristic and unknown sounds are retained.

## Version 1.5
- One-time startup preference reset on upgrade: radar starts disabled; remembering state is off. Users may opt in again. Other settings are preserved.
- Creature and other-sound tabs; localized alphabetical sorting, indentation and expansion arrows. Search covers both tabs. Vanilla translations and common action translations are preferred; unknown IDs remain visible.
- Toggle key is ignored in menus.
