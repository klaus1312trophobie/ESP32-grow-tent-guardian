# 🌿 Grow Tent Guardian

Open-source grow tent monitor built from two ESP32 boards. It measures soil moisture, temperature
and humidity, takes pictures of the plants, and tells you on your phone when they need water.

Everything runs locally on the boards: no cloud account, no server. Telegram is optional.

![Dashboard with sample data](docs/images/dashboard.png)

**New here? Start with the [build and setup guide](docs/BUILD_GUIDE.md).**

## Features

**Monitoring**
- Soil moisture, air temperature, humidity, VPD (leaf), dew point and heat index
- Web dashboard with live gauges, 1 h trends, 24 / 48 h chart, min/max values and an event log
- OLED display on the sensor board with animated pages and mini graphs
- Automatic watering detection and a "last watered" timer

**Camera**
- Full-resolution stills (1600×1200) in the dashboard, on demand or every 10 minutes while it is open
- Daily photo via Telegram; photos sent to Telegram are also stored on an SD card

**Alerts (Telegram bot)**
- "Water me", too hot and too cold alerts, plus a daily report
- Commands for status, photo, event log and logging a watering

**Reliability**
- The sensor reaches the hub by ESP-NOW, so it needs no WiFi connection of its own in normal use
- Updates over WiFi with automatic rollback if the new firmware does not work
- History, settings and events survive restarts; watchdogs recover from hangs
- Telegram messages that could not be sent during an outage are delivered later

**Extras**
- [Android home-screen widget](android-widget/) in two designs
- 3D-printable cases for the [camera](cam/case/), the [SHT45 climate sensor](sht45_case/) and the
  [STEMMA soil sensor](soil_case/)

![OLED pages](docs/images/oled.png)

## How it works

```mermaid
flowchart LR
    S["Sensor ESP32<br/>climate + soil sensor, OLED"] -- "ESP-NOW, every 2 s" --> C["Camera hub (ESP32-CAM)<br/>dashboard, history, alerts, SD card"]
    C -- "time, commands" --> S
    C -- "WiFi" --> B["Browser"]
    C -- "WiFi" --> A["Android widget"]
    C -- "internet, optional" --> T["Telegram"]
```

The **camera hub** (`cam/`) is the only board that is permanently in your WiFi. The **sensor board**
(`src/`) measures, drives the OLED and sends its readings to the hub. You need both boards.

## Hardware

- ESP32 DevKit (sensor board)
- AI-Thinker ESP32-CAM with OV2640 and PSRAM (camera hub)
- External 2.4 GHz antenna with extension cable. It is **required**: the tent blocks WiFi, so the antenna has to sit
  outside. One tiny resistor on the ESP32-CAM has to be moved for it, [explained in the guide](docs/BUILD_GUIDE.md#3-prepare-the-camera-hub).
- DHT22 **or** Adafruit SHT45 for temperature and humidity
- Capacitive soil moisture sensor (analog) **or** Adafruit STEMMA soil sensor
- 0.96" SSD1306 OLED, 128×64, I²C

The I²C sensors are detected automatically. Details, wiring and the full parts list are in the
[build guide](docs/BUILD_GUIDE.md).

## Quick start

With [PlatformIO](https://platformio.org/) installed, the parts wired up and the antenna connected:

```bash
cp include/config.example.h include/config.h   # then fill in WiFi, OTA password, Telegram
pio run -e esp32dev_usb -t upload              # sensor board, via USB
cd cam && pio run -e esp32cam_usb -t upload    # camera hub, via USB
```

Open `http://greenguardian.local` and calibrate the soil sensor.

## Telegram commands

| Command | Action |
|---------|--------|
| `/status` | current values, min/max, last watering |
| `/watered` | log a watering |
| `/photo` | take a picture and send it |
| `/log` | last events (restarts, outages) |
| `/help` | command list and dashboard link |

The bot only obeys the chat ID set in `config.h`.

## HTTP API

Served by the hub at `http://greenguardian.local`:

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

`moisture`, `temp` and `humidity` in `/data` are `null` while there is no valid reading. The Android
widget relies on the names in `/data`, so keep them stable.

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
| `android-widget/` | Android home-screen widget |
| `sht45_case/`, `soil_case/` | printable sensor cases |
| `docs/` | build and setup guide |

The dashboard, the display and the default hostname use the short name *Green Guardian*.

Growing cannabis is regulated differently in every country. Follow your local law.

## License

[MIT](LICENSE)
