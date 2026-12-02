SUMMARY = "Arduino remoteocd remote OpenOCD debug tool"
DESCRIPTION = "Prebuilt remoteocd binary distributed by Arduino for aarch64 Linux boards."
HOMEPAGE = "https://downloads.arduino.cc/tools/"
# Prebuilt binary without a license file in the archive
LICENSE = "CLOSED"

PV = "0.1.1"

SRC_URI = "https://downloads.arduino.cc/tools/remoteocd-${PV}-linux-arm64.tar.gz"
SRC_URI[sha256sum] = "b810cd57831b29e8bb54a9990166956cc53e43fd0359fcc6fbe462b14c13f464"

S = "${UNPACKDIR}/remoteocd-${PV}-linux-arm64"

COMPATIBLE_HOST = "aarch64.*-linux"

# arduino-cli creates the data directory this tool is installed into
RDEPENDS:${PN} += "arduino-cli"

REMOTEOCD_DIR = "/var/lib/arduino-cli/.arduino15/packages/arduino/tools/remoteocd/${PV}"

do_install() {
    install -d ${D}${REMOTEOCD_DIR}
    install -m 0755 ${S}/remoteocd ${D}${REMOTEOCD_DIR}/remoteocd
}

FILES:${PN} += "${REMOTEOCD_DIR}"
