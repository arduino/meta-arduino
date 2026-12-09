SUMMARY = "Arduino App CLI command line tool"
DESCRIPTION = "arduino-app-cli is a command line tool running on Arduino UNO Q boards that manages and runs Arduino Apps, provides a HTTP daemon mode to expose RestFul APIs, and auto-updates itself and other components."
HOMEPAGE = "https://github.com/arduino/arduino-app-cli"
LICENSE = "GPL-3.0-or-later"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/GPL-3.0-or-later;md5=1c76c4cc354acaac30ed4d5eefea7245"

PV = "0.15.0~rc3"

SRC_URI = "git://github.com/arduino/arduino-app-cli.git;nobranch=1;protocol=https"
# v0.15.0-rc.3
SRCREV = "0c602339239d67517e53462d736687fb5f02174e"

inherit go useradd systemd

BBCLASSEXTEND = "native"

FILESEXTRAPATHS:prepend := "${THISDIR}:"
SRC_URI += "file://arduino-app-cli.service"

# Separate package for the systemd service, so the daemon can be pulled in
# (or left out) independently of the arduino-app-cli binary/library package.
PACKAGES =+ "${PN}-daemon"

SUMMARY:${PN}-daemon = "Arduino App CLI daemon systemd service"
RDEPENDS:${PN}-daemon = "${PN}"

SYSTEMD_PACKAGES = "${PN}-daemon"
SYSTEMD_SERVICE:${PN}-daemon = "arduino-app-cli.service"
SYSTEMD_AUTO_ENABLE:${PN}-daemon = "enable"

FILES:${PN}-daemon += "${systemd_system_unitdir}/arduino-app-cli.service"

ARDUINO_APP_CLI_DATA_DIR = "/var/lib/arduino-app-cli"

FILES:${PN} += "${ARDUINO_APP_CLI_DATA_DIR}"

# Group owning the arduino-app-cli data directory. The GID must match
# ARDUINO-GID in arduino-image.inc, which also creates this group.
USERADD_PACKAGES = "${PN}"
GROUPADD_PARAM:${PN} = "-g 1001 arduino"

# ARDUINO_APP_CLI_VERSION is a shell variable set in go_do_compile from
# "git describe" (reported by "arduino-app-cli version")
ARDUINO_APP_CLI_LDFLAGS = "-X 'main.Version=$ARDUINO_APP_CLI_VERSION'"

# go.mod requires go 1.27.3, newer than the oe-core toolchain: let go fetch
# it from GOPROXY during do_compile (network is already enabled there).
export GOTOOLCHAIN = "go1.27.3"
# oe-core's go does not install $GOROOT/go.env, so GOSUMDB defaults to empty
# and go refuses to verify the downloaded toolchain ("missing GOSUMDB").
export GOSUMDB = "sum.golang.org"

# This recipe has no vendor/ dir, so go build fetches missing modules from
# GOPROXY live during do_compile; allow network access for that task since
# bitbake blocks it by default.
do_compile[network] = "1"

do_rm_work:prepend() {
    if [ -d "${WORKDIR}/build/pkg/mod" ]; then
        bbwarn "Fixing permissions into ${WORKDIR}/build/pkg/mod"
        chmod -R u+w ${WORKDIR}/build/pkg/mod
    fi
}

# Override do_compile to build only the arduino-app-cli binary
python do_compile() {
    import os
    bb.build.exec_func('go_do_compile', d)
}

go_do_compile() {
    cd ${S}
    # Same as upstream: tag with the leading "v" stripped
    ARDUINO_APP_CLI_VERSION=$(git describe --tags ${SRCREV} | sed -e 's/^v//')
    [ -n "$ARDUINO_APP_CLI_VERSION" ] || bbfatal "git describe failed for ${SRCREV}"
    export CGO_ENABLED=0
    # Invoked directly (not via a variable) so the shell honours the quotes
    # around -ldflags instead of word-splitting them
    ${GO} build -trimpath -ldflags "${ARDUINO_APP_CLI_LDFLAGS}" -tags immutableos \
        -o arduino-app-cli ./cmd/arduino-app-cli/main.go
}

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${S}/arduino-app-cli ${D}${bindir}/arduino-app-cli
}

do_install:append:class-target() {
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/arduino-app-cli.service ${D}${systemd_system_unitdir}/

    install -d ${D}${ARDUINO_APP_CLI_DATA_DIR}

    # 775 root:arduino with the setgid bit, so new files inherit the group
    chown root:arduino ${D}${ARDUINO_APP_CLI_DATA_DIR}
    chmod 2775 ${D}${ARDUINO_APP_CLI_DATA_DIR}
}

RDEPENDS:${PN} += " \
    arduino-router \
    arduino-cli \
    openocd \
    remoteocd \
"

# Not strictly necessary for now
#RDEPENDS:${PN} += " arduino-cloud-connector"
