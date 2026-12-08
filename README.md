# Olive's Immersive Lanterns

Carry a lantern and it lights your way: a lantern anywhere in your hotbar hangs from your hip, swings as you move
and gives off light. Formerly Toni's Immersive Lanterns.

- **Hotbar**: any lantern in the hotbar is lit and shown on the hip (the one in your hand is drawn in the hand).
- **Belt slot (optional)**: with [Accessories](https://modrinth.com/mod/accessories) or
  [Curios](https://modrinth.com/mod/curios) installed, a lantern can be worn in the belt slot to free the hotbar slot.
  Neither mod is required.
- **Light**: the light itself comes from [Sodium Dynamic Lights](https://modrinth.com/mod/sodium-dynamic-lights)
  or [LambDynamicLights](https://modrinth.com/mod/lambdynamiclights). Without one of them the lantern is only shown.
- **Shaders**: with Iris (or Oculus), shader packs that light the world from held items treat the carried lantern as
  held in the off hand.
- **Client side**: works on vanilla servers. On a server without the mod you see your own hotbar lantern; other
  players' lanterns are shown when they wear them in an Accessories or Curios slot (those mods sync it).
- Options (`config/immersivelanterns-client.toml`): hotbar lanterns, left-handed, back lanterns, swinging physics,
  bounciness.

Requires [TxniLib](https://modrinth.com/mod/txnilib).

Built from one source tree for Fabric, NeoForge and Forge across Minecraft versions with
[Stonecutter](https://stonecutter.kikugie.dev/). See
`dev/playtest/README.md` for the automated playtests.

| Minecraft | Loaders |
|---|---|
| 26.3 | Fabric, NeoForge |
| 26.1.2 | Fabric, NeoForge |
| 1.21.1 | Fabric, NeoForge |
| 1.20.1 | Fabric, Forge |

## Building

Needs JDK 25 for Gradle (other JDKs are downloaded as needed).

```
./gradlew dist          # all jars into dist/
./gradlew :26.3-fabric:runClient
```
