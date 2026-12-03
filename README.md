# Egyir

Egyir is a slingshot game. Pull a bird back from the fork, let go, and a Box2D shot arcs across the field. Crates topple, and the enemy birds break or fly off the screen. Clear every target before the shots run out. It started as a single-file libGDX class project. The Gradle build and the original placeholder art are what make it runnable.

![Pull the bird back. The band stretches and dots preview the arc.](docs/aim.png)

![One shot knocks the stack apart and clears the level.](docs/knockout.gif)

![Game over keeps the score and offers another try.](docs/game-over.png)

## Play

Desktop, from a built jar (Java 17 or newer):

```bash
./gradlew lwjgl3:jar
java -jar lwjgl3/build/libs/Egyir-1.0.0.jar
```

Or skip the jar and run it straight from Gradle:

```bash
./gradlew lwjgl3:run
```

The window is 960×540. The browser build uses the same playfield. After this branch is on `main` and GitHub Pages is set to deploy from Actions, the page is published from the Pages workflow at `https://nanaabat.github.io/peric/`.

## Controls

Drag the bird itself. The pull is clamped to a circle around the sling, the band stretches to the bird, and dots preview the arc. Release to launch. Speed grows with how far you pulled, and the direction is opposite the pull. Gravity bends the shot. The camera follows the bird, then pans back when it stops or leaves the screen. The next bird loads into the sling after that.

Mouse on the desktop jar and touch on the HTML build use the same path.

You have 4 shots. A broken crate is 100 points. An enemy knocked out or destroyed is 500. Clearing the last enemy adds 1000 for each shot you did not fire. The level is won only when every enemy is gone. If the last shot ends with an enemy still standing, the game over card shows the score and a Retry button. `R` retries too.

## Build

Java 17 or newer. The Gradle wrapper downloads Gradle 9.9.3 on the first run. libGDX is 1.14.2.

| Command | What it does |
| --- | --- |
| `./gradlew test` | Checks the slingshot launch, the score rules, and the original projectile equation |
| `./gradlew lwjgl3:run` | Opens the desktop game |
| `./gradlew lwjgl3:jar` | Builds `lwjgl3/build/libs/Egyir-1.0.0.jar`, a runnable jar with the natives and the assets |
| `./gradlew teavm:gdx_teavm_web_js_release_build` | Builds the HTML5 game into `teavm/build/dist/js/release/webapp` |
| `./gradlew teavm:gdx_teavm_web_js_run` | Serves a debug build at `http://localhost:8080` and reloads as you edit |

To try the page locally, build the release and serve the folder:

```bash
./gradlew teavm:gdx_teavm_web_js_release_build
python3 -m http.server -d teavm/build/dist/js/release/webapp 8080
```

Open `http://localhost:8080`. The canvas is fixed at 960×540, the same size as the desktop window, so the edges the bird bounces off are in the same place.

### GitHub Actions

- [Build](.github/workflows/build.yml) runs the tests, the desktop jar, and the HTML5 build on every push and pull request. The jar is uploaded as an artifact. A push to `main` also updates a prerelease tagged `latest` and attaches `Egyir-1.0.0.jar`.
- Pushing a tag such as `v1.0.0` publishes a versioned GitHub Release with that jar.
- [Pages](.github/workflows/pages.yml) deploys the HTML5 build on `main`. In the repository settings, set Pages to deploy from GitHub Actions (Settings → Pages → Source: GitHub Actions).

## Art

The original sprites were never committed. The PNGs in `assets/` are simple drawings made for this repo (see `tools/generate_placeholders.py`). They are not art from Angry Birds or any other game. Replace a file with your own image of the same name and the game picks it up on the next launch. Paths live in `AssetPaths`.

The class project sizes characters by dividing the texture, so the PNG's pixel size is the on-screen size. Placeholders are drawn to match a 960×540 window:

| File | On-screen size | Why |
| --- | --- | --- |
| `frame-1.png` … `frame-8.png` and the three direction folders | texture ÷ 30 | A 900×900 frame draws at 30×30 |
| `monster-1.png`, `monster-2.png` | height ÷ 8, width taken from the bird frame ÷ 25 | A 320px-tall monster draws 40px tall |
| `crates.png` | texture ÷ 5 | A 240×240 crate draws at 48×48, and the stack steps by that width |
| `Full-Background.png` | × 0.35 from the bottom-left | 2743×1543 fills the 960×540 window |
| `slingshot.png` | placeholder fork | The band in play is drawn on top of the painted fork in the background |
| `white-circle.png` | about 10px | Dots along the preview arc while you aim |

The direction folders keep the original names (`AngryBirdsLeft`, `AngryBirdsUp`, `AngryBirdsDown`) so a recovered sprite sheet can be dropped in without a code change. Right-facing frames sit in the assets root, named `frame-1.png` through `frame-8.png`.

There is no audio. The class project never opened a sound file.

Regenerate the placeholders with:

```bash
python3 tools/generate_placeholders.py
```

## Roadmap

The shot and the bounce checks are the class project on purpose. These are the gaps around that behavior:

- Draw `slingshot.png` instead of the fork painted into the background.
- Use the up and down flight animations. They are loaded every frame and never drawn; only the right-facing and left-facing frames are.
- Give the shot a real arc. `gravity3` is never set, so the vertical step is just `vy × t`.
- Hit the crates and the critters. Nothing collides with them today.
- Score a hit, then put a new bird in the pocket.
- Add original sound for the stretch, the release, and a bounce.
- Scale the characters with the window, instead of dividing texture size by a constant.

## Good first issues

1. **Add real art.** Draw or commission original sprites and replace the PNGs listed above. Keep the filenames, or update `AssetPaths` and the README table together. Please don't add copyrighted sprites.
2. **Draw the slingshot.** `slingshot.png` is loaded and positioned. `render` never draws it. The anchor should stay `50 + height × 0.7` unless you also move the painted fork.
3. **Show the up and down frames.** `currentBirdFrameUp` and `currentBirdFrameDown` are already advanced with the other animations.
4. **Aim dots.** `white-circle.png` is loaded for a trajectory preview. The preview itself was left commented out in the class project.
5. **A ground bounce that loses a little speed**, then a reset when the bird settles, so a shot can end.
6. **Original sound effects**, wired from `assets/audio/`, for the pull, the release, and a bounce.

## Layout

```
core/          game code (the class project, split into classes)
lwjgl3/        desktop launcher
teavm/         HTML5 launcher (TeaVM)
assets/        sprites. Same paths the class project loaded
docs/          screenshot and gameplay GIF
tools/         regenerates the placeholder art
REFLECTION.md  the original course reflection
```

The class write-up that used to be this README is in [REFLECTION.md](REFLECTION.md). How to contribute is in [CONTRIBUTING.md](CONTRIBUTING.md). The license is [MIT](LICENSE).
