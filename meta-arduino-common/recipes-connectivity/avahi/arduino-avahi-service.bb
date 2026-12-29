SUMMARY = "mDNS advertisement of the Arduino board for App Lab"
DESCRIPTION = "Advertises the board as an _arduino._tcp service through avahi, with its \
serial number, so that App Lab finds it on the network. The service file is generated at \
every boot from a template, because the serial number is read from the board."
SECTION = "console/utils"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = " \
    file://arduino-avahi-service \
    file://arduino-avahi-service.service \
"

S = "${UNPACKDIR}"

inherit systemd

# What the board is, as the discovery of App Lab matches it: the board id is the last
# field of the machine FQBN (unoq, ventunoq) and the product id is set in the machine
# configuration. Without them the board is not recognised.
ARDUINO_AVAHI_BOARD ??= "${@(d.getVar('ARDUINO_FQBN') or '').split(':')[-1]}"
ARDUINO_AVAHI_VID ??= "0x2341"
ARDUINO_AVAHI_PID ??= ""
ARDUINO_AVAHI_DISTRO_VERSION ??= "0.1"

PACKAGE_ARCH = "${MACHINE_ARCH}"

SYSTEMD_PACKAGES = "${PN}"
SYSTEMD_SERVICE:${PN} = "arduino-avahi-service.service"
SYSTEMD_AUTO_ENABLE = "enable"

do_configure[noexec] = "1"

python do_compile() {
    for var in ('ARDUINO_AVAHI_BOARD', 'ARDUINO_AVAHI_PID'):
        if not d.getVar(var):
            bb.warn('%s is not set for machine %s: App Lab will not recognise the board' % (var, d.getVar('MACHINE')))
}

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${UNPACKDIR}/arduino-avahi-service ${D}${bindir}/

    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${UNPACKDIR}/arduino-avahi-service.service ${D}${systemd_system_unitdir}/

    install -d ${D}${datadir}/${BPN}
    cat >${D}${datadir}/${BPN}/arduino.service.in <<TEMPLATE
<?xml version="1.0" standalone='no'?>
<!DOCTYPE service-group SYSTEM "avahi-service.dtd">
<service-group>
<name replace-wildcards="yes">%h</name>
<service>
<type>_arduino._tcp</type>
<port>80</port>
<txt-record>board=${ARDUINO_AVAHI_BOARD}</txt-record>
<txt-record>vid=${ARDUINO_AVAHI_VID}</txt-record>
<txt-record>pid=${ARDUINO_AVAHI_PID}</txt-record>
<txt-record>vid.0=${ARDUINO_AVAHI_VID}</txt-record>
<txt-record>pid.0=${ARDUINO_AVAHI_PID}</txt-record>
<txt-record>distro_version=${ARDUINO_AVAHI_DISTRO_VERSION}</txt-record>
<txt-record>ssh_upload=no</txt-record>
<txt-record>tcp_check=no</txt-record>
<txt-record>auth_upload=yes</txt-record>
<txt-record>serial_number=@SERIAL@</txt-record>
</service>
</service-group>
TEMPLATE
}

# The service file itself is written at boot.
FILES:${PN} += "${datadir}/${BPN}"
RDEPENDS:${PN} = "avahi-daemon"
