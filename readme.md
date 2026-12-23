[Modrinth](https://modrinth.com/mod/vmod) | [Curseforge](https://www.curseforge.com/minecraft/mc-mods/vmod/files/all?page=1&pageSize=20)

# About this branch

Backport of VMod 1.9.1 to Minecraft 1.19.2, Forge 43.5.2. There is no Fabric version here.

Players need [Valkyrien Skies 2 2.4.12 for 1.19.2](https://github.com/Retried/Valkyrien-Skies-2/releases), Architectury API 6.6.92 and Kotlin for Forge 3.12.0. Patchouli is optional and adds the guide book.

VMod uses obfuscated classes of vs-core, whose names change between builds. After changing `vs2_version` in `gradle.properties`, check the mixins `PhysLevelImpl` and `ShipObjectServerWorldMixin`.

# How to build

1) You need JDK 17 or newer
2) Run "./gradlew :forge:build"
3) Grab the mod from "forge/build/libs/VMod-Forge-1.19.2-....jar" (not the "dev-shadow" or "sources" one)

"Valkyrien-Ship-Schematics" is a copy of the sources of [SuperSpaceEye/Valkyrien-Ship-Schematics](https://github.com/SuperSpaceEye/Valkyrien-Ship-Schematics) (commit 87849e8, MIT).
