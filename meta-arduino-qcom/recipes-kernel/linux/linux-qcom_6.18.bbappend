FILESEXTRAPATHS:prepend := "${THISDIR}/linux-qcom-6.18:"

SRC_URI:append:ventuno-q = " \
    file://0013-dt-bindings-leds-nxp-pca963x-Fix-reg-maximum-for-pca.patch \
"
