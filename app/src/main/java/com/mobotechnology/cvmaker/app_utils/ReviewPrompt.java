package com.mobotechnology.cvmaker.app_utils;

import android.app.Activity;
import android.content.Context;

import com.google.android.play.core.review.ReviewInfo;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;

/**
 * Google Play in-app review, asked at the one moment we know the user got value:
 * right after they exported a resume or letter.
 *
 * Gates (all local, no network):
 * - the user has just exported something (flag set by {@link #markExported});
 * - they never accepted the old "rate us" dialog ({@link AppUtils#isAppRatedOnce});
 * - at least 30 days since the last prompt, at most 3 prompts in total.
 *
 * Play decides whether the dialog is actually shown (it enforces its own quota), and the
 * task always completes, so the caller never has to handle a result.
 */
public final class ReviewPrompt {

    private static final String PREF_PENDING = "review_prompt_pending";
    private static final String PREF_LAST_SHOWN_MS = "review_prompt_last_shown_ms";
    private static final String PREF_SHOWN_COUNT = "review_prompt_shown_count";
    private static final long MIN_INTERVAL_MS = 30L * 24 * 60 * 60 * 1000;
    private static final int MAX_PROMPTS = 3;

    private ReviewPrompt() {
    }

    /** Call when an export (download, share, email, print) has just been triggered. */
    public static void markExported(Context context) {
        AppUtils.saveDataInPreferences(context, PREF_PENDING, "true");
    }

    /** Call from onResume of the screens the user lands on after exporting. */
    public static void maybeShow(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (!Boolean.parseBoolean(AppUtils.getDataFromPreferences(activity, PREF_PENDING))) return;
        if (AppUtils.isAppRatedOnce(activity)) {
            AppUtils.saveDataInPreferences(activity, PREF_PENDING, "");
            return;
        }
        int shownCount = parseInt(AppUtils.getDataFromPreferences(activity, PREF_SHOWN_COUNT));
        long lastShown = parseLong(AppUtils.getDataFromPreferences(activity, PREF_LAST_SHOWN_MS));
        long now = System.currentTimeMillis();
        if (shownCount >= MAX_PROMPTS || now - lastShown < MIN_INTERVAL_MS) return;

        // Consume the flag first so a failure never causes a retry loop on every resume.
        AppUtils.saveDataInPreferences(activity, PREF_PENDING, "");
        AppUtils.saveDataInPreferences(activity, PREF_LAST_SHOWN_MS, String.valueOf(now));
        AppUtils.saveDataInPreferences(activity, PREF_SHOWN_COUNT, String.valueOf(shownCount + 1));

        try {
            final ReviewManager manager = ReviewManagerFactory.create(activity);
            manager.requestReviewFlow().addOnCompleteListener(task -> {
                if (!task.isSuccessful() || activity.isFinishing()) return;
                ReviewInfo info = task.getResult();
                manager.launchReviewFlow(activity, info);
            });
        } catch (Exception ignored) {
            // Play Services missing or throttled: nothing to do, the app must never break over a prompt.
        }
    }

    /** True while the in-app review was requested in the last 30 days, so the legacy dialog stays quiet. */
    public static boolean recentlyPrompted(Context context) {
        long lastShown = parseLong(AppUtils.getDataFromPreferences(context, PREF_LAST_SHOWN_MS));
        return lastShown > 0 && System.currentTimeMillis() - lastShown < MIN_INTERVAL_MS;
    }

    private static int parseInt(String s) {
        try {
            return s == null || s.isEmpty() ? 0 : Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static long parseLong(String s) {
        try {
            return s == null || s.isEmpty() ? 0L : Long.parseLong(s);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}
