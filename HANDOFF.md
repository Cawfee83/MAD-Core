# MAD Core live handoff

## Resume here

**0.1.9 — Share mailbox alignment and facing across workers.** Player reported couriers catching on the side like Gary. Core 0.1.9 MailboxAccess resolves the envelope-side tile, centers the worker and faces the slot throughout interaction. Farming 0.7.26 retains local routing and Logistics 0.1.22 keeps segmented travel, sighting and claims. A blocked front prevents transfer. Use all three together in Neo Testing. Targeted Java compile with cached dependencies and stubs, four-direction geometry checks and Farming syntax parse passed. Full build and gameplay pending. Test Gary and courier collection and delivery from behind, with front blocked and after clearing it.

Player liked the kit UI, requested a Close button, reported Survival harvesting and used /fill on the old hall. Exact teardown blocker unknown. Close now uses normal screen close, retaining deposits. Next test the new Close button and switch to Survival to try harvesting a wall, lantern, door and bed while verifying player chests remain removable. Use Creative for construction and sneak twice with an empty hand for teardown. Keep test builds out of Releases. Provide one concise complete PowerShell block with backup.

**Creative pilot implemented.** Next, test the saved plan in game with Core 0.1.8 and Logistics 0.1.4. Core's construction package provides the material ledger, menu and screen. Logistics owns the recipe, plan, checks and block changes. Keep the 5×5 controller and three foundations. Enter saves the chosen design's position and rotation and closes the hologram. Reposition retains deposits, Esc keeps the old plan, Cancel refunds and Build is explicit. Charge different amounts per design, with more for larger buildings. No separate kit item. See Logistics for test details.

Java 21 direct compilation of the new Core classes and Logistics plus isolated HallCheck passed against NeoForge 21.1.268. Full Gradle build blocked here by uncached NeoForm runtime. No in-game test yet.

 The shared construction kit and protection work comes before courier AI. Pilot in [MAD-Logistics main](https://github.com/Cawfee83/MAD-Logistics/blob/main/HANDOFF.md) at warehouse 0.1.4. Reference MAD-Mining on `feature/snow-layer-placement`, under `src/main/java/com/cawfee83/mad_mining/` in `client/LiftCrateScreen.java`, `LiftCrateMenu.java` and `MineLiftKit.java`. Keep the elevator itself unchanged. Test that included equipment such as the starter backpack cannot be harvested and regenerated through repeated builds.

The player still saw gaps in Neo Testing and suspects the installed Core jar predates the fix. Verify which build is installed before changing geometry again. Use Git pull and local PowerShell builds, no jar downloads. Keep the foundation fix separate from new kit development in history.

- Cawfee83/MAD-Core on `fix/corner-foundation-occlusion`, NeoForge 1.21.1, version 0.1.8. Gameplay checkpoint `b7cdc40` addresses visible terrain gaps beside recessed foundations. Main at checkpoint was `a4eba72`. No merge or release implied.
- Next regression check when touching foundations — place one flush with terrain and inspect all four sides from an angle. Keep the recessed look and ensure adjacent terrain remains visible. No dedicated regression test recorded here.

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
- Keep the testing loop simple. Give one copyable PowerShell block when needed, with verified branch, dependencies and filenames. Stop on errors, back up outside the mods folder, and replace only the intended module after a successful build. Explain where backups land. Distinguish isolated checks, builds and actual gameplay.
- Preserve what the user already likes. A request to fix the direction of an animation shouldn't change movement, timing or balance. Treat existing worlds and player-built structures as valuable.

## MAD design preferences

- Use the established family of controller faces, tabs, upgrade slots, icons, labels, tooltips and interactions. Check a sibling controller before designing a new one. Keep settings relevant and defaults useful.
- Make work understandable from across the yard. Workers face the object, reach the right part and take long enough to see what happened. Align the animation, visible contents and actual transfer. Check clearance and sight lines from player height.
- Favor practical mechanisms, restrained materials and small functional details. Use vanilla items where they fit. Introduce custom parts when they earn their place. Keep manual interaction convenient alongside automation.
- Automate repetitive errands. Batch trips, account for stack limits and different outputs, respect stock reserves, and let workers continue useful tasks when one input is unavailable.
