// Generated from docs/MODULES.md by tools/gen_site_data.py. Do not edit by hand.
window.NEXO_MODULES = [
  {
    "name": "Aimbot",
    "category": "Combat",
    "desc": "Smoothly aims at the best target.",
    "options": [
      {
        "name": "Range",
        "type": "Number",
        "default": "6"
      },
      {
        "name": "Smoothness",
        "type": "Number",
        "default": "0.35"
      },
      {
        "name": "Speed Variance %",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Max Turn (deg/tick)",
        "type": "Number",
        "default": "0"
      }
    ]
  },
  {
    "name": "AnchorAura",
    "category": "Combat",
    "desc": "Places, charges and detonates respawn anchors near the nearest player (not in the Nether).",
    "options": [
      {
        "name": "Range",
        "type": "Number",
        "default": "4.5"
      },
      {
        "name": "Target Range",
        "type": "Number",
        "default": "8"
      },
      {
        "name": "Glowstone Charges",
        "type": "Number",
        "default": "1"
      },
      {
        "name": "Min Self Distance",
        "type": "Number",
        "default": "4.0"
      }
    ]
  },
  {
    "name": "AutoBlock",
    "category": "Combat",
    "desc": "Holds up your offhand shield when an enemy player is nearby.",
    "options": [
      {
        "name": "Range",
        "type": "Number",
        "default": "5"
      },
      {
        "name": "Players",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Hostile Mobs",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Projectiles",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "AutoClicker",
    "category": "Combat",
    "desc": "Hold attack (or use) to auto-click at a randomized CPS.",
    "options": [
      {
        "name": "Button",
        "type": "Choice",
        "default": "Left"
      },
      {
        "name": "Min CPS",
        "type": "Number",
        "default": "8"
      },
      {
        "name": "Max CPS",
        "type": "Number",
        "default": "12"
      },
      {
        "name": "Wait Cooldown",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "AutoCrystal",
    "category": "Combat",
    "desc": "Places and breaks end crystals using estimated damage (enemy vs you).",
    "options": [
      {
        "name": "Place",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Break",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Auto Switch",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Delay (ticks)",
        "type": "Number",
        "default": "2"
      }
    ]
  },
  {
    "name": "AutoPot",
    "category": "Combat",
    "desc": "Throws Instant Health splash potions when your health is low.",
    "options": [
      {
        "name": "Health Below",
        "type": "Number",
        "default": "8"
      },
      {
        "name": "Regeneration",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Speed",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Strength",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "AutoTotem",
    "category": "Combat",
    "desc": "Keeps a Totem of Undying in your offhand (or a hotbar slot).",
    "options": [
      {
        "name": "Mode",
        "type": "Choice",
        "default": "Offhand"
      },
      {
        "name": "Hotbar Slot",
        "type": "Number",
        "default": "9"
      },
      {
        "name": "Equip Below Health",
        "type": "Number",
        "default": "20"
      },
      {
        "name": "Delay (ticks)",
        "type": "Number",
        "default": "1"
      }
    ]
  },
  {
    "name": "AutoTrap",
    "category": "Combat",
    "desc": "Traps the closest enemy player in blocks.",
    "options": [
      {
        "name": "Obsidian Only",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Top",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Range",
        "type": "Number",
        "default": "4.5"
      },
      {
        "name": "Target Range",
        "type": "Number",
        "default": "5.5"
      }
    ]
  },
  {
    "name": "AutoWeapon",
    "category": "Combat",
    "desc": "Switches to the best weapon in your hotbar before attacking.",
    "options": [
      {
        "name": "Prefer Axe",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Include Mace",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Include Trident",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Switch Back",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "AutoWeb",
    "category": "Combat",
    "desc": "Places cobwebs on the nearest player's feet and head.",
    "options": [
      {
        "name": "Range",
        "type": "Number",
        "default": "4.5"
      },
      {
        "name": "Target Range",
        "type": "Number",
        "default": "6"
      },
      {
        "name": "Place At",
        "type": "Choice",
        "default": "Both"
      },
      {
        "name": "Min Self Distance",
        "type": "Number",
        "default": "1.5"
      }
    ]
  },
  {
    "name": "BedAura",
    "category": "Combat",
    "desc": "Places beds next to the nearest player and detonates them (works in the Nether and the End).",
    "options": [
      {
        "name": "Range",
        "type": "Number",
        "default": "4.5"
      },
      {
        "name": "Target Range",
        "type": "Number",
        "default": "8"
      },
      {
        "name": "Min Self Distance",
        "type": "Number",
        "default": "4.0"
      },
      {
        "name": "Delay (ticks)",
        "type": "Number",
        "default": "2"
      }
    ]
  },
  {
    "name": "BowAimbot",
    "category": "Combat",
    "desc": "Aims your bow or crossbow at the best target (drop + lead).",
    "options": [
      {
        "name": "Range",
        "type": "Number",
        "default": "50"
      },
      {
        "name": "Predict Movement",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Prediction Scale",
        "type": "Number",
        "default": "1.0"
      },
      {
        "name": "Aim At",
        "type": "Choice",
        "default": "Center"
      }
    ]
  },
  {
    "name": "BowSpam",
    "category": "Combat",
    "desc": "Hold right-click with a bow to shoot arrows rapidly at a low charge.",
    "options": [
      {
        "name": "Charge Ticks",
        "type": "Number",
        "default": "5"
      },
      {
        "name": "Charge Jitter (ticks)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Only With Arrows",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "Burrow",
    "category": "Combat",
    "desc": "Places a block inside your own space (jump packets, place, then move back). Needs obsidian or an ender chest.",
    "options": [
      {
        "name": "Block",
        "type": "Choice",
        "default": "Obsidian"
      },
      {
        "name": "Rubberband Offset",
        "type": "Number",
        "default": "1.2"
      },
      {
        "name": "Turn Off After",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "Criticals",
    "category": "Combat",
    "desc": "Your hits count as critical hits (used by KillAura, TriggerBot and AutoClicker).",
    "options": [
      {
        "name": "Mode",
        "type": "Choice",
        "default": "Packet"
      },
      {
        "name": "Chance %",
        "type": "Number",
        "default": "100"
      },
      {
        "name": "Min Delay (ticks)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Skip While Sprinting",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "Hitboxes",
    "category": "Combat",
    "desc": "Bigger target hitboxes for aiming. The server still checks the real hitbox.",
    "options": [
      {
        "name": "Expand",
        "type": "Number",
        "default": "0.25"
      },
      {
        "name": "Players",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Mobs",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Animals",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "KillAura",
    "category": "Combat",
    "desc": "Auto-attacks targets in range.",
    "options": [
      {
        "name": "Range",
        "type": "Number",
        "default": "3.5"
      },
      {
        "name": "Priority",
        "type": "Choice",
        "default": "Distance"
      },
      {
        "name": "Players",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Mobs",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "PopCounter",
    "category": "Combat",
    "desc": "Announces every totem pop in chat with a running count per player.",
    "options": [
      {
        "name": "Include Yourself",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Include Others",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Skip Players Far Away",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Max Distance",
        "type": "Number",
        "default": "64"
      }
    ]
  },
  {
    "name": "Reach",
    "category": "Combat",
    "desc": "Hit and interact from further away (vanilla servers cap near 4 / 5.5).",
    "options": [
      {
        "name": "Entity",
        "type": "Number",
        "default": "3.5"
      },
      {
        "name": "Block",
        "type": "Number",
        "default": "5.0"
      },
      {
        "name": "Weapon Only",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Sneak Disables",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "Surround",
    "category": "Combat",
    "desc": "Surrounds your feet with blocks to block crystal damage.",
    "options": [
      {
        "name": "Obsidian Only",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Blocks/Tick",
        "type": "Number",
        "default": "2"
      },
      {
        "name": "Layers",
        "type": "Number",
        "default": "1"
      },
      {
        "name": "Diagonals",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "TntAura",
    "category": "Combat",
    "desc": "Places TNT next to the nearest player and lights it. Needs TNT and flint & steel (or a fire charge) in your hotbar.",
    "options": [
      {
        "name": "Range",
        "type": "Number",
        "default": "4.5"
      },
      {
        "name": "Target Range",
        "type": "Number",
        "default": "8"
      },
      {
        "name": "TNT Blocks",
        "type": "Number",
        "default": "3"
      },
      {
        "name": "Min Self Distance",
        "type": "Number",
        "default": "6.0"
      }
    ]
  },
  {
    "name": "TriggerBot",
    "category": "Combat",
    "desc": "Attacks whatever your crosshair is on, when your cooldown is ready.",
    "options": [
      {
        "name": "Players",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Mobs",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Hostile Mobs Only",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Crits Only",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "Velocity",
    "category": "Combat",
    "desc": "Take less (or no) knockback.",
    "options": [
      {
        "name": "Horizontal %",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Vertical %",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Chance %",
        "type": "Number",
        "default": "100"
      },
      {
        "name": "Randomize %",
        "type": "Number",
        "default": "0"
      }
    ]
  },
  {
    "name": "AirJump",
    "category": "Movement",
    "desc": "Jump again while in the air.",
    "options": [
      {
        "name": "Max Jumps (0 = unlimited)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Jump Height",
        "type": "Number",
        "default": "0.42"
      },
      {
        "name": "Cooldown (ticks)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Reset Fall Distance",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "AntiVoid",
    "category": "Movement",
    "desc": "Saves you from falling into the void.",
    "options": [
      {
        "name": "Mode",
        "type": "Choice",
        "default": "Bounce"
      },
      {
        "name": "Trigger Height (blocks)",
        "type": "Number",
        "default": "4"
      },
      {
        "name": "Bounce Strength",
        "type": "Number",
        "default": "0.9"
      }
    ]
  },
  {
    "name": "AutoSprint",
    "category": "Movement",
    "desc": "Always sprint while moving forward.",
    "options": [
      {
        "name": "All Directions",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Pause When Using Item",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Pause When Sneaking",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "AutoWalk",
    "category": "Movement",
    "desc": "Holds a movement key for you.",
    "options": [
      {
        "name": "Direction",
        "type": "Choice",
        "default": "Forward"
      },
      {
        "name": "Sprint",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Jump When Blocked",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Stop When Hurt",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "Blink",
    "category": "Movement",
    "desc": "Your movement is held back, then released all at once when you disable it.",
    "options": [
      {
        "name": "Max Seconds",
        "type": "Number",
        "default": "5"
      },
      {
        "name": "Pulse (ticks, 0 = off)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Release When Hurt",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "ElytraBot",
    "category": "Movement",
    "desc": "Flies to coordinates with an elytra and fireworks. Use .elytra <x> <z> or .elytra highway <direction>.",
    "options": [
      {
        "name": "Altitude",
        "type": "Choice",
        "default": "Fixed"
      },
      {
        "name": "Cruise Height",
        "type": "Number",
        "default": "120"
      },
      {
        "name": "Boost Below Speed",
        "type": "Number",
        "default": "1.0"
      },
      {
        "name": "Firework Cooldown (ticks)",
        "type": "Number",
        "default": "40"
      }
    ]
  },
  {
    "name": "ElytraFly",
    "category": "Movement",
    "desc": "Control your elytra: W = fly forward, Space/Shift = up/down. Jump in the air to take off.",
    "options": [
      {
        "name": "Mode",
        "type": "Choice",
        "default": "Control"
      },
      {
        "name": "Speed",
        "type": "Number",
        "default": "1.5"
      },
      {
        "name": "Vertical Speed",
        "type": "Number",
        "default": "0.75"
      },
      {
        "name": "Boost Strength",
        "type": "Number",
        "default": "0.05"
      }
    ]
  },
  {
    "name": "EntitySpeed",
    "category": "Movement",
    "desc": "Speeds up the vehicle or mount you're riding.",
    "options": [
      {
        "name": "Mode",
        "type": "Choice",
        "default": "Set"
      },
      {
        "name": "Speed",
        "type": "Number",
        "default": "1.2"
      },
      {
        "name": "Boost Factor",
        "type": "Number",
        "default": "1.5"
      },
      {
        "name": "Keep Vertical Motion",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "FastLadder",
    "category": "Movement",
    "desc": "Climb ladders and vines faster.",
    "options": [
      {
        "name": "Speed",
        "type": "Number",
        "default": "0.3"
      },
      {
        "name": "Follow Look Direction",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Down Speed",
        "type": "Number",
        "default": "0.3"
      }
    ]
  },
  {
    "name": "Flight",
    "category": "Movement",
    "desc": "Fly freely. Space = up, Shift = down. Server needs allow-flight=true.",
    "options": [
      {
        "name": "Mode",
        "type": "Choice",
        "default": "Velocity"
      },
      {
        "name": "Speed",
        "type": "Number",
        "default": "1.0"
      },
      {
        "name": "Vertical Speed",
        "type": "Number",
        "default": "1.0"
      },
      {
        "name": "Acceleration",
        "type": "Number",
        "default": "0.25"
      }
    ]
  },
  {
    "name": "Follow",
    "category": "Movement",
    "desc": "Follows a player. Set who with .follow <name>.",
    "options": [
      {
        "name": "Stop Distance",
        "type": "Number",
        "default": "2.5"
      },
      {
        "name": "Give Up Beyond",
        "type": "Number",
        "default": "64"
      },
      {
        "name": "Sprint",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Jump When Blocked",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "Freecam",
    "category": "Movement",
    "desc": "Look around freely. Your real character stays put as far as the server can tell.",
    "options": [
      {
        "name": "Speed",
        "type": "Number",
        "default": "1.0"
      },
      {
        "name": "Vertical Speed",
        "type": "Number",
        "default": "1.0"
      },
      {
        "name": "Pass Through Blocks",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Block Attacks/Placing While Active",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "Glide",
    "category": "Movement",
    "desc": "Fall slowly instead of dropping.",
    "options": [
      {
        "name": "Fall Speed",
        "type": "Number",
        "default": "0.05"
      },
      {
        "name": "Horizontal Boost",
        "type": "Number",
        "default": "1.0"
      },
      {
        "name": "Min Fall Distance",
        "type": "Number",
        "default": "0.0"
      },
      {
        "name": "Only While Holding Jump",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "GoTo",
    "category": "Movement",
    "desc": "Walks to coordinates. Use .goto <x> <y> <z>, .goto <x> <z> or .goto stop.",
    "options": [
      {
        "name": "Sprint",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Allow Swimming",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Max Drop (blocks)",
        "type": "Number",
        "default": "3"
      },
      {
        "name": "Search Budget",
        "type": "Number",
        "default": "12000"
      }
    ]
  },
  {
    "name": "HighJump",
    "category": "Movement",
    "desc": "Jump higher.",
    "options": [
      {
        "name": "Multiplier",
        "type": "Number",
        "default": "1.8"
      },
      {
        "name": "Only While Sprinting",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Sneak Disables",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "InvMove",
    "category": "Movement",
    "desc": "Walk, jump and sprint while an inventory/chest screen is open.",
    "options": [
      {
        "name": "Jump",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Sprint",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Sneak",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Arrow Keys Look",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "Jesus",
    "category": "Movement",
    "desc": "Float on water and lava. Hold Shift to sink.",
    "options": [
      {
        "name": "Mode",
        "type": "Choice",
        "default": "Float"
      },
      {
        "name": "Water",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Lava",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Rise Speed",
        "type": "Number",
        "default": "0.12"
      }
    ]
  },
  {
    "name": "Jetpack",
    "category": "Movement",
    "desc": "Hold Space to keep flying upward.",
    "options": [
      {
        "name": "Power",
        "type": "Number",
        "default": "0.4"
      },
      {
        "name": "Horizontal Boost",
        "type": "Number",
        "default": "1.0"
      },
      {
        "name": "Fuel (ticks, 0 = unlimited)",
        "type": "Number",
        "default": "0"
      }
    ]
  },
  {
    "name": "LongJump",
    "category": "Movement",
    "desc": "Jumps a lot further horizontally when you jump while moving.",
    "options": [
      {
        "name": "Boost",
        "type": "Number",
        "default": "1.2"
      },
      {
        "name": "Vertical",
        "type": "Number",
        "default": "0.5"
      },
      {
        "name": "Cooldown (ticks)",
        "type": "Number",
        "default": "12"
      },
      {
        "name": "Only While Sprinting",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "NoClip",
    "category": "Movement",
    "desc": "Move through blocks (Space/Shift = up/down).",
    "options": [
      {
        "name": "Fly",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Speed",
        "type": "Number",
        "default": "0.6"
      },
      {
        "name": "Vertical Speed",
        "type": "Number",
        "default": "0.6"
      },
      {
        "name": "Reset Fall Distance",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "NoFall",
    "category": "Movement",
    "desc": "Tells the server you're on the ground so you take no fall damage.",
    "options": [
      {
        "name": "Mode",
        "type": "Choice",
        "default": "Packet"
      },
      {
        "name": "Trigger Distance",
        "type": "Number",
        "default": "2.5"
      },
      {
        "name": "Interval (ticks)",
        "type": "Number",
        "default": "1"
      },
      {
        "name": "Skip Over Water",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "NoPush",
    "category": "Movement",
    "desc": "Other players and mobs (and optionally water currents) can't push you around.",
    "options": [
      {
        "name": "Entities",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Water/Lava Currents",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "NoSlow",
    "category": "Movement",
    "desc": "No slowdown while eating, blocking or drawing a bow.",
    "options": [
      {
        "name": "Eating/Drinking",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Blocking (Shield)",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Bows/Crossbows/Tridents",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Other Items",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "Parkour",
    "category": "Movement",
    "desc": "Automatically jumps when you reach the edge of a block.",
    "options": [
      {
        "name": "Edge Distance",
        "type": "Number",
        "default": "3.0"
      },
      {
        "name": "Min Speed",
        "type": "Number",
        "default": "0.02"
      },
      {
        "name": "Only While Sprinting",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Skip Small Drops",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "ReverseStep",
    "category": "Movement",
    "desc": "Drop down ledges quickly (fast fall for short drops).",
    "options": [
      {
        "name": "Height",
        "type": "Number",
        "default": "2"
      },
      {
        "name": "Fall Speed",
        "type": "Number",
        "default": "1.0"
      },
      {
        "name": "Sneak Disables",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "SafeWalk",
    "category": "Movement",
    "desc": "You can't walk off the edge of blocks (hold Shift to override).",
    "options": [
      {
        "name": "Edge Distance",
        "type": "Number",
        "default": "3.0"
      },
      {
        "name": "Allowed Drop (blocks)",
        "type": "Number",
        "default": "1"
      },
      {
        "name": "Sneak Overrides",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "Sneak",
    "category": "Movement",
    "desc": "Holds the sneak key for you.",
    "options": [
      {
        "name": "Only While Moving",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Only At Edges",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "Speed",
    "category": "Movement",
    "desc": "Move faster. Bhop/LowHop also hop constantly while moving.",
    "options": [
      {
        "name": "Mode",
        "type": "Choice",
        "default": "Strafe"
      },
      {
        "name": "Multiplier",
        "type": "Number",
        "default": "1.6"
      },
      {
        "name": "Hop Height",
        "type": "Number",
        "default": "0.42"
      },
      {
        "name": "Ground Only",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "Spider",
    "category": "Movement",
    "desc": "Climb walls by walking into them.",
    "options": [
      {
        "name": "Speed",
        "type": "Number",
        "default": "0.3"
      },
      {
        "name": "Require Jump Key",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Sneak Holds On",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Only While Pushing Into Wall",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "Step",
    "category": "Movement",
    "desc": "Walk up blocks. Attribute = real step height (may rubber-band), Jump = auto-jump.",
    "options": [
      {
        "name": "Mode",
        "type": "Choice",
        "default": "Attribute"
      },
      {
        "name": "Height",
        "type": "Number",
        "default": "1.0"
      },
      {
        "name": "Sneak Disables",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Pause In Liquids",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "Strafe",
    "category": "Movement",
    "desc": "Steer freely in the air without losing speed.",
    "options": [
      {
        "name": "Min Speed",
        "type": "Number",
        "default": "0.24"
      },
      {
        "name": "Max Speed",
        "type": "Number",
        "default": "1.0"
      },
      {
        "name": "Air Control %",
        "type": "Number",
        "default": "100"
      },
      {
        "name": "Also On Ground",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "Timer",
    "category": "Movement",
    "desc": "Speeds up (or slows down) the whole game clock. Servers may rubber-band you.",
    "options": [
      {
        "name": "Speed",
        "type": "Number",
        "default": "1.5"
      },
      {
        "name": "Only While Moving",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Normal While Sneaking",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "VehicleFly",
    "category": "Movement",
    "desc": "Control your vehicle's flight: WASD + Space/Shift.",
    "options": [
      {
        "name": "Speed",
        "type": "Number",
        "default": "1.0"
      },
      {
        "name": "Vertical",
        "type": "Number",
        "default": "0.5"
      },
      {
        "name": "Acceleration",
        "type": "Number",
        "default": "1.0"
      },
      {
        "name": "Fly Where You Look",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "BlockSearch",
    "category": "Render",
    "desc": "Highlights the blocks you pick with .search add <block> through walls.",
    "options": [
      {
        "name": "Range (chunks)",
        "type": "Number",
        "default": "4"
      },
      {
        "name": "Max Results",
        "type": "Number",
        "default": "500"
      },
      {
        "name": "Chunks/Tick",
        "type": "Number",
        "default": "4"
      },
      {
        "name": "Rescan Every (ticks)",
        "type": "Number",
        "default": "60"
      }
    ]
  },
  {
    "name": "BoxEsp",
    "category": "Render",
    "desc": "Draws boxes with health bars around entities, through walls.",
    "options": [
      {
        "name": "Players",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Mobs",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Animals",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Items",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "BreakEsp",
    "category": "Render",
    "desc": "Highlights blocks other players are mining, with a progress bar.",
    "options": [
      {
        "name": "Show Name",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Show Progress",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Ignore Yourself",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Range",
        "type": "Number",
        "default": "64"
      }
    ]
  },
  {
    "name": "ChunkBorders",
    "category": "Render",
    "desc": "Shows chunk edges and the 16-block sections inside them.",
    "options": [
      {
        "name": "Extra Chunks Around",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Height (blocks)",
        "type": "Number",
        "default": "48"
      },
      {
        "name": "Corner Lines",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Section Lines (every 16)",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "Esp",
    "category": "Render",
    "desc": "Outline players/mobs/items through walls (friends are green).",
    "options": [
      {
        "name": "Players",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Mobs",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Animals",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Items",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "Fullbright",
    "category": "Render",
    "desc": "See in the dark (client-side night vision).",
    "options": [
      {
        "name": "Remove Darkness Effect",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Remove Blindness",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Remove Nausea",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "HoleEsp",
    "category": "Render",
    "desc": "Shows safe holes (bedrock/obsidian on every side) around you. Green = bedrock, orange = obsidian.",
    "options": [
      {
        "name": "Range",
        "type": "Number",
        "default": "10"
      },
      {
        "name": "Up/Down Range",
        "type": "Number",
        "default": "4"
      },
      {
        "name": "Bedrock Holes",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Obsidian Holes",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "LightLevel",
    "category": "Render",
    "desc": "Shows where monsters can spawn: dark floor spots near you.",
    "options": [
      {
        "name": "Radius",
        "type": "Number",
        "default": "8"
      },
      {
        "name": "Up/Down Range",
        "type": "Number",
        "default": "3"
      },
      {
        "name": "Mark Light Up To",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Skip Spots Open To The Sky",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "Nametags",
    "category": "Render",
    "desc": "Shows name, health and distance above players.",
    "options": [
      {
        "name": "Mobs",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Animals",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Invisible",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Health",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "NoRender",
    "category": "Render",
    "desc": "Removes annoying visual effects.",
    "options": [
      {
        "name": "Hurt Cam",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Vignette",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Nausea",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Blindness",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "Radar",
    "category": "Render",
    "desc": "Top-down radar showing nearby players and mobs.",
    "options": [
      {
        "name": "Range",
        "type": "Number",
        "default": "48"
      },
      {
        "name": "Size",
        "type": "Number",
        "default": "80"
      },
      {
        "name": "Position",
        "type": "Choice",
        "default": "Left"
      },
      {
        "name": "Rotate With View",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "StorageEsp",
    "category": "Render",
    "desc": "Boxes around storage blocks and spawners, through walls.",
    "options": [
      {
        "name": "Chests/Barrels",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Trapped Chests",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Shulkers",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Ender Chests",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "TargetHud",
    "category": "Render",
    "desc": "Shows health, armor and distance of whoever you're fighting.",
    "options": [
      {
        "name": "Position",
        "type": "Choice",
        "default": "Bottom Center"
      },
      {
        "name": "Use Crosshair Target",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Show Armor",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Show Distance",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "Tracers",
    "category": "Render",
    "desc": "Draws lines to entities so you can find them through walls.",
    "options": [
      {
        "name": "Players",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Mobs",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Animals",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Items",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "Trajectories",
    "category": "Render",
    "desc": "Shows the flight path of bows, pearls and throwables before you let go.",
    "options": [
      {
        "name": "Bow",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Bow When Not Drawing",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Crossbow",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Trident",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "Waypoints",
    "category": "Render",
    "desc": "Shows saved waypoints. Use .waypoint add|del|list <name>.",
    "options": [
      {
        "name": "Max Distance (0 = any)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Show Distance",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Fade With Distance",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Show Other Dimensions",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "Xray",
    "category": "Render",
    "desc": "Hides almost every block so you can see ores. Toggling reloads chunks.",
    "options": [
      {
        "name": "Coal",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Iron",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Copper",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Gold",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "Zoom",
    "category": "Render",
    "desc": "Zoom in like a spyglass. Bind it to a key and toggle.",
    "options": [
      {
        "name": "Zoom",
        "type": "Number",
        "default": "4.0"
      },
      {
        "name": "Smooth Zoom",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Smooth Speed",
        "type": "Number",
        "default": "0.3"
      }
    ]
  },
  {
    "name": "AntiAFK",
    "category": "Player",
    "desc": "Does small human-looking actions so you don't get kicked for being idle.",
    "options": [
      {
        "name": "Interval (sec)",
        "type": "Number",
        "default": "30"
      },
      {
        "name": "Interval Jitter %",
        "type": "Number",
        "default": "25"
      },
      {
        "name": "Rotate",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Rotate Amount (deg)",
        "type": "Number",
        "default": "8"
      }
    ]
  },
  {
    "name": "AnvilHelper",
    "category": "Player",
    "desc": "Combines items in an anvil for you (item + book, or two of the same).",
    "options": [
      {
        "name": "Combine",
        "type": "Choice",
        "default": "Item + Enchanted Book"
      },
      {
        "name": "Max Level Cost",
        "type": "Number",
        "default": "30"
      },
      {
        "name": "Delay (ticks)",
        "type": "Number",
        "default": "3"
      },
      {
        "name": "Delay Jitter (ticks)",
        "type": "Number",
        "default": "0"
      }
    ]
  },
  {
    "name": "AutoArmor",
    "category": "Player",
    "desc": "Automatically puts on better armor from your inventory.",
    "options": [
      {
        "name": "Delay (ticks)",
        "type": "Number",
        "default": "3"
      },
      {
        "name": "Delay Jitter (ticks)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Prefer Elytra",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Ignore Pieces Below % Durability",
        "type": "Number",
        "default": "0"
      }
    ]
  },
  {
    "name": "AutoBrew",
    "category": "Player",
    "desc": "Fuels, fills and runs a brewing stand when you open it. Ingredient: .brew add <item>.",
    "options": [
      {
        "name": "Delay (ticks)",
        "type": "Number",
        "default": "3"
      },
      {
        "name": "Delay Jitter (ticks)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Add Blaze Powder",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Take Finished Potions",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "AutoBuild",
    "category": "Player",
    "desc": "Builds a platform, wall, box, pillar or bridge from your hotbar blocks. Turn it on where you want it.",
    "options": [
      {
        "name": "Shape",
        "type": "Choice",
        "default": "Platform"
      },
      {
        "name": "Size",
        "type": "Number",
        "default": "5"
      },
      {
        "name": "Height",
        "type": "Number",
        "default": "3"
      },
      {
        "name": "Hollow (Box)",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "AutoEat",
    "category": "Player",
    "desc": "Eats the best fitting food from your hotbar when hungry.",
    "options": [
      {
        "name": "Eat Below",
        "type": "Number",
        "default": "14"
      },
      {
        "name": "Avoid Waste",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Emergency Below",
        "type": "Number",
        "default": "6"
      },
      {
        "name": "Use Offhand",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "AutoEnchant",
    "category": "Player",
    "desc": "Handles the enchanting table: loads lapis and an item, picks an option, takes the result.",
    "options": [
      {
        "name": "Enchant Option",
        "type": "Choice",
        "default": "Best Affordable"
      },
      {
        "name": "Delay (ticks)",
        "type": "Number",
        "default": "3"
      },
      {
        "name": "Delay Jitter (ticks)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Keep Going With More Items",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "AutoFarm",
    "category": "Player",
    "desc": "Harvests grown crops around you and replants them from your hotbar.",
    "options": [
      {
        "name": "Range",
        "type": "Number",
        "default": "4.0"
      },
      {
        "name": "Crops/Tick",
        "type": "Number",
        "default": "2"
      },
      {
        "name": "Delay (ticks)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Delay Jitter (ticks)",
        "type": "Number",
        "default": "0"
      }
    ]
  },
  {
    "name": "AutoFish",
    "category": "Player",
    "desc": "Automatically reels in and recasts your fishing rod.",
    "options": [
      {
        "name": "Reel Delay Min (ticks)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Reel Delay Max (ticks)",
        "type": "Number",
        "default": "3"
      },
      {
        "name": "Recast Delay (ticks)",
        "type": "Number",
        "default": "14"
      },
      {
        "name": "Recast Jitter (ticks)",
        "type": "Number",
        "default": "4"
      }
    ]
  },
  {
    "name": "AutoMine",
    "category": "Player",
    "desc": "Digs a straight line to the nearest ore of the types you pick, mining everything in the way.",
    "options": [
      {
        "name": "Search Range",
        "type": "Number",
        "default": "16"
      },
      {
        "name": "Coal",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Iron",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Copper",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "AutoReplenish",
    "category": "Player",
    "desc": "Refills low hotbar stacks from your inventory.",
    "options": [
      {
        "name": "Refill Below",
        "type": "Number",
        "default": "16"
      },
      {
        "name": "Delay (ticks)",
        "type": "Number",
        "default": "4"
      },
      {
        "name": "Delay Jitter (ticks)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Refill Emptied Slots",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "AutoRespawn",
    "category": "Player",
    "desc": "Respawns instantly when you die.",
    "options": [
      {
        "name": "Delay (ticks)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Delay Jitter (ticks)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Log Death Coordinates",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "AutoSign",
    "category": "Player",
    "desc": "Writes the text for you when a sign editor opens. Set it with .sign, or repeat your last sign.",
    "options": [
      {
        "name": "Text",
        "type": "Choice",
        "default": "From .sign"
      }
    ]
  },
  {
    "name": "AutoStash",
    "category": "Player",
    "desc": "Moves your chosen items into the chest or shulker box you open. Set them with .stash add <item>.",
    "options": [
      {
        "name": "What To Store",
        "type": "Choice",
        "default": "My List"
      },
      {
        "name": "Items/Tick",
        "type": "Number",
        "default": "2"
      },
      {
        "name": "Delay (ticks)",
        "type": "Number",
        "default": "1"
      },
      {
        "name": "Delay Jitter (ticks)",
        "type": "Number",
        "default": "0"
      }
    ]
  },
  {
    "name": "AutoTool",
    "category": "Player",
    "desc": "Switches to the fastest hotbar tool for the block you are mining.",
    "options": [
      {
        "name": "Switch Back",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Switch Back Delay (ticks)",
        "type": "Number",
        "default": "8"
      },
      {
        "name": "Save Tools Below (uses left)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Sword For Cobwebs",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "AutoTrade",
    "category": "Player",
    "desc": "Open a villager and it trades for you. Set wanted items with .trade add <item>.",
    "options": [
      {
        "name": "Which Trades",
        "type": "Choice",
        "default": "My List"
      },
      {
        "name": "Delay (ticks)",
        "type": "Number",
        "default": "3"
      },
      {
        "name": "Delay Jitter (ticks)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Max Trades (0 = unlimited)",
        "type": "Number",
        "default": "0"
      }
    ]
  },
  {
    "name": "ChestStealer",
    "category": "Player",
    "desc": "Grabs everything (or just what you want) from an opened chest.",
    "options": [
      {
        "name": "Filter",
        "type": "Choice",
        "default": "All"
      },
      {
        "name": "Items/Tick",
        "type": "Number",
        "default": "2"
      },
      {
        "name": "Delay (ticks)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Delay Jitter (ticks)",
        "type": "Number",
        "default": "0"
      }
    ]
  },
  {
    "name": "FastBreak",
    "category": "Player",
    "desc": "Break blocks faster: no delay between blocks, boosted mining speed, optional instant finish.",
    "options": [
      {
        "name": "Remove Break Delay",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Break Delay (ticks)",
        "type": "Number",
        "default": "0"
      },
      {
        "name": "Speed Multiplier",
        "type": "Number",
        "default": "2.0"
      },
      {
        "name": "Randomize %",
        "type": "Number",
        "default": "0"
      }
    ]
  },
  {
    "name": "FastPlace",
    "category": "Player",
    "desc": "No delay between placing/using items.",
    "options": [
      {
        "name": "Blocks",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Throwables",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Everything Else",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "InventoryCleaner",
    "category": "Player",
    "desc": "Throws away junk items from your main inventory.",
    "options": [
      {
        "name": "Cobble/Stone/Deepslate",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Andesite/Diorite/Granite",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Dirt/Gravel/Sand",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Rotten Flesh/Spider Eye",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "InvSort",
    "category": "Player",
    "desc": "Sorts your inventory (by type, name or amount), then turns itself off.",
    "options": [
      {
        "name": "Sort By",
        "type": "Choice",
        "default": "Category"
      },
      {
        "name": "Include Hotbar",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Sort Open Chest Instead",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Delay (ticks)",
        "type": "Number",
        "default": "2"
      }
    ]
  },
  {
    "name": "Nuker",
    "category": "Player",
    "desc": "Breaks blocks around you. All = anything, Flat = only at/above your feet, Smash = instantly breakable blocks, Same Block = whatever you look at, Ores = ores only.",
    "options": [
      {
        "name": "Mode",
        "type": "Choice",
        "default": "All"
      },
      {
        "name": "Order",
        "type": "Choice",
        "default": "Nearest"
      },
      {
        "name": "Range",
        "type": "Number",
        "default": "4.0"
      },
      {
        "name": "Blocks/Tick (creative)",
        "type": "Number",
        "default": "1"
      }
    ]
  },
  {
    "name": "Printer",
    "category": "Player",
    "desc": "Builds a loaded schematic. Use .printer load <file> and .printer here, then turn this on.",
    "options": [
      {
        "name": "Reach",
        "type": "Number",
        "default": "4.5"
      },
      {
        "name": "Blocks/Tick",
        "type": "Number",
        "default": "2"
      },
      {
        "name": "Delay (ticks)",
        "type": "Number",
        "default": "1"
      },
      {
        "name": "Delay Jitter (ticks)",
        "type": "Number",
        "default": "0"
      }
    ]
  },
  {
    "name": "Scaffold",
    "category": "Player",
    "desc": "Places blocks under your feet. Hold Space to tower upward.",
    "options": [
      {
        "name": "Tower",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Tower Speed",
        "type": "Number",
        "default": "0.42"
      },
      {
        "name": "Tower While Moving",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Safe Walk",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "TreeFeller",
    "category": "Player",
    "desc": "Hold attack on a log to chop the entire tree it belongs to.",
    "options": [
      {
        "name": "Reach",
        "type": "Number",
        "default": "4.5"
      },
      {
        "name": "Max Logs",
        "type": "Number",
        "default": "150"
      },
      {
        "name": "Top Down",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Rotate",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "Tunnel",
    "category": "Player",
    "desc": "Digs a straight tunnel the way you face. Stops at lava, water and drops.",
    "options": [
      {
        "name": "Width",
        "type": "Number",
        "default": "1"
      },
      {
        "name": "Height",
        "type": "Number",
        "default": "2"
      },
      {
        "name": "Dig Reach",
        "type": "Number",
        "default": "3"
      },
      {
        "name": "Walk Forward",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "XCarry",
    "category": "Player",
    "desc": "Keeps items in the inventory crafting slots when you close the inventory.",
    "options": [
      {
        "name": "Sneak Closes Normally",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "AutoReconnect",
    "category": "Client",
    "desc": "Rejoins the server after a disconnect, with a cancel button on the screen.",
    "options": [
      {
        "name": "Wait (sec)",
        "type": "Number",
        "default": "5"
      },
      {
        "name": "Max Attempts (0 = unlimited)",
        "type": "Number",
        "default": "10"
      }
    ]
  },
  {
    "name": "ChatFilter",
    "category": "Client",
    "desc": "Hides spam and unwanted chat lines; optional auto-reply when someone says your name.",
    "options": [
      {
        "name": "Block Repeated Messages",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Repeat Window (sec)",
        "type": "Number",
        "default": "10"
      },
      {
        "name": "Repeats Allowed",
        "type": "Number",
        "default": "1"
      },
      {
        "name": "Block Filter Words",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "ChatLogger",
    "category": "Client",
    "desc": "Writes every chat message to logs/nexoclient-chat.log.",
    "options": [
      {
        "name": "Timestamps",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "One File Per Day",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Skip Empty Lines",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Only Lines With My Name",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "Client",
    "category": "Client",
    "desc": "HUD and theme options.",
    "options": [
      {
        "name": "Theme",
        "type": "Choice",
        "default": "Nexo"
      },
      {
        "name": "Custom Color",
        "type": "Color",
        "default": "0x8B6BFF"
      },
      {
        "name": "GUI Module Order",
        "type": "Choice",
        "default": "Default"
      },
      {
        "name": "Auto Profile Per Server",
        "type": "On/off",
        "default": "off"
      }
    ]
  },
  {
    "name": "EntityLogger",
    "category": "Client",
    "desc": "Alerts when players enter or leave range and when valuable items drop nearby.",
    "options": [
      {
        "name": "Players",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Report Players Leaving",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Include Friends",
        "type": "On/off",
        "default": "off"
      },
      {
        "name": "Valuable Items",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "Macros",
    "category": "Client",
    "desc": "Press a key to send a chat message or run a command. Set them with .macro <key> <text>.",
    "options": [
      {
        "name": "Cooldown (ticks)",
        "type": "Number",
        "default": "10"
      }
    ]
  },
  {
    "name": "PacketLogger",
    "category": "Client",
    "desc": "Writes packet names to logs/nexoclient-packets.log (and optionally chat).",
    "options": [
      {
        "name": "Incoming",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Outgoing",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Filter",
        "type": "Choice",
        "default": "All"
      },
      {
        "name": "Hide Movement Spam",
        "type": "On/off",
        "default": "on"
      }
    ]
  },
  {
    "name": "Panic",
    "category": "Client",
    "desc": "Turns off every module at once.",
    "options": [
      {
        "name": "Close Open Menu",
        "type": "On/off",
        "default": "on"
      },
      {
        "name": "Clear Chat Window",
        "type": "On/off",
        "default": "off"
      }
    ]
  }
];
