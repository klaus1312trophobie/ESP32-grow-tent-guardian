# Case for the Adafruit STEMMA soil sensor (#4026)

Encloses only the electronics at the top; the probe passes through a slot into the soil. PETG, two parts,
snap closure without screws or glue.

![Preview](preview.png)

| File | Content |
|------|---------|
| `soil_case_plate.stl` | all parts including plugs on one plate, ready to print |
| `soil_case_base.stl` / `soil_case_cover.stl` | single parts |
| `soil_case_plugs.stl` | 4 plugs for fill port and vent (2 needed, 2 spare) |
| `build_soil_case.py` | model (Python + manifold3d), regenerates the STLs |

Outer size 47.8 × 20.6 × 13 mm (23.7 mm wide including the snap hooks).

**Status:** not printed and tested yet.

## Dimensions

Source: [Adafruit-STEMMA-Soil-Sensor-PCB](https://github.com/adafruit/Adafruit-STEMMA-Soil-Sensor-PCB),
`Adafruit STEMMA Soil Sensor.brd`

- Board 76.2 × 13.97 mm, 1.6 mm thick; total height 7.0 mm according to Adafruit
- 2 holes Ø 2.54 mm at x = 22.86, y = 2.54 / 11.176 (measured from the connector end)
- The sensing copper starts at x = 25.4. The case covers 6.4 mm of it, a small constant offset that
  calibration takes care of.
- JST-PH-4 on the side, opening towards the board edge

## Sealing

Two small potting chambers seal the places where board and cable leave the case. The electronics stay free.

- **Probe end:** the board passes through a double wall. The chamber in between is filled with silicone,
  which surrounds the board on all sides.
- **Cable end:** the wires pass through a notch in a double wall, sealed the same way.
- **Joint:** a lip on the cover reaches into the base on three sides (labyrinth); the fourth side is the
  potting chamber.

Why: a printed cable gland does not seal reliably around four thin wires, and a sealing lip does not seal
against the rough board edge. Potting everything would lock the connector in place and keep
heat away from the temperature sensor.

**Material:** neutral-cure silicone (labelled "neutral"). Do not use acetic-cure silicone, which smells of
vinegar: it corrodes copper.

## Assembly

1. Plug in the JST cable and place the board on the base, pins through the holes.
2. Put some silicone into both chambers of the base, around the board and the wires.
3. Press the cover on until the four hooks click.
4. Inject more silicone through the fill port in the cover (large hole) until it comes out of the small
   vent. Then press one plug into each chamber (large peg into the fill port, small one into the vent) and
   wipe off the excess. Let it cure for 24 h.

To open: pull the hooks outwards with a fingernail and cut the silicone along the joint.

## Printing

Base with its floor down, cover with its roof down, both without supports. 0.2 mm layers and 3 walls are enough.
