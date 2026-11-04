/*
 * Copyright (C) 2026 Navotpala Tech (Bliss Co-Labs Inc.)
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Navotpala-Commercial
 * Part of retro-style (vendor/retro-style). Licensed under the GNU Affero General Public
 * License v3.0, or under a commercial license from Navotpala Tech (info@navotpala.tech).
 * See LICENSE and LICENSE_COMMERCIAL in vendor/retro-style.
 */

package com.android.systemui.shade.shared.model

/**
 * Where the floating Dual Shade panels open on wide screens, from [RetroUiApplied].
 *
 * `anchor=bottom_end` opens them above a bottom tray (tablet system bar) instead of under the top
 * status bar.
 */
object ShadePanelAnchor {
    val isBottom: Boolean by lazy { RetroUiApplied["anchor"] == "bottom_end" }
}
