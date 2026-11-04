/*
 * Copyright (C) 2026 Navotpala Tech (Bliss Co-Labs Inc.)
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Navotpala-Commercial
 * Part of retro-style (vendor/retro-style). Licensed under the GNU Affero General Public
 * License v3.0, or under a commercial license from Navotpala Tech (info@navotpala.tech).
 * See LICENSE and LICENSE_COMMERCIAL in vendor/retro-style.
 */

package com.android.systemui.shade.shared.model

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SmallTest
import com.android.systemui.SysuiTestCase
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith

@SmallTest
@RunWith(AndroidJUnit4::class)
class RetroUiAppliedTest : SysuiTestCase() {

    @Test
    fun parse_readsPairs() {
        assertThat(
                RetroUiApplied.parse("style=kitkat;anchor=bottom_end;bar_buttons=vol_down,power")
            )
            .containsExactly(
                "style",
                "kitkat",
                "anchor",
                "bottom_end",
                "bar_buttons",
                "vol_down,power",
            )
    }

    @Test
    fun parse_skipsMalformedPairs() {
        assertThat(RetroUiApplied.parse("style=m3;;broken;=x;variant="))
            .containsExactly("style", "m3", "variant", "")
    }

    @Test
    fun parse_unsetIsEmpty() {
        assertThat(RetroUiApplied.parse(null)).isEmpty()
    }
}
