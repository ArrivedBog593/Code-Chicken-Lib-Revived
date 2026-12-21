This is an unofficial port of the original [CodeChicken Lib](https://www.curseforge.com/minecraft/mc-mods/codechicken-lib-1-8) by [ChickenBones and covers1624](https://github.com/TheCBProject/CodeChickenLib).

Since the mod is licensed under LGPL-2.1, I am allowed to fork and update it.

CodeChickenLib
==============
[![](http://cf.way2muchnoise.eu/short_codechicken-lib-revived_downloads.svg)](https://www.curseforge.com/minecraft/mc-mods/codechicken-lib-1-8)
[![](http://cf.way2muchnoise.eu/versions/Available%20for_codechicken-lib-revived_full.svg)](https://www.curseforge.com/minecraft/mc-mods/codechicken-lib-1-8/files)
[![](https://img.shields.io/discord/214781374698225666.svg?logo=discord&label=Discord&labelColor=2d2d2d&style=flat)](https://discord.gg/9nr3qyC)
[![](https://img.shields.io/badge/Nexus%20index-maven-blue?style=flat&labelColor=2d2d2d)](https://nexus.covers1624.net/#browse/browse:maven-hosted:codechicken%2FCodeChickenLib)
[![](https://img.shields.io/badge/Patreon-covers1624-red?style=flat&labelColor=2d2d2d&logo=patreon)](https://www.patreon.com/covers1624)



This is a library of systems to help make various aspects of minecraft modding easier.
It contains libraries for 3D math and transformations, model rendering, packets, config, colours, ASM and a few other things.


Grab it on CurseForge [here!](https://www.curseforge.com/minecraft/mc-mods/codechicken-lib-1-8)


Maven for developers (JitPack): `https://jitpack.io`

```groovy
repositories {
    maven {
        url = "https://jitpack.io"
        content { includeGroup "com.github.ArrivedBog593" }
    }
}

dependencies {
    implementation "com.github.ArrivedBog593:Code-Chicken-Lib-Revived:1.0.0-neoforge-26.1.2"
}
```

Credits
-------
- Original mod by [ChickenBones and covers1624](https://github.com/TheCBProject/CodeChickenLib): [CurseForge](https://www.curseforge.com/minecraft/mc-mods/codechicken-lib-1-8)
- NeoForge 26.1.2 port by ArrivedBog593

License
-------
Released under the GNU Lesser General Public License v2.1, see [LICENSE](LICENSE).
