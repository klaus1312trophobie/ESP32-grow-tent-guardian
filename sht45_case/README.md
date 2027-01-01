# SHT45 case (louvered radiation shield with hinged lid)

For the Adafruit SHT45 breakout (#5665), connected with jumper wires on the pin header. No screws, no glue.

![Preview](preview.png)

| File | Part | Print |
|------|------|-------|
| `sht45_case_body.stl` | body with roof and louvers | roof on the bed, no supports |
| `sht45_case_lid.stl` | bottom lid with air slots, two open hinge knuckles and a snap latch | as oriented, no supports |
| `sht45_case_plate.stl` | both parts side by side for a single print job | as oriented, no supports |

Mount: `../cam/case/pole_clip_19mm.stl` (the same clip as the camera) + M3×16 screw + M3 nut, for a
vertical pole.

Board dimensions come from Adafruit's official EAGLE file: 25.4 × 17.78 × 1.6 mm, 2.5 mm holes spaced
20.32 × 12.7 mm.

## Assembly

1. Plug the jumper wires onto the pin header.
2. With the sensor facing up, push the board from below up under the roof until the two hooks on the long
   sides snap in. Two pins locate it in two diagonal holes. To release it, push the hooks outwards
   with a fingernail.
3. Route the cable through the notch at the bottom of the wall below the pin header.
4. Attach the lid: hold it from below and push it up on the hinge side until the two open knuckles
   snap onto the pin of the body.
5. Swing the lid shut; the latch snaps over the ridge. To open it, pull the top of the latch outwards.

Air enters through the lid and leaves through the 45° louvers. Roof and louvers keep the lamp's light off the
sensor. Do not hang it directly below a lamp, driver or fan motor.

## Rebuild

`python3 build_sht45_case.py` (needs `manifold3d` and `numpy`). The script also checks that lid and body do
not collide while opening (0–120°) and that no region starts in mid-air.
