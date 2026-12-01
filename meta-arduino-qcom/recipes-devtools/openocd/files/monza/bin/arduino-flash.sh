#!/bin/sh

# SPDX-FileCopyrightText: Copyright (C) Arduino s.r.l. and/or its affiliated companies
#
# SPDX-License-Identifier: BSD-3-Clause

. "$(dirname "$(readlink -f $0)")/arduino-common.sh"

if [ $# -eq 2 ] ; then
	ZEPHYR=$1
	SKETCH=$2
elif [ $# -eq 1 ] ; then
	SKETCH=$1
else
	echo "Usage: $0 [zephyr.elf] sketch.elf-zsk.bin"
	exit 1
fi

CMDS="reset_config srst_only srst_push_pull; init; reset; halt; flash info 0"
if [ -z "$ZEPHYR" ] ; then
	echo
	echo WARNING: Only flashing the sketch, not the Zephyr core
	echo
else
	CMDS="$CMDS; flash write_image erase $ZEPHYR"
fi
CMDS="$CMDS; flash write_image erase $SKETCH 0x80F0000 bin; reset; shutdown"

openocd_run -c "$CMDS"
