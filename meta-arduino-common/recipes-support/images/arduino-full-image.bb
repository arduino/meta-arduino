DESCRIPTION = "Arduino full system image that includes docker, weston, \
multimedia packages (VPU and GPU), and the Arduino App CLI orchestrator."

LICENSE = "MIT"

require recipes-support/images/arduino-container-image.bb

# Everything App Lab needs on the board (App CLI orchestrator and its configuration helpers)
CORE_IMAGE_EXTRA_INSTALL += " \
    packagegroup-arduino-applab \
"

ARDUINO-USER = "arduino"

# The arduino user is created by arduino-core-minimal, which packagegroup-arduino-applab
# pulls in, so only this image has it. The groups and the empty password are the policy of
# the image, so they are set here and not in arduino-image.inc, shared with images that
# have no such user.
arduino_user_setup() {
    if ! grep -q '^${ARDUINO-USER}:' ${IMAGE_ROOTFS}${sysconfdir}/passwd; then
        return
    fi

    export PSEUDO="${FAKEROOTENV} ${STAGING_DIR_NATIVE}${bindir}/pseudo"
    perform_usermod "${IMAGE_ROOTFS}" "--prefix ${IMAGE_ROOTFS} -p '' -a -G audio,sudo,users,plugdev,gpiod,dialout,video,input,render,adm ${ARDUINO-USER}"
    # The docker group is created by the docker package, when the image has it.
    if grep -q '^docker:' ${IMAGE_ROOTFS}${sysconfdir}/group; then
        perform_usermod "${IMAGE_ROOTFS}" "--prefix ${IMAGE_ROOTFS} -a -G docker ${ARDUINO-USER}"
    fi
}

ROOTFS_POSTPROCESS_COMMAND += "arduino_user_setup"
