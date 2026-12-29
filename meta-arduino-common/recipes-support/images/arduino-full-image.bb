DESCRIPTION = "Arduino full system image that includes docker, weston, \
multimedia packages (VPU and GPU), and the Arduino App CLI orchestrator."

LICENSE = "MIT"

require recipes-support/images/arduino-container-image.bb

# Everything App Lab needs on the board (App CLI orchestrator and its configuration helpers)
CORE_IMAGE_EXTRA_INSTALL += " \
    packagegroup-arduino-applab \
"
