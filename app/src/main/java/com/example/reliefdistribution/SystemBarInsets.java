package com.example.reliefdistribution;

import android.view.View;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Applies system-bar window insets to a root view (Phase 21, targetSdk 35).
 * Android 15 enforces edge-to-edge for targetSdk 35 apps: window decor no
 * longer fits system windows by default and status/navigation bar colors
 * from the theme are ignored. Every activity therefore enables edge-to-edge
 * and pads its root view by the system-bar insets (added to any padding the
 * layout already declares, e.g. activity_create_relief_request) so content
 * and bottom navigation are never obscured by the system bars.
 */
public final class SystemBarInsets {

    private SystemBarInsets() {
    }

    public static void apply(ComponentActivity activity, View root) {
        EdgeToEdge.enable(activity);
        int[] basePadding = {
                root.getPaddingLeft(), root.getPaddingTop(),
                root.getPaddingRight(), root.getPaddingBottom()
        };
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(
                    basePadding[0] + bars.left,
                    basePadding[1] + bars.top,
                    basePadding[2] + bars.right,
                    basePadding[3] + bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(root);
    }
}
