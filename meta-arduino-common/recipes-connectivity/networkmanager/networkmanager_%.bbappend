FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

SRC_URI:append = " \
    file://NetworkManager.conf \
    file://00-arduino-networkmanager.rules \
"

do_install:append() {
    install -Dm 0644 ${WORKDIR}/sources/NetworkManager.conf ${D}${sysconfdir}/NetworkManager/NetworkManager.conf
    # Only members of the arduino group may manage the network.
    install -Dm 0644 ${WORKDIR}/sources/00-arduino-networkmanager.rules ${D}${datadir}/polkit-1/rules.d/00-arduino-networkmanager.rules
}
