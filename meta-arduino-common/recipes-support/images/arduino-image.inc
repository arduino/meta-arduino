# Setup image features
IMAGE_FEATURES:append = " ssh-server-dropbear"
IMAGE_FEATURES:append = " enable-adbd"

# Necessary to actually start android-tools-adbd, not just install it.
inherit image-adbd

# Install root devicetree and devicetree overlays
CORE_IMAGE_EXTRA_INSTALL += " \
    arduino-device-tree \
"

# Install custom u-boot scripts (mandatory for eMMC / SD Card boot)
CORE_IMAGE_EXTRA_INSTALL += " \
    u-boot-script-arduino \
"

# USB composite gadget (acm / ffs-adb / ncm), driven by /etc/default/usbgx.
# Also ships a drop-in making android-tools-adbd (when installed) attach to the
# ffs.adb function created here instead of composing its own gadget.
CORE_IMAGE_EXTRA_INSTALL += " \
    arduino-usb-gadget \
    libusbgx-config \
"

# Expand rootfs filesystem on first boot to fit media storage
CORE_IMAGE_EXTRA_INSTALL += " \
    expand-rootfs \
"

# Install extra packages (minimal)
CORE_IMAGE_EXTRA_INSTALL += " \
    packagegroup-arduino-bringup \
"

# NetworkManager (from packagegroup-arduino-bringup) manages the network.
# Drop systemd-networkd, recommended by systemd: it manages no interface here,
# and its systemd-networkd-wait-online times out after 2 minutes on every boot.
BAD_RECOMMENDATIONS += "systemd-networkd"

# Install extra packages (extra), comment if too big
CORE_IMAGE_EXTRA_INSTALL += " \
    packagegroup-arduino-bringup-extra \
"

# Privilege escalation and user administration
CORE_IMAGE_EXTRA_INSTALL += " \
    sudo \
"

# Change users and passwords
# echo -n "password" | openssl passwd -6 -stdin
# escape any $ character
inherit extrausers
EXTRA_USERS_PARAMS = "usermod -p '' root;"

# Arduino's 20-gpiod.rules hands /dev/gpiochip* to the gpiod group, which therefore has
# to exist.
EXTRA_USERS_PARAMS += " \
    groupadd -r gpiod; \
"

ARDUINO-USER = "arduino"

# Install GPIO device permissions on supported Qualcomm boards
CORE_IMAGE_EXTRA_INSTALL:append:monza = " udev-rules-arduino"
CORE_IMAGE_EXTRA_INSTALL:append:imola = " udev-rules-arduino"

# The arduino user is created by the packages that need it (arduino-core-minimal), so an
# image has it only when it installs one of them. The groups, the empty password and the
# home permissions are the policy of the image: they are set on the user if it is there.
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

# /etc/buildinfo identifies the build: BUILD_ID=<YYYYMMDD>-<os-release BUILD_ID>
write_buildinfo() {
    build_id=$(sed -n 's/^BUILD_ID=//p' ${IMAGE_ROOTFS}${sysconfdir}/os-release | tr -d '"')
    if [ -z "$build_id" ]; then
        bbnote "BUILD_ID not found in ${sysconfdir}/os-release, skipping ${sysconfdir}/buildinfo"
        return
    fi

    printf 'BUILD_ID=%s-%s\n' "${DATE}" "$build_id" > ${IMAGE_ROOTFS}${sysconfdir}/buildinfo
}

ROOTFS_POSTPROCESS_COMMAND += "write_buildinfo"

fakeroot add_custom_sudoers () {
    # Enable sudo group for arduino user
    install -d -m 0755 ${IMAGE_ROOTFS}${sysconfdir}/sudoers.d
    printf '%%sudo\tALL=(ALL:ALL) ALL\n' > ${IMAGE_ROOTFS}${sysconfdir}/sudoers.d/sudo-group
    chmod 0440 ${IMAGE_ROOTFS}${sysconfdir}/sudoers.d/sudo-group
}

IMAGE_PREPROCESS_COMMAND += "add_custom_sudoers"
