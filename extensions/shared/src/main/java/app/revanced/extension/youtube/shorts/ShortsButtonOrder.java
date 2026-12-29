package app.revanced.extension.youtube.shorts;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;

import app.revanced.extension.shared.utils.Utils;

public final class ShortsButtonOrder {
    private static WeakReference<View> hooked = new WeakReference<>(null);

    public static void start() {
        Utils.runOnMainThread(() -> {
            Activity activity = Utils.getActivity();
            if (activity == null) return;
            View root = activity.getWindow().getDecorView();
            if (hooked.get() == root) return;
            hooked = new WeakReference<>(root);

            int found = activity.getResources().getIdentifier(
                    "elements_button_bar_container", "id", activity.getPackageName());
            final int id = found != 0 ? found : activity.getResources().getIdentifier(
                    "elements_button_bar_container", "id", "com.google.android.youtube");
            if (id == 0) return;

            root.getViewTreeObserver().addOnGlobalLayoutListener(() -> scan(root, id));
            scan(root, id);
        });
    }

    private static void scan(View view, int id) {
        if (view.getId() == id) {
            swap(view);
        } else if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) scan(group.getChildAt(i), id);
        }
    }

    private static void swap(View view) {
        if (!(view instanceof ViewGroup group)) return;
        View share = null, comments = null, like = null;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            CharSequence label = child.getContentDescription();
            if (label == null) continue;
            String text = label.toString().toLowerCase();
            if (text.startsWith("share")) share = child;
            else if (text.contains("comment")) comments = child;
            else if (text.contains("like") && !text.contains("dislike")) like = child;
        }
        if (like != null && comments != null && share != null) {
            arrange(group, like, share, comments);
            return;
        }
        for (int i = 0; i < group.getChildCount(); i++) swap(group.getChildAt(i));
    }

    // Grow the button column by one slot so Dislike fits between Like and Comments.
    private static void arrange(ViewGroup host, View like, View share, View comments) {
        int slot = like.getHeight();
        if (slot == 0 || !(host.getParent() instanceof ViewGroup container)) return;
        if (container.getPaddingTop() != slot) {
            container.setClipToPadding(false);
            container.setPadding(container.getPaddingLeft(), slot,
                    container.getPaddingRight(), container.getPaddingBottom());
            return;
        }
        if (host.getTop() == slot) host.layout(host.getLeft(), 0, host.getRight(), host.getBottom());
        int swap = Math.max(0, comments.getTop() - share.getTop());
        for (int i = 0; i < host.getChildCount(); i++) {
            View child = host.getChildAt(i);
            int move = child == like ? 0 : slot;
            if (child == comments) move -= swap;
            if (child == share) move += swap;
            child.setTranslationY(move);
        }
        ShortsDislike.attach(host, like);
    }
}
