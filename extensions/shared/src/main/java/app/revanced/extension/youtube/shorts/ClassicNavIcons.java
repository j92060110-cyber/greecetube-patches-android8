package app.revanced.extension.youtube.shorts;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.view.*;
import android.widget.*;

import app.revanced.extension.shared.utils.Utils;

public final class ClassicNavIcons {
    private static ViewGroup bar;
    private static long lastSearch;
    private static boolean started;

    public static void start() {
        Utils.runOnMainThreadDelayed(() -> {
            if (started) return;
            Activity activity = Utils.getActivity();
            if (activity == null) {
                start();
                return;
            }
            started = true;
            View root = activity.getWindow().getDecorView();
            root.getViewTreeObserver().addOnPreDrawListener(() -> {
                update(root);
                return true;
            });
        }, 16);
    }

    private static void update(View root) {
        if (bar == null || !bar.isAttachedToWindow()) {
            long now = System.currentTimeMillis();
            if (now - lastSearch < 30) return;
            lastSearch = now;
            bar = findBar(root);
            if (bar == null) return;
        }
        for (int i = 0; i < bar.getChildCount(); i++) {
            View tab = bar.getChildAt(i);
            TextView label = find(tab, TextView.class);
            ImageView image = find(tab, ImageView.class);
            if (label == null || image == null) continue;
            String name = label.getText().toString();
            String icon = name.equals("Home") ? "yt_fill_home_black_24"
                    : name.equals("Shorts") ? "yt_fill_youtube_shorts_black_24"
                    : name.equals("Subscriptions") ? "yt_fill_subscriptions_black_24" : null;
            if (icon == null) continue;
            boolean selected = tab.isSelected() || label.isSelected() || image.isSelected();
            boolean ours = image.getDrawable() != null && image.getDrawable() == image.getTag();
            if (selected && ours) continue;
            if (!selected) {
                // Only undo our own icon; leave YouTube's untouched.
                if (!ours) continue;
                icon = icon.replace("yt_fill_", "yt_outline_");
            }

            int id = image.getResources().getIdentifier(icon, "drawable", image.getContext().getPackageName());
            if (id == 0) id = image.getResources().getIdentifier(icon, "drawable", "com.google.android.youtube");
            if (id == 0) continue;
            Drawable classic = image.getContext().getDrawable(id).mutate();
            classic.setTint(label.getCurrentTextColor());
            image.setTag(selected ? classic : null);
            image.setImageDrawable(classic);
        }
    }

    private static ViewGroup findBar(View view) {
        if (!(view instanceof ViewGroup group)) return null;
        for (int i = 0; i < group.getChildCount(); i++) {
            ViewGroup found = findBar(group.getChildAt(i));
            if (found != null) return found;
        }
        return hasText(group, "Home") && hasText(group, "Subscriptions") ? group : null;
    }

    private static boolean hasText(View view, String text) {
        if (view instanceof TextView t) return text.contentEquals(t.getText());
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                if (hasText(group.getChildAt(i), text)) return true;
            }
        }
        return false;
    }

    private static <T extends View> T find(View view, Class<T> type) {
        if (type.isInstance(view) && view.getVisibility() == View.VISIBLE) return type.cast(view);
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                T found = find(group.getChildAt(i), type);
                if (found != null) return found;
            }
        }
        return null;
    }
}
