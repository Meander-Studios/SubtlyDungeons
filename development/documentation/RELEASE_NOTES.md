# [6.1] - 12/20/26
This update we,'ve been fixing bugs, ~~stealing~~ porting features from Bedrock Edition, and hiding the magic behind your pets following you!

## New Features
### Invisible Armor Toggle
- Added Invisible Armor button to the player inventory
- Ported from Bedrock Edition
- Must be enabled via GameRule

### Textures
- Added baby Frostbite leader texture

### GameRules
- Added Invisible Armor GameRule

## Changes
### Custom Terrain Settings
- Marginally improved the custom terrain system
    - Oceans should look much nicer and much deeper!
- Biome and continent scale are now back to being just 50% larger.

### Sneaky Tamed Animal Teleporting
- Tamable animals (wolves, cats, etc.) will now be more subtle when they teleport to their owners
- Tamed animals will no longer teleport if their owner can see them
- Tamed animals will no longer teleport if their owner can see the location their tamable wants to teleport to
- Can be disabled by disabling the Advanced Mobs GameRule

### Title Screen
- Changed the Title Screen to look a little bit different!
- The new design is somewhat inspired by Bedrock Edition!

### Recipes
- Changed Wood and Log slabs and stairs to be usable as cooking fuel

## Technical Changes
### Data Tags
- Added `invisibility_reactive_equipment` item tag

### Bug Fixes & Optimizations
- Fixed a bug causing biome names to show their registry identifier, rather than their name
- Fixed a typo relating to discreet (not DISCRETE!) weapons
- Fixed custom terrain sliders not properly snapping
- Fixed false log warning about Sunkens not having attributes
- Fixed bug preventing Conduit advancements from being granted