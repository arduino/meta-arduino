# SPDX-License-Identifier: MIT
# Copyright (C) 2026 Arduino S.r.l.

SUMMARY = "Arduino App Lab support"
DESCRIPTION = "Everything App Lab needs on the board: the App CLI daemon and the configuration \
helpers and drop-ins it drives. Leave this packagegroup out of an image to get none of it."
LICENSE = "MIT"

inherit packagegroup

# udev-rules-arduino is machine specific
PACKAGE_ARCH = "${MACHINE_ARCH}"

RDEPENDS:${PN} = " \
    arduino-app-cli-daemon \
    arduino-app-cli-applab \
    arduino-avahi-service \
    arduino-usb-gadget-adbd-arduino-user \
    udev-rules-arduino \
"
