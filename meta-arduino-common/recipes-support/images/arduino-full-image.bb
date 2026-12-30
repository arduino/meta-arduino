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
    perform_usermod "${IMAGE_ROOTFS}" "--prefix ${IMAGE_ROOTFS} -p '' -a -G audio,sudo,users,plugdev,dialout,video,input,render,adm ${ARDUINO-USER}"
    # These groups are created by the package that needs them (docker, udev-rules-arduino,
    # polkit-group-rule-network, which lets App Lab drive NetworkManager with nmcli),
    # when the image has it.
    for group in docker gpiod network; do
        if grep -q "^$group:" ${IMAGE_ROOTFS}${sysconfdir}/group; then
            perform_usermod "${IMAGE_ROOTFS}" "--prefix ${IMAGE_ROOTFS} -a -G $group ${ARDUINO-USER}"
        fi
    done
}

ROOTFS_POSTPROCESS_COMMAND += "arduino_user_setup"
