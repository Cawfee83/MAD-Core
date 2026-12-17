# MAD: Decor — future module design proposal

Brainstorm captured: 2026-12-17. Status: idea/backlog, not implemented; not a prerequisite for releasing Mining or Farming. MAD: Decor is a working name.

## Goal

Functional architecture for survival Minecraft: attractive modular buildings and public utilities that fit naturally into a MAD settlement. Keep JEI and crafting simple, avoid a unique item/recipe for every design, and let the player see the full-scale structure before committing resources. Larger builds should cost more because they require more actual construction materials, not because they require a separate expensive controller.

## Agreed design direction

- A single reusable type of Decor Controller; the earlier Small/Medium/Large controller idea is superseded by a universal controller with catalog filters.
- Reuse MAD: Core corner foundations and shared building/construction infrastructure wherever practical. Reuse the detached work-zone interface pattern, rather than a conventional modal inventory screen, for browsing and world placement.
- Filter the catalog by size (All, Small, Medium, Large, potentially additional categories later) and ideally independently by purpose (Decorative, Utility, Storage, Agriculture, Workshop, etc.).
- Cycle previous/next through the filtered designs. Show structure name, dimensions, and material requirements; an optional thumbnail can supplement the world preview.
- Preview the selected structure at actual scale in the terrain as a translucent hologram. Let the player walk around it. Rotate all designs in 90-degree steps; recalculate bounds, block states, and highlighted foundation positions after rotation. Use the controller as an anchor, with template-defined placement offsets.
- Highlight obstructing world blocks in red, missing corner foundations in yellow, correctly placed foundations in green, and the ordinary structure preview in cyan/transparent. Exact colors can be refined for usability. Required foundation positions must be clearly visible.
- Confirm the design and orientation before depositing resources. Persist the pending plan and hologram while the player goes off to gather materials, including across saves/reloads and chunk unloading. Allow a preview visibility toggle.
- Actual survival materials are deposited into the Decor Controller, using the MAD: Mining lodge elevator toolbox as the interaction model: required item list, deposited/required counts, remaining requirements, and progress. Avoid a unique crafting recipe for every building.
- Construction is enabled only once the required foundations, clear placement space, and material requirements are satisfied. Revalidate on the server at construction time. Preview, rotation, and browsing are free. Refund deposits safely on cancellation or explicit design reset.
- Ordinary decorative structures need no resident worker or ongoing power. Functional components obey their own normal power and input requirements.

## Candidate structures

| Structure | Intended role / notes |
| --- | --- |
| Village fountain | Attractive, accessible replenishing vanilla water source. Use a reliable vanilla infinite-water arrangement (e.g., a 4-by-4, one-block-deep basin where appropriate); test that water remains usable after bucket extraction. |
| Refined Storage network kiosk | Sheltered player crafting/drop-off point with a real RS Crafting Grid, concealed cable routing, ivy/leaf lattice and lanterns. Connect to the player's existing network; no free network or bypass of normal RS requirements. Optional RS integration; hide incompatible templates when RS is absent. |
| Composting station | Place near farms; bulk-deposit compostable items and walk away while they turn into bone meal. Prefer a concealed vanilla hopper -> composter -> hopper/output barrel arrangement over a new ticking automation system. Test non-compostable inputs, throughput and output-full behavior. |
| Village forge/workshop | Attractive furnace array with input, fuel and output storage; vanilla automation where practical. |
| Horse stable | Covered stalls, hay, saddle/horse-armor storage. |
| Nether gateway | Decorative Nether portal structure, preserving normal portal mechanics. |
| Other decorative ideas | Benches, wells, woodpiles, market stalls, gazebos, sheds, greenhouses, houses, barns, watchtowers, windmills, landscaping/gardens. |

## Proposed architecture (to validate when development begins)

- Data-driven catalog based on original Minecraft structure templates (.nbt) plus metadata: ID, display name, size and purpose categories, template bounds, controller anchor, four corner offsets as applicable, allowed rotations, dependencies, construction material manifest and optional functional configuration. Support rectangular and varied-size footprints rather than imposing fixed dimensions.
- Derive material counts from template blocks where possible, with explicit overrides for doors, beds, multi-block states, fluids, pots, modded blocks and other nontrivial item-to-block mappings. Never give away functional modded components. Avoid cloning inventory contents or other unsafe block-entity data.
- Consider optional datapack-extensible templates and user-authored structures after the basic system works.
- Inspect Core's current foundation API, Farming's detached work-zone UI, and Mining's elevator toolbox before implementing; reuse or extract shared code when sensible. Keep Decor-specific catalog and logic outside Core itself.
- Pending plan state should be server-authoritative and saved: template ID/version, rotation, anchor, foundation requirements, deposited material inventory, construction state and ownership/permissions as applicable. Client renders only the preview. Avoid unnecessarily scanning/ticking distant or unloaded previews.
- Construction must not silently overwrite player blocks. Check replaceable-block policy, existing foundations, entities, liquids, world bounds, chunk loading, multiplayer permissions and concurrent edits. Validate material inventory and world placement before committing; avoid partial placement, item duplication and material loss.
- Deconstruction is an attractive future feature, modeled on existing MAD lodges: track original placed blocks; preserve player additions and modifications, handle functional blocks/contents safely, and return resources only under a duplication-safe policy. Exact refund and foundation/controller behavior remain open.

## Suggested milestones (not committed scope)

1. Inspect shared systems and define a minimal catalog/template contract.
2. One decorative controller; detached catalog and rotation; test one asymmetric decorative structure, corner highlights and obstruction colors.
3. Persistent plan, mining-style material deposits, cancellation/refunds and validated construction.
4. First usable catalog, with a fountain and composting station; optional RS network kiosk after integration checks.
5. Expand with workshops/stables/other structures, evaluate safe deconstruction and datapack support.

## Acceptance tests to remember

- Rotate a rectangular/asymmetric design through all four orientations; preview, corner highlights and eventual build agree.
- Obstruct a required block, remove it, and check red preview feedback and construction gating.
- Confirm a design, deposit partial resources, save/reload, return later, and complete it with the correct requirements intact.
- Cancel and recover deposits without duplication. Verify no construction with missing resources, corners or a newly obstructed footprint.
- Test functional structures against vanilla rules, and RS kiosk with and without the dependency.
- Keep the catalog manageable as it grows; only one Decor Controller item/recipe plus shared foundation pieces.
