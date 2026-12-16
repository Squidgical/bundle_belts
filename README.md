# Bundle Belts - A Jab's Fixed Addon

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

Mod ID: `bundle_belts`\
Java package: `dev.jyx.mc.bundlebelts`

## License

[CC0-1.0 license](./LICENSE)

## TODO

What's left

- [x] Bundle Belt
  - [x] Existence
    - [x] register item
    - [x] enable equipping in legs slot
    - [x] define crafting recipe
  - [ ] Appearance
    - [ ] create belt model & texture (dye color dynamic)
      - [x] model
      - [ ] texture (there's a really awful one)
  - [x] Behavior
    - [x] extend player inventory with dynamically placed belt contents UI widget
    - [x] implement bundle-only slots (6)
    - [x] implement compass slot
    - [x] implement map book slot
    - [x] implement clock slot
    - [x] prevent item from being unequipped when storage is not empty (virtual curse of binding)
    - [x] implement on death behavior
