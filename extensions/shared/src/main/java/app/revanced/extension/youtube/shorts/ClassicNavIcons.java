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
            if (app.revanced.extension.youtube.settings.Settings.LIBRARY_TAB.get()
                    && (name.equals("You") || name.equals("Library"))) {
                library(tab, label, image);
                continue;
            }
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

    private static Drawable libraryIcon;
    private static String libraryState = "";

    private static void library(View tab, TextView label, ImageView image) {
        if (!"Library".contentEquals(label.getText())) label.setText("Library");
        hideRing(image);
        fixSize(image);
        boolean selected = tab.isSelected() || label.isSelected() || image.isSelected();
        int color = label.getCurrentTextColor();
        String state = selected + " " + color;
        if (image.getDrawable() == libraryIcon && state.equals(libraryState)) return;

        int id = image.getResources().getIdentifier(selected ? "gt_library_fill" : "gt_library_outline",
                "drawable", image.getContext().getPackageName());
        if (id == 0) id = image.getResources().getIdentifier(selected ? "gt_library_fill" : "gt_library_outline",
                "drawable", "com.google.android.youtube");
        if (id == 0) return;
        libraryIcon = image.getContext().getDrawable(id).mutate();
        libraryIcon.setTint(color);
        libraryState = state;
        image.setClipToOutline(false);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImageDrawable(libraryIcon);
    }

    // The avatar ring can be a background, a foreground or a view next to the icon.
    private static void hideRing(ImageView image) {
        if (image.getBackground() != null) image.setBackground(null);
        if (android.os.Build.VERSION.SDK_INT >= 23 && image.getForeground() != null) {
            image.setForeground(null);
        }
        if (!(image.getParent() instanceof ViewGroup holder) || find(holder, TextView.class) != null) return;
        if (holder.getBackground() != null) holder.setBackground(null);
        for (int i = 0; i < holder.getChildCount(); i++) {
            View other = holder.getChildAt(i);
            if (other != image && other.getAlpha() != 0) other.setAlpha(0);
        }
    }

    private static void fixSize(ImageView image) {
        if (image.getPaddingLeft() != 0 || image.getPaddingTop() != 0
                || image.getPaddingRight() != 0 || image.getPaddingBottom() != 0) {
            image.setPadding(0, 0, 0, 0);
        }
        int size = Math.min(image.getWidth(), image.getHeight());
        if (size == 0) return;
        float scale = 24 * image.getResources().getDisplayMetrics().density / size;
        if (image.getScaleX() != scale) image.setScaleX(scale);
        if (image.getScaleY() != scale) image.setScaleY(scale);
        if (image.getParent() instanceof ViewGroup parent && parent.getClipChildren()) {
            parent.setClipChildren(false);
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
