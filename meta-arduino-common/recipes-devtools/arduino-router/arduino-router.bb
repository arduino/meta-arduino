SUMMARY = "Arduino Router - MessagePack RPC Router service"
DESCRIPTION = "MessagePack RPC Router that allows RPC calls between multiple \
MessagePack RPC clients connected in a star topology network, where the Router \
is the central node."
HOMEPAGE = "https://github.com/arduino/arduino-router"
LICENSE = "GPL-3.0-or-later"
LIC_FILES_CHKSUM = "file://LICENSE.txt;md5=1ebbd3e34237af26da5dc08a4e440464"

PV = "0.11.0"

SRC_URI = "git://github.com/arduino/arduino-router.git;protocol=https;nobranch=1"
SRCREV = "e25c513d74a0105c020b677a1c9b8228618fb586"

inherit go systemd

# This recipe has no vendor/ dir, so go build fetches missing modules from
# GOPROXY live during do_compile; allow network access for that task since
# bitbake blocks it by default.
do_compile[network] = "1"

# ARDUINO_ROUTER_VERSION is a shell variable set in do_compile from
# "git describe"
ARDUINO_ROUTER_LDFLAGS = "-X 'main.Version=$ARDUINO_ROUTER_VERSION'"

do_compile() {
    cd ${S}
    # Same as upstream: tag with the leading "v" stripped
    ARDUINO_ROUTER_VERSION=$(git describe --tags ${SRCREV} | sed -e 's/^v//')
    [ -n "$ARDUINO_ROUTER_VERSION" ] || bbfatal "git describe failed for ${SRCREV}"
    export CGO_ENABLED=0
    ${GO} build -trimpath -ldflags "${ARDUINO_ROUTER_LDFLAGS}" -o arduino-router .
    ${GO} build -trimpath -ldflags "${ARDUINO_ROUTER_LDFLAGS}" -o arduino-router-cli ./cmd/arduino-router-cli
}

do_rm_work:prepend() {
    if [ -d "${WORKDIR}/build/pkg/mod" ]; then
        bbwarn "Fixing permissions into ${WORKDIR}/build/pkg/mod"
        chmod -R u+w ${WORKDIR}/build/pkg/mod
    fi
}

DEBIAN_DIR = "${S}/debian/arduino-router"

SYSTEMD_SERVICE:${PN} = " \
    arduino-router.service \
    arduino-router-serial.service \
    arduino-router-serial.path \
"

SYSTEMD_AUTO_ENABLE = "enable"

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${S}/arduino-router ${D}${bindir}/arduino-router
    install -m 0755 ${S}/arduino-router-cli ${D}${bindir}/arduino-router-cli

    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${DEBIAN_DIR}/etc/systemd/system/arduino-router.service \
        ${D}${systemd_system_unitdir}/
    install -m 0644 ${DEBIAN_DIR}/etc/systemd/system/arduino-router-serial.service \
        ${D}${systemd_system_unitdir}/
    install -m 0644 ${DEBIAN_DIR}/etc/systemd/system/arduino-router-serial.path \
        ${D}${systemd_system_unitdir}/

    install -d ${D}${libdir}/systemd/system-generators
    install -m 0755 \
        ${DEBIAN_DIR}/usr/lib/systemd/system-generators/systemd-arduino-router.sh \
        ${D}${libdir}/systemd/system-generators/systemd-arduino-router

    install -d ${D}/var/lib/arduino-router/config
    install -m 0644 ${DEBIAN_DIR}/var/lib/arduino-router/config/10-imola.conf \
        ${D}/var/lib/arduino-router/config/
    install -m 0644 ${DEBIAN_DIR}/var/lib/arduino-router/config/10-monza.conf \
        ${D}/var/lib/arduino-router/config/
}

RDEPENDS:${PN} += "socat"

FILES:${PN} += " \
    ${libdir}/systemd/system-generators/systemd-arduino-router \
    /var/lib/arduino-router/ \
"
