# 🌿 Grow Tent Guardian

**An open-source monitor for your grow tent, built from two ESP32 boards.** It measures soil moisture, temperature
and humidity, calculates VPD, takes pictures of the plants and tells you on your phone when they need water.

Everything runs on the boards themselves: no cloud account, no server, no subscription. Telegram is optional.

![Web dashboard with sample data](docs/images/dashboard.png)

*The dashboard, shown with sample data.*

> **Want to build one?** The [build and setup guide](docs/BUILD_GUIDE.md) takes you from loose parts to a running
> monitor, including wiring, soldering the camera's antenna, flashing and calibration.

> [!IMPORTANT]
> **The camera needs an external antenna.** A grow tent blocks WiFi, so with its built-in antenna the camera board has no
> reception inside the tent. You need a 2.4 GHz antenna **and an extension cable** that brings it outside the tent, and
> you have to **re-solder one tiny resistor** on the ESP32-CAM. See [External antenna](#external-antenna-required) and
> the [step-by-step soldering instructions](docs/BUILD_GUIDE.md#switch-the-board-to-the-external-antenna-required).

## Contents

- [Features](#features)
- [How it works](#how-it-works)
- [Hardware](#hardware)
- [External antenna (required)](#external-antenna-required)
- [Quick start](#quick-start)
- [The dashboard](#the-dashboard)
- [The display](#the-display)
- [Alerts and Telegram](#alerts-and-telegram)
- [The camera](#the-camera)
- [Android widget](#android-widget)
- [3D-printed cases](#3d-printed-cases)
- [Configuration](#configuration)
- [HTTP API](#http-api)
- [Updates](#updates)
- [Built to keep running](#built-to-keep-running)
- [Security](#security)
- [Project layout](#project-layout)
- [Contributing](#contributing)
- [License](#license)

## Features

| | |
|---|---|
| 💧 **Soil** | moisture in %, calibrated to your pot, automatic watering detection, "last watered" timer |
| 🌡️ **Climate** | temperature, humidity, leaf VPD with growth stage, dew point, heat index |
| 📈 **History** | 48 hours at one point every 5 minutes, 1 h trends, min/max values |
| 📷 **Camera** | 1600×1200 pictures on demand, daily photo, archive on SD card |
| 🔔 **Alerts** | thirsty plants, heat, cold and sensor failure via Telegram, plus a daily report |
| 🖥️ **Display** | OLED on the sensor board with animated pages and mini graphs |
| 📱 **Phone** | responsive dashboard, Telegram bot, Android home-screen widget |
| 🛠️ **Maintenance** | updates over WiFi with automatic rollback, event log, self-recovery |
| 🧩 **Cases** | printable housings for camera and sensors, with a clip for 19 mm tent poles |

## How it works

```mermaid
flowchart LR
    S["Sensor ESP32<br/>climate + soil sensor, OLED"] -- "ESP-NOW, every 2 s" --> C["Camera hub (ESP32-CAM)<br/>dashboard, history, alerts, SD card"]
    C -- "time, commands" --> S
    C -- "WiFi" --> B["Browser"]
    C -- "WiFi" --> A["Android widget"]
    C -- "internet, optional" --> T["Telegram"]
```

The system has two boards, and you need both:

- The **sensor board** (`src/`) reads the sensors once per second, averages the climate values over 10 seconds, shows
  everything on the OLED and sends it to the hub every 2 seconds. It stores the soil calibration, the water threshold
  and the min/max values.
- The **camera hub** (`cam/`) is the only board that is permanently in your WiFi. It serves the dashboard, records the
  history, sends the alerts and takes the pictures.

They talk over **ESP-NOW**, a direct radio link between ESP32 chips, so the sensor board needs no WiFi connection of
its own in normal use. The sensor board finds the right radio channel by itself and searches again if your router
changes it.

The reflective lining of a tent blocks WiFi. That is why the hub uses an
[external antenna outside the tent](#external-antenna-required).

## Hardware

| Part | Notes |
|------|-------|
| ESP32 DevKit | sensor board |
| AI-Thinker ESP32-CAM with OV2640 and PSRAM | camera hub |
| ESP32-CAM-MB USB board | to flash and power the camera |
| **2.4 GHz antenna with U.FL (IPEX) pigtail** | **required** for the camera hub, see [below](#external-antenna-required) |
| **Antenna extension cable** | **required**, leads the antenna out of the tent; connectors must match (SMA or RP-SMA) |
| DHT22 **or** Adafruit SHT45 | temperature and humidity |
| Capacitive soil sensor (analog) **or** Adafruit STEMMA soil sensor | soil moisture |
| 0.96" SSD1306 OLED, 128×64, I²C | display |
| microSD card | optional, photo archive |

The SHT45 and the STEMMA sensor are detected automatically and then replace the DHT22 and the analog sensor. If they
stop answering, the firmware falls back to the other sensor, if one is connected. This I²C support is newer and less
tested than DHT22 plus analog sensor.

**Wiring at a glance** (sensor board, everything at 3.3 V):

| Device | ESP32 pins |
|--------|------------|
| OLED, SHT45, STEMMA soil sensor | SDA = GPIO 21, SCL = GPIO 22 |
| DHT22 | DATA = GPIO 32 |
| Analog soil sensor | AOUT = GPIO 34 |

The full parts list, wiring tables and a diagram are in the [build guide](docs/BUILD_GUIDE.md#1-get-the-parts).

## External antenna (required)

The camera hub sits inside the tent, but its antenna must be **outside**. Without that, it does not reach your WiFi, and
there is no dashboard, no picture and no Telegram message.

1. **Get** a 2.4 GHz antenna with a U.FL pigtail and an extension cable, as short as your setup allows.
2. **Re-solder the ESP32-CAM.** Plugging the antenna in is not enough: a tiny 0 Ω resistor next to the antenna socket
   decides which antenna is used, and it is normally set to the built-in one. Move it, or bridge the pads with solder.
3. **Connect the antenna before you power the board** and lead the cable out through a cable port of the tent.

![Move the resistor from the upper to the lower pad](docs/images/antenna-jumper.svg)

**➡️ [Step-by-step soldering instructions](docs/BUILD_GUIDE.md#switch-the-board-to-the-external-antenna-required)**

Some ESP32-CAM boards are sold with the external antenna already selected. Then there is nothing to solder. The sensor
board needs no change.

## Quick start

For readers who know PlatformIO. Everyone else should follow the [guide](docs/BUILD_GUIDE.md).

1. Wire the sensor board, [switch the ESP32-CAM to its external antenna](docs/BUILD_GUIDE.md#switch-the-board-to-the-external-antenna-required) and connect the antenna.
2. Get the code and create your configuration:

   ```bash
   git clone https://github.com/klaus1312trophobie/grow-tent-guardian.git
   cd grow-tent-guardian
   cp include/config.example.h include/config.h
   ```

   Fill in WiFi, an update password of your own and, if you want, your Telegram bot.
3. Flash both boards over USB:

   ```bash
   pio run -e esp32dev_usb -t upload
   pio run -d cam -e esp32cam_usb -t upload
   ```

4. Open `http://greenguardian.local` and [calibrate the soil sensor](docs/BUILD_GUIDE.md#6-calibrate-the-soil-sensor).

## The dashboard

Open `http://greenguardian.local` in any browser in your home network. It works on phones too.

- **Gauges** for soil, temperature, humidity and VPD with a short verdict. Soil, temperature and humidity also show
  the change over the last hour.
- **Status banner** that says in one sentence whether something needs your attention
- **History chart** for 24 or 48 hours; point at it or touch it to read the values
- **Tent camera** with the latest picture, "New picture", "Send to Telegram" and the SD card archive. In the dark period
  it says "Lights off" instead of showing a black square.
- **Water & soil sensor**: log a watering and calibrate dry and wet
- **Settings**: water alert threshold, hour of the daily report, Telegram test
- **System and events**: signal strength, radio link, uptime, firmware, and a log of restarts and outages with their cause

**VPD** (vapour pressure deficit) combines temperature and humidity into one number that says how strongly the air
pulls water out of the leaves. The firmware assumes that a leaf is 2 °C cooler than the air (`LEAF_TEMP_OFFSET`) and
sorts the value like this:

| VPD (kPa) | Shown as |
|-----------|----------|
| below 0.4 | too low, mold risk |
| 0.4 to 0.8 | seedlings / clones |
| 0.8 to 1.2 | vegetative sweet spot |
| 1.2 to 1.6 | flowering sweet spot |
| 1.6 and above | too high, plants stressed |

## The display

The OLED rotates through soil moisture, temperature, humidity, VPD and a swaying leaf. The pages show trend arrows,
min/max values and graphs of the last 2 hours. When the soil is too dry, the display asks for water. The picture moves
by one pixel every few minutes to protect the display from burn-in.

![OLED pages](docs/images/oled.png)

## Alerts and Telegram

| Message | When | Setting |
|---------|------|---------|
| 🥵 Water me | soil below the threshold (default 40 %), reminder every 6 hours | dashboard |
| 🔥 Too hot | above 32 °C | `TEMP_HIGH_ALERT` |
| 🥶 Too cold | below 15 °C | `TEMP_LOW_ALERT` |
| 🚿 Watering detected | moisture rises by 12 points or more within 15 minutes and ends above 90 % | – |
| 📡 Sensor not reachable | no data for 5 minutes, and again when it is back | – |
| 🔄 Board restarted | after every start, with the reason | – |
| 🌿 Daily report | 9:00 by default | dashboard |
| 📷 Daily photo | 13:00 by default | `CAM_PHOTO_HOUR` |

Messages that could not be sent during an internet outage are kept for up to 12 hours and delivered later. They are
held in memory, so a restart of the hub loses them.

The bot understands these commands:

| Command | Action |
|---------|--------|
| `/status` | current values, min/max, last watering |
| `/watered` | log a watering |
| `/photo` | take a picture and send it |
| `/log` | last events (restarts, outages) |
| `/help` | command list and dashboard link |

It only obeys the chat ID set in `config.h`. Without a bot token, everything else still works.

## The camera

- Takes single pictures at full resolution instead of a video stream, which keeps the camera cool
- Takes a new picture when the last one is older than 10 minutes and someone looks at the dashboard
- Stores every photo that goes to Telegram on the SD card as well, in the folder `/tent`
- Adjusts the JPEG quality by itself to get the best picture that fits into memory
- Never uses the flash LED, so it does not disturb the plants' dark period
- Brightness, contrast, saturation, exposure and sharpness can be changed live at `http://greenguardian.local/cam`

> ⚠️ Insert an empty SD card. A card that cannot be read is formatted, until a card has worked once.

## Android widget

Shows soil moisture, temperature, humidity, VPD and the last watering on your home screen, in a green design and in a
black, white and red one. A tap opens the dashboard. It is in English and German and runs on Android 8.0 or newer.
You build it yourself with the address of your hub: [instructions](android-widget/).

## 3D-printed cases

All parts are designed to print without supports. STL files and the Python scripts that generate them are included.

| [Camera](cam/case/) | [SHT45 climate sensor](sht45_case/) | [STEMMA soil sensor](soil_case/) |
|---|---|---|
| ![Camera case on a tent pole](cam/case/preview.png) | ![SHT45 case](sht45_case/preview.png) | ![Soil sensor case](soil_case/preview.png) |
| tilts and turns on a 19 mm pole clip, collets for lenses from 10 to 14 mm | louvers keep light off the sensor and let air through, snap-on hinged lid | protects the electronics, sealed with silicone; not printed and tested yet |

## Configuration

Basic settings are in `include/config.h` and are compiled into the firmware. The most important ones:

| Setting | Default | Meaning |
|---------|---------|---------|
| `WIFI_SSID`, `WIFI_PASSWORD` | – | your 2.4 GHz network |
| `HOSTNAME` | `greenguardian` | address of the dashboard: `http://<name>.local` |
| `OTA_PASSWORD` | – | protects updates over WiFi |
| `TELEGRAM_BOT_TOKEN`, `TELEGRAM_CHAT_ID` | empty | your bot, leave empty to switch Telegram off |
| `TZ_INFO` | Central Europe | time zone for reports, photos and clock |
| `TEMP_HIGH_ALERT`, `TEMP_LOW_ALERT` | 32 / 15 °C | temperature alerts |
| `LEAF_TEMP_OFFSET` | 2 °C | difference between air and leaf for VPD |
| `CAM_PHOTO_HOUR` | 13 | hour of the daily photo, -1 = off |
| `CAM_VFLIP`, `CAM_HMIRROR` | 0 | turn or mirror the picture |

If you change `HOSTNAME`, also change `upload_port` in `cam/platformio.ini`.

Calibration, water threshold and report hour are set in the dashboard. They survive restarts and updates.

## HTTP API

The hub serves everything at `http://greenguardian.local`, ready for Home Assistant, Node-RED or your own scripts.

| Request | Result |
|---------|--------|
| `GET /data` | current values and system state as JSON |
| `GET /history?hours=N` | history, one point every 5 min, up to 48 h (default 24): `[[time, soil, temp, humidity], …]` |
| `GET /events` | event log |
| `GET /snapshot.jpg` | last picture, retaken if older than 10 min (`?fresh=1` = always take a new one) |
| `GET /status` | camera, SD card and Telegram status |
| `GET /cam` | picture tuning page |
| `GET /sd` | photos on the SD card |
| `POST /api/calibrate?type=wet` or `type=dry` | current soil reading = 100 % or 0 % |
| `POST /api/settings?threshold=40&reportHour=9` | water alert threshold (%), report hour (-1 = off) |
| `POST /api/watered` | log a watering (`?at=<unix time>` for an earlier one) |
| `POST /api/reset-minmax` | reset min/max |
| `POST /api/telegram-test`, `/api/telegram-photo` | send a test message or a photo |
| `POST /api/sensor-ota?min=10` | sensor joins the WiFi for an update |
| `POST /api/sensor-restart` | restart the sensor board |

`/data` returns, among other fields:

```json
{
  "moisture": 75, "temp": 23.9, "humidity": 56.1,
  "vpd": 0.96, "vpdStage": "vegetative sweet spot", "dewPoint": 14.6,
  "minmax": {"tempMin": 20.9, "tempMax": 26.3, "humMin": 50.4, "humMax": 63.6, "soilMin": 63, "soilMax": 97},
  "threshold": 40, "lastWatered": 1798750800, "now": 1798824600
}
```

`moisture`, `temp` and `humidity` are `null` while there is no valid reading. Times are Unix timestamps. The Android
widget relies on these names, so keep them stable.

## Updates

After the first USB flash, both boards are updated over WiFi:

```bash
pio run -d cam -e esp32cam -t upload   # camera hub
pio run -e esp32dev -t upload          # sensor board, press "Sensor update mode" in the dashboard first
```

A new firmware has to prove that it works. If it crashes or does not get online within 10 minutes, the board returns to
the previous version by itself. More in the [guide](docs/BUILD_GUIDE.md#9-updates-over-wifi).

## Built to keep running

- Watchdogs restart a board that hangs, and the reason appears in the event log.
- The history is saved to flash with every point, so a power cut costs at most a few minutes.
- The hub reconnects to the WiFi by itself and restarts after 10 minutes without it.
- The camera is restarted when it stops delivering pictures.
- Short sensor dropouts and single outliers are filtered out.
- If the hub is silent for 5 minutes, the sensor board joins the WiFi so that it can still be updated.

## Security

This project is made for a trusted home network:

- **Do not expose the hub to the internet** (no port forwarding). The dashboard, pictures and API have
  no login, so anyone who can reach the hub can use them, including `/coredump`, which returns a
  memory dump that may contain your passwords. Use a VPN for access from outside.
- Dashboard traffic (HTTP) and the ESP-NOW link are not encrypted.
- The Telegram connection is encrypted, but the server certificate is not verified.
- Your passwords and the bot token belong in `include/config.h`, which git ignores. Never commit it,
  and do not share compiled firmware files: they contain the same values.

## Project layout

| Path | Content |
|------|---------|
| `src/` | firmware of the sensor board |
| `cam/` | firmware of the camera hub, `cam/case/` = its case |
| `include/` | shared code, dashboard page, `config.example.h` |
| `scripts/` | build helper that reads the update password from `config.h` |
| `android-widget/` | Android home-screen widget |
| `sht45_case/`, `soil_case/` | printable sensor cases |
| `docs/` | build and setup guide |

The dashboard, the display and the default hostname use the short name *Green Guardian*.

Built with [PlatformIO](https://platformio.org/), the Arduino core for ESP32,
[ArduinoJson](https://arduinojson.org/) and Adafruit's GFX and SSD1306 libraries.

## Contributing

Bug reports, ideas and pull requests are welcome. For a bug, please include the sensors you use and the lines from the
*Events* card of the dashboard, and remove anything private. Problems during the build are often covered by the
[troubleshooting table](docs/BUILD_GUIDE.md#10-troubleshooting).

## License

[MIT](LICENSE)

Growing cannabis is regulated differently in every country. Follow your local law.
