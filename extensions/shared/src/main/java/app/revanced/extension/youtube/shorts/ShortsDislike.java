package app.revanced.extension.youtube.shorts;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.Toast;

import java.util.HashSet;
import java.util.Set;

import app.revanced.extension.shared.utils.Utils;
import app.revanced.extension.youtube.shared.VideoInformation;

public final class ShortsDislike {
    private static final String TAG = "shorts_dislike";
    private static final Set<String> disliked = new HashSet<>();
    private static Object service;
    private static String[] names;

    private static Object[] parts;

    public static void capture(Object a, Object b, Object c, Object d) {
        if (parts == null && a != null && b != null && c != null && d != null) {
            parts = new Object[]{a, b, c, d};
        }
    }

    private static String methodNames() {
        return "";
    }

    private static void createService() throws Exception {
        if (service != null) return;
        if (parts == null) throw new IllegalStateException("nothing captured yet");
        for (java.lang.reflect.Constructor<?> constructor : Class.forName(methodNames().split(",")[6]).getConstructors()) {
            if (constructor.getParameterTypes().length != 4) continue;
            service = constructor.newInstance(parts);
            names = methodNames().split(",");
            return;
        }
        throw new IllegalStateException("constructor not found");
    }

    private static final java.util.Map<String, Long> counts = new java.util.concurrent.ConcurrentHashMap<>();

    private static String countLabel() {
        String videoId = VideoInformation.getVideoId();
        if (!(app.revanced.extension.youtube.settings.Settings.RYD_ENABLED.get()) || videoId.isEmpty()) return "Dislike";
        Long count = counts.get(videoId);
        if (count == null) {
            counts.put(videoId, -1L); // Loading, only request once.
            new Thread(() -> fetch(videoId)).start();
            return "Dislike";
        }
        if (count < 0) return "Dislike";
        long total = count + (disliked.contains(videoId) ? 1 : 0);
        return android.icu.text.CompactDecimalFormat.getInstance(java.util.Locale.getDefault(),
                android.icu.text.CompactDecimalFormat.CompactStyle.SHORT).format(total);
    }

    private static void fetch(String videoId) {
        try {
            java.net.HttpURLConnection connection = (java.net.HttpURLConnection) new java.net.URL(
                    "https://returnyoutubedislikeapi.com/votes?videoId=" + videoId).openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            try (java.util.Scanner scanner = new java.util.Scanner(connection.getInputStream(), "UTF-8")) {
                String body = scanner.useDelimiter("\\A").next();
                counts.put(videoId, new org.json.JSONObject(body).getLong("dislikes"));
            } finally {
                connection.disconnect();
            }
        } catch (Exception e) {
            android.util.Log.e("ShortsDislike", "count fetch failed", e);
        }
    }

    public static void onLike() {
        disliked.remove(VideoInformation.getVideoId());
    }

    static void attach(View bar, View like) {
        ViewParent p = bar.getParent();
        while (p instanceof View v) {
            if (v.getId() != View.NO_ID && "reel_player_overlay_container".equals(
                    v.getResources().getResourceEntryName(v.getId()))) break;
            p = v.getParent();
        }
        if (!(p instanceof ViewGroup page) || like.getHeight() == 0) return;

        Button button = page.findViewWithTag(TAG);
        if (button == null) {
            Button b = new Button(page.getContext());
            b.setTag(TAG);
            b.setOnClickListener(v -> press(b));
            page.addView(b, new ViewGroup.LayoutParams(like.getWidth(), like.getHeight()));
            new Runnable() {
                @Override
                public void run() {
                    b.invalidate();
                    if (b.isAttachedToWindow()) b.postDelayed(this, 300);
                }
            }.run();
            button = b;
        }
        Rect rect = new Rect(0, 0, like.getWidth(), like.getHeight());
        page.offsetDescendantRectToMyCoords(like, rect);
        button.setX(rect.left);
        button.setY(rect.top + like.getHeight());
        button.anchor = new java.lang.ref.WeakReference<>(like);
    }

    private static final class Button extends View {
        private final android.graphics.Bitmap iconOff = decode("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");
        private final android.graphics.Bitmap iconOn = decode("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");

        private static android.graphics.Bitmap decode(String data) {
            byte[] bytes = android.util.Base64.decode(data, android.util.Base64.DEFAULT);
            return android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        }

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

        Button(Context context) {
            super(context);
        }

        java.lang.ref.WeakReference<View> anchor = new java.lang.ref.WeakReference<>(null);

        private final android.view.ViewTreeObserver.OnPreDrawListener syncWithLike = () -> {
            View like = anchor.get();
            float alpha = like != null && like.isShown() ? 1 : 0;
            for (Object v = like; alpha > 0 && v instanceof View view && view != getParent(); v = view.getParent()) {
                alpha *= view.getAlpha();
            }
            if (getAlpha() != alpha) setAlpha(alpha);
            int visibility = alpha > 0 ? VISIBLE : INVISIBLE;
            if (getVisibility() != visibility) setVisibility(visibility);
            return true;
        };

        private final Runnable ticker = new Runnable() {
            @Override
            public void run() {
                invalidate();
                postDelayed(this, 300);
            }
        };

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            post(ticker);
            getViewTreeObserver().addOnPreDrawListener(syncWithLike);
        }

        @Override
        protected void onDetachedFromWindow() {
            getViewTreeObserver().removeOnPreDrawListener(syncWithLike);
            removeCallbacks(ticker);
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            boolean on = disliked.contains(VideoInformation.getVideoId());
            android.graphics.Bitmap icon = on ? iconOn : iconOff;
            // The source images are xxhdpi (3x).
            float size = icon.getWidth() / 3f * getResources().getDisplayMetrics().density;
            float left = (getWidth() - size) / 2;
            float top = getHeight() * 0.41f - size / 2;
            paint.setColor(Color.WHITE);
            canvas.drawBitmap(icon, null,
                    new android.graphics.RectF(left, top, left + size, top + size), paint);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(12 * getResources().getDisplayMetrics().scaledDensity);
            canvas.drawText(countLabel(), getWidth() / 2f, getHeight() * 0.8f, paint);
        }
    }

    private static void press(Button button) {
        String videoId = VideoInformation.getVideoId();
        View like = button.anchor.get();
        CharSequence label = like == null ? null : like.getContentDescription();
        boolean liked = label != null && !label.toString().toLowerCase().contains("like this video");
        if (disliked.contains(videoId) || !liked) {
            toggle(button);
            return;
        }
        // Let YouTube remove the like (and its highlight) before the dislike is sent.
        button.setClickable(false);
        like.performClick();
        button.postDelayed(() -> {
            button.setClickable(true);
            if (videoId.equals(VideoInformation.getVideoId())) toggle(button);
        }, 700);
    }

    private static void toggle(View button) {
        try {
            String videoId = VideoInformation.getVideoId();
            createService();
            boolean remove = disliked.contains(videoId);
            Object request = service.getClass().getMethod(names[remove ? 4 : 0]).invoke(service);
            request.getClass().getMethod(names[1], byte[].class).invoke(request, (Object) new byte[0]);
            request.getClass().getMethod(names[2], String.class).invoke(request, videoId);
            service.getClass().getMethod(names[remove ? 5 : 3], request.getClass()).invoke(service, request);
            if (remove) disliked.remove(videoId);
            else disliked.add(videoId);
            button.invalidate();
        } catch (Exception e) {
            Toast.makeText(Utils.getContext(),
                    "Failed: " + (e.getCause() != null ? e.getCause() : e), Toast.LENGTH_LONG).show();
        }
    }
}
