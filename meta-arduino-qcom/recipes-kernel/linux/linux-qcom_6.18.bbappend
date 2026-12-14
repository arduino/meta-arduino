FILESEXTRAPATHS:prepend := "${THISDIR}/linux-qcom-6.18:"

SRC_URI:append:ventuno-q = " \
    file://0013-dt-bindings-leds-nxp-pca963x-Fix-reg-maximum-for-pca.patch \
    file://0014-dt-bindings-leds-nxp-pca963x-Add-multicolor-LED-supp.patch \
    file://0015-leds-pca963x-Add-multicolor-LED-class-support.patch \
    file://0016-arm64-dts-qcom-monaco-arduino-monza-microcontroller-.patch \
"
