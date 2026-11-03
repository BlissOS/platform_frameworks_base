/*
 * Copyright (C) 2026 Navotpala Tech (Bliss Co-Labs Inc.)
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Navotpala-Commercial
 * Part of retro-style (vendor/retro-style). Licensed under the GNU Affero General Public
 * License v3.0, or under a commercial license from Navotpala Tech (info@navotpala.tech).
 * See LICENSE and LICENSE_COMMERCIAL in vendor/retro-style.
 */

package com.android.systemui.qs.panels.ui.compose

import android.content.Context
import android.graphics.Typeface
import android.service.quicksettings.Tile.STATE_ACTIVE
import android.service.quicksettings.Tile.STATE_UNAVAILABLE
import android.widget.TextClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.android.systemui.common.shared.model.Icon
import com.android.systemui.qs.panels.ui.compose.infinitegrid.SmallTileContent
import com.android.systemui.qs.panels.ui.viewmodel.IconProvider
import com.android.systemui.qs.panels.ui.viewmodel.TileGridViewModel
import com.android.systemui.qs.panels.ui.viewmodel.TileViewModel
import com.android.systemui.qs.panels.ui.viewmodel.toIconProvider
import com.android.systemui.qs.panels.ui.viewmodel.toUiState
import com.android.systemui.qs.tileimpl.QSTileImpl
import com.android.systemui.res.R
import com.android.systemui.shade.shared.model.RetroUiStyle

private val HoloBlue = Color(RetroUiStyle.HOLO_BLUE)
private val HoloDivider = Color(0x33FFFFFF)
private val SecondaryText = Color(0xFFBEBEBE)

/** KitKat tablet clock header: large thin Holo-blue time with the date under it. */
@Composable
fun KitKatQuickSettingsHeader(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        AndroidView(
            factory = { context ->
                TextClock(context).apply {
                    format12Hour = "h:mm a"
                    format24Hour = "H:mm"
                    textSize = 44f
                    setTextColor(RetroUiStyle.HOLO_BLUE)
                    typeface = Typeface.create("sans-serif-thin", Typeface.NORMAL)
                }
            }
        )
        AndroidView(
            factory = { context ->
                TextClock(context).apply {
                    format12Hour = "EEEE, MMMM d"
                    format24Hour = "EEEE, MMMM d"
                    isAllCaps = true
                    textSize = 12f
                    setTextColor(SecondaryText.toArgb())
                }
            }
        )
    }
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(HoloDivider))
}

/** KitKat tablet quick settings: one full-width row per tile with a Holo ON/OFF switch. */
@Composable
fun KitKatTileList(
    viewModel: TileGridViewModel,
    listening: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    val tiles = viewModel.tileViewModels
    TileListener(tiles, listening)
    Column(modifier.fillMaxWidth()) {
        tiles.forEach { tile ->
            key(tile.spec) {
                KitKatTileRow(tile)
                Spacer(Modifier.fillMaxWidth().height(1.dp).background(HoloDivider))
            }
        }
    }
}

@Composable
private fun KitKatTileRow(tile: TileViewModel) {
    val resources = LocalContext.current.resources
    val uiState by
        produceState(tile.currentState.toUiState(resources), tile, resources) {
            tile.state.collect { value = it.toUiState(resources) }
        }
    val icon by
        produceState(tile.currentState.toIconProvider(), tile) {
            tile.state.collect { value = it.toIconProvider() }
        }
    val enabled = uiState.visualState != STATE_UNAVAILABLE
    val active = uiState.visualState == STATE_ACTIVE

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier =
            Modifier.fillMaxWidth()
                .heightIn(min = 52.dp)
                .clickable(enabled = enabled) { tile.mainClick(null) }
                .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        SmallTileContent(
            iconProvider = { kitKatTileIcon(icon) },
            color = if (enabled) Color.White else SecondaryText,
            size = { 24.dp },
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = uiState.label,
                color = if (enabled) Color.White else SecondaryText,
                fontSize = 16.sp,
                fontFamily = FontFamily.SansSerif,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (uiState.secondaryLabel.isNotEmpty()) {
                Text(
                    text = uiState.secondaryLabel,
                    color = SecondaryText,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (uiState.isToggleable || uiState.handlesToggleClick) {
            HoloSwitch(
                checked = active,
                enabled = enabled,
                onToggle = {
                    if (uiState.handlesToggleClick) tile.toggleClick() else tile.mainClick(null)
                },
            )
        }
    }
}

/** The Holo ON/OFF switch: a dark track with a labelled thumb that turns blue when on. */
@Composable
private fun HoloSwitch(checked: Boolean, enabled: Boolean, onToggle: () -> Unit) {
    val trackShape = RoundedCornerShape(2.dp)
    Box(
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
        modifier =
            Modifier.width(80.dp)
                .height(28.dp)
                .clip(trackShape)
                .background(Color(0x33FFFFFF))
                .clickable(enabled = enabled, onClick = onToggle),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier =
                Modifier.width(40.dp)
                    .fillMaxHeight()
                    .clip(trackShape)
                    .background(if (checked) HoloBlue else Color(0xFF5A5A5A)),
        ) {
            Text(text = if (checked) "ON" else "OFF", color = Color.White, fontSize = 11.sp)
        }
    }
}

private fun Context.kitKatTileIcon(icon: IconProvider): Icon =
    icon.icon?.let {
        if (it is QSTileImpl.ResourceIcon) {
            Icon.Resource(it.resId, null)
        } else {
            Icon.Loaded(it.getDrawable(this), null)
        }
    } ?: Icon.Resource(R.drawable.ic_error_outline, null)
