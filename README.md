# MAD: Core

[NeoForge 1.21.1 • 0.1.36 release notes](RELEASE_NOTES.md)

Shared infrastructure for Modular Automated Design. Go MAD with Minecraft.

Target: Minecraft 1.21.1, NeoForge 21.1.268, Java 21. Core can be installed independently.

Build with Gradle 8.8 (`gradle build`). A Gradle wrapper can be copied from MAD-Mining locally, including its binary wrapper JAR.

Inventory discovery policy belongs to each consuming mod; Core provides capability-based inventory access. Future work: logical double-chest identity, safe ownership and discovery, transfer tests, shared foundations and upgrades. Do not migrate registered legacy blocks without save compatibility testing.
