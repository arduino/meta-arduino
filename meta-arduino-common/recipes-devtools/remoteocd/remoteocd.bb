SUMMARY = "remoteocd, the OpenOCD upload tool of the Arduino Zephyr cores"
DESCRIPTION = "Flashes the MCU of an Arduino board with OpenOCD: on the board itself, \
or through adb or ssh from a host. The Arduino Zephyr cores call it as their upload tool."
HOMEPAGE = "https://github.com/arduino/remoteocd"
LICENSE = "GPL-3.0-or-later"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/GPL-3.0-or-later;md5=1c76c4cc354acaac30ed4d5eefea7245"

PV = "0.1.1"

SRC_URI = "git://github.com/arduino/remoteocd.git;nobranch=1;protocol=https"
SRCREV = "7109bed7d4f138795d7a5c07c0b9d292fd81d77d"

inherit go

GO_INSTALL = "${GO} build -trimpath -ldflags '-X main.Version=${PV}' -o remoteocd ."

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

# Override do_compile to use GO_INSTALL
python do_compile() {
    import os
    bb.build.exec_func('go_do_compile', d)
}

go_do_compile() {
    cd ${S}
    export CGO_ENABLED=0
    ${GO_INSTALL}
}

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${S}/remoteocd ${D}${bindir}/remoteocd
}

# Locally on the board it runs the OpenOCD installed in /opt/openocd.
RDEPENDS:${PN} += "openocd"
