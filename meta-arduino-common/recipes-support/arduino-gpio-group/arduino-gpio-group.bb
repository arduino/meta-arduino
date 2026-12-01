SUMMARY = "Arduino gpio group and GPIO device permissions"
DESCRIPTION = "Creates the gpio system group and installs a udev rule giving it \
read/write access to the GPIO character devices (/dev/gpiochipN), so that \
non-root users in the gpio group can use libgpiod tools and libraries, as on Debian."
SECTION = "base"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://60-arduino-gpio.rules"

S = "${UNPACKDIR}"

inherit useradd allarch

USERADD_PACKAGES = "${PN}"
GROUPADD_PARAM:${PN} = "--system gpio"

do_configure[noexec] = "1"
do_compile[noexec] = "1"

do_install() {
    install -d ${D}${nonarch_base_libdir}/udev/rules.d
    install -m 0644 ${UNPACKDIR}/60-arduino-gpio.rules ${D}${nonarch_base_libdir}/udev/rules.d/
}

FILES:${PN} += "${nonarch_base_libdir}/udev/rules.d/60-arduino-gpio.rules"
