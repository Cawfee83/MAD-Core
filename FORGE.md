# MAD Forge development

Use Minecraft 1.19.2, Forge 43.5.0 and a Java 17 JDK. The three checkouts must be siblings. All work is local to the Forge branches.

| Repository | Forge base | NeoForge reference | Mod ID | Version |
|---|---|---|---|---|
| MAD-Core | main 1e69c40 | main 1e69c40 | mad_core | 0.1.3 |
| MAD-Farming | main 6e18761 (Refined Agriculture 0.7.0) | feature/mad-farming-core bddd759 | refinedagriculture | 0.7.19 |
| MAD-Mining | main 58e96b7 | main 58e96b7 | mad_mining | 0.7.13 |

## Building

Set JAVA_HOME to a Java 17 JDK. From MAD-Core run the following.

~~~powershell
.\Build-Forge.ps1 -Clean
.\Build-Forge.ps1 -Offline
.\Build-Forge.ps1 -GameTests
.\Build-Forge.ps1 -GameTests -WithoutRS
~~~

The wrapper uses Gradle 8.8 and ForgeGradle 6.0.54. Offline builds require cached artifacts. With -GameTests the script runs Farming first, then Mining with Farming present. Do not rebuild either dependency while a server is running. The script checks all three checkouts before building and stops at the first failure. It returns the three distribution paths. It never installs, publishes or copies files to a launcher profile.

For an individual module, use .\gradlew.bat build in its checkout. Build Core first and rebuild it after changing shared code. Its named jar under build/forge-dev is the compile and development dependency. Use only the reobfuscated jars under build/libs for a Forge installation. Install one Core jar alongside Farming, Mining or both. Do not put the two versions of Refined Agriculture in the same profile.

Run .\gradlew.bat runGameTestServer from Farming or Mining. Add -PwithoutRS to omit RS at runtime. Add -PwithFarming from Mining after building Farming to load both companions and test shared inventory ownership. GameTest worlds live under run-gametest and run-gametest-nors. They are disposable. Use runClient for visual checks, with the same optional flags. The client directories are run and run-nors.

## What to share

Keep scheduling, route selection, stock limits, geometry, claims, diagnostics, transaction rules, animation timing and tests aligned by source changes. Core owns the foundation, speed multiplier, survey movement mixin, inventory identity, chest animation and exclusive home lookup. Keep module policy in the module. A storage position in overlapping homes must have no automatic owner.

| Boundary | Forge 1.19.2 approach |
|---|---|
| Registration and events | DeferredRegister and RegistryObject, Forge and MOD event buses, Forge 43 metadata and Java 17 mixins |
| Storage | Block entity capabilities and LazyOptional lifetimes. Resolve live handlers and never force-load chunks |
| Refined Storage | Optional RS 1.11.7 API from Curse Maven file 4861827. Keep RS imports in RsBridge. Adapt the 0.7.0 network node, permissions, cable graph and storage operations. Each module owns its node ID. RS 2 is specific to NeoForge |
| Persistence | Native CompoundTag and ItemStack save/load with ForgeData. Keep old registry IDs, slot numbers and ownership fields |
| Menus and input | SimpleChannel with explicit direction, server menu checks and main-thread handlers. NetworkHooks for extra menu data. PoseStack, Forge screen registration and 1.19 item rendering |
| World behavior | BlockPathTypes, Forge break and interaction events, Forge ore tags, explicit lift rider feet placement and Forge spawn packets |
| Resources | Pack format 9, plural recipes, loot_tables and structures directories, item result keys and forge_data lighting. Optional cable drops use an optional item tag so absent RS items parse cleanly |

The Forge branch retains the existing refinedagriculture blocks, items and block entities. New recipes use mad_core:corner_foundation. Old barn foundations still bind to structures and legacy storage remains readable. The old barn foundation and RA storage crafting recipes are retired as in Farming 0.7.19. Legacy blocks should be tested in a copy of a 0.7.0 save. No downgrade of NeoForge worlds, automatic remapping of Refined Excavation, or conversion of RS 2 network data is provided. Cherry and bamboo button variants are unavailable on 1.19.2.

## Updating both loaders

1. Record the exact source commit for each module. Review the change since the last reference with git diff, including assets, data, translations and tests. For Farming, compare against feature/mad-farming-core. The historical Forge base remains main.
2. Backport Core contracts first. Cherry-pick small platform-neutral commits onto forge/1.19.2 when clean. For mixed commits, port the behavior and keep the loader implementations in the table. Avoid wholesale branch merges. Record the source SHA in each port commit.
3. Apply Farming, then Mining. Keep save keys and packet validation stable. Increment the protocol when packet fields change. Synchronize gradle.properties, mods.toml and required Core ranges. Check for newly added registry entries or unsupported vanilla content.
4. Run clean builds, both GameTest profiles and the combined ownership test. Check server logs for missing data and mixin errors even when the build succeeds. Confirm output jar manifests, refmaps and embedded metadata. Repeat client checks before distributing anything.
5. Send common bug fixes in the other direction as focused commits after testing separately on both loaders. Keep each loader's launch profiles, saves, builds and release branches separate.

## Manual acceptance

- Use a fresh isolated Forge client and dedicated server. Try Core alone, each pair and the trio with and without RS. Check join, reconnect, dimension changes, chunk unload and restart.
- On a backed-up 0.7.0 world copy inspect legacy farms, mirrored buildings, bound corners, livestock, residents, storage contents, names, stock settings, cables and ownership. Break and rebuild a copy and check for missing mappings or duplicate drops.
- Check screen scaling, typing, buttons, terminal edits, zone overlays, locator, rod movement, sound cues, worker clothes and poses, fishing line, lift render and multiplayer rider position.
- Exercise redstone, FE where supported, RS permissions, cable reconnection, full storage, local fallback, double chests and overlapping homes. Confirm four upgrades and removal without duplication.
- Exercise field and pen boundaries, gates, crops, forestry, husbandry and fishing over a full day. Check lift calls, passenger safety, excavation, obstruction reports, workshop supplies, headframe removal and return trips. Test optional Farmer's Delight and JEI profiles separately.

## Verification on 2026-12-17

The offline clean PowerShell build produced three reobfuscated jars. Forge 43.5.0 development GameTest servers ran under Java 17. Farming reported 28 of 28 passing with RS 1.11.7 and 28 of 28 without it. Mining with Farming present reported 78 of 78 passing in each configuration. These totals include conditional cases that return early when an optional mod is absent. The RS runs exercised insertion, extraction, disconnection and reconnection. The combined runs checked that overlapping homes reject shared inventory ownership.

The Forge fixtures use explicit lighting for crops, a surveyed lodge, end-of-shift delivery and separate clocks for the chicken and other delivery tests. Mining expectations reflect the 0.7.13 radius, shift, one-block miner, clearance and central lift timber. Workshop fixtures isolate stick conservation from optional axe crafting.

These are development server results. Client rendering, live multiplayer, production installation, optional JEI and Farmer's Delight and an existing 0.7.0 world remain unverified.
