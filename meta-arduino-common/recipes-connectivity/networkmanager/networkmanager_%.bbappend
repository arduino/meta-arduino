FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

SRC_URI:append = " \
    file://NetworkManager.conf \
    file://10-allow-any-user.conf \
"

do_install:append() {
    install -Dm 0644 ${WORKDIR}/sources/NetworkManager.conf ${D}${sysconfdir}/NetworkManager/NetworkManager.conf
    install -Dm 0644 ${WORKDIR}/sources/10-allow-any-user.conf ${D}${sysconfdir}/NetworkManager/conf.d/10-allow-any-user.conf
}
