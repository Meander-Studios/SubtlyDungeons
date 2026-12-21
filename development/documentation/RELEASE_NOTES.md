# [6.2] - UNRELEASED

## New Features
### Server-Safe Mode Mode
- Added Server-Safe Mode
- When enabled, players can join Realms and Servers that do not have Subtly Dungeons installed
- Is togglable from the Online Options screen

### Dye Cauldrons
- Added Dye Cauldrons
- Leather and Wolf Armor may be dyed this way
- From Bedrock Edition!

### Snowy Leaves
- Added Snowy Leaves
- Leaves will transition to white during snow
- From Bedrock Edition!

### Tutorial Tooltips
- Added Tutorial Tooltips
- Brief descriptions of certain items in their tooltips
- Can be disabled via Options
    - Diabling Tutorials will also disable tutorial toasts
- Are data-driven
    - You can make your own! Or change the existing ones!
- Also from Bedrock Edition!
    - Developer Note: We had this idea before Mojang added it to the game!
- Developer Note: We believe that finding new things and testing them out on your own is part of the fun. This system will likely not expand beyond redstone blocks & certain functional items.

### Shield Indicator
- Added Shield Indicator option

## Changes
### Leather Armor
- Changed Leather armor so that the brown pads are also slightly dyed
- Directly from [Colourful Leather Armour](https://modrinth.com/resourcepack/colourful-leather-armour)!

### Crafting
- Removed the ability to repair items via Crafting Table
    - Items may still be repaired via grindstone or enchantment table

### Crosshair
- Changed crosshair to be dynamic
- Crosshair will now change when the player is able to place a block
- Mojang originally did this during Village & Pillage

## Technical Changes
### Resource Pack
- Added the `tooltip_tutorials` resource format at `assets/<namespace>/tooltip_tutorials/<path>.json`.

#### Tooltip Tutorial
- `items` - A single item or item tag ID, or a list of IDs, to attach a tutorial to
- `description` - A single text component or list of text components displayed in the item tooltip

### Data Tags
- Added `tooltip_tutorial/redstone/redstone_conductors` block item tag
- Added `tooltip_tutorial/redstone/redstone_powered` block item tag
- Added `tooltip_tutorial/redstone/redstone_power_sources` block item tag

### Bug Fixes & Optimizations