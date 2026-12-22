# MAD [module] live handoff

Copy this to HANDOFF.md in the new module. Copy Core's AGENTS.md beside it and adapt the module name. Replace bracketed prompts and remove this paragraph.

## Resume here

- [Repository, active branch, loader, version, dependency and last relevant commit]
- [Approved goal and next concrete action. Keep unapproved ideas separate.]
- [Last verified behavior, checks run, user feedback and remaining uncertainty]

## Decisions worth keeping

[What should the player see? Why was this approach chosen? Which existing feature sets the standard? Which behaviors and saves must survive the change?]

## Build and test

[Key files, verified build workflow and a short repeatable in-game check]

## How we work together

- Be direct, warm and conversational. A little humor fits. Explain mechanics in plain language using what the player sees. When asked why something happened, trace the actual behavior before guessing or changing it.
- Treat brainstorming as design discussion. When asked for concepts, stay at that stage. Generate images only on explicit request. Once the direction is approved, take initiative on details and deliver a meaningful, testable milestone. Ask only when a decision affects the result and existing work doesn't answer it.
- Review the screenshots, previous decisions and related implementations first. If the user says “like the others,” find the working example. Don't make them teach the same behavior again.
- Keep the testing loop simple. Give one copyable PowerShell block when needed, with verified branch, dependencies and filenames. Stop on errors, back up outside the mods folder, and replace only the intended module after a successful build. Explain where backups land. Distinguish isolated checks, builds and actual gameplay.
- Preserve what the user already likes. A request to fix the direction of an animation shouldn't change movement, timing or balance. Treat existing worlds and player-built structures as valuable.

## MAD design preferences

- Keep item tooltips and mouse-over help consistent across controllers, tabs, fields, icons, construction kits and other menus. Use yellow for purpose, aqua for the next action, gray for useful details and red for warnings. Include only the lines the player needs right now. Keep the item name and custom lore intact. Use short, plain language and the exact control names. Explain important defaults, limits and irreversible actions before the click. Skip repeated labels, translation keys, developer notes, redundant game-mode labels and unrelated upgrade instructions. Keep technical detail in Diagnostics.

- Use the established family of controller faces, tabs, upgrade slots, icons, labels, tooltips and interactions. Check a sibling controller before designing a new one. Keep settings relevant and defaults useful.
- Make work understandable from across the yard. Workers face the object, reach the right part and take long enough to see what happened. Align the animation, visible contents and actual transfer. Check clearance and sight lines from player height.
- Favor practical mechanisms, restrained materials and small functional details. Use vanilla items where they fit. Introduce custom parts when they earn their place. Keep manual interaction convenient alongside automation.
- Automate repetitive errands. Batch trips, account for stack limits and different outputs, respect stock reserves, and let workers continue useful tasks when one input is unavailable.
