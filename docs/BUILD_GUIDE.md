# Build and setup guide

From loose parts to a running monitor. Plan an evening, plus printing time if you want the cases.

1. [Get the parts](#1-get-the-parts)
2. [Wire the sensor board](#2-wire-the-sensor-board)
3. [Prepare the camera hub](#3-prepare-the-camera-hub)
4. [Create a Telegram bot (optional)](#4-create-a-telegram-bot-optional)
5. [Configure and flash](#5-configure-and-flash)
6. [Calibrate the soil sensor](#6-calibrate-the-soil-sensor)
7. [Print the cases and install everything](#7-print-the-cases-and-install-everything)
8. [Android widget (optional)](#8-android-widget-optional)
9. [Updates over WiFi](#9-updates-over-wifi)
10. [Troubleshooting](#10-troubleshooting)

## 1. Get the parts

| # | Part | Notes |
|---|------|-------|
| 1 | ESP32 DevKit (ESP-WROOM-32) | sensor board |
| 1 | AI-Thinker ESP32-CAM with OV2640 | camera hub; must have PSRAM |
| 1 | ESP32-CAM-MB USB board | the easiest way to flash and power the camera |
| 1 | Climate sensor: DHT22 **or** Adafruit SHT45 (#5665) | a bare 4-pin DHT22 also needs a 10 kΩ resistor between VCC and DATA; 3-pin modules have it built in |
| 1 | Soil sensor: capacitive, analog **or** Adafruit STEMMA soil sensor (#4026) | not the resistive type with two bare prongs, it corrodes |
| 1 | 0.96" OLED, SSD1306, 128×64, I²C | address `0x3C` |
| 2 | 5 V USB supply and cable | a good one for the camera, 1 A or more |
| 1 | microSD card (optional) | photo archive |
| 1 | 2.4 GHz antenna (optional) | for weak WiFi, see step 3 |
| – | jumper wires | |

For the printed cases: PETG, and one M3×16 screw with nut per pole clip.

You also need a 2.4 GHz WiFi network. The ESP32 cannot use 5 GHz.

> The SHT45 and STEMMA soil sensor support is newer and less tested than DHT22 plus analog sensor.

## 2. Wire the sensor board

Disconnect USB while wiring. Everything runs at 3.3 V.

**Display (always)**

| OLED | ESP32 |
|------|-------|
| VCC | 3V3 |
| GND | GND |
| SDA | GPIO 21 |
| SCL | GPIO 22 |

**Climate sensor (pick one)**

| DHT22 | ESP32 | | SHT45 | ESP32 |
|-------|-------|-|-------|-------|
| VCC (+) | 3V3 | | VIN | 3V3 |
| DATA (OUT) | GPIO 32 | | SDA | GPIO 21 |
| GND (−) | GND | | SCL | GPIO 22 |
| | | | GND | GND |

**Soil sensor (pick one)**

| Analog | ESP32 | | STEMMA | ESP32 |
|--------|-------|-|--------|-------|
| VCC | 3V3 | | VIN | 3V3 |
| AOUT | GPIO 34 | | SDA | GPIO 21 |
| GND | GND | | SCL | GPIO 22 |
| | | | GND | GND |

```
   DHT22                ESP32 DevKit                OLED SSD1306
  ┌───────┐         ┌─────────────────┐            ┌─────────────┐
  │ VCC   ├─────────┤ 3V3         3V3 ├────────────┤ VCC         │
  │ DATA  ├─────────┤ GPIO 32  GPIO 21├────────────┤ SDA         │
  │ GND   ├─────────┤ GND      GPIO 22├────────────┤ SCL         │
  └───────┘         │             GND ├────────────┤ GND         │
   Soil (analog)    │                 │            └─────────────┘
  ┌───────┐         │                 │             SHT45 / STEMMA soil
  │ VCC   ├─────────┤ 3V3             │             share the same four
  │ AOUT  ├─────────┤ GPIO 34         │             I²C wires as the OLED
  │ GND   ├─────────┤ GND             │
  └───────┘         └─────────────────┘
```

I²C devices share the same two data lines. The firmware looks for the SHT45 and the STEMMA sensor at
start and every 30 seconds and uses them instead of the DHT22 and the analog sensor.

The display is meant to be mounted upside down. If your picture is the wrong way round, search for
`setRotation` in `src/main.cpp`.

## 3. Prepare the camera hub

1. Push the camera's ribbon cable fully into its socket and close the latch.
2. Plug the ESP32-CAM onto the ESP32-CAM-MB board. Check the orientation: the USB socket and the
   camera's pin labels must line up as in the board's documentation.
3. Optional: insert a microSD card.

> ⚠️ **Use an empty SD card.** If the card cannot be read, the firmware formats it and erases
> everything on it. It stops doing so once a card has worked.

**External antenna:** many ESP32-CAM boards have an antenna socket, but it only works after moving a tiny
0 Ω resistor next to it. That takes fine soldering. Try the built-in antenna first.

## 4. Create a Telegram bot (optional)

Skip this step if you only want the dashboard.

1. In Telegram, open **@BotFather**, send `/newbot` and follow the questions.
2. Copy the token it gives you. Treat it like a password.
3. You get your chat ID in step 5, from your own bot.

## 5. Configure and flash

Install [PlatformIO](https://platformio.org/install) (the VS Code extension or the command line version),
then download this repository and open a terminal in its folder.

**Create your configuration**

```bash
cp include/config.example.h include/config.h
```

Edit `include/config.h`:

| Setting | Value |
|---------|-------|
| `WIFI_SSID`, `WIFI_PASSWORD` | your 2.4 GHz network |
| `OTA_PASSWORD` | a password of your own, protects updates over WiFi |
| `TELEGRAM_BOT_TOKEN` | the token from step 4, or empty |
| `TELEGRAM_CHAT_ID` | `"0"` for now, or empty without Telegram |
| `TZ_INFO` | your time zone as a [POSIX string](https://github.com/nayarsystems/posix_tz_db/blob/master/zones.csv); the default is Central Europe |
| `TEMP_HIGH_ALERT`, `TEMP_LOW_ALERT` | limits for temperature alerts in °C |

Both boards use this one file. Git ignores it, so your passwords stay on your computer.

**Flash the sensor board.** Connect it by USB:

```bash
pio run -e esp32dev_usb -t upload
```

The port is set to `/dev/ttyUSB0`. On Windows or macOS add `--upload-port COM5` (your port;
`pio device list` shows it). The display should light up and show readings after about 10 seconds.

**Flash the camera hub.** Connect it by USB:

```bash
cd cam
pio run -e esp32cam_usb -t upload
```

If the upload does not start, hold the IO0 button on the ESP32-CAM-MB, press RST, then release IO0.

**Open the dashboard** at `http://greenguardian.local`. If that does not work, use the IP address from
your router's device list. The "Sensor" line in the System card should say *online* within a minute.

**Finish Telegram:** send `/start` to your bot. It answers with your chat ID. Put it into `config.h` as
`TELEGRAM_CHAT_ID`, flash the camera hub again, and press "Telegram test" in the dashboard.

## 6. Calibrate the soil sensor

Every sensor and soil is different, so the percentage only makes sense after calibration.

1. **0 %:** with the sensor in dry soil or in the air, wait 30 seconds and press **Set dry (0%)**.
2. **100 %:** put the sensor into the pot, water thoroughly, let the water spread and
   press **Just watered**.
3. Set **Water alert below (%)**. 40 is the default; adjust it after watching a few watering cycles.

Good contact matters: push the sensor in firmly, close to the roots, and do not move it afterwards.
Never let water reach the electronics at the top of the analog sensor. Calibration is stored on the sensor
board and survives updates. The analog and the STEMMA sensor each keep their own.

Waterings are detected automatically when moisture rises by at least 12 points within 15 minutes and ends
above 90 %. For smaller amounts use **Log watering** or `/watered`.

## 7. Print the cases and install everything

All cases are designed to print without supports, in PETG, with 0.2 mm layers and 3 walls.

| Case | Print | Instructions |
|------|-------|--------------|
| Camera hub | `case_body`, `case_lid`, one `lens_ring`, `pole_clip_19mm` | [cam/case](../cam/case/) |
| SHT45 | `sht45_case_plate`, and `pole_clip_19mm` from the camera case | [sht45_case](../sht45_case/) |
| STEMMA soil sensor | `soil_case_plate` | [soil_case](../soil_case/) |

The pole clip fits 19 mm tent poles. For other diameters change `POLE_D` and `CLIP_ID` (0.5 mm
smaller than the pole) in `cam/case/build_case.py` and run it again.

Placement:

- **Climate sensor** at canopy height, in moving air, out of direct light and away from heat sources
- **Camera** high on a pole, looking down at the plants
- **Both boards and power supplies** where no water can drip or splash on them. Keep mains plugs off
  the floor and add a drip loop to the cables.

If the picture is upside down or mirrored, set `CAM_VFLIP` or `CAM_HMIRROR` in `config.h` and flash the
camera again. Colors, exposure and sharpness can be changed live at `http://greenguardian.local/cam`.

## 8. Android widget (optional)

Shows soil, temperature, humidity and VPD on your home screen. See [android-widget](../android-widget/).

## 9. Updates over WiFi

After the first USB flash, no cable is needed.

**Camera hub**

```bash
cd cam && pio run -e esp32cam -t upload
```

**Sensor board:** press **Sensor update mode** in the dashboard first, because this board is normally not
in the WiFi. Then, within 10 minutes:

```bash
pio run -e esp32dev -t upload
```

The OTA password is read from `config.h`. If you change it there, the boards still expect the old one until
they are flashed again, so do that change over USB.

A new firmware must prove that it works within 10 minutes. Otherwise the board goes back to the previous
version by itself. Do not cut the power during the first minute after an update.

When `include/gg_now.h` changes, update both boards: sensor first, then camera.

If an upload fails with "No response" or "Listen failed", your computer's firewall probably blocks port 8266
(adjust the address range to your network):

```bash
sudo ufw allow from 192.168.1.0/24 to any port 8266 proto tcp
```

## 10. Troubleshooting

| Problem | What to check |
|---------|---------------|
| `greenguardian.local` does not open | Use the IP address. Some networks and older Android versions do not support `.local` names. |
| Hub does not join the WiFi | 2.4 GHz enabled? SSID and password correct? Watch the log: `cd cam && pio device monitor` |
| Sensor stays offline | Both boards flashed with the same version and the same `WIFI_SSID`? The sensor finds the radio channel by looking for that network, so it should be in range. |
| Climate sensor not responding | Check VCC, DATA and GND; a bare DHT22 needs the 10 kΩ resistor. |
| Display stays dark | Check SDA and SCL. Some displays use address `0x3D`: change `OLED_ADDR`. |
| Soil value is stuck or jumps | Usually poor contact with the soil. Push the sensor in again and water around it. |
| Camera not found | Reseat the ribbon cable and use a stronger 5 V supply. |
| Board restarts again and again | Almost always the power supply or cable. The event log in the dashboard shows the cause. |
| Telegram is silent | Token and chat ID correct? Have you sent `/start` to the bot? Press "Telegram test". |
