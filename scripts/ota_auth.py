# PlatformIO extra script: takes the OTA password from include/config.h (git-ignored),
# so that it never has to be written into platformio.ini.
import os
import re

Import("env")  # noqa: F821  (provided by PlatformIO)

project = env.subst("$PROJECT_DIR")  # noqa: F821
for path in ("include/config.h", "../include/config.h"):
    path = os.path.join(project, path)
    if os.path.isfile(path):
        with open(path, encoding="utf-8") as f:
            m = re.search(r'^\s*#define\s+OTA_PASSWORD\s+"([^"]*)"', f.read(), re.M)
        if m and m.group(1):
            env.Append(UPLOADERFLAGS=["--auth=" + m.group(1)])  # noqa: F821
        break
else:
    print("include/config.h is missing: copy include/config.example.h and fill it in")
