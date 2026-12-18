# More Mob Variants (26.4 port)

New vanilla-style looks for pigs, cows, chickens, cats, wolves, sheep, zombies, skeletons and spiders, for Minecraft 26.4 on **Fabric** and **NeoForge**.

This is a port by **MohgWorks** of nyuppo's [More Mob Variants](https://modrinth.com/mod/more-mob-variants), which stopped updating before 26.x. All mob textures and the original design are nyuppo's work, released under CC0 ([original source](https://github.com/nyuppo/MobVariants), see `ORIGINAL_LICENSE_CC0.txt`). This port is not affiliated with or endorsed by nyuppo.

## What's in it

- **Pigs, cows, chickens, cats and wolves** use the vanilla variant registries, so the new looks work with `/summon` (`variant:"moremobvariants:spotted"`), spawn eggs and other mods. Our variants spawn in temperate biomes alongside the vanilla ones. Albino cows appear in taigas; bone chickens and skeleton wolves in the Nether.
- **Zombies, skeletons, spiders and sheep** get a random variant when they spawn. Mossy skeletons appear in jungles and swamps, sandy skeletons more often in deserts. Some spiders have their own eye glow and some sheep have their own wool.
- **Sheep lambs** sometimes roll a fresh look instead of copying a parent.
- **Wolf breeding**: certain parent pairs can produce breeding-only breeds (basenji, French bulldog, German shepherd, golden retriever and others).
- Name a sheep `rainbow` for rainbow wool.

Babies use the new 26.x baby models with vanilla textures.

## Requirements

- Minecraft 26.4 or 26.4.1, Java 25
- Fabric: Fabric Loader 0.20.1+ and Fabric API
- NeoForge: 26.4.1.0-beta or newer

Install on both the server and the client.

## Building

```
./gradlew build
```

Jars end up in `fabric/build/libs` and `neoforge/build/libs`. Code and assets shared by both loaders live in `common/`.

## License

CC0-1.0, the same as the original mod.
