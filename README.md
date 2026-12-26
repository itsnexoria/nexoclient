# Nexo Client (Fabric 1.21.11)

Utility client for CheatSMP. Client-only Fabric mod. A small set of mixins hooks the game (check them with `.debug mixins`); everything else is plain Fabric API.

## Build
Needs JDK 21.

    ./gradlew build        # jar ends up in build/libs/nexoclient-<version>.jar (version set in gradle.properties; not the -sources one)
    ./gradlew runClient    # optional: test in a dev client (heavy on RAM)

Low on RAM? Push to GitHub: .github/workflows/build.yml builds the jar for you
(Actions tab -> latest run -> Artifacts -> nexoclient).

Install: drop the jar in .minecraft/mods together with Fabric API 0.141.x for 1.21.11.

## ClickGUI
Left: category tabs. Middle: modules (click = select, switch or right-click = toggle, middle-click = bind).
Right: settings of the selected module. Just start typing to search every module.
Drag the NEXO logo to move the window. Bottom-left chip cycles the theme
(Nexo, Ocean, Sunset, Forest, Cherry, Mono, Rainbow).

## Controls
- Right Shift: open/close the ClickGUI (rebindable in Minecraft controls)
- Right Ctrl: open/close the Window GUI (Wurst/Meteor style)
- Mouse wheel scrolls whichever pane the cursor is over
- Config saved to config/nexoclient.json

## Modules (113)
Combat: Burrow, AutoWeb, AnchorAura, BedAura, TntAura, BowSpam, PopCounter, KillAura, TriggerBot, AutoClicker, Aimbot, BowAimbot, AutoTotem, AutoLog, AutoShield, ElytraSwap, BaseFinder, AutoCrystal, AutoPot, AutoBlock, AutoWeapon,
        Surround, AutoTrap, Reach, Hitboxes, Criticals, Velocity
Movement: GoTo, ElytraBot, Freecam, EntitySpeed, Follow, Flight, Speed, Step, HighJump, Glide, Jesus, Spider, FastLadder, AutoSprint, AutoWalk, Sneak, NoFall, NoSlow,
          SafeWalk, NoPush, Timer, AirJump, Parkour, ElytraFly, Strafe, LongJump, VehicleFly, Jetpack,
          Blink, NoClip, AntiVoid, ReverseStep, InvMove
Render: HoleEsp, BreakEsp, TargetHud, Trajectories, ChunkBorders, LightLevel, Esp, BoxEsp, Tracers, Nametags, StorageEsp, BlockSearch, Waypoints, Radar, Fullbright, Xray, Zoom, NoRender
Player: AutoTrade, AutoStash, AutoSign, AutoBrew, AutoEnchant, AnvilHelper, AutoMine, Printer, AutoBuild, InvSort, AutoFarm, TreeFeller, Tunnel, Scaffold, Nuker, FastBreak, ChestStealer, AutoEat, AutoTool, AutoArmor, AutoReplenish, InventoryCleaner, XCarry, AutoFish,
        FastPlace, AutoRespawn, AntiAFK
Client: Client (HUD + theme), AutoReconnect, EntityLogger, Macros, ChatFilter, PacketLogger, ChatLogger, Panic (END key = everything off)

Every module has a "Hold Bind" setting: the keybind then only keeps it on while the key is held.

## Diagnostics
    .debug mixins            which game hooks attached (OK / MISSING)
    .debug perf              what each module costs per tick/frame
    .debug packets on|show   count packets in/out
Rubberband guard: 3 server teleports within 3s turns off the movement modules (Client > Anti-Rubberband).

## Licensing
Licensing is switched off until `License.API_URL` is set (it is empty by default). See LICENSING.md in nexo-licensing.zip. `.license <key>` / `.license status` in chat.

## Chat commands (type in chat, never sent to the server)
    .toggle <module>     (.t)
    .bind <module> <key|none>
    .modules
    .friend add|remove|list <name>    friends are never targeted by KillAura/Aimbot/TriggerBot
    .macro <key> <text or /command>, .unmacro <key>, .macros   key macros (Macros module)
    .filter add|remove|list|clear <word>      words ChatFilter hides
    .autoreply add|remove|list|clear <text>   replies ChatFilter sends when you are mentioned
    .follow <player>|off                      who Follow walks after
    .loot|.stash|.brew|.trade add|remove|list|clear <item>   item lists (ChestStealer, AutoStash, AutoBrew, AutoTrade)
    .sign <l1> | <l2> | <l3> | <l4>              what AutoSign writes
    .selftest                                  check every module, option and hook from inside the game
    .profiles                                  open the profile switcher screen
    .goto <x> <y> <z> | <x> <z> | stop          walk to coordinates (GoTo)
    .elytra <x> <z> | highway <dir> | stop     elytra autopilot (ElytraBot)
    .printer list|load <file>|here|origin|info|unload   build a schematic (Printer)
    .nuker add|remove|list|clear|find|preset    block list for Nuker (Nuker > List Use)
    .xray add|remove|list|clear|find|preset      choose which blocks Xray shows
    .search add|remove|list|clear|find|preset    choose which blocks BlockSearch highlights
    .config save|load <name>, .config list    module profiles
    .waypoint add|del <name>, .waypoint list  (.wp)
    .coords    send your coordinates to chat
    .debug mixins|perf|packets
    .panic
    .help

## Adding a module
Copy any file in modules/, extend Module, add it in ModuleManager.init(). That's it.

## Server notes (vanilla Fabric server)
- Flight needs allow-flight=true in server.properties
- Step/Speed can rubber-band because the vanilla server re-checks movement
  (needs a small server-side mod to relax; planned along with licensing)

## Documentation

Every module, option (with default, range and explanation) and command is documented in
[docs/MODULES.md](docs/MODULES.md) and [docs/COMMANDS.md](docs/COMMANDS.md). Both are generated from the source by
`python3 tools/gen_docs.py`, so re-run that after changing modules.

## Tests

`bash tools/tests/run-tests.sh` checks the pathfinder (flat ground, walls, ledges, drops, gaps, ladders, water, lava),
the schematic reader (.schem, .litematic, .nbt) and the color picker maths. It needs only a JDK and python3, no Minecraft.
In-game, `.selftest` checks every module, option and game hook.

## Command buttons

Every chat command also has buttons in the menu, at the bottom of the options of the module it belongs to
(for example GoTo has *Go To Coordinates...*, Xray has *Add Block...*, Printer has *Load Schematic...*). Buttons that need
something typed open a small dialog. The result of a command shows in the menu's footer. The *Client* module has
buttons for profiles, friends, the self-test and the module list.
