#pragma once
// ======================= Green Guardian – configuration =======================
// Copy this file to config.h and fill in your values. config.h is git-ignored: it holds
// your passwords, never commit it. Both boards are built with the same file.

// --- WiFi (2.4 GHz) ---
#define WIFI_SSID          "YOUR_WIFI_SSID"
#define WIFI_PASSWORD      "YOUR_WIFI_PASSWORD"
#define HOSTNAME           "greenguardian"      // -> http://greenguardian.local
#define OTA_PASSWORD       "CHOOSE_YOUR_OWN"    // protects updates over WiFi

// --- Telegram ---
// Token from @BotFather. Chat ID: start with "0", send /start to your bot and it replies with
// your ID (see docs/BUILD_GUIDE.md). Leave both empty to run without Telegram.
#define TELEGRAM_BOT_TOKEN ""
#define TELEGRAM_CHAT_ID   ""

// --- Time zone as a POSIX TZ string (here: Central Europe incl. daylight saving) ---
#define TZ_INFO            "CET-1CEST,M3.5.0,M10.5.0/3"
#define NTP_SERVER         "pool.ntp.org"

// --- Pins of the sensor ESP32 ---
#define PIN_DHT            32
#define PIN_SOIL           34   // ADC1, input-only – perfect for analog
#define I2C_SDA            21
#define I2C_SCL            22
#define OLED_ADDR          0x3C

// --- Defaults (changeable in the web UI, stored in flash) ---
#define DEFAULT_ALERT_THRESHOLD 40   // % soil moisture -> "water me" alert
#define DEFAULT_REPORT_HOUR     9    // daily Telegram report at 09:00
#define DEFAULT_DRY_RAW         3000 // ADC value in dry soil / air  = 0 %
#define DEFAULT_WET_RAW         1300 // ADC value right after watering = 100 %

// --- Climate alerts (cannabis likes 20–30 °C) ---
#define TEMP_HIGH_ALERT    32.0f
#define TEMP_LOW_ALERT     15.0f
#define LEAF_TEMP_OFFSET   2.0f      // leaf is ~2 °C cooler than air (for VPD)

// --- Camera hub (ESP32-CAM, firmware in cam/) ---
// Defaults are in cam_link.h; uncomment a line to change it, then re-flash the camera.
//#define CAM_PHOTO_HOUR         13    // daily Telegram photo, -1 = off
//#define CAM_SNAPSHOT_MAX_AGE_S 600   // dashboard picture refresh interval in seconds
//#define CAM_JPEG_QUALITY       5     // 0-63, lower = better quality
//#define CAM_VFLIP              1     // picture upside down
//#define CAM_HMIRROR            1     // picture mirrored
//#define CAM_TELEGRAM_AS_FILE   1     // send as file: Telegram keeps the original JPEG
