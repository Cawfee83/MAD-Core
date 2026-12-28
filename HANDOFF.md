# MAD Core live handoff

## QA checkpoint · 2026-12-28 · development

Use QA.md for autonomous review and regression checks. First suite exercise covers Hazel in Guardians 0.1.27 and Logistics 0.1.109. Core 0.1.51 checks the actual snow collision height at the envelope tile, rounds to the nearest navigation Y and checks overhead clearance. Logistics order lab exercises all four sides. Next check — Walk through snow layers at a chunk boundary with upgrades. Pause at unloaded terrain and resume without teleporting or forcing chunks. See CI for the exact commit result. Live play pending.


## Previous checkpoint

2026-12-28 • development • 2fe83454 • 0.1.50

Use this checkpoint to resume the MAD suite. Workshop should pull development. Current test versions are Core 0.1.50, Farming 0.7.208, Logistics 0.1.107, Guardians 0.1.26, Mining 0.7.67 and Utilities 0.6.14. Check installed versions in Workshop before assuming these changes have been played.

The current focus is worker shopping lists. Read Logistics and Guardians HANDOFF.md first for the Hazel test. WorkerDemand and WorkerOrders provide shared arithmetic and review hooks. Logistics owns physical paper balances, inbox credit, follow-ups and board merging. Keep Logistics optional. Preserve shared snow navigation, walking pace during leisure and the Cow Barn controller design.

Next in game, test the partial delivery scenario in Logistics with the updated Farming and Guardians jars.

GitHub build passed at the code commit above. Workshop installation and live gameplay remain unverified. The shared Gradle check validates directly referenced model textures during check and jar builds.

## Earlier checkpoints

Validate model textures on check and jar builds. Verify with Workshop.

0.1.50 • Keep idle workers at walking pace, choose outdoor stops and pause 10–30 seconds. Test four upgrades and recall during a pause.

0.1.49 • Support the Caretaker two-tab layout in the shared controller tab strip. Check the overview at GUI scale 2 after CI.

0.1.49 • Standardize controller overview panels, statistics, meter and job status on Cow Barn. Check the overview at GUI scale 2 after CI.

0.1.48 • Capture the active path region during evaluator preparation and release it after each search. Test in Workshop after CI.


0.1.48 • Share snow-aware ground navigation and corner alignment across MAD workers. Test in Workshop after CI.


0.1.47 • Include worker homes such as the pigsty and farmstead regardless of block ID. Test in Workshop after CI.


0.1.47 • Allow space for wool mode beside search and keep compact tabs readable. Test in Workshop after CI.


0.1.47 • Shared live previews, compact tabs, stock meters, caretaker footer and loaded-town walking. Test in Workshop after CI.


Use `development` for ongoing changes and Workshop testing. Promote verified commits to `main`. Check the MAD build workflow before sending a build to Workshop.


Testing 0.1.46 • Share Cow Barn dashboard and stock panel with per-item edits, search, progress and toggles. Java syntax verified. Run Workshop and check in game.

## Previous checkpoint

Testing 0.1.45 • QuantityArrows shared client widget. Click or scroll on arrows only, Shift ×8. Keep help off editable controls. Stub interaction tests passed. Java syntax passed. ModDev 2.0.107 unavailable here. Run Workshop and check in game.

## Previous checkpoint

Testing 0.1.44 • Shared optional WorkerStock rack counts, totals, local Keep. Isolated fallback/cache tests passed. Full Gradle blocked by missing ModDev 2.0.107.

## Previous checkpoint

Testing 0.1.43 • QuantityScroll uses Shift ×8 for whole steps, including arrow clicks. Run tools/QuantityScrollTest.java with assertions enabled.

## Previous checkpoint

**Testing 0.1.42 • Click-to-edit Cow Barn stock**

QuantityScroll routes fractional wheel input using a stable item/field key. Only Farming 0.7.182 opts in. Click and hover to adjust by 1 or Shift by 5. Scrolling elsewhere releases capture. Enter or another click saves, Escape cancels. Java parse, Core assertions and simulated 30-row table passed. ModDev unavailable here. Next, test a quantity, scroll off it and press Escape to verify no write.

## Previous checkpoint

**Testing 0.1.41 • Cow Barn dashboard pilot**

Dashboard adds pixel icons, beveled keys, heading and segmented indicators. Only Farming 0.7.181 opts in. Leave Guardians and other modules unchanged. Java parse and isolated widget checks passed. ModDev unavailable here, no live test. Next, open a powered Cow Barn, change herd limits, check Zones and verify the Worker preview.

## Previous checkpoint

**Testing 0.1.40 • Opt-in controller UI**

Only Guardians 0.1.7 uses MadControllerScreen and ControllerUi. Preserve existing WorkerCard and other controller layouts until the player approves the pilot. Shared walnut surface, bronze borders, icon buttons, tabs, worker preview, schedule and portrait shortcut. Regenerate with java tools/Walnut.java. Java parse and simulated screen state tests passed with stand-ins. ModDev unavailable here. Next, test a powered caretaker cottage and click the footer portrait to check live Hazel and the highlighted shift.

## Previous checkpoint

**Testing 0.1.39 • Shared worker portraits and live activity**

Reusable client WorkerCard for role atlas portraits, 64px skins and bounded name/activity lines. Use it for new worker overviews. Build with Core 0.1.39. Java source parse and isolated card bounds checks passed. Full build and gameplay unverified. Next, open Overview during active work and check the name, activity and nearby controls.

## Previous checkpoint

**Testing 0.1.38 • Drag and pin shopping lists independently per view**

HUD Position opens a sample list in construction kits without an offhand item. Drag the title, right-click to reset or click the tack to lock. Gameplay and inventory each save relative position and pin state. Existing corner preference migrates. JEI bounds follow the inventory panel. Build with Core 0.1.38.

**Checks.** Java 21 syntax parse passed. Isolated layout tests covered dragging, pinning, reset, serialization and scaling. No NeoForge build or in-game test here.

**Next.** Pin gameplay at top centre and inventory at lower left, relog and check both with an offhand list.

### Prior release notes

**CurseForge preparation • NeoForge 1.21.1.** See RELEASE_NOTES.md. Core 0.1.36, Farming 0.7.162, Mining 0.7.51 and Logistics 0.1.84 (first public beta). Code snapshot 1b53958c3c on `development`. Utilities unchanged. No upload or publication.

**In game.** Player confirmed cyan guides through water, stopping above a tunnel and returning after a block was removed. Exact installed builds unverified.

**Checks.** Gradle versions and dependency declarations reviewed. No compiled release files or live end-to-end refund and delivery verification here.

**Next.** Build the four together in Workshop for Neo Testing and Release. Verify two remote teardowns leave a third kit intact and a courier combines 20 warehouse seeds with 12 farm seeds before publishing Core first.

### Previous candidate

**Neo Testing • direct prefab refunds.** Build Core 0.1.36 first, Farming 0.7.162, Logistics 0.1.84 and Mining 0.7.51. On successful dismantle, return one controller, three corners and deposited stacks directly to the player with vanilla inventory overflow handling. No replacement controller or corner writes at the staging square. Existing terrain records still apply to the footprint. Old Warehouse marker entries are excluded from restoration. Preserve pending kit pickup rules.

**Checks.** Java syntax parsed. Isolated kit test with stub inventory passed in both teardown orders with different capacities, mixed variants and an empty creative kit. Source checks passed. No full NeoForge build or in-game results yet.

**Next.** Reuse a 5×5 square for two remote builds. Place a third partial kit there. Dismantle the first two in reverse with a full inventory. Check overflow, original ground, upgrades, unchanged third kit and no second refund. Repeat on existing saves including Warehouse and the Fishing Lodge.

### Previous build

**Neo Testing • support guides and placement range.** Build Core 0.1.35 first, then Farming 0.7.161, Mining 0.7.50 and Logistics 0.1.83. Update both sides. The site packet changed. Use the shared 32-block radius for movement, saved plans and server acceptance. After saving, the kit shows a suggested count and an independent Supports toggle. Cyan columns scan down at most 16 blocks from foundation cells (Warehouse basement included, Fishing Lodge only below the eight planned pile ends). No changes to construction costs, terrain or existing required support checks.

**Checks.** Java syntax parsed. Isolated stub checks passed for terrain, shrinking gaps, depth cap, basement and fishing pile ends. No full NeoForge build or in-game report yet.

**Next.** In Workshop test saving and reopening at 32 blocks, rejection at 33, both overlay toggles, partial fill and a rotated Fishing Lodge in deep water.

### Previous build

**0.1.34 • Shopping list Shift-click.** Core only, on client and server. For an offhand list, Shift-clicking a highlighted storage stack takes up to one stack, limited by remaining demand, source stock and free main inventory space. The tooltip shows what fits. Recheck loaded kit contributions on the server and suppress same-tick repeats on just-completed rows. Compatible ordinary slots use safeTake. The optional RS 2.0.9 server hook caps destination simulation and insertion for inventory transfers, retaining RS permissions, energy and rollback. Cursor transfers stay native. Unloaded projects use the paper's most recent balance.

Java parsing and isolated tests with stand-ins passed for exact and partial transfers, inventory limits, same-tick repeat, exclusions, tooltip and simulated RS extraction. Workshop compile, mixin loading and live tests pending. Try 32 of 48 planks with 64 in a chest, then repeat in an RS grid. Check that 16 transfer, the highlight clears and the source loses exactly 16. Verify startup without RS too.

### Previous build

**0.1.33 • JEI bookmarks.** The player's 0.1.32 greenhouse list covered JEI's left bookmark controls in a large chest. Core now supplies a padded exclusion rectangle from the actual scaled HUD layout through JEI's optional global GUI handler. No area when hidden, unequipped or outside a container. Build Core only.

Java parsing, simulated greenhouse layout, resizing, F1, removal and isolated shortage checks passed. Workshop build and live JEI verification pending. Open a double chest with a bookmarked recipe and verify the favorites and page buttons clear the list and reclaim space on unequip.

### Previous build

**0.1.32 • Offhand storage highlights.** Build Core only. Reuse the live checklist deficit and recipe predicates for gold borders, tint and hover counts across all lists. Ignore player, crafting, locked and inactive slots. Standard storage uses NeoForge container foreground events. Optional client RsShoppingMixin follows Refined Storage 2.0.9 virtual item cells and resource tooltips. Exclude zero-stock entries and fluids. No RS jar changes.

Java parsing and isolated tests with stand-ins passed for item alternatives, remaining counts, slot exclusions, list completion and virtual grid cases. Workshop compilation, optional mixin loading and live rendering pending. Test 32 of 48 planks in inventory with a chest and a filtered, scrolled RS grid. Check both wood variants show 16 more needed and clear on pickup. Also check standalone launch without RS.

### Previous build

**0.1.31 • Shopping list position.** Build Core only. Keep the checklist upper right during play and upper left in inventory and container screens to leave the right margin for JEI. Scale against the space beside or above the container and account for the vanilla recipe book. Offhand use still passes through.

Java syntax and isolated checks with stand-ins passed for screen transitions, F1, chest, recipe book widths and hand interactions. Workshop and live JEI testing pending. Open a chest with a list equipped, toggle the recipe book in inventory, then close the screen and verify the checklist returns to the right.

### Previous build

**0.1.30 • Offhand shopping checklist.** Build Core only with existing Farming 0.7.160, Mining 0.7.49 and Logistics 0.1.82. All lists share tooltip allocation and HUD rows. Render upper right during play and alongside containers. F1 hides the checklist. Pass through offhand use on air, blocks and entities. Main-hand right-click and drops discard the paper.

Java parsing and isolated tests with stand-ins passed for inventory counts, both hands, disposal, hiding and chest layout. Workshop compilation and game testing pending. Equip a list in the offhand and take mixed logs from a chest. Verify the live checkmark, F1 and that repeated chest opens preserve the list.

### Previous build

**Project shopping lists • Neo Testing.** Build Core 0.1.29 first, then Farming 0.7.160, Mining 0.7.49 and Logistics 0.1.82. The kit paper button issues or refreshes one list in the player's inventory per project. Includes all eight Farming designs, the lodge, warehouse and elevator crate. Inventory checks use each recipe's predicates. The list retains its last site balance while away. Loaded sites refresh or invalidate carried lists every ten ticks. Main-hand right-click or drop discards the list. Keep new kits registered on both sides.

Java parsing and isolated list checks with stand-ins passed for mixed stacks, full inventories, repeated clicks, deposits, unloads, replacement and completion. Workshop build and live testing pending. Test two half-supplied kits, then deposit mixed wood, reposition and refresh. Verify the second list survives completing the first and that dropping a list leaves no item.

### Previous build

**Construction sites • Neo Testing.** Build Core 0.1.28 first, then Farming 0.7.159, Mining 0.7.48 and Logistics 0.1.81 together. Accept a plan up to 16 blocks from its foundation despite obstructions. The owner's visible site shows blockers and a footprint after acceptance. Check entities at Build. Reposition keeps actual contributions and Esc leaves the previous plan in place. No Cancel button. Withdraw by stack, half or Shift-click a row. Only sneak-use an empty pending controller to pick it up. Existing standalone and completed building controls stay separate. The D.Y.E. machine has no corner kit.

Java source parsing and isolated stack transfer checks with stand-ins passed. Workshop compilation and in-game testing pending. In Survival save over a buried block, load mixed wood, toggle outlines, reposition, then check pickup refusal before emptying the kit and recovering the controller once.

### Earlier testing

**0.1.27 • Neo Testing.** Shared mailbox return routes favor sheltered spots near beds and controllers and keep the front of the mailbox clear. Use Core 0.1.27, Farming 0.7.158, Mining 0.7.46 and Logistics 0.1.78. The player wants all workers to leave the post, do useful work or wait inside until delivery. Keep couriers, genuine outbound trips, alternate crops, manual orders and remote cancellation intact. Existing local versions unavailable. Java 21 parsed eight files. Isolated destination tests and miner visit checks passed with stubs. Workshop compilation and live pathing pending. Verify a posted paper remains accessible to a courier while its owner goes inside, then confirm physical collection after delivery.

### Earlier candidate

**MAD: Core 0.1.26 • Release candidate.** See RELEASE_NOTES.md. Workshop set: Core 0.1.26 first, Mining 0.7.44, Farming 0.7.156, Logistics 0.1.78. Verify all four load together. Local installed versions unavailable. Full Workshop build and game tests pending. No upload.

### Previous development notes

**0.1.26 • Wilma throat clear.** Neo Testing with Core 0.1.26 and Farming 0.7.154. Replaced the existing event clip with a short natural throat clear. Mono Vorbis decoded and reviewed. Check both angler variants during leisure on Voice/Speech in game. No whistle or pipe changes.

**Share supply deficit messages and show missing construction materials (0.1.25).** Neo Testing with Core 0.1.25. SupplyMessage handles quantities and matching plank credits. Hover construction status to see all missing materials. Verify a partially funded kit. Isolated Java checks passed. Workshop compile and in-game testing pending.

**0.1.24 • Share prefab terrain, shallow source checks, legacy floor codecs and deferred crop loot.** Neo Testing, build Core 0.1.24 first. Pending Workshop and in-game checks for preview, placement, crop drops and dismantling on existing farms. Keep deep and flowing water blocked outside purpose-built fishing supports.

**0.1.23 • Share worker demand and optional order review.** Neo Testing with Core 0.1.23, Logistics 0.1.73, Farming 0.7.142 and Mining 0.7.40. WorkerDemand owns deficits, row limits, order ownership and single-use inbox quantities. WorkerOrders is an optional server bridge installed by Logistics. Future workers call WorkerOrders.review(controller, key, deficits) with complete live quantities after local, carried and Keep accounting on normal polls and settings changes. Do not include inbox or courier cargo in the local totals. Skip unknown snapshots. Cancel only the matching named automatic order.

Java 21 syntax and isolated review checks with stand-ins passed. Gradle, Workshop and live gameplay unverified. Run a worker without Logistics and confirm ordinary local work continues.

**0.1.22 • WorkerParticles.** Neo Testing. Build Core before Farming 0.7.139. Shared client-only ambient effect API in client/WorkerParticles. A visible renderer owns one Source per machine. Use due() before sampling and emit() for loaded chunk, range, camera and shared per-tick limits. Minimal suppresses all, Decreased caps at one per tick, All at three. No common-side client class references. First consumer is the greenhouse. Existing gameplay particles are unchanged.

Isolated Java 21 stub test passed cadence, camera, distance, settings and caps. No local Workshop or Gradle build. Compare nearby greenhouses at All and Minimal in Neo Testing.

## Previous test

**0.1.21 • WorkerCarry.** Neo Testing with Farming 0.7.133. One handle per task, renew hold every server tick and release on unlink. Server tick cancellation expires after missed renewals, leaving the actual mob and its AI flags intact. Core owns grip position, conflict checks and burst timing. Farming owns the chicken presentation and escort policy.

Java 21 parsed five changed sources. Isolated Core checks with stub game types passed for range, competing holds, renewal, release, leash takeover, missing owner, timeout and burst timing. Workshop versions unavailable. No Gradle or live test here. Next run a long coop cull with both variants, verify pickup, flaps, door clearance and one deposit, then interrupt a second carry and check recovery. No release.

## Previous checkpoint

**0.1.20 • Worker voices.** Neo Testing only. Build Core 0.1.20 first, then Farming 0.7.127, Mining 0.7.38 and Logistics 0.1.68. Local Workshop versions unavailable. No release upload.

WorkerAudio handles 13 paired replies, five alternate shepherd cues, alternate whistle and throat-clear, and two pipe breaths. Use Role and matching _base and _alt resources for future workers. Keep VOICE separate from creature and tool audio.

Sneak and use a brush to hear the new style. Three-second reply cooldown per worker. Previously quiet workers also acknowledge successful inventory opens. No new idle chatter. Java 21 syntax and isolated selection, registration, sleep, cooldown and puff timing checks passed. 35 mono Vorbis files decoded. Full build and live mix pending. Next, toggle the style twice at least three seconds apart, then mute Voice/Speech to confirm silence.

## Previous checkpoint

**0.1.19 • Worker appearance variants.** Neo Testing only. Build Core 0.1.19 first, then Farming 0.7.126, Mining 0.7.37 and Logistics 0.1.67. Installed JARs and local Workshop versions unavailable. No release upload.

WorkerStyle owns persistent controller bits. WorkerPortrait and the original 256×256 portrait atlas are client-only. The 13 looks use 21 face frames including courier duty, rest and sleep. Keep portrait enum order aligned with the atlas.

Current appearances remain the defaults. With controller permission and build rights, sneak and right-click a worker with a main-hand brush to toggle the alternate without consuming it. Saved per controller or warehouse station, independent of names, job state and entity UUID. Ordinary inventory interaction stays intact.

Java 21 syntax checks passed. Isolated controller data checks covered 16 station combinations, restoration and toggle guards. Offline model study used simplified uniforms. Full NeoForge build and game test pending. Next, brush one worker, verify the inventory opens normally without the brush gesture, reload and check the choice persists, then toggle back.

## Previous checkpoint

**0.1.18 • Shared worker scheduling and storage order.** Neo Testing only. Build Core 0.1.18 first, then Farming 0.7.125, Mining 0.7.36 and Logistics 0.1.66. Local Workshop checkout and installed versions unavailable. No release upload.

WorkerBudget coordinates existing Farming and Mining discovery batches per server level (4 scans, 3 routes, 24 lure checks per tick). Idle courier path searches have a separate two-grant queue. ServiceOrder prefers units already reachable within a service leg, preserving a leading network target. Future workers should retry deferred discovery without advancing failure timers. Keep motion, commits, and safety checks live.

Java 21 isolated checks passed for scheduling fairness (120 contenders), separate worlds, mixed worker queues and service order. Mail lookup simulation passed for unload, replacement, reassignment and release. Changed Java files parsed. Full NeoForge build and in-game behavior pending. Run WorkerPolicyCheck with assertions. In Neo Testing start several farm residents and a miner together and verify each gets a turn.

## Previous checkpoint

**Core 0.1.17 + Farming 0.7.119 • Workshop test pending.** Build both for Neo Testing. Route all worker vocalizations through com.cawfee83.mad_core.audio.WorkerAudio.VOICE. Mute Friendly Creatures, raise Voice/Speech and listen two blocks from Bo Peep during bellows strokes. Mute Voice/Speech for comparison. Check the fisherman's whistle and throat clearing. Tools unchanged. Core metadata now follows Gradle.

**0.1.16 • UI hover help.** Check construction kit deposits, complete rows and refunds. Speed upgrades install by right-clicking the controller. Yellow purpose, aqua action, gray details, red warnings. Java syntax and isolated hover geometry checked. Workshop build and in-game verification pending.

**0.1.15 • Workshop test pending.** Client ladder steps for muted MAD workers. Check a forester climbing both ways and stopping. Audible workers retain vanilla steps.

**0.1.14 • Test pending.** Yellow explains the item, aqua shows setup or use, gray adds a short detail. Check the Corner Foundation and silent recipe unlocks.

**0.1.13 • Workshop test pending.** Preserve user lore. Check Corner Foundation and Speed Upgrade, then verify silent recipe discovery on login. Survival crafting passed with 0.1.11 before the recipe book change.

**MAD Core 0.1.12** on `development` • NeoForge 1.21.1 • Java 21. Workshop test pending.

**Next test** — Log into an existing world without JEI or Toast Control. Open a crafting table with Show All and verify MAD recipes appear without unlock toasts. Rejoin and check for repeats. The login handler compiled against NeoForge classes with bus stubs. Survival crafting passed on Core 0.1.11, Farming 0.7.55 and Mining 0.7.22 for Core corners and the Farmstead, Composter and Mining controllers.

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

- Keep item tooltips and mouse-over help consistent across controllers, tabs, fields, icons, construction kits and other menus. Use yellow for purpose, aqua for the next action, gray for useful details and red for warnings. Include only the lines the player needs right now. Keep the item name and custom lore intact. Use short, plain language and the exact control names. Explain important defaults, limits and irreversible actions before the click. Skip repeated labels, translation keys, developer notes, redundant game-mode labels and unrelated upgrade instructions. Keep technical detail in Diagnostics. Keep construction deposits, refunds and upgrade installation consistent with the actual controls.

- Use the established family of controller faces, tabs, upgrade slots, icons, labels, tooltips and interactions. Check a sibling controller before designing a new one. Keep settings relevant and defaults useful.
- Make work understandable from across the yard. Workers face the object, reach the right part and take long enough to see what happened. Align the animation, visible contents and actual transfer. Check clearance and sight lines from player height.
- Favor practical mechanisms, restrained materials and small functional details. Use vanilla items where they fit. Introduce custom parts when they earn their place. Keep manual interaction convenient alongside automation.
- Automate repetitive errands. Batch trips, account for stack limits and different outputs, respect stock reserves, and let workers continue useful tasks when one input is unavailable.
