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

# gpio group and udev permissions on /dev/gpiochipN
CORE_IMAGE_EXTRA_INSTALL += " \
    arduino-gpio-group \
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

# Create the arduino system user (UID/GID assigned by the system, not fixed)
# with its home directory. The arduino group is also created by arduino-app-cli
# when installed, hence groupadd -f (no error if it exists).
EXTRA_USERS_PARAMS += " \
    groupadd -f arduino; \
    useradd -m -g arduino -p '' -G audio,sudo,users,plugdev -d /home/arduino -s /bin/bash arduino; \
    usermod -aG adm,dialout,video,render,input,gpio arduino; \
"

fakeroot add_custom_sudoers () {
    # Enable sudo group
    install -d -m 0755 ${IMAGE_ROOTFS}${sysconfdir}/sudoers.d
    printf '%%sudo\tALL=(ALL:ALL) ALL\n' > ${IMAGE_ROOTFS}${sysconfdir}/sudoers.d/sudo-group
    chmod 0440 ${IMAGE_ROOTFS}${sysconfdir}/sudoers.d/sudo-group
}

# Default arduino-cli data directory for login shells of the arduino user
add_arduino_cli_env () {
    install -d -m 0755 ${IMAGE_ROOTFS}${sysconfdir}/profile.d
    printf 'export ARDUINO_CLI_DATA_DIR=/var/lib/arduino-cli/.arduino15\n' > ${IMAGE_ROOTFS}${sysconfdir}/profile.d/arduino-cli.sh
    chmod 0644 ${IMAGE_ROOTFS}${sysconfdir}/profile.d/arduino-cli.sh
}

IMAGE_PREPROCESS_COMMAND += "add_custom_sudoers add_arduino_cli_env"
