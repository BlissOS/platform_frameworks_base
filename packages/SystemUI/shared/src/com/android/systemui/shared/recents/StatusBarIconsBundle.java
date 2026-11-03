/*
 * Copyright (C) 2026 Navotpala Tech (Bliss Co-Labs Inc.)
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Navotpala-Commercial
 * Part of retro-style (vendor/retro-style). Licensed under the GNU Affero General Public
 * License v3.0, or under a commercial license from Navotpala Tech (info@navotpala.tech).
 * See LICENSE and LICENSE_COMMERCIAL in vendor/retro-style.
 */

package com.android.systemui.shared.recents;

/**
 * Keys of the {@link android.os.Bundle} sent with
 * {@link ILauncherProxy#onStatusBarIconsChanged}: the visible status bar slot icons, in status
 * bar order, as parallel arrays.
 */
public final class StatusBarIconsBundle {
    /** {@code String[]}: slot names (e.g. "bluetooth", "alarm_clock", "zen"). */
    public static final String KEY_SLOTS = "slots";
    /** {@code Parcelable[]} of {@link android.graphics.drawable.Icon}. */
    public static final String KEY_ICONS = "icons";
    /** {@code CharSequence[]}: content descriptions. */
    public static final String KEY_DESCRIPTIONS = "descriptions";

    private StatusBarIconsBundle() {}
}
