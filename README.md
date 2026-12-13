# Balanced Backpacks - A Jab's Fixed Addon

Not affiliated with [Green_Jab](https://www.youtube.com/@GreenJab), creator of
[Jab's Fixed Minecraft](https://modrinth.com/mod/jabs-fixed-minecraft). Go
[show them some love](https://ko-fi.com/greenjab).

---

This mod is intended for use with Jab's Fixed MC. It should work without Jab's Fixed, but some of
its features may not make sense.

---

This mod was developed according to the AI:R policy from the
[0rwx AI use specification](https://0rwx.com/). This means AI tools have been given **read-only
access** to the project, but all code has been written by hand.

[Additional project instructions](./AGENTS.md) tell all compatible AI tools to follow this policy
and explicitly instruct them not to facilitate workarounds, such as providing code snippets for a
human to copy-paste into the project.

If you wish to contribute, you are expected to adhere to this policy. AI:R contributions are not
mandatory; AI:0 is perfectly fine if preferred.

## Build

Requires JDK 25. From this directory, run:

```sh
./gradlew build
```

Compiled jars are written to `build/libs/`. Common and client sources are separated under `src/main`
and `src/client`.

## Development

```sh
./gradlew runClient
```

Mod ID: `balanced_backpacks`\
Java package: `dev.jyx.mc.balancedbackpacks`

## License

[CC0-1.0 license](./LICENSE)

## TODO

What's left

- [ ] Backpacks
  - [x] Existence
    - [x] register item
    - [x] enable equipping in chest slot
    - [x] define crafting recipe (gate behind entering midgame, eg nether materials)
    - [x] add shapeless dyeing recipes
  - [ ] Appearance
    - [x] create backpack model and texture
    - [x] make the model look like a backpack
    - [ ] make the texture look like a backpack
    - [ ] add dye coloring textures
  - [ ] Behavior
    - [ ] extend player inventory with dynamically placed backpack contents UI widget(s)
    - [ ] implement basic storage functionality
    - [ ] prevent item from being unequipped when storage is not empty (virtual curse of binding)
    - [ ] implement 'special' storage area for potions (dynamic slots like a bundle, permits 64
          potions total)
    - [ ] second 'special' storage area for enchanted books (a bundle-like expanding storage w/
          capacity for 8 books total, enchanted books only)
    - [ ] implement map book slot + integration with world map view (predicate on Jab's Fixed being
          installed)
- [ ] Bundle Belt
  - [ ] Existence
    - [ ] register item
    - [ ] enable equipping in leggings slot
    - [ ] define crafting recipe (gate behind access to gold)
    - [ ] gamerule gate the recipe, default on
  - [ ] Appearance
    - [ ] create belt model & texture
    - [ ] create 3D bundle models & textures (4 levels of fullness)
    - [ ] dynamic addition of bundles to belt based on belt storage use
  - [ ] Behavior
    - [ ] extend player inventory with dynamically placed belt contents UI widget (below hotbar?)
    - [ ] implement bundle-only slots (6? 8?)
    - [ ] prevent item from being unequipped when storage is not empty (virtual curse of binding)
- [ ] Tool Belt
  - slots hold tools
  - has an auto-swap functionality
    - should have delay, maybe 15 ticks before correct tool equipped?
    - should require empty offhand, maybe 'animate'; move correct tool from belt -> offhand, swap
      hands, move wrong tool from offhand -> belt, something to do during the delay
    - perhaps a distinct late-game 'Tool Belt' item could have this functionality instead, as the
      bundle belt is intended to be accessible in early game
