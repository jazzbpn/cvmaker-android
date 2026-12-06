package com.mobotechnology.cvmaker.app_utils;

/**
 * Every ad decision, with no Android code, so it is covered by plain unit tests (AdRulesTest).
 * AppSingleton and SendActivity only do the SDK calls; the "should we?" answers come from here.
 */
public final class AdRules {

    private AdRules() {
    }

    /** At most one full-screen ad (interstitial, rewarded or app-open) per 90 s. */
    public static final long INTERSTITIAL_GAP_MS = 90_000;
    /** App-open ads at most once per 10 min. */
    public static final long APP_OPEN_GAP_MS = 10 * 60_000;
    public static final int INTERSTITIAL_MAX_RETRIES = 5;
    static final long FIRST_RETRY_MS = 30_000;

    /** Subscribers and the non-Play build never see ads. */
    public static boolean isAdFree(boolean playStoreMode, boolean subscribed) {
        return !playStoreMode || subscribed;
    }

    /** Wait before retrying a failed interstitial load (30 s, 1, 2, 4, 8 min), or -1 to stop retrying. */
    public static long retryDelayMs(int retriesSoFar) {
        return retriesSoFar >= 0 && retriesSoFar < INTERSTITIAL_MAX_RETRIES ? FIRST_RETRY_MS << retriesSoFar : -1;
    }

    /** One full-screen ad at a time, and none within gapMs of the last one closing. */
    public static final class Pacer {
        private long lastClosedAt = -1;
        private boolean showing = false;

        public void started() {
            showing = true;
        }

        /** The ad could not be shown: free the slot without starting the gap. */
        public void failed() {
            showing = false;
        }

        public void closed(long now) {
            showing = false;
            lastClosedAt = now;
        }

        public boolean isDue(long gapMs, long now) {
            return !showing && (lastClosedAt < 0 || now - lastClosedAt >= gapMs);
        }
    }

    // ---- Free unlock: watch-only rewarded videos (AdMob: no reward for clicks or installs) ----

    public enum AfterVideo {WATCH_AGAIN_NOT_FINISHED, WATCH_NEXT, UNLOCK}

    /** Remote counter starts at 0, so the default remote value 1 means two videos. */
    public static int requiredVideos(int remoteCounter) {
        return Math.max(1, remoteCounter + 1);
    }

    public static int videosLeft(int required, int watched) {
        return Math.max(1, required - watched);
    }

    /** What to do when a rewarded video closes. Only a fully watched video counts. */
    public static AfterVideo afterVideoClosed(boolean earnedReward, int watched, int required) {
        if (!earnedReward) return AfterVideo.WATCH_AGAIN_NOT_FINISHED;
        return watched >= required ? AfterVideo.UNLOCK : AfterVideo.WATCH_NEXT;
    }

    /**
     * No video to show (no fill / no network). First time: ask the user to retry. Second time in a row:
     * unlock anyway, so a user is never stuck because Google had no ad.
     */
    public static boolean unlockWhenNoVideo(int unavailableInARow) {
        return unavailableInARow >= 2;
    }
}
