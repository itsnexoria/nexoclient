# Modules

Generated from the source by `tools/gen_docs.py`. Every module also has **Hold Bind**, **Show In List** and **Favorite**.
Hover any option in the menu for the same explanation, middle-click an option to reset it, and use **Reset all options** at the bottom of a module.

114 modules in 5 categories.

## Combat

### Aimbot

Smoothly aims at the best target.

| Option | Type | Default | What it does |
|---|---|---|---|
| Range | Number | 6  (2 to 50, step 1) | Only aims at targets within this many blocks. |
| Smoothness | Number | 0.35  (0.05 to 1.0, step 0.05) | How quickly your view turns toward the target. Low is slow and smooth, 1 snaps instantly. |
| Speed Variance % | Number | 0  (0 to 50, step 5) | Randomly speeds up or slows the aim each tick by up to this much, so turns aren't uniform. |
| Max Turn (deg/tick) | Number | 0  (0 to 180, step 5) | Most degrees your view can turn in one tick. 0 = no limit. |
| Aim Wobble (deg) | Number | 0  (0 to 5, step 0.1) | Adds a small random shake, in degrees, to every turn so the aim isn't robotic. |
| Mouse GCD Snap | On/off | off | Snaps every turn to the step size a real mouse can make at your sensitivity, removing 'too perfect' angles. |
| Aim At | Choice | Center  (one of: Center, Head, Feet, Closest) | Center, Head or Feet of the target, or the Closest point to you. |
| Priority | Choice | Distance  (one of: Distance, Angle, Health) | Which target to pick when several are available. |
| FOV | Number | 360  (10 to 360, step 5) | Only targets inside this field of view in front of you. 360 = all around. |
| Through Walls | On/off | on | Also works on targets you can't see because of blocks in the way. |
| Sticky Target | On/off | off | Stays on the current target until it's no longer valid, instead of switching to whoever is best each tick. |
| Only When Attacking | On/off | off | Only aims while you hold the attack button. |
| Weapon Only | On/off | off | Only works while you hold a sword or axe. |
| Pause While Using Item | On/off | off | Does nothing while you are eating, drawing a bow or blocking. |
| Players | On/off | on | Include other players. |
| Mobs | On/off | off | Include mobs (zombies, creepers, animals...). |
| Animals | On/off | off | Include passive animals (cows, pigs, sheep...). |
| AntiBot | On/off | on | Ignores fake players that servers use as bots or decoys. |
| Ignore Teammates | On/off | on | Skips players on your scoreboard team. |
| Aim At Creative Players | On/off | off | Also aims at players in creative mode. |
| Silent Rotations | On/off | off |  |
| Predict Movement | On/off | off |  |
| Predict Strength | Number | 1.0  (0.1 to 3.0, step 0.1) |  |

### AnchorAura

Places, charges and detonates respawn anchors near the nearest player (not in the Nether).

| Option | Type | Default | What it does |
|---|---|---|---|
| Range | Number | 4.5  (2.0 to 6.0, step 0.5) | How far away, in blocks, this works. |
| Target Range | Number | 8  (3 to 20, step 1) | Only goes after players within this many blocks. |
| Glowstone Charges | Number | 1  (1 to 4, step 1) | How many glowstone to charge the anchor with before it's set off. |
| Min Self Distance | Number | 4.0  (2.0 to 10.0, step 0.5) | Won't detonate an anchor closer to you than this. |
| Delay (ticks) | Number | 2  (0 to 20, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Switch Back | On/off | on | Goes back to the slot you were on once you're done. |
| Instant Detonate | On/off | on |  |

### AutoBlock

Holds up your offhand shield when an enemy player is nearby.

| Option | Type | Default | What it does |
|---|---|---|---|
| Range | Number | 5  (2 to 12, step 0.5) | Raises your shield when an enemy is within this many blocks. |
| Players | On/off | on | Include other players. |
| Hostile Mobs | On/off | off | Also raises the shield for hostile mobs. |
| Projectiles | On/off | off | Also raises the shield for incoming arrows and other projectiles. |
| Only If They Face You | On/off | off | Only blocks for enemies that are looking at you. |
| Release When Attacking | On/off | on | Lowers the shield while you hold attack. |

### AutoClicker

Hold attack (or use) to auto-click at a randomized CPS.

| Option | Type | Default | What it does |
|---|---|---|---|
| Button | Choice | Left  (one of: Left, Right) | Left clicks to attack, Right clicks to use or place. |
| Min CPS | Number | 8  (1 to 30, step 1) | Slowest click rate. Each click picks a random speed between Min and Max. |
| Max CPS | Number | 12  (1 to 30, step 1) | Fastest click rate. Each click picks a random speed between Min and Max. |
| Wait Cooldown | On/off | off | Waits for your attack cooldown to refill so every hit does full damage. |
| Skip Click % | Number | 0  (0 to 30, step 1) | Chance that a click is skipped, so the rhythm isn't perfect. |
| Max Target Hurt Time | Number | 10  (0 to 10, step 1) | Only hits a target whose hurt timer is at or below this. Lower waits for their invulnerability frames to end; 10 hits anytime. |
| Weapon Only | On/off | off | Only works while you hold a sword or axe. |
| Pause While Using Item | On/off | off | Does nothing while you are eating, drawing a bow or blocking. |

### AutoCrystal

Places and breaks end crystals using estimated damage (enemy vs you).

| Option | Type | Default | What it does |
|---|---|---|---|
| Place | On/off | on | Places end crystals next to your target. |
| Break | On/off | on | Hits crystals to make them explode. |
| Auto Switch | On/off | on | Switches to crystals in your hotbar when it needs them. |
| Delay (ticks) | Number | 2  (0 to 20, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Range | Number | 4.5  (2.0 to 8.0, step 0.5) | Furthest distance a crystal is placed or hit from. |
| Target Range | Number | 8  (3 to 20, step 1) | Only goes after players within this many blocks. |
| Min Damage | Number | 5  (1 to 40, step 1) | Only uses a crystal if it would hurt the target by at least this much (2 = one heart). |
| Max Self Damage | Number | 6  (1 to 40, step 1) | Never uses a crystal that would hurt you by more than this (2 = one heart). |
| Min Health | Number | 10  (0 to 20, step 1) | Stops using crystals when your own health drops to this or lower. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |
| Place Delay (ticks) | Number | 2  (0 to 20, step 1) | Ticks to wait after placing a crystal before the next action. |
| Wall Check | On/off | on | Won't hit crystals you can't see (unless they're right next to you). |
| Predict Target Movement | On/off | on | Aims at where a moving target will be, not where they are now. |
| Prediction (ticks) | Number | 2  (1 to 8, step 1) | How many ticks ahead it predicts. |
| Rotate | On/off | off | Turns your view toward what it's acting on. |
| Switch Back | On/off | on | Goes back to the slot you were on once you're done. |
| Auto Obsidian | On/off | off | If there's nothing to put a crystal on near the target, places an obsidian block first. |
| Target Priority | Choice | Closest  (one of: Closest, Lowest Health) | Closest goes after the nearest player, Lowest Health after the weakest one in range. |
| Instant Place | On/off | on |  |
| Silent Rotations | On/off | off |  |
| Hold Slot After Use (ticks) | Number | 4  (0 to 20, step 1) |  |
| Face Place Below HP | Number | 8  (0 to 36, step 1) |  |

### AutoLog

Disconnects when your health gets dangerously low.

| Option | Type | Default | What it does |
|---|---|---|---|
| Below Health | Number | 6  (1 to 19, step 1) |  |
| Only Without Totems | On/off | on |  |

### AutoPot

Throws Instant Health splash potions when your health is low.

| Option | Type | Default | What it does |
|---|---|---|---|
| Health Below | Number | 8  (2 to 20, step 1) | Throws a healing potion when your health is at or below this (20 = full health). |
| Regeneration | On/off | off | Also throws splash Regeneration when low on health. |
| Speed | On/off | off | How fast this moves you. Higher is faster but more likely to get rubber-banded. |
| Strength | On/off | off | Also throws splash Strength when you're fighting and don't have it. |
| Fire Resistance | On/off | on | Throws splash Fire Resistance when you're on fire. |
| Throw Angle | Number | 90  (45 to 90, step 5) | How far down you look when throwing. 90 = at your feet. |
| Pause While Using Item | On/off | on | Does nothing while you are eating, drawing a bow or blocking. |
| Cooldown Jitter (ticks) | Number | 0  (0 to 20, step 1) | Adds a random extra wait between potion throws. |
| Cooldown (ticks) | Number | 12  (2 to 60, step 1) | Minimum ticks between potion throws. |

### AutoShield

Blocks with your offhand shield when you are threatened (weapon in main hand).

| Option | Type | Default | What it does |
|---|---|---|---|
| Enemy Range | Number | 4.0  (2.0 to 8.0, step 0.5) |  |
| Block Melee | On/off | on |  |
| Block Projectiles | On/off | on |  |

### AutoTotem

Keeps a Totem of Undying in your offhand (or a hotbar slot).

| Option | Type | Default | What it does |
|---|---|---|---|
| Mode | Choice | Offhand  (one of: Offhand, Hotbar) | Offhand keeps a totem in your offhand. Hotbar keeps one in the slot chosen below. |
| Hotbar Slot | Number | 9  (1 to 9, step 1) | Which hotbar slot (1 to 9) holds the totem in Hotbar mode. |
| Equip Below Health | Number | 20  (1 to 20, step 1) | Only equips a totem when your health is at or below this. 20 always keeps one ready. |
| Delay (ticks) | Number | 1  (0 to 20, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |
| Predict Fall Damage | On/off | on | Also equips a totem if the fall you're in would kill you. |
| Only If Offhand Empty | On/off | off | Only moves a totem in when your offhand is empty, never replacing another item. |
| Pause While Using Item | On/off | off | Does nothing while you are eating, drawing a bow or blocking. |
| Instant Re-equip After Pop | On/off | on | The moment your own totem pops, the next one is equipped with no delay. |
| Predict Crystal Damage | On/off | on |  |
| Pre-Stage In Combat | On/off | off |  |
| Combat Range | Number | 6.0  (2.0 to 16.0, step 0.5) |  |

### AutoTrap

Traps the closest enemy player in blocks.

| Option | Type | Default | What it does |
|---|---|---|---|
| Obsidian Only | On/off | on | Only places obsidian, so other blocks in your hotbar are never used. |
| Top | On/off | on | Also places a block above the target's head so they can't jump out. |
| Range | Number | 4.5  (2.0 to 8.0, step 0.5) | How far away, in blocks, this works. |
| Target Range | Number | 5.5  (2.0 to 16.0, step 0.5) | Only goes after players within this many blocks. |
| Blocks/Tick | Number | 2  (1 to 8, step 1) | Blocks placed per tick. Higher is faster but looks more suspicious. |
| Wall Height | Number | 2  (1 to 3, step 1) | How tall the walls around the target are. |
| Delay (ticks) | Number | 0  (0 to 20, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |
| Disable When Done | On/off | off | Turns itself off once the trap is complete. |

### AutoWeapon

Switches to the best weapon in your hotbar before attacking.

| Option | Type | Default | What it does |
|---|---|---|---|
| Prefer Axe | On/off | off | Picks an axe over a sword when both are in your hotbar. |
| Include Mace | On/off | on | Allow switching to a mace. |
| Include Trident | On/off | on | Allow switching to a trident. |
| Switch Back | On/off | off | Goes back to the slot you were on after you stop attacking. |
| Switch Back Delay (ticks) | Number | 10  (1 to 60, step 1) | Ticks to wait before switching back. |

### AutoWeb

Places cobwebs on the nearest player's feet and head.

| Option | Type | Default | What it does |
|---|---|---|---|
| Range | Number | 4.5  (2.0 to 6.0, step 0.5) | How far away, in blocks, this works. |
| Target Range | Number | 6  (2 to 16, step 1) | Only goes after players within this many blocks. |
| Place At | Choice | Both  (one of: Feet, Head, Both) | Feet, Head, or Both. Feet goes first so the head web has something to stand against. |
| Min Self Distance | Number | 1.5  (0.0 to 6.0, step 0.5) | Won't place a web closer to you than this, so you don't web yourself. |
| Delay (ticks) | Number | 2  (0 to 20, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |

### BedAura

Places beds next to the nearest player and detonates them (works in the Nether and the End).

| Option | Type | Default | What it does |
|---|---|---|---|
| Range | Number | 4.5  (2.0 to 6.0, step 0.5) | How far away, in blocks, this works. |
| Target Range | Number | 8  (3 to 20, step 1) | Only goes after players within this many blocks. |
| Min Self Distance | Number | 4.0  (2.0 to 10.0, step 0.5) | Won't set off a bed closer to you than this. |
| Delay (ticks) | Number | 2  (0 to 20, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |

### BowAimbot

Aims your bow or crossbow at the best target (drop + lead).

| Option | Type | Default | What it does |
|---|---|---|---|
| Range | Number | 50  (10 to 200, step 5) | Aims at targets within this many blocks. |
| Silent Rotations | On/off | off |  |
| Predict Movement | On/off | on | Leads the shot to where a moving target will be and accounts for arrow drop. |
| Prediction Scale | Number | 1.0  (0.5 to 2.0, step 0.1) | Multiplies how far ahead it leads a moving target. 1 is exact, change it if shots land short or long. |
| Aim At | Choice | Center  (one of: Center, Head, Feet) | Center, Head or Feet of the target. |
| Priority | Choice | Distance  (one of: Distance, Angle, Health) | Which target to pick when several are available. |
| Smoothness | Number | 1.0  (0.05 to 1.0, step 0.05) | How quickly your view turns to the aim point. 1 snaps instantly. |
| Max Turn (deg/tick) | Number | 0  (0 to 180, step 5) | Most degrees your view can turn in one tick. 0 = no limit. |
| Aim Wobble (deg) | Number | 0  (0 to 5, step 0.1) | Adds a small random shake, in degrees, to every turn so the aim isn't robotic. |
| Mouse GCD Snap | On/off | off | Snaps every turn to the step size a real mouse can make at your sensitivity, removing 'too perfect' angles. |
| Min Charge % | Number | 15  (0 to 100, step 5) | Won't start aiming until the bow is drawn this far. |
| Crossbow | On/off | on | Also aims a loaded crossbow. |
| Through Walls | On/off | off | Also aims at targets behind blocks. |
| FOV | Number | 360  (10 to 360, step 5) | Only targets inside this field of view in front of you. 360 = all around. |
| Players | On/off | on | Include other players. |
| Mobs | On/off | off | Include mobs (zombies, creepers, animals...). |
| Animals | On/off | off | Include passive animals (cows, pigs, sheep...). |
| Ignore Teammates | On/off | on | Skips players on your scoreboard team. |

### BowSpam

Hold right-click with a bow to shoot arrows rapidly at a low charge.

| Option | Type | Default | What it does |
|---|---|---|---|
| Charge Ticks | Number | 5  (3 to 20, step 1) | How long the bow is drawn before each shot. 20 is a full draw, lower is faster but weaker. |
| Charge Jitter (ticks) | Number | 0  (0 to 5, step 1) | Adds a random extra charge time so shots aren't evenly spaced. |
| Only With Arrows | On/off | on | Does nothing if you have no arrows (creative mode ignores this). |

### Burrow

Places a block inside your own space (jump packets, place, then move back). Needs obsidian or an ender chest.

| Option | Type | Default | What it does |
|---|---|---|---|
| Block | Choice | Obsidian  (one of: Obsidian, Ender Chest, Any Block) | Obsidian, Ender Chest, or any block from your hotbar to place in your own space. |
| Rubberband Offset | Number | 1.2  (-2.0 to 5.0, step 0.1) | Height of the last position packet. It makes the server pull you into the block's space. |
| Turn Off After | On/off | on | Switches itself off after one use. |

### Criticals

Your hits count as critical hits (used by KillAura, TriggerBot and AutoClicker).

| Option | Type | Default | What it does |
|---|---|---|---|
| Mode | Choice | Packet  (one of: Packet, Tiny, NCP) | Packet, Tiny and NCP send different small hop packets before a hit. Try another if one gets flagged. |
| Chance % | Number | 100  (0 to 100, step 5) | How often a hit gets the crit packets. |
| Min Delay (ticks) | Number | 0  (0 to 20, step 1) | Minimum ticks between crit packet sequences, so they aren't sent on every single hit. |
| Skip While Sprinting | On/off | off | Doesn't send crit packets while sprinting. |
| Skip While Blind | On/off | on | Doesn't send crit packets while you have blindness, where crits don't work. |

### Hitboxes

Bigger target hitboxes for aiming. The server still checks the real hitbox.

| Option | Type | Default | What it does |
|---|---|---|---|
| Expand | Number | 0.25  (0.05 to 3.0, step 0.05) | How much bigger other players' hitboxes are, in blocks. Makes them easier to hit. |
| Players | On/off | on | Include other players. |
| Mobs | On/off | off | Include mobs (zombies, creepers, animals...). |
| Animals | On/off | off | Also enlarge animal hitboxes. |
| Skip Friends | On/off | on | Never enlarges the hitbox of players on your friends list. |
| Skip Teammates | On/off | off | Never enlarges the hitbox of players on your team. |

### KillAura

Auto-attacks targets in range.

| Option | Type | Default | What it does |
|---|---|---|---|
| Range | Number | 3.5  (1.0 to 6.0, step 0.1) | Attack targets within this many blocks. Most servers only allow about 3 to 4.5. |
| Priority | Choice | Distance  (one of: Distance, Health, Angle, Armor, Hurt Time, Smart) | Which target to hit first: Distance, lowest Health, closest to your Angle, lowest Armor, or lowest Hurt Time. |
| Players | On/off | on | Include other players. |
| Mobs | On/off | off | Include mobs (zombies, creepers, animals...). |
| Animals | On/off | off | Also attack passive animals (cows, pigs...). |
| Villagers | On/off | off | Also attack villagers. |
| Invisible | On/off | on | Include entities that are invisible. |
| Attack Tamed Pets | On/off | off | Allows hitting tamed wolves, cats and other pets. Off protects them. |
| Attack Creative Players | On/off | off | Also attacks players in creative mode, who can't be hurt. |
| AntiBot | On/off | on | Ignores fake players that servers use as bots or decoys. |
| Ignore Teammates | On/off | on | Never attacks players on your scoreboard team. |
| FOV | Number | 360  (30 to 360, step 10) | Only targets inside this field of view in front of you. 360 = all around. |
| Through Walls | On/off | on | Allows hitting targets you can't see because of blocks in the way. |
| Sticky Target | On/off | off | Stays on the current target until it's no longer valid, instead of switching to whoever is best each tick. |
| Multi Target | On/off | off | Hits several targets in the same tick. |
| Cycle Targets | On/off | off | Spreads hits across everyone in range instead of always hitting the best target. |
| Hits Per Target | Number | 2  (1 to 10, step 1) | How many hits each target gets before it moves on to the next one. |
| Max Targets | Number | 3  (2 to 10, step 1) | How many targets Multi Target hits at once. |
| Rotate | On/off | on | Turns your view toward the target before attacking. |
| Rotation Speed | Number | 0.6  (0.05 to 1.0, step 0.05) | How fast your view turns toward the target. 1 snaps instantly. |
| Max Turn (deg/tick) | Number | 0  (0 to 180, step 5) | Most degrees your view can turn in one tick while aiming. 0 = no limit. |
| Aim Wobble (deg) | Number | 0  (0 to 5, step 0.1) | Adds a small random shake, in degrees, to every turn so the aim isn't robotic. |
| Mouse GCD Snap | On/off | off | Snaps every turn to the step size a real mouse can make at your sensitivity, removing 'too perfect' angles. |
| Aim At | Choice | Center  (one of: Center, Head, Feet, Closest, Random) | Center, Head or Feet of the target, Closest point to you, or Random spot on the body that changes now and then. |
| Raycast Check | On/off | off | Only attacks when your crosshair is actually on the target, like a legit hit. |
| Wait Cooldown | On/off | on | Waits for your attack cooldown to refill so every hit does full damage. |
| Cooldown % | Number | 100  (50 to 100, step 5) | How much of the attack cooldown must be refilled before it hits. 100 = full-damage hits only. |
| Max CPS (no cooldown) | Number | 12  (1 to 20, step 1) | Clicks per second cap when Wait Cooldown is off (1.8-style fighting). |
| Attack Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a small random pause between attacks so the rhythm isn't perfectly even. |
| Max Target Hurt Time | Number | 10  (0 to 10, step 1) | Only hits a target whose hurt timer is at or below this. Lower waits for their invulnerability frames to end; 10 hits anytime. |
| Miss Chance % | Number | 0  (0 to 50, step 1) | Chance that an attack is only a swing and doesn't hit, like a real player's whiffs. |
| Weapon Only | On/off | off | Only works while you hold a sword or axe. |
| Shield Breaker | On/off | off | Switches to an axe from your hotbar when the target is blocking with a shield. |
| Sprint Reset (W-Tap) | On/off | off | Stops your sprint after each hit so it restarts, which keeps the extra knockback. |
| Pause In Screens | On/off | on | Stops attacking while a menu or inventory is open. |
| Pause While Using Item | On/off | off | Does nothing while you are eating, drawing a bow or blocking. |
| Smart Crit | On/off | off |  |
| Silent Rotations | On/off | off |  |
| Backtrack | On/off | off |  |
| Backtrack Window (ms) | Number | 200  (50 to 500, step 10) |  |
| Predict Movement | On/off | off |  |
| Predict Strength | Number | 1.0  (0.1 to 3.0, step 0.1) |  |
| Expand Hitbox | On/off | off |  |
| Expand Amount | Number | 0.15  (0.05 to 0.6, step 0.05) |  |

### PopCounter

Announces every totem pop in chat with a running count per player.

| Option | Type | Default | What it does |
|---|---|---|---|
| Include Yourself | On/off | on | Also announces your own totem pops. |
| Include Others | On/off | on | Also announces other players' totem pops. |
| Skip Players Far Away | On/off | on | Ignores pops from players further than Max Distance. |
| Max Distance | Number | 64  (8 to 256, step 8) | How far away a pop still gets announced. |
| Forget Count After (sec) | Number | 120  (10 to 900, step 10) | Resets a player's pop count if they haven't popped for this long. |
| Show On Screen List | On/off | on | Shows recent pops in a list on the right of the screen. |
| List Shows Pops For (sec) | Number | 20  (5 to 120, step 5) | How long a player stays in the list after their last pop. |

### Reach

Hit and interact from further away (vanilla servers cap near 4 / 5.5).

| Option | Type | Default | What it does |
|---|---|---|---|
| Entity | Number | 3.5  (3.0 to 6.0, step 0.1) | How far you can hit entities. Vanilla is 3. |
| Block | Number | 5.0  (4.5 to 8.0, step 0.1) | How far you can break and place blocks. Vanilla is 4.5. |
| Weapon Only | On/off | off | Only works while you hold a sword or axe. |
| Sneak Disables | On/off | off | Switches the effect off while you hold sneak. |

### Surround

Surrounds your feet with blocks to block crystal damage.

| Option | Type | Default | What it does |
|---|---|---|---|
| Obsidian Only | On/off | on | Only places obsidian, so other blocks in your hotbar are never used. |
| Blocks/Tick | Number | 2  (1 to 8, step 1) | Blocks placed per tick while building the ring around you. |
| Layers | Number | 1  (1 to 2, step 1) | How many blocks high the wall around you is. |
| Diagonals | On/off | off | Also blocks the four diagonal corners. |
| Floor | On/off | off | Also fills the block under your feet if it's empty. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |
| Delay (ticks) | Number | 0  (0 to 10, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Disable When Done | On/off | off | Turns itself off once the wall is complete. |

### TntAura

Places TNT next to the nearest player and lights it. Needs TNT and flint & steel (or a fire charge) in your hotbar.

| Option | Type | Default | What it does |
|---|---|---|---|
| Range | Number | 4.5  (2.0 to 6.0, step 0.5) | How far away, in blocks, this works. |
| Target Range | Number | 8  (3 to 20, step 1) | Only goes after players within this many blocks. |
| TNT Blocks | Number | 3  (1 to 10, step 1) | How many TNT blocks to place around the target before lighting. |
| Min Self Distance | Number | 6.0  (3.0 to 15.0, step 0.5) | Won't light TNT closer to you than this, so you don't blow yourself up. |
| Delay (ticks) | Number | 3  (0 to 20, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Ignite | On/off | on | Lights the TNT with flint & steel or a fire charge. Off only places it. |

### TriggerBot

Attacks whatever your crosshair is on, when your cooldown is ready.

| Option | Type | Default | What it does |
|---|---|---|---|
| Players | On/off | on | Include other players. |
| Mobs | On/off | on | Include mobs (zombies, creepers, animals...). |
| Hostile Mobs Only | On/off | off | Only hits hostile mobs, never passive animals. |
| Crits Only | On/off | off | Waits until you're falling so every hit is a critical hit. |
| Weapon Only | On/off | off | Only works while you hold a sword or axe. |
| Extra Delay (ticks) | Number | 0  (0 to 20, step 1) | Extra ticks to wait after the cooldown is ready. 0 hits as soon as possible. |
| Animals | On/off | off | Also hit passive animals. |
| Villagers | On/off | off | Include villagers and wandering traders. |
| Invisible | On/off | on | Include entities that are invisible. |
| Reaction Time (ticks) | Number | 0  (0 to 10, step 1) | Ticks your crosshair must stay on a target before the first hit, like a human reaction. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay between hits. |
| Max Target Hurt Time | Number | 10  (0 to 10, step 1) | Only hits a target whose hurt timer is at or below this. Lower waits for their invulnerability frames to end; 10 hits anytime. |
| Miss Chance % | Number | 0  (0 to 50, step 1) | Chance that an attack is only a swing and doesn't hit, like a real player's whiffs. |
| Pause While Using Item | On/off | off | Does nothing while you are eating, drawing a bow or blocking. |
| AntiBot | On/off | on | Ignores fake players that servers use as bots or decoys. |
| Ignore Teammates | On/off | on | Skips players on your scoreboard team. |
| Attack Creative Players | On/off | off | Also hits players in creative mode, who can't be hurt. |
| Skip Blocking Targets | On/off | on |  |

### Velocity

Take less (or no) knockback.

| Option | Type | Default | What it does |
|---|---|---|---|
| Horizontal % | Number | 0  (0 to 100, step 5) | How much sideways knockback you still take. 0 = none, 100 = normal. |
| Vertical % | Number | 0  (0 to 100, step 5) | How much upward knockback you still take. 0 = none, 100 = normal. |
| Chance % | Number | 100  (0 to 100, step 5) | How often the reduction applies. Below 100 some hits knock you back normally. |
| Randomize % | Number | 0  (0 to 50, step 5) | Randomly varies the knockback you take by up to this much each hit. |

## Movement

### AirJump

Jump again while in the air.

| Option | Type | Default | What it does |
|---|---|---|---|
| Max Jumps (0 = unlimited) | Number | 0  (0 to 20, step 1) | How many extra jumps you get before touching the ground. 0 is unlimited. |
| Jump Height | Number | 0.42  (0.2 to 1.2, step 0.02) | How high each extra jump goes. |
| Cooldown (ticks) | Number | 0  (0 to 20, step 1) | Ticks between extra jumps. |
| Reset Fall Distance | On/off | off | Sets your fall distance to zero client-side so you don't count as having fallen. |

### AntiVoid

Saves you from falling into the void.

| Option | Type | Default | What it does |
|---|---|---|---|
| Mode | Choice | Bounce  (one of: Bounce, Return) | Bounce launches you up when you fall into the void. Return teleports you back to your last safe spot. |
| Trigger Height (blocks) | Number | 4  (1 to 30, step 1) | How many blocks above the bottom of the world it kicks in. |
| Bounce Strength | Number | 0.9  (0.3 to 3.0, step 0.1) | How hard Bounce mode launches you back up. |

### AutoSprint

Always sprint while moving forward.

| Option | Type | Default | What it does |
|---|---|---|---|
| All Directions | On/off | off | Sprints in any direction, not only forward. |
| Pause When Using Item | On/off | on | Stops sprinting while you eat, block or draw a bow. |
| Pause When Sneaking | On/off | on | Stops sprinting while you sneak. |

### AutoWalk

Holds a movement key for you.

| Option | Type | Default | What it does |
|---|---|---|---|
| Direction | Choice | Forward  (one of: Forward, Backward, Left, Right) | Which movement key is held for you. |
| Sprint | On/off | off | Also holds sprint when walking forward. |
| Jump When Blocked | On/off | off | Jumps automatically when you run into a block. |
| Stop When Hurt | On/off | off | Turns itself off when you take damage. |

### Blink

Your movement is held back, then released all at once when you disable it.

| Option | Type | Default | What it does |
|---|---|---|---|
| Max Seconds | Number | 5  (1 to 120, step 1) | Automatically releases held movement after this many seconds. |
| Pulse (ticks, 0 = off) | Number | 0  (0 to 100, step 1) | Releases the held movement every this many ticks and keeps blinking, so it looks like lag instead of a freeze. |
| Release When Hurt | On/off | off | Releases everything and stops when you take damage. |

### BunnyHop

Chains sprint-jumps automatically for a steady speed boost.

| Option | Type | Default | What it does |
|---|---|---|---|
| Boost | Number | 1.08  (1.0 to 1.3, step 0.01) |  |
| Force Sprint | On/off | on |  |

### ElytraBot

Flies to coordinates with an elytra and fireworks. Use .elytra <x> <z> or .elytra highway <direction>.

| Option | Type | Default | What it does |
|---|---|---|---|
| Altitude | Choice | Fixed  (one of: Fixed, Start Height) | Fixed uses Cruise Height. Start Height holds the height you took off at. |
| Cruise Height | Number | 120  (20 to 320, step 5) | The height it holds while flying. 120 is right under the Nether roof. |
| Boost Below Speed | Number | 1.0  (0.3 to 2.5, step 0.1) | Uses a firework when your speed drops under this. |
| Firework Cooldown (ticks) | Number | 40  (10 to 200, step 5) | Minimum ticks between fireworks. |
| Turn Speed | Number | 0.2  (0.05 to 1.0, step 0.05) | How quickly it steers toward the target. |
| Max Climb Angle | Number | 40  (10 to 60, step 5) | Steepest upward angle it will fly at. |
| Max Dive Angle | Number | 25  (5 to 60, step 5) | Steepest downward angle it will fly at. |
| Avoid Ground Within | Number | 6  (2 to 20, step 1) | Climbs if the ground is closer than this many blocks below. |
| Land At Target | On/off | on | Glides down and lands when close to the target. |
| Start Landing Within | Number | 60  (20 to 300, step 10) | How far from the target it starts descending. |
| Auto Takeoff | On/off | on | Jumps and starts gliding by itself. |

**Buttons** (at the bottom of the options, the same as the chat commands):

- **Fly To Coordinates...**: Flies there with your elytra and fireworks.
- **Highway East (+X)**: Flies in a straight line toward +X, for Nether highways.
- **Highway West (-X)**: Flies in a straight line toward -X.
- **Highway South (+Z)**: Flies in a straight line toward +Z.
- **Highway North (-Z)**: Flies in a straight line toward -Z.
- **Stop Flying**: Cancels the flight.

### ElytraFly

Control your elytra: W = fly forward, Space/Shift = up/down. Jump in the air to take off.

| Option | Type | Default | What it does |
|---|---|---|---|
| Mode | Choice | Control  (one of: Control, Boost) | Control locks your speed to your view. Boost speeds you up gradually along your view, up to Speed. |
| Speed | Number | 1.5  (0.3 to 10.0, step 0.1) | How fast you glide. |
| Vertical Speed | Number | 0.75  (0.1 to 5.0, step 0.05) | How fast you rise with Space and sink with Shift. |
| Boost Strength | Number | 0.05  (0.01 to 0.3, step 0.01) | Boost mode: how much speed is added each tick while you hold W. |
| Hover When Idle | On/off | on | Holds you in place while you aren't pressing a movement key. |
| Hover Fall Speed | Number | 0.0  (0.0 to 0.2, step 0.01) | How fast you sink while hovering. 0 holds you still. |
| Auto Takeoff | On/off | on | Starts gliding for you when you press jump in the air while wearing an elytra. |
| Takeoff Cooldown (ticks) | Number | 10  (5 to 40, step 1) | Minimum ticks between auto takeoffs. |
| Reset Fall Distance | On/off | on | Sets your fall distance to zero client-side so you don't count as having fallen. |

### ElytraSwap

Swaps your chestplate for an elytra and back, then turns itself off.

### EntitySpeed

Speeds up the vehicle or mount you're riding.

| Option | Type | Default | What it does |
|---|---|---|---|
| Mode | Choice | Set  (one of: Set, Boost) | Set drives your mount at a fixed speed, Boost multiplies the speed it already has. |
| Speed | Number | 1.2  (0.2 to 6.0, step 0.1) | How fast this moves you. Higher is faster but more likely to get rubber-banded. |
| Boost Factor | Number | 1.5  (1.0 to 5.0, step 0.1) | Boost mode: how many times faster than its current speed. |
| Keep Vertical Motion | On/off | on | Leaves jumping and falling alone, so only sideways speed changes. |
| Only When Pressing Forward | On/off | off | Only speeds up while W is held. |

### FastLadder

Climb ladders and vines faster.

| Option | Type | Default | What it does |
|---|---|---|---|
| Speed | Number | 0.3  (0.1 to 2.0, step 0.05) | How fast you climb ladders and vines. |
| Follow Look Direction | On/off | off | Climbs down when you look down and walk, instead of always going up. |
| Down Speed | Number | 0.3  (0.05 to 2.0, step 0.05) | How fast you climb down when Follow Look Direction is on. |

### Flight

Fly freely. Space = up, Shift = down. Server needs allow-flight=true.

| Option | Type | Default | What it does |
|---|---|---|---|
| Mode | Choice | Velocity  (one of: Velocity, Creative, Smooth, Glide) | Velocity sets your motion directly, Creative uses the built-in creative flight, Smooth eases in and out, Glide sinks slowly. |
| Speed | Number | 1.0  (0.1 to 10.0, step 0.1) | How fast this moves you. Higher is faster but more likely to get rubber-banded. |
| Vertical Speed | Number | 1.0  (0.1 to 10.0, step 0.1) | How fast you go up with Space and down with Shift. |
| Acceleration | Number | 0.25  (0.05 to 1.0, step 0.05) | Smooth mode only: how quickly you speed up and slow down. |
| Sprint Multiplier | Number | 1.0  (1.0 to 3.0, step 0.1) | Extra speed multiplier while you sprint. 1 = none. |
| Anti-Kick | On/off | on | Dips you slightly now and then so servers don't kick you for flying. |
| Anti-Kick Interval (ticks) | Number | 30  (5 to 80, step 1) | How often the anti-kick dip happens while hovering. |
| Anti-Kick Drop | Number | 0.05  (0.01 to 0.5, step 0.01) | How far the anti-kick dip drops you. |
| Hover Wobble | Number | 0.0  (0.0 to 0.2, step 0.01) | Adds a tiny up-and-down bob while hovering so you aren't perfectly still. |
| Glide Fall Speed | Number | 0.04  (0.0 to 0.3, step 0.01) | Glide mode: how fast you sink when not pressing up or down. |
| Reset Fall Distance | On/off | on | Sets your fall distance to zero client-side so you don't count as having fallen. |
| Stop Motion On Disable | On/off | on | Slows you to a near stop when you turn it off, instead of carrying the speed. |
| Pause In Liquids | On/off | off | Doesn't fly while in water or lava. |

### Follow

Follows a player. Set who with .follow <name>.

| Option | Type | Default | What it does |
|---|---|---|---|
| Stop Distance | Number | 2.5  (1.0 to 10.0, step 0.5) | How close you walk up to the player before stopping. |
| Give Up Beyond | Number | 64  (10 to 256, step 8) | Stops following if they get further away than this. |
| Sprint | On/off | on | Sprints while following. |
| Jump When Blocked | On/off | on | Jumps when you run into a block. |
| Turn Speed | Number | 0.5  (0.1 to 1.0, step 0.05) | How fast your view turns toward the player. |
| Humanize Turning | On/off | on | Adds small natural wobble to turns and the odd hop while running. |
| Silent Rotations (keep looking around) | On/off | off |  |

**Buttons** (at the bottom of the options, the same as the chat commands):

- **Follow Player...**: Choose who to follow, then turn Follow on.
- **Stop Following**: Forgets the player.

### Freecam

Look around freely. Your real character stays put as far as the server can tell.

| Option | Type | Default | What it does |
|---|---|---|---|
| Speed | Number | 1.0  (0.1 to 10.0, step 0.1) | How fast this moves you. Higher is faster but more likely to get rubber-banded. |
| Vertical Speed | Number | 1.0  (0.1 to 10.0, step 0.1) | How fast you go up with Space and down with Shift. |
| Pass Through Blocks | On/off | on | Lets the camera fly through walls and the ground. |
| Block Attacks/Placing While Active | On/off | on | Stops hits, block breaking and placing from being sent, since the server thinks you're somewhere else. |
| Show Where You Really Are | On/off | on | Draws a box on the spot the server still thinks you're standing on. |
| Return To Start On Disable | On/off | on | Puts you back where you were when you turn it off. |

### Glide

Fall slowly instead of dropping.

| Option | Type | Default | What it does |
|---|---|---|---|
| Fall Speed | Number | 0.05  (0.0 to 0.5, step 0.01) | How fast you sink while gliding. Lower is slower, 0 hovers. |
| Horizontal Boost | Number | 1.0  (1.0 to 2.0, step 0.05) | Multiplies your sideways speed while gliding. |
| Min Fall Distance | Number | 0.0  (0.0 to 10.0, step 0.5) | Only starts gliding after you've fallen this far. |
| Only While Holding Jump | On/off | off | Only glides while Space is held. |
| Sneak Stops | On/off | on | Stops gliding while you sneak. |

### GoTo

Walks to coordinates. Use .goto <x> <y> <z>, .goto <x> <z> or .goto stop.

| Option | Type | Default | What it does |
|---|---|---|---|
| Sprint | On/off | on | Sprints while walking. |
| Allow Swimming | On/off | on | Lets the path go through water. |
| Max Drop (blocks) | Number | 3  (1 to 10, step 1) | Longest fall the path may include. Fall damage starts above 3. |
| Search Budget | Number | 12000  (2000 to 60000, step 1000) | How hard it searches for a path. Higher finds longer routes but takes longer to plan. |
| Replan Every (ticks) | Number | 100  (20 to 400, step 10) | How often it recalculates the path as new terrain loads. |
| Arrive Distance | Number | 1.5  (0.5 to 5.0, step 0.5) | How close counts as having arrived. |
| Humanize Turning | On/off | on | Adds a little natural wobble to turns. |
| Silent Rotations (keep looking around) | On/off | off |  |
| Turn Speed | Number | 0.45  (0.1 to 1.0, step 0.05) | How fast your view turns toward the next step. |
| Show Path | On/off | on | Draws the planned route. Yellow means only part of the way is planned so far. |
| Dig Through Blocks When Stuck | On/off | off | When there is no walkable route, mines the blocks in the way toward the goal. |
| Bridge Gaps When Stuck | On/off | off | When there is no floor ahead, places blocks from your hotbar to cross. |
| Pillar Up When Stuck | On/off | off | When the goal is above you, jumps and places blocks under you to climb. |
| Stuck Helper Time (ticks) | Number | 400  (40 to 2000, step 20) | How long the dig/bridge/pillar helper may work before GoTo gives up. |
| Stuck Helper Picks Tool | On/off | on | Switches to the fastest tool while digging. |

**Buttons** (at the bottom of the options, the same as the chat commands):

- **Go To Coordinates...**: Walks to the coordinates you type. Leave Y empty to ignore height.
- **Stop Walking**: Cancels the current trip.

### HighJump

Jump higher.

| Option | Type | Default | What it does |
|---|---|---|---|
| Multiplier | Number | 1.8  (1.0 to 10.0, step 0.1) | How many times higher than a normal jump. |
| Only While Sprinting | On/off | off | Only jumps higher while you sprint. |
| Sneak Disables | On/off | off | Switches the effect off while you hold sneak. |

### InvMove

Walk, jump and sprint while an inventory/chest screen is open.

| Option | Type | Default | What it does |
|---|---|---|---|
| Jump | On/off | on | Space works while a container is open. |
| Sprint | On/off | on | Sprint works while a container is open. |
| Sneak | On/off | off | Sneak works while a container is open. |
| Arrow Keys Look | On/off | off | Arrow keys turn your view while a container is open. |
| Look Speed | Number | 4  (1 to 15, step 1) | Degrees per tick the arrow keys turn you. |

### Jesus

Float on water and lava. Hold Shift to sink.

| Option | Type | Default | What it does |
|---|---|---|---|
| Mode | Choice | Float  (one of: Float, Dolphin) | Float rises steadily, Dolphin hops across the surface. |
| Water | On/off | on | Works on water. |
| Lava | On/off | on | Works on lava. |
| Rise Speed | Number | 0.12  (0.03 to 0.5, step 0.01) | How fast you push up out of the liquid. |
| Horizontal Speed | Number | 1.0  (1.0 to 3.0, step 0.1) | Multiplies your sideways speed while on the liquid. |
| Sneak Sinks | On/off | on | Lets you sink while holding sneak. |

### Jetpack

Hold Space to keep flying upward.

| Option | Type | Default | What it does |
|---|---|---|---|
| Power | Number | 0.4  (0.1 to 4.0, step 0.05) | How hard you're pushed upward while holding jump. |
| Horizontal Boost | Number | 1.0  (1.0 to 3.0, step 0.1) | Multiplies your sideways speed while the jetpack is firing. |
| Fuel (ticks, 0 = unlimited) | Number | 0  (0 to 400, step 5) | How long you can fire before running out. Refills when you land. 0 never runs out. |

### LongJump

Jumps a lot further horizontally when you jump while moving.

| Option | Type | Default | What it does |
|---|---|---|---|
| Boost | Number | 1.2  (0.2 to 5.0, step 0.1) | How strong the forward boost is when you jump. |
| Vertical | Number | 0.5  (0.2 to 1.5, step 0.05) | How high the long jump launches you. |
| Cooldown (ticks) | Number | 12  (0 to 40, step 1) | Ticks before you can long jump again. |
| Only While Sprinting | On/off | off | Only works while you sprint. |

### NoClip

Move through blocks (Space/Shift = up/down).

| Option | Type | Default | What it does |
|---|---|---|---|
| Fly | On/off | on | Lets you move up and down freely while inside blocks. |
| Speed | Number | 0.6  (0.1 to 5.0, step 0.1) | How fast this moves you. Higher is faster but more likely to get rubber-banded. |
| Vertical Speed | Number | 0.6  (0.1 to 5.0, step 0.1) | How fast you go up with Space and down with Shift. |
| Reset Fall Distance | On/off | on | Sets your fall distance to zero client-side so you don't count as having fallen. |
| Stop Motion On Disable | On/off | on | Slows you to a near stop when you turn it off, instead of carrying the speed. |

### NoFall

Tells the server you're on the ground so you take no fall damage.

| Option | Type | Default | What it does |
|---|---|---|---|
| Mode | Choice | Packet  (one of: Packet, Reset, Both) | Packet tells the server you're on the ground, Reset zeroes your fall distance client-side, Both does both. |
| Trigger Distance | Number | 2.5  (0.5 to 30.0, step 0.5) | Only fakes being on the ground after you've fallen this many blocks. |
| Interval (ticks) | Number | 1  (1 to 10, step 1) | How often the on-ground packet is sent while falling. |
| Skip Over Water | On/off | on | Doesn't trigger while in water, where falling is safe anyway. |
| Skip While Gliding | On/off | on | Doesn't trigger while flying with an elytra. |

### NoPush

Other players and mobs (and optionally water currents) can't push you around.

| Option | Type | Default | What it does |
|---|---|---|---|
| Entities | On/off | on | Other players and mobs can't shove you. |
| Water/Lava Currents | On/off | off | Flowing water and lava don't carry you along. |

### NoSlow

No slowdown while eating, blocking or drawing a bow.

| Option | Type | Default | What it does |
|---|---|---|---|
| Eating/Drinking | On/off | on | No slowdown while eating food or drinking potions. |
| Blocking (Shield) | On/off | on | No slowdown while blocking with a shield. |
| Bows/Crossbows/Tridents | On/off | on | No slowdown while drawing a bow, crossbow or trident. |
| Other Items | On/off | on | No slowdown for any other item you hold down right-click on. |

### Parkour

Automatically jumps when you reach the edge of a block.

| Option | Type | Default | What it does |
|---|---|---|---|
| Edge Distance | Number | 3.0  (1.0 to 6.0, step 0.5) | How far ahead, in blocks of your current speed, it looks for the edge. |
| Min Speed | Number | 0.02  (0.0 to 0.3, step 0.01) | Slowest you can be moving for it to jump. |
| Only While Sprinting | On/off | off | Only jumps while you sprint. |
| Skip Small Drops | On/off | on | Doesn't jump when the next block down is just a one-block step. |
| Jump Height | Number | 0.42  (0.2 to 0.8, step 0.02) | How high the automatic jump is. |
| Sneak Disables | On/off | on | Switches the effect off while you hold sneak. |

### ReverseStep

Drop down ledges quickly (fast fall for short drops).

| Option | Type | Default | What it does |
|---|---|---|---|
| Height | Number | 2  (1 to 10, step 1) | Pulls you down quickly when stepping off ledges up to this many blocks high. |
| Fall Speed | Number | 1.0  (0.3 to 5.0, step 0.1) | How fast you're pulled down off a ledge. |
| Sneak Disables | On/off | on | Switches the effect off while you hold sneak. |

### SafeWalk

You can't walk off the edge of blocks (hold Shift to override).

| Option | Type | Default | What it does |
|---|---|---|---|
| Edge Distance | Number | 3.0  (1.0 to 6.0, step 0.5) | How far ahead, in blocks of your current speed, it looks for the edge. |
| Allowed Drop (blocks) | Number | 1  (1 to 8, step 1) | Drops up to this many blocks are allowed. Anything deeper is treated as an edge. |
| Sneak Overrides | On/off | on | Holding sneak lets you walk off the edge on purpose. |

### Sneak

Holds the sneak key for you.

| Option | Type | Default | What it does |
|---|---|---|---|
| Only While Moving | On/off | off | Only sneaks while you press a movement key. |
| Only At Edges | On/off | off | Only sneaks when you're at a ledge, and walks normally elsewhere. |

### Speed

Move faster. Bhop/LowHop also hop constantly while moving.

| Option | Type | Default | What it does |
|---|---|---|---|
| Mode | Choice | Strafe  (one of: Strafe, Bhop, LowHop) | Strafe is plain faster walking. Bhop and LowHop also hop constantly while you move. |
| Multiplier | Number | 1.6  (1.0 to 4.0, step 0.1) | How many times faster than normal sprinting. |
| Hop Height | Number | 0.42  (0.2 to 0.6, step 0.02) | How high Bhop jumps. LowHop always uses a small fixed hop. |
| Ground Only | On/off | off | Only speeds you up while on the ground. |
| Work In Liquids | On/off | off | Also speeds you up in water and lava. |
| Sneak Disables | On/off | on | Switches the effect off while you hold sneak. |
| Instant Stop | On/off | off |  |

### Spider

Climb walls by walking into them.

| Option | Type | Default | What it does |
|---|---|---|---|
| Speed | Number | 0.3  (0.1 to 2.0, step 0.05) | How fast you climb walls. |
| Require Jump Key | On/off | off | Only climbs while you hold jump. |
| Sneak Holds On | On/off | on | Sneaking against the wall holds you in place instead of climbing. |
| Only While Pushing Into Wall | On/off | on | Only climbs while you press a movement key. |

### Step

Walk up blocks. Attribute = real step height (may rubber-band), Jump = auto-jump.

| Option | Type | Default | What it does |
|---|---|---|---|
| Mode | Choice | Attribute  (one of: Attribute, Jump) | Attribute raises your real step height (can rubber-band). Jump auto-jumps when you walk into a block. |
| Height | Number | 1.0  (1.0 to 2.5, step 0.5) | How many blocks high you can walk up (Attribute mode). |
| Sneak Disables | On/off | on | Switches the effect off while you hold sneak. |
| Pause In Liquids | On/off | on | Goes back to normal step height while you're in water or lava. |

### Strafe

Steer freely in the air without losing speed.

| Option | Type | Default | What it does |
|---|---|---|---|
| Min Speed | Number | 0.24  (0.05 to 2.0, step 0.02) | Slowest speed you keep while steering in the air, so you don't stall mid-jump. |
| Max Speed | Number | 1.0  (0.2 to 3.0, step 0.05) | Most horizontal speed Strafe will keep. |
| Air Control % | Number | 100  (10 to 100, step 5) | How much your keys steer you. 100 turns instantly, lower keeps some old momentum. |
| Also On Ground | On/off | off | Also applies on the ground, not only in the air. |
| Work In Liquids | On/off | off | Also works in water and lava. |
| Only When Moving Forward | On/off | off | Only strafes while W is held. |

### Timer

Speeds up (or slows down) the whole game clock. Servers may rubber-band you.

| Option | Type | Default | What it does |
|---|---|---|---|
| Speed | Number | 1.5  (0.1 to 5.0, step 0.1) | How fast the whole game runs. Below 1 is slow motion. |
| Only While Moving | On/off | off | Only changes game speed while you press a movement key. |
| Normal While Sneaking | On/off | off | Game speed goes back to normal while you sneak. |

### VehicleFly

Control your vehicle's flight: WASD + Space/Shift.

| Option | Type | Default | What it does |
|---|---|---|---|
| Speed | Number | 1.0  (0.2 to 8.0, step 0.1) | How fast your boat or horse flies. |
| Vertical | Number | 0.5  (0.1 to 5.0, step 0.1) | How fast it rises with jump and sinks with sneak. |
| Acceleration | Number | 1.0  (0.05 to 1.0, step 0.05) | How quickly you speed up and slow down. 1 is instant, lower is smoother. |
| Fly Where You Look | On/off | off | W flies in the direction you look, including up and down. |
| Hold Height When Idle | On/off | on | Keeps the vehicle in the air when you press nothing. Off lets it sink slowly. |

## Render

### BaseFinder

Finds likely player bases by counting storage blocks, and saves their coordinates.

| Option | Type | Default | What it does |
|---|---|---|---|
| Min Storage Blocks | Number | 8  (2 to 64, step 1) |  |
| Chunk Range | Number | 8  (2 to 32, step 1) |  |

### BlockSearch

Highlights the blocks you pick with .search add <block> through walls.

| Option | Type | Default | What it does |
|---|---|---|---|
| Range (chunks) | Number | 4  (1 to 12, step 1) | How many chunks around you are searched. |
| Max Results | Number | 500  (50 to 5000, step 50) | Stops after this many matches so a huge area doesn't flood the screen. |
| Chunks/Tick | Number | 4  (1 to 16, step 1) | How many chunks are scanned per tick. Lower is lighter on performance, higher finds things sooner. |
| Rescan Every (ticks) | Number | 60  (5 to 400, step 5) | How long to wait between scans of the whole area. |
| Skip Rescans Until You Move (blocks) | Number | 6  (0 to 64, step 1) | While you stand still it skips most rescans. Move this far and it scans again. 0 always rescans. |
| Style | Choice | Outline  (one of: Outline, Filled) | Outline draws a box, Filled also tints it. |
| Color | Choice | By Block  (one of: By Block, Accent) | By Block gives each block type its own color, Accent uses the client color for all. |
| Exposed Only | On/off | off | Only shows blocks that touch air or another see-through block, so buried ones are skipped. |
| Tracers | On/off | off | Draws a line from the bottom of the screen to each match. |
| Show Count | On/off | on | Shows how many blocks were found. |

**Buttons** (at the bottom of the options, the same as the chat commands):

- **Add Block...**: Add a block to the 
- **Add The Block I'm Looking At**: Adds the block your crosshair is on.
- **Remove Block...**: Take a block off the list.
- **Find A Block Name...**: Search block names, in case you're not sure how one is spelled.
- **Add A Preset...**: Adds a whole group at once: ores, valuables, storage, redstone or nether.
- **Show The List**: Prints the list in chat.
- **Clear The List**: Removes every block from the list.

### BoxEsp

Draws boxes with health bars around entities, through walls.

| Option | Type | Default | What it does |
|---|---|---|---|
| Players | On/off | on | Include other players. |
| Mobs | On/off | off | Include mobs (zombies, creepers, animals...). |
| Animals | On/off | off | Include passive animals (cows, pigs, sheep...). |
| Items | On/off | off | Include dropped items on the ground. |
| Invisible | On/off | on | Include entities that are invisible. |
| Ignore Teammates | On/off | off | Skips players on your scoreboard team. |
| Style | Choice | Outline  (one of: Outline, Filled, Corners) | Outline draws a box, Filled adds a tint, Corners draws only the four corners. |
| Fill Opacity % | Number | 20  (0 to 80, step 5) | How strong the tint inside the box is. |
| Health Bar | On/off | on | Draws a health bar next to each box. |
| Health Text | On/off | off | Shows the health number next to the box. |
| Range | Number | 96  (16 to 512, step 16) | How far away, in blocks, this works. |

### BreakEsp

Highlights blocks other players are mining, with a progress bar.

| Option | Type | Default | What it does |
|---|---|---|---|
| Show Name | On/off | on | Shows who is breaking each block. |
| Show Progress | On/off | on | Shows how far along the breaking is, in percent. |
| Ignore Yourself | On/off | on | Doesn't mark blocks you are breaking. |
| Range | Number | 64  (8 to 256, step 8) | How far away, in blocks, this works. |
| Forget After (sec) | Number | 8  (2 to 30, step 1) | Removes a mark if no update comes in for this long. |

### ChunkBorders

Shows chunk edges and the 16-block sections inside them.

| Option | Type | Default | What it does |
|---|---|---|---|
| Extra Chunks Around | Number | 0  (0 to 3, step 1) | Also draw this many rings of neighbouring chunks. |
| Height (blocks) | Number | 48  (16 to 128, step 16) | How far above and below you the lines reach. |
| Corner Lines | On/off | on | Vertical lines at the corners of each chunk. |
| Section Lines (every 16) | On/off | on | Horizontal outlines every 16 blocks of height. |
| Line Width | Number | 1  (1 to 3, step 1) | How thick the lines are. |

### Esp

Outline players/mobs/items through walls (friends are green).

| Option | Type | Default | What it does |
|---|---|---|---|
| Players | On/off | on | Include other players. |
| Mobs | On/off | off | Include mobs (zombies, creepers, animals...). |
| Animals | On/off | off | Include passive animals (cows, pigs, sheep...). |
| Items | On/off | off | Include dropped items on the ground. |
| Invisible | On/off | on | Include entities that are invisible. |
| Ignore Teammates | On/off | off | Skips players on your scoreboard team. |
| Color | Choice | Type  (one of: Type, Health, Distance, Rainbow, Chams) | How outlines are colored: by Type, by Health (green to red), by Distance, or Rainbow. Boxes, tracers and radar follow it too. |
| Range | Number | 96  (16 to 512, step 16) | Only highlights entities within this many blocks. |

### Fullbright

See in the dark (client-side night vision).

| Option | Type | Default | What it does |
|---|---|---|---|
| Remove Darkness Effect | On/off | on | Removes the pulsing darkness from wardens client-side. |
| Remove Blindness | On/off | off | Removes the blindness effect client-side. |
| Remove Nausea | On/off | off | Removes the wobbling nausea effect client-side. |

### HoleEsp

Shows safe holes (bedrock/obsidian on every side) around you. Green = bedrock, orange = obsidian.

| Option | Type | Default | What it does |
|---|---|---|---|
| Range | Number | 10  (4 to 24, step 1) | How far away, in blocks, this works. |
| Up/Down Range | Number | 4  (1 to 10, step 1) | How many blocks above and below you it looks. |
| Bedrock Holes | On/off | on | Show holes made only of bedrock. |
| Obsidian Holes | On/off | on | Show holes that include obsidian. |
| Bedrock Color | Color | 0x44FF66 | Color of bedrock holes. |
| Obsidian Color | Color | 0xFFB030 | Color of obsidian holes. |
| Filled | On/off | on | Tints the inside of each hole. |
| Max Holes | Number | 150  (20 to 600, step 10) | Most holes drawn at once. |

### LightLevel

Shows where monsters can spawn: dark floor spots near you.

| Option | Type | Default | What it does |
|---|---|---|---|
| Radius | Number | 8  (3 to 16, step 1) | How far around you it looks. |
| Up/Down Range | Number | 3  (1 to 8, step 1) | How many blocks above and below you it looks. |
| Mark Light Up To | Number | 0  (0 to 7, step 1) | Marks spots with this block light level or lower. 0 is where monsters can spawn. |
| Skip Spots Open To The Sky | On/off | on | Ignores places with sky overhead. |
| Pause Between Sweeps (ticks) | Number | 20  (0 to 100, step 1) | Rest between full scans of the area. Higher is lighter on performance. |
| Max Marks | Number | 400  (50 to 2000, step 50) | Most marks drawn at once. |

### Nametags

Shows name, health and distance above players.

| Option | Type | Default | What it does |
|---|---|---|---|
| Mobs | On/off | off | Include mobs (zombies, creepers, animals...). |
| Animals | On/off | off | Include passive animals (cows, pigs, sheep...). |
| Invisible | On/off | on | Include entities that are invisible. |
| Health | On/off | on | Shows health and the health bar. |
| Distance | On/off | on | Shows how far away each player is in their nametag. |
| Ping | On/off | off | Shows each player's ping. |
| Held Item | On/off | off | Shows the item they're holding. |
| Background Opacity % | Number | 70  (0 to 100, step 5) | How solid the dark box behind the name is. |
| Range | Number | 96  (16 to 512, step 16) | How far away, in blocks, this works. |

### NoRender

Removes annoying visual effects.

| Option | Type | Default | What it does |
|---|---|---|---|
| Hurt Cam | On/off | on | Removes the screen shake when you take damage. |
| Vignette | On/off | on | Removes the dark edges of the screen. |
| Nausea | On/off | off | Removes the wobbling nausea effect client-side. |
| Blindness | On/off | off | Removes the blindness effect client-side. |
| Darkness | On/off | off | Removes the pulsing darkness effect client-side. |

### Radar

Top-down radar showing nearby players and mobs.

| Option | Type | Default | What it does |
|---|---|---|---|
| Range | Number | 48  (16 to 256, step 8) | How far away, in blocks, this works. |
| Size | Number | 80  (50 to 200, step 10) | Size of the radar on screen. |
| Position | Choice | Left  (one of: Left, Right, Top Left, Top Right) | Which corner the radar sits in. |
| Rotate With View | On/off | on | Up on the radar is where you look. Off keeps north at the top. |
| Dot Size | Number | 1  (1 to 4, step 1) | How big each dot is. |
| Players | On/off | on | Include other players. |
| Mobs | On/off | off | Include mobs (zombies, creepers, animals...). |
| Animals | On/off | off | Include passive animals (cows, pigs, sheep...). |
| Items | On/off | off | Include dropped items on the ground. |

### StorageEsp

Boxes around storage blocks and spawners, through walls.

| Option | Type | Default | What it does |
|---|---|---|---|
| Chests/Barrels | On/off | on | Highlight chests, trapped chests and barrels. |
| Trapped Chests | On/off | on | Highlight trapped chests in their own color. |
| Shulkers | On/off | on | Highlight shulker boxes. |
| Ender Chests | On/off | on | Highlight ender chests. |
| Spawners | On/off | on | Highlight mob spawners. |
| Hoppers | On/off | off | Highlight hoppers. |
| Furnaces | On/off | off | Highlight furnaces, blast furnaces and smokers. |
| Dispensers/Droppers | On/off | off | Highlight dispensers and droppers. |
| Brewing Stands | On/off | off | Highlight brewing stands. |
| Beacons | On/off | off | Highlight beacons. |
| Decorated Pots | On/off | off | Highlight decorated pots. |
| Signs | On/off | off | Highlight signs. |
| Filled Boxes | On/off | off | Tints the inside of each box. |
| Chunk Range | Number | 5  (1 to 32, step 1) | How many chunks around you are scanned for storage blocks. |
| Scan Interval (ticks) | Number | 20  (2 to 200, step 1) | How often it re-scans nearby chunks. Higher is lighter on performance. |
| Max Boxes | Number | 300  (20 to 2000, step 20) | Most boxes drawn at once. |
| Min Value To Show | Number | 0  (0 to 200, step 5) |  |
| Brighten By Value | On/off | on |  |
| Show Value Label | On/off | on |  |
| Draw Distance (0 = all) | Number | 0  (0 to 512, step 16) | Skips drawing boxes further away than this. |

### TargetHud

Shows health, armor and distance of whoever you're fighting.

| Option | Type | Default | What it does |
|---|---|---|---|
| Position | Choice | Bottom Center  (one of: Bottom Center, Left, Right, Under Crosshair) | Where the panel sits on screen. |
| Use Crosshair Target | On/off | on | Also shows whatever you're looking at when KillAura has no target. |
| Show Armor | On/off | on | Shows the target's armor points. |
| Show Distance | On/off | on | Shows how far away the target is. |
| Show Winning/Losing | On/off | on | Compares your health to theirs. |
| Opacity % | Number | 80  (20 to 100, step 5) | How solid the panel background is. |

### Tracers

Draws lines to entities so you can find them through walls.

| Option | Type | Default | What it does |
|---|---|---|---|
| Players | On/off | on | Include other players. |
| Mobs | On/off | off | Include mobs (zombies, creepers, animals...). |
| Animals | On/off | off | Include passive animals (cows, pigs, sheep...). |
| Items | On/off | off | Include dropped items on the ground. |
| Invisible | On/off | on | Include entities that are invisible. |
| Ignore Teammates | On/off | off | Skips players on your scoreboard team. |
| From | Choice | Bottom  (one of: Bottom, Center, Top) | Where the lines start: bottom of the screen or the center. |
| Target | Choice | Center  (one of: Center, Feet, Head) | Which part of the entity the line ends at. |
| Line Width | Number | 1  (1 to 4, step 1) | How thick the lines are. |
| Fade With Distance | On/off | off | Lines get fainter the further the target is. |
| Range | Number | 128  (16 to 512, step 16) | How far away, in blocks, this works. |

### Trajectories

Shows the flight path of bows, pearls and throwables before you let go.

| Option | Type | Default | What it does |
|---|---|---|---|
| Bow | On/off | on | Show the path for a drawn bow. |
| Bow When Not Drawing | On/off | off | Also shows a full-power path while you hold a bow without drawing it. |
| Crossbow | On/off | on | Show the path for a loaded crossbow. |
| Trident | On/off | on | Show the path for a trident you're charging. |
| Ender Pearls | On/off | on | Show where an ender pearl will land. |
| Snowballs/Eggs/XP | On/off | on | Show the path for snowballs, eggs and XP bottles. |
| Potions | On/off | on | Show the path for splash and lingering potions. |
| Detect Entity Hits | On/off | on | Ends the line on a mob or player it would hit, in red. |
| Landing Marker | On/off | on | Draws a small box where it lands. |
| Max Flight Ticks | Number | 120  (20 to 300, step 10) | How long the simulated flight lasts. |
| Line Width | Number | 2  (1 to 4, step 1) | How thick the line is. |

### Waypoints

Shows saved waypoints. Use .waypoint add|del|list <name>.

| Option | Type | Default | What it does |
|---|---|---|---|
| Max Distance (0 = any) | Number | 0  (0 to 5000, step 50) | Hides waypoints further away than this. 0 shows them all. |
| Show Distance | On/off | on | Shows how far away each waypoint is. |
| Fade With Distance | On/off | off | Waypoints get fainter the further away they are. |
| Show Other Dimensions | On/off | off | Also shows waypoints saved in other dimensions. Their coordinates won't match where you are, so it's off by default. |

### Xray

Hides almost every block so you can see ores. Toggling reloads chunks.

| Option | Type | Default | What it does |
|---|---|---|---|
| Coal | On/off | on | Show coal ore. |
| Iron | On/off | on | Show iron ore. |
| Copper | On/off | on | Show copper ore. |
| Gold | On/off | on | Show gold ore. |
| Redstone | On/off | on | Show redstone ore. |
| Lapis | On/off | on | Show lapis ore. |
| Diamond | On/off | on | Show diamond ore. |
| Emerald | On/off | on | Show emerald ore. |
| Nether Ores | On/off | on | Show nether quartz and nether gold ore. |
| Ancient Debris | On/off | on | Show ancient debris. |
| Chests | On/off | on | Show chests, trapped chests, ender chests and barrels. |
| Spawners | On/off | on | Show mob spawners. |
| Lava | On/off | off | Show lava so you can spot it before you dig into it. |
| Custom Blocks | On/off | on | Also shows the blocks you added with .xray add <block>. |
| Custom Blocks Only | On/off | off | Shows only your .xray list and hides all the built-in ore options. |
| Night Vision | On/off | on | Keeps night vision on while Xray is active, so ores in dark caves are visible. |

**Buttons** (at the bottom of the options, the same as the chat commands):

- **Add Block...**: Add a block to the 
- **Add The Block I'm Looking At**: Adds the block your crosshair is on.
- **Remove Block...**: Take a block off the list.
- **Find A Block Name...**: Search block names, in case you're not sure how one is spelled.
- **Add A Preset...**: Adds a whole group at once: ores, valuables, storage, redstone or nether.
- **Show The List**: Prints the list in chat.
- **Clear The List**: Removes every block from the list.

### Zoom

Zoom in like a spyglass. Bind it to a key and toggle.

| Option | Type | Default | What it does |
|---|---|---|---|
| Zoom | Number | 4.0  (1.5 to 30.0, step 0.5) | How many times your view is magnified. |
| Smooth Zoom | On/off | on | Eases in to the zoom instead of snapping. |
| Smooth Speed | Number | 0.3  (0.05 to 1.0, step 0.05) | How fast the smooth zoom closes in. |

## Player

### AntiAFK

Does small human-looking actions so you don't get kicked for being idle.

| Option | Type | Default | What it does |
|---|---|---|---|
| Interval (sec) | Number | 30  (1 to 300, step 1) | Seconds between small movements that stop servers kicking you for being idle. |
| Interval Jitter % | Number | 25  (0 to 80, step 5) | Randomizes the time between actions by up to this percent. |
| Rotate | On/off | on | Turns your view a little. |
| Rotate Amount (deg) | Number | 8  (1 to 60, step 1) | How far each random turn goes. |
| Swing Arm | On/off | on | Swings your arm. |
| Jump | On/off | off | Jumps now and then. |
| Walk Around | On/off | off | Takes a few steps in a random direction. |

### AnvilHelper

Combines items in an anvil for you (item + book, or two of the same).

| Option | Type | Default | What it does |
|---|---|---|---|
| Combine | Choice | Item + Enchanted Book  (one of: Item + Enchanted Book, Two Of The Same Item) | Item + Enchanted Book puts a book on a tool or armor piece. Two Of The Same Item merges a pair. |
| Max Level Cost | Number | 30  (1 to 39, step 1) | Won't take a result that costs more levels than this. |
| Delay (ticks) | Number | 3  (1 to 40, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |
| Turn Off When Nothing Left | On/off | off | Switches itself off when there's nothing more to combine. |

### AutoArmor

Automatically puts on better armor from your inventory.

| Option | Type | Default | What it does |
|---|---|---|---|
| Delay (ticks) | Number | 3  (0 to 40, step 1) | Ticks to wait between armor swaps. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |
| Prefer Elytra | On/off | off | Wears an elytra instead of a chestplate. |
| Ignore Pieces Below % Durability | Number | 0  (0 to 90, step 5) | Won't put on armor that's below this much durability. |
| Pause In Combat | On/off | off | Does nothing while KillAura has a target. |

### AutoBrew

Fuels, fills and runs a brewing stand when you open it. Ingredient: .brew add <item>.

| Option | Type | Default | What it does |
|---|---|---|---|
| Delay (ticks) | Number | 3  (1 to 40, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |
| Add Blaze Powder | On/off | on | Puts blaze powder in the fuel slot when it's empty. |
| Take Finished Potions | On/off | on | Takes the potions out when the brew is done. |
| Turn Off After Collecting | On/off | on | Switches itself off after one batch, so it doesn't brew your finished potions again. |

**Buttons** (at the bottom of the options, the same as the chat commands):

- **Add Item...**: Add an item to the 
- **Add The Item In My Hand**: Adds whatever you are holding.
- **Remove Item...**: Take an item off the list.
- **Show The List**: Prints the list in chat.
- **Clear The List**: Removes every item from the list.

### AutoBuild

Builds a platform, wall, box, pillar or bridge from your hotbar blocks. Turn it on where you want it.

| Option | Type | Default | What it does |
|---|---|---|---|
| Shape | Choice | Platform  (one of: Platform, Wall, Box, Pillar, Bridge) | Platform is a floor under you, Wall stands in front of you, Box surrounds you, Pillar is a column, Bridge is a line forward. |
| Size | Number | 5  (1 to 15, step 1) | Width of the shape (length for Bridge). |
| Height | Number | 3  (1 to 15, step 1) | How tall a Wall, Box or Pillar is. |
| Hollow (Box) | On/off | on | Only builds the outer shell of a Box, not the inside. |
| Blocks | Choice | Any Block  (one of: Any Block, Selected Only, Obsidian Only) | Any Block uses whatever block is in your hotbar, Selected Only uses just the one in hand, Obsidian Only uses obsidian. |
| Blocks/Tick | Number | 2  (1 to 8, step 1) | Blocks placed per tick. Higher is faster but looks more suspicious. |
| Delay (ticks) | Number | 0  (0 to 10, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |
| Reach | Number | 4.5  (2.0 to 6.0, step 0.5) | How far away it will place blocks from. |
| Turn Off When Done | On/off | on | Switches itself off when the build is finished or can't continue. |

### AutoEat

Eats the best fitting food from your hotbar when hungry.

| Option | Type | Default | What it does |
|---|---|---|---|
| Eat Below | Number | 14  (1 to 19, step 1) | Starts eating when your food level is at or below this (20 = full bar). |
| Avoid Waste | On/off | on | Picks food that fits the hunger you're missing, so a steak isn't wasted on a tiny gap. |
| Emergency Below | Number | 6  (1 to 19, step 1) | At or below this food level it eats anything, even if it wastes some. |
| Use Offhand | On/off | on | Also eats food held in your offhand. |
| Eat While Moving | On/off | on | Keeps eating while you walk. Turn off to only eat standing still. |
| Allow Bad Effects | On/off | off | Allows food with harmful effects, like rotten flesh or pufferfish. |
| Allow Chorus Fruit | On/off | off | Allows chorus fruit, which teleports you randomly. |
| Allow Golden Apples | On/off | off | Allows golden apples. Usually better saved for emergencies. |

### AutoEnchant

Handles the enchanting table: loads lapis and an item, picks an option, takes the result.

| Option | Type | Default | What it does |
|---|---|---|---|
| Enchant Option | Choice | Best Affordable  (one of: Best Affordable, Top (Level 1), Middle (Level 2), Bottom (Level 3)) | Best Affordable takes the strongest option you can pay for. The others always pick that slot. |
| Delay (ticks) | Number | 3  (1 to 40, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |
| Keep Going With More Items | On/off | on | After taking one enchanted item, loads the next unenchanted one. |

### AutoFarm

Harvests grown crops around you and replants them from your hotbar.

| Option | Type | Default | What it does |
|---|---|---|---|
| Range | Number | 4.0  (1.0 to 6.0, step 0.5) | How far away, in blocks, this works. |
| Crops/Tick | Number | 2  (1 to 8, step 1) | How many crops are harvested or replanted per tick. |
| Delay (ticks) | Number | 0  (0 to 10, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |
| Replant | On/off | on | Plants a new seed where each crop was, from your hotbar. |
| Wheat | On/off | on | Harvest wheat. |
| Carrots | On/off | on | Harvest carrots. |
| Potatoes | On/off | on | Harvest potatoes. |
| Beetroot | On/off | on | Harvest beetroot. |
| Nether Wart | On/off | on | Harvest nether wart. |
| Sugar Cane | On/off | on |  |
| Cactus | On/off | on |  |
| Bamboo | On/off | off |  |
| Bone Meal Crops | On/off | off |  |

### AutoFish

Automatically reels in and recasts your fishing rod.

| Option | Type | Default | What it does |
|---|---|---|---|
| Reel Delay Min (ticks) | Number | 0  (0 to 20, step 1) | Fastest reaction after a bite. Each catch picks a time between Min and Max. |
| Reel Delay Max (ticks) | Number | 3  (0 to 20, step 1) | Slowest reaction after a bite. |
| Recast Delay (ticks) | Number | 14  (5 to 100, step 1) | Ticks to wait after reeling in before casting again. |
| Recast Jitter (ticks) | Number | 4  (0 to 20, step 1) | Adds a random extra delay before recasting. |
| Auto Recast | On/off | on | Casts again after each catch. |
| Recast If No Bite (sec, 0 = never) | Number | 0  (0 to 120, step 5) | Reels in and casts again if nothing bites for this long. |
| Pause In Screens | On/off | on | Does nothing while a menu or inventory is open. |

### AutoMine

Digs a straight line to the nearest ore of the types you pick, mining everything in the way.

| Option | Type | Default | What it does |
|---|---|---|---|
| Search Range | Number | 16  (6 to 48, step 2) | How far it looks for ore. |
| Silent Rotations (keep looking around) | On/off | off |  |
| Coal | On/off | off | Mine coal ore. |
| Iron | On/off | on | Mine iron ore. |
| Copper | On/off | off | Mine copper ore. |
| Gold | On/off | on | Mine gold ore. |
| Redstone | On/off | off | Mine redstone ore. |
| Lapis | On/off | off | Mine lapis ore. |
| Diamond | On/off | on | Mine diamond ore. |
| Emerald | On/off | on | Mine emerald ore. |
| Ancient Debris | On/off | on | Mine ancient debris. |
| Use .search List | On/off | off | Also goes for the blocks on your .search list. |
| Turn Speed | Number | 0.4  (0.1 to 1.0, step 0.05) | How fast your view turns toward the ore. |
| Walk Toward Ore | On/off | on | Walks forward when nothing is in the way. |
| Stop At Lava/Water | On/off | on | Stops and turns itself off if liquid is near what it's about to mine. |
| Stop When Hurt | On/off | on | Stops and turns itself off if you take damage. |
| Auto Tool | On/off | on | Switches to the fastest tool for each block. |

### AutoReplenish

Refills low hotbar stacks from your inventory.

| Option | Type | Default | What it does |
|---|---|---|---|
| Refill Below | Number | 16  (1 to 63, step 1) | Refills a hotbar stack from your inventory when it's down to this many items. |
| Delay (ticks) | Number | 4  (1 to 40, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |
| Refill Emptied Slots | On/off | on | Refills a hotbar slot with the same item when it runs out. |
| Only Blocks | On/off | off | Only refills blocks. |
| Pause In Combat | On/off | off | Does nothing while KillAura has a target. |

### AutoRespawn

Respawns instantly when you die.

| Option | Type | Default | What it does |
|---|---|---|---|
| Delay (ticks) | Number | 0  (0 to 100, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Delay Jitter (ticks) | Number | 0  (0 to 40, step 1) | Adds a random extra delay before respawning. |
| Log Death Coordinates | On/off | on | Prints where you died in chat. |

### AutoSign

Writes the text for you when a sign editor opens. Set it with .sign, or repeat your last sign.

| Option | Type | Default | What it does |
|---|---|---|---|
| Text | Choice | From .sign  (one of: From .sign, Repeat Last Sign) | From .sign writes the lines you set with .sign. Repeat Last Sign copies the last sign you wrote by hand. |

**Buttons** (at the bottom of the options, the same as the chat commands):

- **Set Sign Text...**: The four lines AutoSign writes.
- **Clear Sign Text**: Stops AutoSign from writing anything.

### AutoStash

Moves your chosen items into the chest or shulker box you open. Set them with .stash add <item>.

| Option | Type | Default | What it does |
|---|---|---|---|
| What To Store | Choice | My List  (one of: My List, Everything Except Hotbar) | My List only moves items you added with .stash add <item>. Everything Except Hotbar moves all but your hotbar. |
| Items/Tick | Number | 2  (1 to 27, step 1) | How many stacks are moved per tick. |
| Delay (ticks) | Number | 1  (0 to 20, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |
| Auto Close | On/off | off | Closes the container when there is nothing left to store or it's full. |

**Buttons** (at the bottom of the options, the same as the chat commands):

- **Add Item...**: Add an item to the 
- **Add The Item In My Hand**: Adds whatever you are holding.
- **Remove Item...**: Take an item off the list.
- **Show The List**: Prints the list in chat.
- **Clear The List**: Removes every item from the list.

### AutoTool

Switches to the fastest hotbar tool for the block you are mining.

| Option | Type | Default | What it does |
|---|---|---|---|
| Switch Back | On/off | off | Goes back to the slot you were on once you're done. |
| Switch Back Delay (ticks) | Number | 8  (1 to 60, step 1) | Ticks to wait before switching back. |
| Save Tools Below (uses left) | Number | 0  (0 to 100, step 1) | Won't use a tool with this many uses or fewer left. 0 uses everything. |
| Sword For Cobwebs | On/off | on | Uses a sword on cobwebs, which they cut fastest. |

### AutoTrade

Open a villager and it trades for you. Set wanted items with .trade add <item>.

| Option | Type | Default | What it does |
|---|---|---|---|
| Which Trades | Choice | My List  (one of: My List, Anything I Can Afford) | My List only trades for items you added with .trade add <item>. Anything I Can Afford takes every trade you can pay for. |
| Delay (ticks) | Number | 3  (1 to 40, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |
| Max Trades (0 = unlimited) | Number | 0  (0 to 500, step 1) | Stops after this many trades in one visit. |
| Close When Nothing Left | On/off | on | Closes the villager screen when no wanted trade is left or your inventory is full. |

**Buttons** (at the bottom of the options, the same as the chat commands):

- **Add Item...**: Add an item to the 
- **Add The Item In My Hand**: Adds whatever you are holding.
- **Remove Item...**: Take an item off the list.
- **Show The List**: Prints the list in chat.
- **Clear The List**: Removes every item from the list.

### ChestStealer

Grabs everything (or just what you want) from an opened chest.

| Option | Type | Default | What it does |
|---|---|---|---|
| Filter | Choice | All  (one of: All, Valuables, Gear, No Junk, My List) | All takes everything, Valuables only rare items, Gear only tools, weapons and armor, No Junk skips rotten flesh, dirt and the like, My List only what you added with .loot add <item>. |
| Min Value (Valuables mode) | Number | 4  (1 to 60, step 1) |  |
| Items/Tick | Number | 2  (1 to 27, step 1) | Stacks taken from the chest each tick. |
| Delay (ticks) | Number | 0  (0 to 20, step 1) | Ticks to wait between grabs. 0 is as fast as possible. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |
| Random Order | On/off | off | Takes items in a random order instead of top to bottom. |
| Auto Close | On/off | off | Closes the chest when it's empty or your inventory is full. |
| Close Delay (ticks) | Number | 3  (0 to 20, step 1) | Ticks to wait before auto closing. |

**Buttons** (at the bottom of the options, the same as the chat commands):

- **Add Item...**: Add an item to the 
- **Add The Item In My Hand**: Adds whatever you are holding.
- **Remove Item...**: Take an item off the list.
- **Show The List**: Prints the list in chat.
- **Clear The List**: Removes every item from the list.

### FastBreak

Break blocks faster: no delay between blocks, boosted mining speed, optional instant finish.

| Option | Type | Default | What it does |
|---|---|---|---|
| Remove Break Delay | On/off | on | Skips the short pause between breaking one block and starting the next. |
| Break Delay (ticks) | Number | 0  (0 to 5, step 1) | Pause kept between blocks when Remove Break Delay is on. 0 = none. |
| Speed Multiplier | Number | 2.0  (1.0 to 20.0, step 0.5) | How many times faster the block cracks. 1 = normal. Servers with a mining-speed check may put the block back if it's too high. |
| Randomize % | Number | 0  (0 to 50, step 5) | Randomly varies the boost each tick by up to this much. |
| Instant Finish At % | Number | 100  (30 to 100, step 5) | Finishes the block once it's this far along. 100 = off. |
| Skip Blocks Harder Than (0 = no limit) | Number | 0  (0 to 60, step 1) | Doesn't speed up very hard blocks like obsidian. 0 boosts everything. |
| Only While Holding A Tool | On/off | off | Only works while you hold something with durability (a tool or weapon). |

### FastPlace

No delay between placing/using items.

| Option | Type | Default | What it does |
|---|---|---|---|
| Blocks | On/off | on | No delay between placing blocks. |
| Throwables | On/off | on | No delay between throwing pearls, snowballs, eggs, potions and XP bottles. |
| Everything Else | On/off | on | No delay when using any other item. |

### InventoryCleaner

Throws away junk items from your main inventory.

| Option | Type | Default | What it does |
|---|---|---|---|
| Cobble/Stone/Deepslate | On/off | on | Throws away stone, cobblestone and deepslate. |
| Andesite/Diorite/Granite | On/off | on | Throws away andesite, diorite and granite. |
| Dirt/Gravel/Sand | On/off | off | Throws away dirt, gravel and sand. Off by default because they're handy for building. |
| Rotten Flesh/Spider Eye | On/off | on | Throws away rotten flesh and spider eyes. |
| Poisonous Potato | On/off | on | Throws away poisonous potatoes. |
| Netherrack | On/off | off | Throws away netherrack. |
| Seeds | On/off | off | Throws away wheat, beetroot, melon and pumpkin seeds. |
| Bones/Feathers/String | On/off | off | Throws away bones, feathers and string. |
| Pause In Combat | On/off | on | Does nothing while KillAura has a target. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |
| Delay (ticks) | Number | 3  (1 to 40, step 1) | Ticks to wait between throwing items away. |

### InvSort

Sorts your inventory (by type, name or amount), then turns itself off.

| Option | Type | Default | What it does |
|---|---|---|---|
| Sort By | Choice | Category  (one of: Category, Name, Count) | Category groups weapons, tools, armor, food and blocks. Name is A to Z. Count puts the biggest stacks first. |
| Include Hotbar | On/off | off | Also sorts your hotbar. Off leaves it exactly as you set it up. |
| Sort Open Chest Instead | On/off | on | If a chest or shulker box is open, sorts its contents instead of your inventory. |
| Delay (ticks) | Number | 2  (1 to 20, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |
| Turn Off When Done | On/off | on | Switches itself off once everything is in order. |

### Nuker

Breaks blocks around you. All = anything, Flat = only at/above your feet, Smash = instantly breakable blocks, Same Block = whatever you look at, Ores = ores only.

| Option | Type | Default | What it does |
|---|---|---|---|
| Mode | Choice | All  (one of: All, Flat, Smash, Same Block, Ores) | All breaks every block in range, Flat only at or above your feet, Smash only blocks that break instantly, Same Block only the type you look at, Ores only ores. |
| Order | Choice | Nearest  (one of: Nearest, Easiest, Top Down) | Which block it breaks first: Nearest, Easiest (softest), or Top Down. |
| Range | Number | 4.0  (1.0 to 8.0, step 0.5) | How far away blocks are broken. |
| Blocks/Tick (creative) | Number | 1  (1 to 10, step 1) | In creative, how many blocks break per tick. |
| Through Walls | On/off | on | Also breaks blocks you can't see. Off only breaks ones with a clear line. |
| Skip Containers | On/off | on | Never breaks chests, furnaces and other blocks with inventories. |
| Rotate | On/off | off | Turns your view toward what it's acting on. |
| Silent Rotations | On/off | off |  |
| Rotation Speed | Number | 0.6  (0.1 to 1.0, step 0.05) | How fast your view turns. 1 snaps instantly. |
| Skip Falling Blocks | On/off | off | Never breaks sand, gravel and other falling blocks. |
| List Use | Choice | Off  (one of: Off, Only These, Never These) | Off ignores the .nuker list, Only These breaks just the listed blocks, Never These breaks everything except them. |
| Auto Tool | On/off | on | Switches to the fastest tool for each block. |
| Don't Dig Below Y | Number | -64  (-64 to 320, step 1) | Never breaks blocks below this height. |

**Buttons** (at the bottom of the options, the same as the chat commands):

- **Add Block...**: Add a block to the 
- **Add The Block I'm Looking At**: Adds the block your crosshair is on.
- **Remove Block...**: Take a block off the list.
- **Find A Block Name...**: Search block names, in case you're not sure how one is spelled.
- **Add A Preset...**: Adds a whole group at once: ores, valuables, storage, redstone or nether.
- **Show The List**: Prints the list in chat.
- **Clear The List**: Removes every block from the list.

### Printer

Builds a loaded schematic. Use .printer load <file> and .printer here, then turn this on.

| Option | Type | Default | What it does |
|---|---|---|---|
| Reach | Number | 4.5  (2.0 to 6.0, step 0.5) | How far away it places blocks from. |
| Blocks/Tick | Number | 2  (1 to 8, step 1) | Blocks placed per tick. Higher is faster but looks more suspicious. |
| Delay (ticks) | Number | 1  (0 to 10, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay of up to this many ticks, so the timing isn't perfectly regular. |
| Build Order | Choice | Bottom Up  (one of: Bottom Up, Top Down, Nearest First) | Bottom Up builds in layers from the ground, Top Down from the roof, Nearest First starts with what is closest to you. |
| Pull Blocks From Inventory | On/off | on | Moves needed blocks from your inventory into your last hotbar slot. |
| Show Missing Blocks | On/off | on | Outlines blocks that still need to be placed. |
| Ghost Blocks Shown | Number | 120  (20 to 400, step 20) | How many outlines are drawn at once. |

**Buttons** (at the bottom of the options, the same as the chat commands):

- **List Schematics**: Shows the files in your schematics folder.
- **Load Schematic...**: Loads a .schem, .litematic or .nbt file from the schematics folder.
- **Set Origin Here**: The schematic's corner will be built where you stand.
- **Show Info**: Prints what is loaded and where it will be built.
- **Unload**: Forgets the loaded schematic.

### Scaffold

Places blocks under your feet. Hold Space to tower upward.

| Option | Type | Default | What it does |
|---|---|---|---|
| Tower | On/off | on | Hold jump to build straight up. |
| Tower Speed | Number | 0.42  (0.2 to 1.0, step 0.02) | How fast you rise while towering. |
| Tower While Moving | On/off | off | Allows towering while you also walk. |
| Safe Walk | On/off | on | Stops you walking off the edge while scaffolding. |
| Block Counter | On/off | on | Shows how many usable blocks you have left on screen. |
| Block Pick | Choice | Selected  (one of: Selected, Largest Stack, First) | Selected uses the block in your hand, Largest Stack uses your biggest stack, First uses the first block in your hotbar. |
| Expand | Number | 0  (0 to 6, step 1) | Places this many blocks ahead of you in the direction you walk. |
| Keep Same Height | On/off | off | Keeps building at the height you started at, until you jump. |
| Delay (ticks) | Number | 0  (0 to 10, step 1) | Ticks to wait between actions. 20 ticks = 1 second. Lower is faster. |
| Delay Jitter (ticks) | Number | 0  (0 to 10, step 1) | Adds a random extra delay between placements. |
| Stop Sprinting | On/off | off | Stops you sprinting while scaffolding. |

### TreeFeller

Hold attack on a log to chop the entire tree it belongs to.

| Option | Type | Default | What it does |
|---|---|---|---|
| Reach | Number | 4.5  (2.0 to 6.0, step 0.5) | How far away a log can be and still get chopped. |
| Max Logs | Number | 150  (10 to 500, step 10) | Most logs it will treat as one tree. |
| Top Down | On/off | on | Cuts from the top of the tree down. Off cuts nearest first. |
| Rotate | On/off | off | Turns your view toward what it's acting on. |
| Silent Rotations | On/off | off |  |
| Keep Bottom Log | On/off | off | Leaves the log you started on, so the tree stump stays. |

### Tunnel

Digs a straight tunnel the way you face. Stops at lava, water and drops.

| Option | Type | Default | What it does |
|---|---|---|---|
| Width | Number | 1  (1 to 5, step 2) | How many blocks wide the tunnel is. |
| Height | Number | 2  (2 to 4, step 1) | How many blocks tall the tunnel is. |
| Dig Reach | Number | 3  (1 to 4, step 1) | How many blocks ahead it digs at once. |
| Walk Forward | On/off | on | Walks forward by itself once the way is clear. |
| Lock To Straight Line | On/off | on | Snaps your view to the nearest compass direction so the tunnel stays straight. |
| Rotate To Blocks | On/off | off | Turns your view toward each block as it's dug. |
| Silent Rotations | On/off | off |  |
| Stop At Lava/Water | On/off | on | Stops and turns itself off if a liquid is in the way. |
| Stop At Drops | On/off | on | Stops and turns itself off before walking off a ledge. |
| Stop When Hurt | On/off | on | Stops and turns itself off if you take damage. |

### XCarry

Keeps items in the inventory crafting slots when you close the inventory.

| Option | Type | Default | What it does |
|---|---|---|---|
| Sneak Closes Normally | On/off | off | Hold sneak while closing the inventory to really close it and drop the crafting items. |

## Client

### AutoReconnect

Rejoins the server after a disconnect, with a cancel button on the screen.

| Option | Type | Default | What it does |
|---|---|---|---|
| Wait (sec) | Number | 5  (1 to 120, step 1) | How long the disconnect screen counts down before rejoining. |
| Max Attempts (0 = unlimited) | Number | 10  (0 to 50, step 1) | Stops auto reconnecting after this many tries in a row. 0 never stops. |

### ChatFilter

Hides spam and unwanted chat lines; optional auto-reply when someone says your name.

| Option | Type | Default | What it does |
|---|---|---|---|
| Block Repeated Messages | On/off | on | Hides a message that was already shown recently. |
| Repeat Window (sec) | Number | 10  (2 to 120, step 1) | How long a message counts as recent. |
| Repeats Allowed | Number | 1  (1 to 5, step 1) | How many times the same message may appear in the window before it's hidden. |
| Block Filter Words | On/off | on | Hides lines containing a word from your .filter list. |
| Hide Join/Leave Messages | On/off | off | Hides 'joined the game' and 'left the game' lines. |
| Auto Reply When Mentioned | On/off | off | Sends a random reply from your .autoreply list when someone says your name. |
| Reply Cooldown (sec) | Number | 30  (5 to 300, step 5) | Minimum time between auto replies. |
| Reply Delay (ticks) | Number | 40  (10 to 200, step 5) | How long it waits before replying, plus a little random extra, like typing. |

**Buttons** (at the bottom of the options, the same as the chat commands):

- **Add Filter Word...**: Chat lines containing this word are hidden.
- **Remove Filter Word...**: Stops hiding a word.
- **Show Filter Words**: Prints the list in chat.
- **Add Auto-Reply...**: A message that may be sent when someone says your name.
- **Show Auto-Replies**: Prints the list in chat.

### ChatLogger

Writes every chat message to logs/nexoclient-chat.log.

| Option | Type | Default | What it does |
|---|---|---|---|
| Timestamps | On/off | on | Puts the date and time in front of every logged line. |
| One File Per Day | On/off | off | Writes a separate log file for each day. |
| Skip Empty Lines | On/off | on | Doesn't log blank messages. |
| Only Lines With My Name | On/off | off | Only logs messages that mention your username. |

### Client

HUD and theme options.

| Option | Type | Default | What it does |
|---|---|---|---|
| Theme | Choice | Nexo  (one of: Nexo, Ocean, Sunset, Forest, Cherry, Mono, Rainbow, Custom, Midnight, Toxic, Lava, Ice, Gold, Wave) | Colour theme for the GUI and HUD. |
| Custom Color | Color | 0x8B6BFF | Pick the Custom theme color with the hue, saturation and brightness bars. |
| GUI Size | Choice | Normal  (one of: Compact, Normal, Large, Fill) | How big the menu window is. Fill covers almost the whole screen, Compact is small. |
| Menu Animations | On/off | on | Slide-in when the menu opens and smooth highlight movement. Turn off for an instant, static menu. |
| GUI Module Order | Choice | Default  (one of: Default, Alphabetical, Enabled First, Favorites First) | Order of modules in the menu: Default, Alphabetical, or Enabled First. |
| Menu Particles | On/off | on |  |
| Auto Profile Per Server | On/off | off | On joining a server, loads the profile you saved for it with .config here. |
| List Side | Choice | Right  (one of: Right, Left) | Which side of the screen the list of enabled modules is on. |
| Watermark | On/off | on | Shows the client name in the corner of the screen. |
| ArrayList | On/off | on | Shows the list of enabled modules. |
| Coordinates | On/off | on | Shows your XYZ coordinates on the HUD. |
| Ping/Speed | On/off | on | Shows your ping and movement speed on the HUD. |
| FPS | On/off | off | Shows your frames per second on the HUD. |
| Clock | On/off | off | Shows the current time on the HUD. |
| Nether/Overworld Coords | On/off | off | Shows what your coordinates are in the other dimension (divided or multiplied by 8). |
| List Module Info | On/off | on |  |
| Server TPS | On/off | on |  |
| Armor HUD | On/off | on |  |
| Potion Timers | On/off | on |  |
| Keystrokes + CPS | On/off | off |  |
| Toggle Sounds | On/off | on |  |
| Low Health Warning | On/off | on |  |
| HUD Opacity % | Number | 56  (10 to 100, step 5) | How solid the dark panels behind HUD text are. |
| List Sort | Choice | Length  (one of: Length, Alphabetical) | Orders the module list by name Length or Alphabetically. |
| Hide Render Modules In List | On/off | off | Leaves ESP, Xray and other render modules out of the module list. |
| Anti-Rubberband | On/off | on | Turns off Flight, Speed and similar modules when the server keeps teleporting you back. |
| Toggle Messages | On/off | on | Shows a notification when you turn a module on or off. |

**Buttons** (at the bottom of the options, the same as the chat commands):

- **Open Profile Switcher**: Load, overwrite or create saved setups.
- **Save Profile For This Server**: Saves your setup under this server's address. Turn on Auto Profile Per Server to load it on join.
- **Add Friend...**: Friends are never targeted by combat modules.
- **Remove Friend...**: Takes a player off your friends list.
- **Show Friends**: Prints your friends list in chat.
- **Run Self-Test**: Checks every module, option and game hook from inside the game.
- **Show Enabled Modules**: Prints every module and whether it's on.
- **Show All Commands**: Prints the list of chat commands.

### EntityLogger

Alerts when players enter or leave range and when valuable items drop nearby.

| Option | Type | Default | What it does |
|---|---|---|---|
| Players | On/off | on | Include other players. |
| Report Players Leaving | On/off | on | Also tells you when a player goes out of range. |
| Include Friends | On/off | off | Also reports players on your friends list. |
| Valuable Items | On/off | on | Reports dropped diamonds, netherite, totems, elytra, enchanted items and similar. |
| Range | Number | 128  (16 to 512, step 16) | How far away, in blocks, this works. |
| Check Every (ticks) | Number | 10  (1 to 40, step 1) | How often it looks around. Lower is more responsive. |
| Output | Choice | Chat  (one of: Chat, File, Both) | Chat shows alerts in chat, File writes logs/nexoclient-entities.log, Both does both. |

### Macros

Press a key to send a chat message or run a command. Set them with .macro <key> <text>.

| Option | Type | Default | What it does |
|---|---|---|---|
| Cooldown (ticks) | Number | 10  (0 to 200, step 1) | Minimum ticks between uses. |

**Buttons** (at the bottom of the options, the same as the chat commands):

- **Add Macro...**: Pressing the key sends the text, or runs it as a command if it starts with /.
- **Remove Macro...**: Removes the macro on a key.
- **Show Macros**: Prints every macro in chat.

### PacketLogger

Writes packet names to logs/nexoclient-packets.log (and optionally chat).

| Option | Type | Default | What it does |
|---|---|---|---|
| Incoming | On/off | on | Log packets coming from the server. |
| Outgoing | On/off | on | Log packets you send to the server. |
| Filter | Choice | All  (one of: All, Chat, Movement, Inventory, Entity, World) | Only log one kind of packet: Chat, Movement, Inventory, Entity or World. |
| Hide Movement Spam | On/off | on | Skips the constant movement packets so the log stays readable. |
| Output | Choice | File  (one of: File, Chat, Both) | File writes to logs/nexoclient-packets.log, Chat prints lines in chat, Both does both. |
| Chat Lines Per Second | Number | 20  (1 to 200, step 1) | Caps chat output so it can't flood the screen. |

### Panic

Turns off every module at once.

| Option | Type | Default | What it does |
|---|---|---|---|
| Close Open Menu | On/off | on | Also closes whatever menu is open. |
| Clear Chat Window | On/off | off | Also clears the chat window on your screen. |
