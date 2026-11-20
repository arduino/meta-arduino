FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

SRC_URI:append:imola = " file://imola.cfg"
SRC_URI:append:monza = " file://monza.cfg \
    file://0001-misc-fastrpc-remove-dead-context-drain-in-fastrpc_us.patch \
    file://0002-misc-fastrpc-drop-the-DSP-response-reference-on-chan.patch \
    file://0003-misc-fastrpc-fix-context-leak-and-hang-on-signal-int.patch \
"
