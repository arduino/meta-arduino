SUMMARY = "Arduino App CLI command line tool"
DESCRIPTION = "arduino-app-cli is a command line tool running on Arduino UNO Q boards that manages and runs Arduino Apps, provides a HTTP daemon mode to expose RestFul APIs, and auto-updates itself and other components."
HOMEPAGE = "https://github.com/arduino/arduino-app-cli"
LICENSE = "GPL-3.0-or-later"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/GPL-3.0-or-later;md5=1c76c4cc354acaac30ed4d5eefea7245"

PV = "0.15.0"

SRC_URI = "git://github.com/arduino/arduino-app-cli.git;nobranch=1;protocol=https"
# v0.15.0
SRCREV = "aed47a84b7b6d835bc6ddde5d2036f7a9b4eb942"

inherit go systemd

BBCLASSEXTEND = "native"

SRC_URI += " \
    file://arduino-app-cli.service \
    file://arduino-avahi-serial.service \
    file://arduino-avahi-serial.sh \
    file://arduino.service \
"
SRC_URI:append:class-target = " \
    file://arduino-passwd \
    file://arduino-set-keyboard-layout \
    file://sudoers-arduino-hostname \
    file://sudoers-arduino-keyboard \
    file://sudoers-arduino-passwd \
"

# Separate packages for the systemd service, so the daemon can be pulled in
# (or left out) independently of the arduino-app-cli binary, and for the avahi
# mDNS advertisement, which is only configuration and not part of the daemon.
PACKAGES =+ "${PN}-daemon ${PN}-avahi"

SUMMARY:${PN}-daemon = "Arduino App CLI daemon systemd service"
# arduino-core-minimal creates the arduino user the service runs as.
RDEPENDS:${PN}-daemon = "${PN} arduino-core-minimal"

SUMMARY:${PN}-avahi = "Arduino App CLI mDNS service advertisement for avahi"
RDEPENDS:${PN}-avahi = "avahi-daemon"

SYSTEMD_PACKAGES = "${PN}-daemon ${PN}-avahi"
SYSTEMD_SERVICE:${PN}-daemon = "arduino-app-cli.service"
SYSTEMD_SERVICE:${PN}-avahi = "arduino-avahi-serial.service"
SYSTEMD_AUTO_ENABLE = "enable"

FILES:${PN}-daemon += "${systemd_system_unitdir}/arduino-app-cli.service"

FILES:${PN}-avahi += " \
    ${systemd_system_unitdir}/arduino-avahi-serial.service \
    ${bindir}/arduino-avahi-serial.sh \
    ${sysconfdir}/avahi/services/arduino.service \
"
CONFFILES:${PN}-avahi = "${sysconfdir}/avahi/services/arduino.service"

# The immutableos tag builds the cli for an image that defines its own packages and
# system: the apt/platform updater and the Debian-only system commands are left out.
GO_INSTALL = "-tags immutableos -o arduino-app-cli ./cmd/arduino-app-cli/main.go"

# This recipe has no vendor/ dir, so go build fetches missing modules from
# GOPROXY live during do_compile; allow network access for that task since
# bitbake blocks it by default.
do_compile[network] = "1"

# go.mod requires go 1.27.3, newer than the go of oe-core wrynose (1.26): let go fetch
# the toolchain from GOPROXY during do_compile. oe-core does not install $GOROOT/go.env,
# so GOSUMDB has to be set for go to verify the downloaded toolchain.
export GOTOOLCHAIN = "go1.27.3"
export GOSUMDB = "sum.golang.org"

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
    version=$(git describe --tags ${SRCREV} | sed -e 's/^v//')
    [ -n "$version" ] || bbfatal "git describe failed for ${SRCREV}"
    export CGO_ENABLED=0
    ${GO} build -trimpath -ldflags "-X 'main.Version=$version'" ${GO_INSTALL}
}

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${S}/arduino-app-cli ${D}${bindir}/arduino-app-cli
}

do_install:append:class-target() {
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/arduino-app-cli.service ${D}${systemd_system_unitdir}/
    install -m 0644 ${UNPACKDIR}/arduino-avahi-serial.service ${D}${systemd_system_unitdir}/

    install -d ${D}${sysconfdir}/avahi/services
    install -m 0644 ${UNPACKDIR}/arduino.service ${D}${sysconfdir}/avahi/services/

    install -d ${D}${bindir} ${D}${prefix}/local/bin
    install -d -m 0750 ${D}${sysconfdir}/sudoers.d
    install -m 0755 ${UNPACKDIR}/arduino-avahi-serial.sh ${D}${bindir}/
    install -m 0755 ${UNPACKDIR}/arduino-passwd ${D}${bindir}/
    install -m 0755 ${UNPACKDIR}/arduino-set-keyboard-layout ${D}${prefix}/local/bin/
    install -m 0440 ${UNPACKDIR}/sudoers-arduino-hostname ${D}${sysconfdir}/sudoers.d/zz-arduino-hostname
    install -m 0440 ${UNPACKDIR}/sudoers-arduino-keyboard ${D}${sysconfdir}/sudoers.d/zz-arduino-keyboard
    install -m 0440 ${UNPACKDIR}/sudoers-arduino-passwd ${D}${sysconfdir}/sudoers.d/zz-arduino-passwd
}

FILES:${PN}:append:class-target = " \
    ${bindir}/arduino-passwd \
    ${prefix}/local/bin/arduino-set-keyboard-layout \
    ${sysconfdir}/sudoers.d/zz-arduino-hostname \
    ${sysconfdir}/sudoers.d/zz-arduino-keyboard \
    ${sysconfdir}/sudoers.d/zz-arduino-passwd \
"

RDEPENDS:${PN} += " \
    arduino-router \
    openocd \
"

# The platform it uploads with and the arduino user it runs as.
RDEPENDS:${PN}:append = " arduino-core-minimal"
RDEPENDS:${PN}:append:class-target = " bash kbd kbd-keymaps shadow sudo systemd systemd-vconsole-setup"

# Not strictly necessary for now
#RDEPENDS:${PN} += " arduino-cloud-connector"
