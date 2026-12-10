SUMMARY = "Arduino App CLI runner assets"
DESCRIPTION = "Static assets (bricks and models lists, API docs, compose templates, ...) \
shipped in the arduino/app-bricks-py release wheel, installed in the arduino-app-cli \
data directory. PV must match RunnerVersion in arduino-app-cli's config.go."
HOMEPAGE = "https://github.com/arduino/app-bricks-py"
LICENSE = "MPL-2.0"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MPL-2.0;md5=815ca599c9df247a0c7f619bab123dad"

PV = "0.14.0rc3"

# The wheel is a zip: the downloadfilename makes bitbake unpack it.
SRC_URI = "https://github.com/arduino/app-bricks-py/releases/download/bricks%2F${PV}/arduino_app_bricks-${PV}-py3-none-any.whl;downloadfilename=arduino_app_bricks-${PV}.zip;subdir=${BP}"
SRC_URI[sha256sum] = "d58346461bb4dccf4a248972f50ca1cc7b5bded5968fbd1fbd587a26a70403bd"

S = "${UNPACKDIR}/${BP}"

inherit allarch

ARDUINO_APP_CLI_DATA_DIR = "/var/lib/arduino-app-cli"

do_install() {
    install -d ${D}${ARDUINO_APP_CLI_DATA_DIR}/assets
    cp -R --no-preserve=ownership ${S}/arduino/app_bricks/static ${D}${ARDUINO_APP_CLI_DATA_DIR}/assets/${PV}

    # The daemon provisions new assets next to these at runtime: group-writable. The
    # ownership is set by the daemon unit (StateDirectory) when it starts.
    find ${D}${ARDUINO_APP_CLI_DATA_DIR} -type d -exec chmod 2775 {} +
    find ${D}${ARDUINO_APP_CLI_DATA_DIR} -type f -exec chmod 0664 {} +
}

FILES:${PN} = "${ARDUINO_APP_CLI_DATA_DIR}/assets"
