require ${THISDIR}/arduino-multimedia-image-qcom.inc

# Advertise the board serial number over mDNS (Avahi)
CORE_IMAGE_EXTRA_INSTALL:append = " arduino-avahi-serial"
