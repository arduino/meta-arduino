SUMMARY = "Arduino App CLI command line tool"
DESCRIPTION = "arduino-app-cli is a command line tool running on Arduino UNO Q boards that manages and runs Arduino Apps, provides a HTTP daemon mode to expose RestFul APIs, and auto-updates itself and other components."
HOMEPAGE = "https://github.com/arduino/arduino-app-cli"
LICENSE = "GPL-3.0-or-later"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/GPL-3.0-or-later;md5=1c76c4cc354acaac30ed4d5eefea7245"

PV = "0.15.0~rc3+git"

SRC_URI = "git://github.com/arduino/arduino-app-cli.git;nobranch=1;protocol=https"
SRCREV = "c2c69229c9d61ee0ff34462386276392460e2e15"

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

# Separate packages for the static assets and examples (downloaded at build
# time with the upstream Taskfile), so either can be installed/left out
# independently of the CLI binary and of each other.
# The versions to fetch are pinned upstream in Taskfile.yml.
PACKAGES =+ "${PN}-assets ${PN}-examples"

SUMMARY:${PN}-assets = "Arduino App CLI runner assets"
DESCRIPTION:${PN}-assets = "Static assets (docs, compose templates, ...) installed in the arduino-app-cli data directory."
RDEPENDS:${PN}-assets = "${PN}"

SUMMARY:${PN}-examples = "Arduino App CLI examples"
DESCRIPTION:${PN}-examples = "Example Arduino Apps installed in the arduino-app-cli data directory."
RDEPENDS:${PN}-examples = "${PN}"

ARDUINO_APP_CLI_DATA_DIR = "/var/lib/arduino-app-cli"

ASSETS_DIR = "${WORKDIR}/assets"
EXAMPLES_DIR = "${WORKDIR}/examples"

FILES:${PN}-assets = "${ARDUINO_APP_CLI_DATA_DIR}/assets"
FILES:${PN}-examples = "${ARDUINO_APP_CLI_DATA_DIR}/examples"
FILES:${PN} += "${ARDUINO_APP_CLI_DATA_DIR}"

# Group owning the arduino-app-cli data directory. The GID must match
# ARDUINO-GID in arduino-image.inc, which also creates this group.
USERADD_PACKAGES = "${PN}"
GROUPADD_PARAM:${PN} = "-g 1001 arduino"

# ARDUINO_APP_CLI_VERSION is a shell variable set in go_do_compile from
# "git describe" (reported by "arduino-app-cli version")
ARDUINO_APP_CLI_LDFLAGS = "-X 'main.Version=$ARDUINO_APP_CLI_VERSION'"

GO_INSTALL = " \
    ${GO} build -trimpath -ldflags \"${ARDUINO_APP_CLI_LDFLAGS}\" -o arduino-app-cli ./cmd/arduino-app-cli/main.go && \
    ${GO} build -trimpath -ldflags \"${ARDUINO_APP_CLI_LDFLAGS}\" -tags immutableos -o arduino-app-cli-immutable ./cmd/arduino-app-cli/main.go \
"

# go.mod requires go 1.27.3, newer than the oe-core toolchain: let go fetch
# it from GOPROXY during do_compile (network is already enabled there).
export GOTOOLCHAIN = "go1.27.3"
# oe-core's go does not install $GOROOT/go.env, so GOSUMDB defaults to empty
# and go refuses to verify the downloaded toolchain ("missing GOSUMDB").
export GOSUMDB = "sum.golang.org"

# The go-cross wrapper forces the target GOOS/GOARCH, so host-side helpers
# must be run with the native toolchain. task (a go.mod tool dependency)
# spawns "go run" itself, so the native go must also come first in PATH.
DEPENDS += "go-native"
HOST_GO_TASK = "PATH=${STAGING_BINDIR_NATIVE}:$PATH GOOS=${BUILD_GOOS} GOARCH=${BUILD_GOARCH} GOARM= GOROOT=${STAGING_LIBDIR_NATIVE}/go GOTOOLDIR= ${STAGING_BINDIR_NATIVE}/go tool task"

# This recipe has no vendor/ dir, so go build fetches missing modules from
# GOPROXY live during do_compile; allow network access for that task since
# bitbake blocks it by default. The assets and examples are downloaded there too.
do_compile[network] = "1"
do_compile[cleandirs] += " ${ASSETS_DIR} ${EXAMPLES_DIR}"

do_rm_work:prepend() {
    if [ -d "${WORKDIR}/build/pkg/mod" ]; then
        bbwarn "Fixing permissions into ${WORKDIR}/build/pkg/mod"
        chmod -R u+w ${WORKDIR}/build/pkg/mod
    fi
}

# Override do_compile to use GO_INSTALL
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
    ${GO_INSTALL}
}

# Assets and examples only ship in the target packages
go_do_compile:append:class-target() {
    ${HOST_GO_TASK} download-runner-assets DEST=${ASSETS_DIR}
    # download-examples extracts into <DEST>/examples
    ${HOST_GO_TASK} download-examples DEST=${WORKDIR}
}

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${S}/arduino-app-cli ${D}${bindir}/arduino-app-cli
    install -m 0755 ${S}/arduino-app-cli-immutable ${D}${bindir}/arduino-app-cli-immutable
}

do_install:append:class-target() {
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/arduino-app-cli.service ${D}${systemd_system_unitdir}/

    install -d ${D}${ARDUINO_APP_CLI_DATA_DIR}
    cp -R --no-preserve=ownership ${ASSETS_DIR} ${D}${ARDUINO_APP_CLI_DATA_DIR}/
    cp -R --no-preserve=ownership ${EXAMPLES_DIR} ${D}${ARDUINO_APP_CLI_DATA_DIR}/

    # 775 root:arduino with the setgid bit, so new files inherit the group
    chown root:arduino ${D}${ARDUINO_APP_CLI_DATA_DIR}
    chmod 2775 ${D}${ARDUINO_APP_CLI_DATA_DIR}
    for dir in assets examples; do
        chown -R root:arduino ${D}${ARDUINO_APP_CLI_DATA_DIR}/$dir
        find ${D}${ARDUINO_APP_CLI_DATA_DIR}/$dir -type d -exec chmod 2775 {} +
        find ${D}${ARDUINO_APP_CLI_DATA_DIR}/$dir -type f -exec chmod u=rwX,g=rwX,o=rX {} +
    done
}

RDEPENDS:${PN} += " \
    arduino-router \
    arduino-cli \
    openocd \
    remoteocd \
"

# Not strictly necessary for now
RDEPENDS:${PN} += " arduino-cloud-connector"
