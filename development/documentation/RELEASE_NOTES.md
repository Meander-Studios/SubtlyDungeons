# [6.0 Temperate Tides Part 1] - 12/8/26
Temperate Tides Part 1 has released! We're setting up for even more Aquatic changes in the near future, so keep an eye out! Today's update introduces The Sunken, an aquatic skeleton with arrows that fly straight through the water, alongside some tweaks to the Snow Golem and some additions to make your game more challenging.

There are also tons of bug fixes and new credits. Big shout out to the newest members of the Subtly Dungeons crew!

## New Features
- Added The Sunken mob
- Added Nautical Enchantment
- Added Colossal Squid variants
- Added Chocolate Bottle
- Added Frigid Water
- Added Log Block slabs
- Added Stem Block slabs
- Added chilled Snow Golems

### Chocolate Bottle
- Added Chocolate Bottles, which can be crafted with Sugar, Cocao Beans, and a Water Bottle
- Will reset the drinker's Freezing ticks to 0

### Frigid Water
- When enabled via GameRule, water in cold environments can cause players to freeze
- Can be negated by having light sources nearby

### The Sunken
- A new aquatic Skeleton variant
- Drops coral, bones, and arrows
- Not too hard to evade!

### Monster Variant Spawning
- Biome specific monster variants (Husk, Parched, Frostbite, Strays, Bogged, Drowned, Sunken) will now start to spawn in place of their normal variants
  - The variant to temperate monster ratio will grow with Local Difficulty
    - Variants will take up 100% of spawns when Local Difficulty is greater than 3.0 (Hard mode )
  - Variant biome priority is Cold -> Dry -> Swampy -> Aquatic
    - For example, a snowy beach will prioritize a Frostbite spawn over a Drowned spawn

### Zombie Leaders
- Added unique Frostbite Leader texture

### Colossal Squids
- Added a small chance for giant Squids to spawn in Deep Cold Oceans and Deep Frozen Oceans

### Enchantments
- Added Nautical enchantment
  - Treasure enchantment for crossbows (and bows, secondarily)
  - Removes the extra fluid resistance from arrows fired underwater

### Blocks
- Added Log Slabs
- Added Stripped Log Slabs
- Added Stem Slabs
- Added Stripped Stem Slabs

### GameRules
- Added Harsh Environments
  - When enabled, certain environments become hazardous to players without proper equipment
  - False by default
  - Currently, this only toggles frigid water

### UI
- Added new experimental Multiplayer UI

## Changes
### World Generation
- Modified all biomes to be twice as large as their vanilla sizes
- Modified Custom Terrain Settings system to snap to powers of 2
  - This should help chunk performance
  - The new maximum size is 16 times as large
  - The new minimum size is 16 times as small

### Combat
- Reverted change to projectile y-axis momentum

### Chilled Snow Golems
- Snow Golems that are standing on Blue Ice will now throw Ice Balls instead of Snowballs

### Monsters
#### Stray
- Changed Strays to shoot and drop Freezing Tipped Arrows
- Changed Strays to spawn in Snowy Beaches, Snowy Taigas, and Groves

#### Frostbite
- Changed Frostbites to spawn in Snowy Beaches, Snowy Taigas, and Groves

#### Parched
- Changed Strays to spawn in Badlands and Eroded Badlands

#### Husk
- Changed Frostbites to spawn in Badlands and Eroded Badlands

#### Drowned
- Changed Drowned to replace Zombie spawns in Beach biomes.

#### Skeleton Horse
- Now burn in daylight. Mojang started to add this feature but didn't keep it. Likely to prevent players from losing their horses when they update!

### Blocks
- Changed Ice to no longer cause cold wind noises

### Crafting
- Golden Apples and Enchanted Golden Apples will no longer unlock the Apple Pie recipe
- Red Mushrooms and Shelf Mushrooms will now unlock the Pottage recipe
- Sticks Apples will no longer unlock the Lit Campfire recipe

### Sounds
- Changed Chorus Flower growth sounds to be audible from further distances
- Changed Endermite ambient, death, and hurt sounds
- Changed ambient Grass subtitles to "Grass stirs"

### Splash Text
- Added "Save the world — go outside!"
- Added "Also try Minecraft Dungeons 2!"

### Credits
- Added Mushinx, Rale, SK4RDY, James Robinett, Artemis Ribeiro, and Cameron Fisher!
  - Big thanks to those who were able to volunteer and/or join the Subtly Dungeons team!

## Technical Changes
### Data Tags
- Added `dyed_terracotta_stairs` block item tag
- Added `dyed_terracotta_slabs` block item tag
- Added `chills_snow_golem` block tag
- Added `required_for_leaf_ambience` block tag
- Added `spawns_cold_variant_monsters` biome tag
- Added `spawns_dry_variant_monsters` biome tag
- Added `spawns_swampy_variant_monsters` biome tag
- Added `spawns_aquatic_variant_monsters` biome tag
- Added `has_frigid_water` biome tag
- Added `supports_deep_water_vision` mob effect tag
- Renamed `silent_foliage` block tag to `has_silent_bugs`

### Bug Fixes & Optimizations
- Fixed bug causing all skins to appear slim on the Title Screen
- Fixed bug causing the Experimental GUI settings option to display twice
- Fixed bug causing flaming arrows to destroy non-flammable blocks
- Fixed [[Bug #81]](https://github.com/Meander-Studios/SubtlyDungeons/issues/81) - Multiplayer Server fails with custom icon
- Fixed bug causing Terracotta Blocks to not have a specified tool
- Fixed bug causing the underwater situations to look dark even with effects that should prevent visual darkness
- Fixed memory leaks relating to occlusion
- Fixed bug causing Conduit advancements to be granted incorrectly
- Fixed bug preventing Command Macros from being listed properly in the Controls Screen
- Fixed bugs related to data-driven scansorial entities
- Fixed Deep Frozen Ocean Snow Blocks not playing wind sounds