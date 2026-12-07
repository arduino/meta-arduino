SUMMARY = "Arduino Avahi service with the board serial number"
DESCRIPTION = "Board-specific Avahi service advertising the Arduino board over \
mDNS, and a one-shot systemd service adding the board serial number to it as a \
TXT record, so the board can be deduplicated on network discovery. The unit and \
script come from the arduino-app-cli Debian packaging."
HOMEPAGE = "https://github.com/arduino/arduino-app-cli"
SECTION = "network"
LICENSE = "GPL-3.0-or-later"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/GPL-3.0-or-later;md5=1c76c4cc354acaac30ed4d5eefea7245"

SRC_URI = " \
    file://arduino.service \
    file://arduino-avahi-serial.service \
    file://arduino-avahi-serial.sh \
"

S = "${UNPACKDIR}"

# arduino.service carries per-board TXT records (board, vid, pid)
PACKAGE_ARCH = "${MACHINE_ARCH}"
COMPATIBLE_MACHINE = "(imola|monza)"

inherit systemd

SYSTEMD_SERVICE:${PN} = "arduino-avahi-serial.service"

do_configure[noexec] = "1"
do_compile[noexec] = "1"

do_install() {
    install -d ${D}${sysconfdir}/avahi/services
    install -m 0644 ${UNPACKDIR}/arduino.service ${D}${sysconfdir}/avahi/services/

    install -d ${D}${bindir}
    install -m 0755 ${UNPACKDIR}/arduino-avahi-serial.sh ${D}${bindir}/

    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/arduino-avahi-serial.service ${D}${systemd_system_unitdir}/
}

FILES:${PN} += "${systemd_system_unitdir}/arduino-avahi-serial.service"

RDEPENDS:${PN} += "avahi-daemon"
