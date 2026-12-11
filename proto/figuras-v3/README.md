# Forja exercise figures (v3.0)

This is where I designed the little figures for the gym section of Forja. Each exercise has two poses, how the move starts and how it ends, with the real equipment and the working muscle in red. There are 150 exercises, with the same ids the app uses.

The gym section is turned off since Forja 3.27, but this is still the source for the figures. If I ever change a pose, I change it here, check it in the browser and then generate the Kotlin data again.

## See the figures

```bash
python build.py
```

It writes `forja_figuras.html` and opens it in the browser. It checks all 150 poses first and stops with warnings if one is broken.

For the pixel test the page has to be served, because `file://` can't read the canvas:

```bash
python -m http.server 8731 --bind 127.0.0.1
```

## Files

- `engine.js` draws the body: poses, outlines, muscles, head, hands and feet
- `gear.js` the equipment, about 45 pieces (benches, cables, machines, bars, dumbbells)
- `render.js` the light and dark colors and `renderFrame()`
- `forja_core.py` the same engine in Python, plus the checks
- `g_pecho.py`, `g_espalda.py` and the other `g_*.py` files have the **start** pose, one file per muscle group
- `g_pb.py` has the **end** pose, saved as small changes from the start pose
- `build.py` puts it all together into the HTML
- `emit_kt.py` writes the 300 poses into the app

In `g_pb.py`, `swap=True` means the pose in the group file is the end one and the changes describe the start. If both poses come out the same (planks and other holds), the page draws one figure labeled "Posición".

When a body part stays fixed between both poses (hands on a pull up bar, feet in a lunge, hands on the floor in a push up), set it with inverse kinematics (`wrN` / `akN`), not angles. That way it stays put and the rest of the body moves.

## Coordinates

- 64x64 canvas, floor at `y = 57`, the figure faces `+x`.
- Bones: torso 15.8, upper arm 8.8, forearm 8.3, thigh 11.4, shin 10.3.
- Angles with `hDn(a)`: 0 is down, 90 is forward, 180 is up, -90 is back.

A pose has:

- `px, py` the hips, `to` the torso lean, `hd` extra head turn
- Arm: `wrN` + `ebN` (fixed wrist) **or** `shN` + `faN` (plain angles). An `F` at the end means the far arm.
- Leg: `akN` + `kbN` **or** `hpN` + `snN`. `ftN` forces the foot direction.

`ebN` / `kbN` is which way the elbow or knee should bend, in the same degrees as `hDn`.

Most exercises are drawn from the side. 16 are drawn from the front because you can't tell the move apart from the side (lateral raises, shrugs, cable crossovers, side planks and a few more).

## Checks

`build.py` makes sure that for every exercise:

- no bone gets stretched
- no joint goes off the canvas or below the floor
- the ankles sit at the right height
- the elbow doesn't sit on top of the shoulder

The pixel test in the browser checks all 150 exercises in both themes: nothing cut off, nothing under the floor, the muscle always shows, and no red when muscles are turned off.

## Putting it in the app

```bash
python emit_kt.py
```

It writes `app/src/main/java/com/jotam/mispasos/ui/gym/ForjaFigData.kt`. Don't edit that file by hand. Before writing, it makes both poses of each exercise work the same way so the animation between them looks right (same kind of limb setup, all angles written out, the shortest way around, and the same bend direction for straight limbs).

The engine in the app is `ForjaFig.kt` (body) and `ForjaGear.kt` (about 57 pieces of equipment). The data is split into 8 functions because the JVM doesn't allow methods bigger than 64 KB.

One difference on purpose: the Kotlin version doesn't use the tiny 1e-3 margin the JS has, so a fully straight limb stays straight instead of bending a hair to a random side.

---

Made by Camilo Calderón · [Instagram @jotamilo12](https://www.instagram.com/jotamilo12)
