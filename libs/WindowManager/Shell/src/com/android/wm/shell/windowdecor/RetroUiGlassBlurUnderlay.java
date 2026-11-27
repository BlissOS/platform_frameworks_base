/*
 * Copyright (C) 2026 Navotpala Tech (Bliss Co-Labs Inc.)
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Navotpala-Commercial
 * Part of retro-style (vendor/retro-style).
 */

package com.android.wm.shell.windowdecor;

import android.graphics.Rect;
import android.view.SurfaceControl;

import androidx.annotation.Nullable;

import java.util.function.Supplier;

/**
 * Sibling color layer parked just under a freeform task leash so {@code setBackgroundBlurRadius}
 * can frost the wallpaper/windows behind it. Task leash alpha then composites the opaque app
 * buffers over this underlay — leash-only blur is covered by those buffers and never shows.
 */
final class RetroUiGlassBlurUnderlay {
    private final Supplier<SurfaceControl.Builder> mBuilderSupplier;
    private final Supplier<SurfaceControl.Transaction> mTransactionSupplier;
    private final int mTaskId;

    @Nullable private SurfaceControl mUnderlay;

    RetroUiGlassBlurUnderlay(
            int taskId,
            Supplier<SurfaceControl.Builder> builderSupplier,
            Supplier<SurfaceControl.Transaction> transactionSupplier) {
        mTaskId = taskId;
        mBuilderSupplier = builderSupplier;
        mTransactionSupplier = transactionSupplier;
    }

    /**
     * Creates/updates the underlay to match {@code taskBounds} and {@code blurRadiusPx}. Pass
     * {@code blurRadiusPx <= 0} to hide. {@code relativeToTask} is the freeform task leash.
     */
    void apply(
            @Nullable SurfaceControl relativeToTask,
            Rect taskBounds,
            int blurRadiusPx,
            float cornerRadius) {
        if (relativeToTask == null || !relativeToTask.isValid() || taskBounds.isEmpty()) {
            hide();
            return;
        }
        if (blurRadiusPx <= 0) {
            hide();
            return;
        }
        ensureSurface();
        if (mUnderlay == null || !mUnderlay.isValid()) {
            return;
        }
        final SurfaceControl.Transaction t = mTransactionSupplier.get();
        t.setRelativeLayer(mUnderlay, relativeToTask, /* z= */ -1);
        t.setPosition(mUnderlay, taskBounds.left, taskBounds.top);
        t.setWindowCrop(mUnderlay, taskBounds.width(), taskBounds.height());
        t.setCornerRadius(mUnderlay, cornerRadius);
        t.setBackgroundBlurRadius(mUnderlay, blurRadiusPx);
        // Fully transparent fill: SF still draws background blur for effect layers.
        t.setAlpha(mUnderlay, 1f);
        t.show(mUnderlay);
        t.apply();
    }

    void hide() {
        if (mUnderlay == null || !mUnderlay.isValid()) {
            return;
        }
        final SurfaceControl.Transaction t = mTransactionSupplier.get();
        t.setBackgroundBlurRadius(mUnderlay, 0);
        t.hide(mUnderlay);
        t.apply();
    }

    void release() {
        if (mUnderlay == null) {
            return;
        }
        hide();
        mUnderlay.release();
        mUnderlay = null;
    }

    private void ensureSurface() {
        if (mUnderlay != null && mUnderlay.isValid()) {
            return;
        }
        mUnderlay =
                mBuilderSupplier
                        .get()
                        .setName("Glass blur underlay of Task=" + mTaskId)
                        .setColorLayer()
                        .setHidden(true)
                        .setCallsite("RetroUiGlassBlurUnderlay")
                        .build();
    }
}
