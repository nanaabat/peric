# Contributing to Egyir

Thanks for wanting to help. The live shot is a Box2D slingshot: pull the bird back, preview the arc, and release. Crates and enemies react to the hit, and the score and the game-over card come from `Scoreboard`.

## Setup

Java 17 or newer. From a checkout:

```bash
./gradlew test lwjgl3:run
```

`lwjgl3:run` opens the desktop game. `./gradlew lwjgl3:jar` writes `lwjgl3/build/libs/Egyir-1.0.0.jar`.

The HTML5 build is `./gradlew teavm:gdx_teavm_web_js_release_build`. Output is `teavm/build/dist/js/release/webapp`. Serve that folder with any static server.

## What to keep stable

Launch speed, the pull radius, gravity, and the point values live in `SlingshotMath`, `KnockoutWorld`, and `Scoreboard`. Change those on purpose and cover them with a test. `ProjectileEquation` is the class project's original formula, kept so that math can still be checked on its own.

Run `./gradlew test` before you open a pull request.

## Art

Placeholders are original drawings. Generate them again with `python3 tools/generate_placeholders.py`.

Replacement art has to be original work, or work you have the right to contribute. Sprites from Angry Birds and other commercial games are not welcome, even as a temporary stand-in. Keep the filenames in `AssetPaths`, or change the constant and the size table in the README in the same pull request. On-screen size follows the texture size, so read that table before you export.

The painted fork in `Full-Background.png` sits behind the band drawn in the game. If you move the anchor in `KnockoutWorld`, move that fork too.

## Sound

The class project did not load any audio. New effects belong in `assets/audio/` and should be original: a short recording or something you synthesize. Don't commit ripped game audio.

## Pull requests

- Describe what a player can do after the change.
- If you touched the shot, say which numbers moved and why.
- Screenshots help for anything you can see. A GIF is even better for a shot or an animation.
- The GitHub Actions build runs the tests, the desktop jar, and the HTML5 build. Please keep that green.

## Good first issues

The README list is the best place to start. "Add real art" and "draw the slingshot" are both small enough to land on their own.
