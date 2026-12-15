SUMMARY = "Arduino App CLI examples"
DESCRIPTION = "Example Arduino Apps from arduino/app-bricks-examples, installed in the \
arduino-app-cli data directory. PV must match ExamplesVersion in arduino-app-cli's config.go."
HOMEPAGE = "https://github.com/arduino/app-bricks-examples"
LICENSE = "MPL-2.0"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MPL-2.0;md5=815ca599c9df247a0c7f619bab123dad"

PV = "0.13.2"

# SRCREV is the commit of the ${PV} tag
SRC_URI = "git://github.com/arduino/app-bricks-examples.git;protocol=https;nobranch=1"
SRCREV = "92020217272f34b032d7712eff41ddf2e2a896c5"

S = "${UNPACKDIR}/${BB_GIT_DEFAULT_DESTSUFFIX}"

inherit allarch

ARDUINO_APP_CLI_DATA_DIR = "/var/lib/arduino-app-cli"

do_install() {
    install -d ${D}${ARDUINO_APP_CLI_DATA_DIR}/examples
    for entry in core-and-foundational inspirational bricks examples.json; do
        cp -R --no-preserve=ownership ${S}/$entry ${D}${ARDUINO_APP_CLI_DATA_DIR}/examples/
    done

    # Group-writable. The ownership is set by the daemon unit (StateDirectory) when it starts.
    find ${D}${ARDUINO_APP_CLI_DATA_DIR} -type d -exec chmod 2775 {} +
    find ${D}${ARDUINO_APP_CLI_DATA_DIR} -type f -exec chmod 0664 {} +
}

FILES:${PN} = "${ARDUINO_APP_CLI_DATA_DIR}/examples"
