/*
 * Copyright (C) 2026 Navotpala Tech (Bliss Co-Labs Inc.)
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Navotpala-Commercial
 * Part of retro-style (vendor/retro-style). Licensed under the GNU Affero General Public
 * License v3.0, or under a commercial license from Navotpala Tech (info@navotpala.tech).
 * See LICENSE and LICENSE_COMMERCIAL in vendor/retro-style.
 */

package com.android.systemui.shade.shared.model

import android.graphics.Color

/**
 * The UI style SystemUI's shade panels are drawn in, from [RetroUiApplied].
 *
 * `style=kitkat` swaps the Quick Settings grid for KitKat tablet rows and uses Holo panel colors;
 * `variant` picks `holo_unified` (navy) or `kitkat_stock` (black). A theme pack or UI Style prefs
 * may set `panel_color` (any skin), blur keys, dialog/window keys, and `accent` (KitKat clock).
 */
object RetroUiStyle {
    val isKitKat: Boolean by lazy { RetroUiApplied["style"] == "kitkat" }

    /** Panel background the theme pack / UI Style sets, or null for the skin's own. */
    val panelColor: Int? by lazy { color(RetroUiApplied["panel_color"]) }

    /** Panel background (ARGB) for the KitKat style. */
    val kitKatPanelColor: Int by lazy {
        panelColor
            ?: if (RetroUiApplied["variant"] == "holo_unified") 0xCC1A1F2E.toInt()
            else 0xF0000000.toInt()
    }

    /** Localized panel blur from UI Style / Glass pack defaults. */
    val panelBlur: Boolean by lazy { RetroUiApplied["panel_blur"] == "1" }

    /** Panel blur radius in dp (default 25). */
    val panelBlurRadiusDp: Int by lazy {
        RetroUiApplied["panel_blur_radius"]?.toIntOrNull()?.takeIf { it >= 0 } ?: 25
    }

    /** System dialog surface alpha 0–255, or packed ARGB when the value looks like a color. */
    val dialogAlpha: Int? by lazy { alphaOrColor(RetroUiApplied["dialog_alpha"]) }

    val dialogBlurRadiusDp: Int? by lazy {
        RetroUiApplied["dialog_blur_radius"]?.toIntOrNull()?.takeIf { it >= 0 }
    }

    val windowAlpha: Int? by lazy { alphaOrColor(RetroUiApplied["window_alpha"]) }

    val windowBlurRadiusDp: Int? by lazy {
        RetroUiApplied["window_blur_radius"]?.toIntOrNull()?.takeIf { it >= 0 }
    }

    /** Clock and switch color of the KitKat skin: the pack's accent, else Holo blue. */
    val accent: Int by lazy { color(RetroUiApplied["accent"]) ?: HOLO_BLUE }

    /** Holo blue, the KitKat accent. */
    const val HOLO_BLUE: Int = 0xFF33B5E5.toInt()

    private fun color(value: String?): Int? =
        value?.takeIf { it.isNotEmpty() }?.let { runCatching { Color.parseColor(it) }.getOrNull() }

    private fun alphaOrColor(value: String?): Int? {
        if (value.isNullOrEmpty()) return null
        if (value.startsWith("#")) return color(value)
        return value.toIntOrNull()?.coerceIn(0, 255)
    }
}
