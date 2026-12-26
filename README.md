# Head Skin Preview

A small client-side Fabric mod. Hover a player head in an inventory and the full
skin appears as a 3D model beside the inventory. It adds no items, blocks,
screens, settings or key binds.

> **Status:** this source has **not yet been compiled against the real game** and
> has **not been tested in game**, so no JAR is included. Your first build is the
> first real check. See [What has been checked](#what-has-been-checked).

## Requirements

To play:

- Minecraft Java Edition **26.3** or **26.4 / 26.4.x**
- [Fabric Loader](https://fabricmc.net/use/) 0.20.1 or newer
- Fabric API for your Minecraft version

To build: **JDK 25** and an internet connection.

## Build the JAR

There is one JAR per Minecraft version, because the inventory screen code changed
in 26.4.

### On your computer

Open a terminal in this folder. Check that `java -version` reports 25.

```sh
./gradlew build              # for 26.4 and 26.4.x
./gradlew build -Pmc=26.3    # for 26.3
```

On Windows use `gradlew.bat` instead of `./gradlew`. The first build downloads
Minecraft and takes a few minutes. The JAR appears in `build/libs/`:

- `head-skin-preview-1.0.0+mc26.4.jar`
- `head-skin-preview-1.0.0+mc26.3.jar`

### On GitHub (nothing to install)

1. Create a new repository on GitHub.
2. Upload the **contents** of this folder (not the folder itself).
3. Make sure `.github/workflows/build.yml` arrived. Folders starting with a dot
   are often hidden and get left out. If it is missing, choose *Add file →
   Create new file*, type that path as the name and paste the file's contents.
4. Open the **Actions** tab and wait for the `build` run.
5. Download `head-skin-preview-mc26.3` or `head-skin-preview-mc26.4` from the
   *Artifacts* section of the run. Each is a zip with the JAR inside.

## Install

1. Install Fabric Loader for your Minecraft version.
2. Put Fabric API and the matching Head Skin Preview JAR in your `mods` folder
   (`.minecraft/mods`).
3. Start the Fabric profile.

The mod is only needed on your computer. Servers do not need it.

## Test it in game

Use a world with cheats on.

| # | Case | Command | Expected |
|---|------|---------|----------|
| 1 | Normal head | `/give @s player_head[profile="YourName"]` | Your skin |
| 2 | Another account | `/give @s player_head[profile="Notch"]` | That account's skin, not yours |
| 3 | Base64 texture | Any "custom head" command from a site such as minecraft-heads.com | The custom skin |
| 4 | Directly supplied texture | `/give @s player_head[profile={texture:"entity/player/slim/alex",model:"slim"}]` | Alex, slim arms |
| 5a | No profile | `/give @s player_head` | No preview |
| 5b | Broken data | `/give @s player_head[profile={properties:[{name:"textures",value:"dGhpcyBpcyBub3QgYSBza2lu"}]}]` | No preview |
| 5c | Dead skin URL | `/give @s player_head[profile={properties:[{name:"textures",value:"eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMDAwMDAwMDAwMDAwMDAwMCJ9fX0="}]}]` | No preview |
| 5d | Missing texture file | `/give @s player_head[profile={texture:"entity/player/does_not_exist"}]` | No preview |

The chat box stops at 256 characters and custom head commands are often longer.
Put those in a command block (Creative mode, `/give @s command_block`), change
`@s` to `@p`, and press a button on it.

A skin that still has to download appears a moment after you first hover it.

**Case 6, screens and scales.** Repeat with:

- the survival inventory, a chest, a large chest and a shulker box
- the crafting screen with the recipe book open and closed
- the creative inventory
- active status effects (`/effect give @s minecraft:fire_resistance 120`)
- every GUI scale, and a small window

The preview should stay on screen, leave all slots uncovered, and vanish as soon
as the pointer leaves the head.

## How it works

- After the inventory is drawn, and before the tooltip, the mod asks the screen
  which slot is hovered. If it is not a player head with a profile, it stops
  there.
- The skin comes from the game's own profile lookup and skin cache, the same
  system that draws the head icon. Nothing waits on the render thread. Results
  are kept (64 at most) until the screen closes.
- The model is drawn with the game's own GUI skin renderer, with the classic or
  slim player model and all outer layers.
- It goes to the right of the inventory if it fits, otherwise to the left. It
  moves aside for the recipe book, the status effect list and the tooltip.

| File | Purpose |
|------|---------|
| `client/HeadSkinPreviewClient.java` | Entry point, hooks container screens |
| `client/PreviewOverlay.java` | Hover detection and screen measurements |
| `client/HeadSkinResolver.java` | Head profile to skin texture, cached |
| `client/PlayerModelPainter.java` | Draws the 3D model |
| `logic/PreviewLayout.java` | Where the preview goes |
| `logic/TextureProperty.java` | Reads Base64 texture data |
| `versions/<mc>/` | The code that differs between 26.3 and 26.4 |

## Limitations

- Only 26.3 and 26.4 are covered. A later version needs its own file and folder
  under `versions/`, and may need code changes.
- Only `player_head` items in inventory screens. Mob heads and placed blocks are
  not previewed.
- The game only loads skins from Mojang's texture servers, so other skin URLs
  show nothing.
- No cape or elytra.
- Side panels from other mods (recipe viewers, for example) may overlap.
- On a small window the model shrinks or is left out, and the tooltip may cover
  part of it.
- Near the right edge of the inventory the preview shifts further right to keep
  clear of the tooltip.

## What has been checked

Done:

- Automated checks of the layout and Base64 parsing (`LogicTest`, run by
  `./gradlew build`).
- The whole mod compiled, for both versions, against hand-written stand-ins for
  the game's classes, and the six cases above were simulated. This finds mistakes
  in the mod's own logic, **not** wrong assumptions about Minecraft.

Not done:

- A build against real Minecraft and Fabric, or any run in game. The download
  servers were not reachable where the mod was written.

If the build or startup fails, the likeliest places are the calls to
`graphics.skin(...)` in `PlayerModelPainter` and `skinPatch()` in
`HeadSkinResolver`, or the mixins under `client/mixin/`.

## Credits and licence

The idea of a 3D skin preview came with a reference to
[Skin Preview](https://www.curseforge.com/minecraft/mc-mods/skin-preview) by
noxmatic. That mod previews your own skin in the main menu. It is All Rights
Reserved and links no source, so none of its code or assets are used here.

The Gradle wrapper files come from the
[Fabric example mod](https://github.com/FabricMC/fabric-example-mod).

No licence has been chosen for this mod. Add one before you publish it.
# headSkinPreview
