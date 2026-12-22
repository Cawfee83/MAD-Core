# MAD Core live handoff

## Resume here

**MAD Core 0.1.11** on `fix/corner-foundation-occlusion` • NeoForge 1.21.1 • Java 21. No release or merge requested.

**Next test — Survival pickaxe drops.** Core 0.1.11, Farming 0.7.48 and Mining 0.7.17 in Neo Release Testing without Logistics or RS. Previous build launched, eight controllers crafted and the enclosed 5×3 Farmstead worked with its built-in storage and bed. Mining 0.7.16 broke slowly and was lost. Added pickaxe tags for Mining Controller, Core Corner Foundation, Agriculture Terminal, Cattle Grid and Composter Controller. Tag and loot checks passed. Build and verify that a plain iron pickaxe promptly recovers a fresh controller and a free foundation before testing standalone mine startup. Composter still lacks a recipe. Large prefab Creative restrictions remain.

**Later with Logistics — sheep wheat delivery.** Workshop 1.1 → Pull from GitHub first → Farming 0.7.45 and Logistics 0.1.40 → Neo Testing only. Core 0.1.10 and Mining 0.7.15 can stay installed. Sheep code is pushed. Java parsing and isolated demand and routing checks passed. Workshop build and in-game result are unconfirmed.

1. During work hours, use a powered standalone Sheep Barn with an assigned mailbox and no RS connection. Set two adult sheep, cap 8, Breeding on, Culling and Color Management off.
2. Set wheat Keep to 0. Clear wheat from the herder, barn storage, inbox, trough and warehouse. Leave the wheat Farmer at least 128 surplus wheat above reserves with an assigned mailbox.
3. Expect one 64-wheat request, a courier taking the order to the Farmer, direct delivery to the Sheep Barn, then feeding and breeding. Confirm the request clears. Record the player's result before moving on to dye.

**Previous checkpoint.** Player reported the worker inventory and empty rack update looked good on Core 0.1.10, Farming 0.7.44, Logistics 0.1.39 and Mining 0.7.15. Shared view-only cargo screens retain 2, 9 or 27 slots. Couriers avoid empty chest bays without preventing chest placement.

**Shared UI.** WorkerPack supplies read-only resident inventory copies. CargoScreen is also used by the courier, who retains the activity line. Other workers show occupied slots. Build Core first when refreshing all modules.

## MAD Workshop • Windows

For updates, give the player the **mod checkboxes, destination and one focused test**. Skip PowerShell unless requested or needed for troubleshooting. Default to **Neo Testing** only. Local means Neo Play. Release is for explicit release preparation. Check the installed version columns before diagnosing a missed update. Keep backups outside mods.

MAD Workshop is a standalone Java 21 desktop app delivered as MAD-Workshop.zip. Its JAR stays outside mods. Git sync uses configured branches, with Mining and Utilities following the local checkout by default. Launch test save optionally installs a Testing-only helper for MAD_Testing. Workshop passed simulated install and rollback checks. The player confirmed Workshop 1.1 works on Windows and MAD_Testing loads automatically after clicking Play in CurseForge.

## Shared code

- MailboxAccess supplies the envelope-side tile, centering and facing used by Farming and Logistics. Four-direction checks and targeted compilation passed. Test a blocked front, then clear it and approach from behind. Courier queueing belongs in Logistics.
- The player approved the warehouse appearance and kit. Close preserves contributions. The previous Survival harvesting report and legacy dismantling need regression checks. Keep controller power access layout-specific. The warehouse controller moved up one block, leaving air underneath.
- The warehouse is the pilot. Use Mining's LiftCrateScreen, LiftCrateMenu and MineLiftKit as references. Preserve the existing 5×5 foundation trigger and keep elevator refunds separate.
- Foundation checkpoint `b7cdc40` addresses terrain gaps. Next regression check when touching foundations — place one flush with terrain and inspect all four sides from an angle. Keep the recessed look and ensure adjacent terrain remains visible. No dedicated regression test recorded here.

## Prefab construction • pilot in testing

- Test the warehouse pilot before rolling out elsewhere. Keep existing worlds and placement rules intact while testing. Confirm coverage of classic small builds before changing those.
- Match Mining's LiftCrateScreen and LiftCrateMenu. Keep the brown/gold panel, dim material previews, deposited/required counts, green completed slots, remaining-count tooltips and inventory below. Use a second row when needed. Replace shaft depth with foundation/site readiness. Left-click deposits up to the outstanding amount, right-click deposits one, Shift-click routes matching inventory stacks. No shaped grid.
- Each prefab gets a manageable list of basics, including interchangeable wood where appropriate. Avoid demanding every decorative or rare block. Costs still need tuning. Show refund terms instead of the elevator's permanent-deposit warning.
- Persist actual contributed stacks with their variants and components. Allow cancellation before construction. On demolition return those stacks once through the controller and require collection before pickup. Never mint refunds for free or legacy builds. Test mixed materials, reloads, full inventories and simultaneous access.
- Before enabling Survival, protect generated parts and decorations from harvesting, including frames and displayed items. Track only generated parts. Preserve player storage, additions and normal interactions. Missing fixtures must never strand demolition. Provide accessible redstone and Refined Storage connections. Include item frames in the Composter and Warehouse design pass.

## Decisions worth keeping

Core owns shared infrastructure such as corner foundations, the dowsing rod and encased cable. Keep shared items consistent across modules and avoid duplicates in creative tabs. Consider existing IDs, saved settings, zones and upgrades before changing shared behavior. Check Farming and Mining consumers when modifying an API. Keep Forge 1.19.2 and NeoForge 1.21.1 work distinct.

## How we work together

- Be direct, warm and conversational. A little humor fits. Explain mechanics in plain language using what the player sees. When asked why something happened, trace the actual behavior before guessing or changing it.
- Treat brainstorming as design discussion. When asked for concepts, stay at that stage. Generate images only on explicit request. Once the direction is approved, take initiative on details and deliver a meaningful, testable milestone. Ask only when a decision affects the result and existing work doesn't answer it.
- Review the screenshots, previous decisions and related implementations first. If the user says “like the others,” find the working example. Don't make them teach the same behavior again.
- Preserve what the user already likes. A request to fix the direction of an animation shouldn't change movement, timing or balance. Treat existing worlds and player-built structures as valuable.

## MAD design preferences

- Use the established family of controller faces, tabs, upgrade slots, icons, labels, tooltips and interactions. Check a sibling controller before designing a new one. Keep settings relevant and defaults useful.
- Make work understandable from across the yard. Workers face the object, reach the right part and take long enough to see what happened. Align the animation, visible contents and actual transfer. Check clearance and sight lines from player height.
- Favor practical mechanisms, restrained materials and small functional details. Use vanilla items where they fit. Introduce custom parts when they earn their place. Keep manual interaction convenient alongside automation.
- Automate repetitive errands. Batch trips, account for stack limits and different outputs, respect stock reserves, and let workers continue useful tasks when one input is unavailable.
