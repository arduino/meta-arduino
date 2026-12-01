# SPDX-FileCopyrightText: Copyright (C) Arduino s.r.l. and/or its affiliated companies
#
# SPDX-License-Identifier: BSD-3-Clause

INSTALL_PATH=$(dirname "$(readlink -f $0)")/..

# gpiochip index of the SoC TLMM, which drives the MCU SWD/NRST lines
GPIOCHIP=$(gpiodetect | sed -n 's/^gpiochip\([0-9]*\) \[f100000\.pinctrl\].*/\1/p')

openocd_run() {
	$INSTALL_PATH/bin/openocd -d2 -s ${INSTALL_PATH} \
		${GPIOCHIP:+-c "set GPIOCHIP $GPIOCHIP"} -f openocd_gpiod.cfg "$@"
}
