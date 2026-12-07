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

ARDUINO-USER = "arduino"
ARDUINO-UID = "1001"
ARDUINO-GID = "1001"

# Create arduino user and add to groups. libgpiod's 90-gpio.rules hands
# /dev/gpiochip* to the gpio group, which therefore has to exist. The arduino
# group is also created by arduino-app-cli when installed, hence groupadd -f.
EXTRA_USERS_PARAMS += " \
    groupadd -r gpio; \
    groupadd -f -g ${ARDUINO-GID} ${ARDUINO-USER}; \
    useradd -u ${ARDUINO-UID} -g ${ARDUINO-GID} -p '' -G audio,sudo,users,plugdev,gpio,dialout,video,input,render,adm -d /home/${ARDUINO-USER} -r -s ${base_bindir}/bash ${ARDUINO-USER}; \
"

# GPIO udev rules for the gpio group created above (from meta-arduino-qcom)
CORE_IMAGE_EXTRA_INSTALL:append:monza = " udev-rules-arduino"
CORE_IMAGE_EXTRA_INSTALL:append:imola = " udev-rules-arduino"

# Create home directory for arduino user and set permissions
create_arduino_home() {
    mkdir -p ${IMAGE_ROOTFS}/home/${ARDUINO-USER}/.arduino15
    chown -R ${ARDUINO-UID}:${ARDUINO-GID} ${IMAGE_ROOTFS}/home/${ARDUINO-USER}
    # setgid so files created later in the data dir inherit the arduino group
    chmod g+s ${IMAGE_ROOTFS}/home/${ARDUINO-USER}/.arduino15
}

ROOTFS_POSTPROCESS_COMMAND += "create_arduino_home"

fakeroot add_custom_sudoers () {
    # Enable sudo group for arduino user
    install -d -m 0755 ${IMAGE_ROOTFS}${sysconfdir}/sudoers.d
    printf '%%sudo\tALL=(ALL:ALL) ALL\n' > ${IMAGE_ROOTFS}${sysconfdir}/sudoers.d/sudo-group
    chmod 0440 ${IMAGE_ROOTFS}${sysconfdir}/sudoers.d/sudo-group
}

IMAGE_PREPROCESS_COMMAND += "add_custom_sudoers"
