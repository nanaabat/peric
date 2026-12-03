# Contributing to Egyir

Thanks for wanting to help. Egyir is a class project that now builds and runs. The useful work is the roadmap in the README: real art, a drawn slingshot, collisions, an arc, sound.

## Setup

Java 17 or newer. From a checkout:

```bash
./gradlew test lwjgl3:run
```

`lwjgl3:run` opens the desktop game. `./gradlew lwjgl3:jar` writes `lwjgl3/build/libs/Egyir-1.0.0.jar`.

The HTML5 build is `./gradlew teavm:gdx_teavm_web_js_release_build`. Output is `teavm/build/dist/js/release/webapp`. Serve that folder with any static server.

## What to keep stable

`Egyir.render` is the class project's shot. The edge tests, the order they run, the texture divisors (`/30`, `/25`, `/8`, `/5`), the timer step `t += 0.00003`, and the unset `gravity3` are the game as it was turned in. A change to those numbers changes how a shot feels. Call that out in the pull request, and add or update a test when the formula itself changes.

`ProjectileEquation` and the `getX` / `getY` methods on `Egyir` are covered by `core/src/test/java/com/egyir/ProjectileEquationTest.java`. Run `./gradlew test` before you open a pull request.

## Art

Placeholders are original drawings. Generate them again with `python3 tools/generate_placeholders.py`.

Replacement art has to be original work, or work you have the right to contribute. Sprites from Angry Birds and other commercial games are not welcome, even as a temporary stand-in. Keep the filenames in `AssetPaths`, or change the constant and the size table in the README in the same pull request. On-screen size follows the texture size, so read that table before you export.

`slingshot.png`'s height moves the anchor (`50 + height × 0.7`). If you change the height, move the painted fork in `Full-Background.png` or, better, draw the sprite from code and remove the painted one.

## Sound

The class project did not load any audio. New effects belong in `assets/audio/` and should be original: a short recording or something you synthesize. Don't commit ripped game audio.

## Pull requests

- Describe what a player can do after the change.
- If you touched the shot, say which numbers moved and why.
- Screenshots help for anything you can see. A GIF is even better for a shot or an animation.
- The GitHub Actions build runs the tests, the desktop jar, and the HTML5 build. Please keep that green.

## Good first issues

The README list is the best place to start. "Add real art" and "draw the slingshot" are both small enough to land on their own.
