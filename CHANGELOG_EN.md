# GoetyDelight 1.5.4 — English Changelog

## Additions

### Soul Cage

- Added the `goetydelight:soul_cage` block and block item. After inserting a capture cage containing a mob, it automatically simulates killing it and collects drops and experience.
- Added the Soul Cage GUI:
  - 27 item storage slots;
  - a soul supply slot and a mob-containing capture cage slot;
  - start/stop, target dummy toggle, and attack interval adjustment;
  - recent attack records, possible drops, and JER drop previews;
  - claiming stored experience.
- Souls are consumed per second; consumption depends on the target's max health, boss status, and configuration.
- While running, the cage has a 3×3×3 explosion-protected area: explosions originating inside are cancelled, explosions from outside do not damage blocks or entities inside, and explosions caused by mobs simulated by the cage are also cancelled.
- The two special slots now have hover hints: "Add soul supply" on the left and "Add a capture cage containing a mob" on the right.
- Added configuration for target dummy max health, base soul cost, extra soul cost per health point, boss soul cost multiplier, attack interval bounds, max attack records, boss health threshold, and banned mobs.
- Supports JER drop previews.

### Can of Candy and Candy System

- Added the "Can of Candy" block and block item:
  - holds 11 candies;
  - accepts Ruby Hard Candy, Emerald Hard Candy, and Shadow Crystal Candy;
  - supports filling and emptying in the crafting grid, and preserves and returns its contents when broken;
  - can directly throw candies, applying their effects when hitting mobs;
  - can be used on mobs to feed them candy.
- Candy effects:
  - Emerald Hard Candy: Nourishment, Speed II, Spell Mastery I;
  - Shadow Crystal Candy: 0 hunger but +3 saturation, providing Chill Hide II, Cursed, and Regeneration IV.
- The Can of Candy item tooltip displays the counts of all three candy types.
- Added the Can of Candy recipe and fill/empty recipes.

### Foods and Drinks

- Added Jade Sugar Powder, Jade Cool Tea, Ghost Cake and slices, Triple Ice Cream, Sky Cake, Strawberry Cake and slices.
  - Jade Sugar Powder: 1 hunger, 10 seconds of Nourishment, 15 seconds of Speed II;
  - Jade Cool Tea: 4 hunger, 150 seconds of Nourishment, 180 seconds of Speed I, 30 seconds of Chill Hide I;
  - Ghost Cake: 4 servings, can be sliced into slices with a knife; slices restore an additional 450 soul energy;
  - Triple Ice Cream: 3 servings, each consumption providing effects for a different stage (Night Vision / Speed / Haste and Chill Hide);
  - Sky Cake: 4 servings; after eating, changes the weather and triggers levitation and elytra/storm-related effects;
  - Strawberry Cake: a cooking-pot dish that can use a cake as its container.
- Consumption effects of new/reworked foods are now displayed in item tooltips.
- Added the Apogee and Cyberpsychosis status effects; Sky Cake triggers storm lift and elytra effects.
- Added the hidden item "David Martinez": it can be drunk or placed, and has custom visuals and status effects; it does not appear in creative tabs, JEI, or EMI.

### Hidden Items and Display Filtering

- Hidden items in `ModCreativeModTabs` and items in the configured blacklist are now uniformly filtered from:
  - vanilla creative tabs and the creative search tab;
  - the JEI item list;
  - the EMI item list.
- David Martinez is treated as a hidden item and does not appear in the above locations.

Added `/goetydelight repairDamageTags` to repair the global damage type tag pollution caused by the old Apocalyptium Popsicle.

Added the Soul Ark (Arca) revive logic modification config `misc.arca.enableArcaReviveLogicModification`, disabled by default; when enabled, it triggers Arca revival at `setHealth(0)` and cancels the immediately following `die()`.

## Changes

### Cooking Rituals

- The Night Stove can now substitute for the Shade Stove, and the Apocalyptium Cooking Pot can substitute for the Cursed Ingot Pot.
- The Master cooking ritual no longer requires placing extra Shade Stoves and Cursed Ingot Pots; the Night Stove and Apocalyptium Cooking Pot themselves satisfy the upper-tier requirements.

## Fixes

- Fixed the old Apocalyptium Popsicle blessing permanently polluting global damage type tags; old save pollution is automatically repaired when the server starts.
- Attempted to fix hidden items still appearing in JEI, EMI, and creative tabs.

## Compatibility

- Cooking rituals support the Night Stove and Apocalyptium Cooking Pot (requires Goety Revelation).
- Added hidden-item filtering support for JEI and EMI, along with the EMI compile/runtime dependency.
- Soul Cage supports JER drop previews.
- Hidden Pancake supports Goety's Grave Monstrosity copy.
