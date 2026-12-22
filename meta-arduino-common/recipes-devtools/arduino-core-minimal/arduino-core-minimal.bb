SUMMARY = "Arduino Zephyr core, reduced to what flashing the MCU takes"
DESCRIPTION = "The files of the Arduino Zephyr core that arduino-cli reads to upload a \
sketch to the MCU of the board, installed where arduino-cli looks for them: the \
platform and board descriptions, the variant of the board, the Zephyr loader, and the \
remoteocd tool the platform names as its upload tool. The compiler toolchains, the \
libraries and the llext-edk of the full core are left out: they are needed to compile \
a sketch, not to upload one."
HOMEPAGE = "https://github.com/arduino/ArduinoCore-zephyr"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=86d3f3a95c324c9479bd8986968f4327"

COMPATIBLE_MACHINE = "(imola|monza)"

# The machine configuration picks the core version, its archive and checksum (from the
# package index of the core), and the loader of its board.
PV = "${ARDUINO_CORE_VERSION}"

SRC_URI = "https://downloads.arduino.cc/cores/zephyr/${ARDUINO_CORE_ARCHIVE};sha256sum=${ARDUINO_CORE_SHA256}"

S = "${UNPACKDIR}/ArduinoCore-zephyr"

# The user the core is installed for. The ids are the first free ones of the image: a
# file is owned by the name, which the package manager resolves when it installs it.
inherit useradd

USERADD_PACKAGES = "${PN}"
GROUPADD_PARAM:${PN} = "arduino"
USERADD_PARAM:${PN} = "-g arduino -m -d /home/arduino -s ${base_bindir}/bash arduino"

# Where arduino-cli of the arduino user looks for the core and its tools.
ARDUINO_HOME = "/home/arduino"
ARDUINO_PACKAGES_DIR = "${ARDUINO_HOME}/.arduino15/packages/arduino"

# ARDUINO_ZEPHYR_LOADER is zephyr-<variant>: the variant is the board directory.
ARDUINO_VARIANT = "${@d.getVar('ARDUINO_ZEPHYR_LOADER').replace('zephyr-', '', 1)}"

# The version of the remoteocd recipe.
REMOTEOCD_VERSION = "0.1.1"

do_install() {
    platform=${D}${ARDUINO_PACKAGES_DIR}/hardware/zephyr/${PV}
    install -d ${platform}/firmwares ${platform}/variants

    install -m 0644 ${S}/boards.txt ${S}/platform.txt ${S}/programmers.txt ${platform}/
    install -m 0644 ${S}/firmwares/${ARDUINO_ZEPHYR_LOADER}.elf ${platform}/firmwares/

    # The llext-edk is for compiling: it is most of the variant.
    cp -R --no-preserve=ownership ${S}/variants/${ARDUINO_VARIANT} ${platform}/variants/
    rm -rf ${platform}/variants/${ARDUINO_VARIANT}/llext-edk

    # The platform names remoteocd as the upload tool: arduino-cli runs the one in its
    # tools directory, which is the one of the remoteocd package.
    install -d ${D}${ARDUINO_PACKAGES_DIR}/tools/remoteocd/${REMOTEOCD_VERSION}
    ln -sf ${bindir}/remoteocd ${D}${ARDUINO_PACKAGES_DIR}/tools/remoteocd/${REMOTEOCD_VERSION}/remoteocd

    # arduino-cli writes next to the core: its indexes, and what it installs later.
    chown -R arduino:arduino ${D}${ARDUINO_HOME}
}

FILES:${PN} = "${ARDUINO_HOME}"

RDEPENDS:${PN} += " \
    bash \
    openocd \
    remoteocd \
"

# The loader is firmware for the MCU, not for the CPU of the board.
INSANE_SKIP:${PN} += "already-stripped arch"
INHIBIT_PACKAGE_STRIP = "1"
INHIBIT_PACKAGE_DEBUG_SPLIT = "1"
