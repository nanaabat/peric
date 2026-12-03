# Egyir

Egyir is a small slingshot game: pull a bird back, let go, and watch it fly across a field of crates and critters. It started as a single-file libGDX class project. The shot, the edge bounces, and the character animation are that project. What was missing — a Gradle build, the sprites, and a way to run it — is here, with original placeholder art standing in until real drawings are dropped into the same filenames.

![A shot in the air, crossing toward the crate stack](docs/screenshot.png)

![Pull back and release. The bird leaves the pocket and climbs.](docs/gameplay.gif)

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

- Press, drag, and release to shoot. While the button is held, the bird sits on the pointer. On release it leaves from that point, in the direction opposite the pull. The pull is measured from the slingshot anchor.
- The shot starts gentle. The class project adds a little to a timer on every frame the bird is waiting or flying, and each step is the launch vector times that timer, so a shot speeds up the longer the window has been open. Give the window a few seconds, then pull back and release.
- Left and Right arrows change the stored power value.
- `5` turns `fixedHorizontalDistance` off. `6` turns it on. That flag is the one the class project used while tuning the shot.

The bird bounces when it reaches the left edge, the right edge, the top of the window, or the ground line.

## Build

Java 17 or newer. The Gradle wrapper downloads Gradle 9.9.3 on the first run. libGDX is 1.14.2.

| Command | What it does |
| --- | --- |
| `./gradlew test` | Checks the projectile equation and `Coord` against the class project's formulas |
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
| `slingshot.png` | not drawn | Its height sets the anchor: `50 + height × 0.7`. The placeholder is 96×160, so the anchor is `(128, 162)`. The fork you see is painted into the background at that spot |
| `white-circle.png` | loaded, not drawn | The class project loaded it for a trajectory preview that was left commented out |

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
