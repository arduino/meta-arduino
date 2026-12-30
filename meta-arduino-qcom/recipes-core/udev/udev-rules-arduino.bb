SUMMARY = "Udev rules for Arduino Qualcomm boards"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

inherit useradd

# 20-gpiod.rules hands /dev/gpiochip* to the gpiod group, so the package that ships it
# creates the group. Who belongs to it is the policy of the image.
USERADD_PACKAGES = "${PN}"
GROUPADD_PARAM:${PN} = "-r gpiod"

INHIBIT_DEFAULT_DEPS = "1"

SRC_URI = "\
    file://10-leds.rules \
    file://20-gpiod.rules \
    file://30-builtin-leds.rules \
"

S = "${UNPACKDIR}"

COMPATIBLE_MACHINE = "monza|imola"
PACKAGE_ARCH = "${MACHINE_ARCH}"

do_install() {
    install -d ${D}${nonarch_base_libdir}/udev/rules.d
    install -m 0644 ${UNPACKDIR}/10-leds.rules ${D}${nonarch_base_libdir}/udev/rules.d/
    install -m 0644 ${UNPACKDIR}/20-gpiod.rules ${D}${nonarch_base_libdir}/udev/rules.d/
    install -m 0644 ${UNPACKDIR}/30-builtin-leds.rules ${D}${nonarch_base_libdir}/udev/rules.d/
}

FILES:${PN} = "${nonarch_base_libdir}/udev/rules.d"
