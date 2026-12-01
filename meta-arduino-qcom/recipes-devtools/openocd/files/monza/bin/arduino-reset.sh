#!/bin/sh

# SPDX-FileCopyrightText: Copyright (C) Arduino s.r.l. and/or its affiliated companies
#
# SPDX-License-Identifier: BSD-3-Clause

. "$(dirname "$(readlink -f $0)")/arduino-common.sh"

openocd_run -c "reset_config srst_only srst_push_pull; init; reset; shutdown"
