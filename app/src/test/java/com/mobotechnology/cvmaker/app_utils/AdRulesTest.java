package com.mobotechnology.cvmaker.app_utils;

import static com.mobotechnology.cvmaker.app_utils.AdRules.AfterVideo.UNLOCK;
import static com.mobotechnology.cvmaker.app_utils.AdRules.AfterVideo.WATCH_AGAIN_NOT_FINISHED;
import static com.mobotechnology.cvmaker.app_utils.AdRules.AfterVideo.WATCH_NEXT;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Ad rules with a fake clock (plain millisecond values), no device or network needed. */
public class AdRulesTest {

    private static final long GAP = AdRules.INTERSTITIAL_GAP_MS;
    private static final long T0 = 1_000_000; // fake "now"

    // ---------- Who sees ads ----------

    @Test
    public void freeUserOnPlayStoreSeesAds() {
        assertFalse(AdRules.isAdFree(true, false));
    }

    @Test
    public void subscriberNeverSeesAds() {
        assertTrue(AdRules.isAdFree(true, true));
    }

    @Test
    public void nonPlayStoreBuildNeverShowsAds() {
        assertTrue(AdRules.isAdFree(false, false));
    }

    // ---------- Full-screen pacing ----------

    @Test
    public void firstAdOfTheSessionIsAllowed() {
        assertTrue(new AdRules.Pacer().isDue(GAP, T0));
    }

    @Test
    public void noSecondAdWhileOneIsOnScreen() {
        AdRules.Pacer p = new AdRules.Pacer();
        p.started();
        assertFalse(p.isDue(GAP, T0));
        assertFalse(p.isDue(GAP, T0 + 10 * GAP)); // even much later, while still showing
    }

    @Test
    public void noAdWithin90sOfTheLastOneClosing() {
        AdRules.Pacer p = new AdRules.Pacer();
        p.started();
        p.closed(T0);
        assertFalse(p.isDue(GAP, T0 + 1));
        assertFalse(p.isDue(GAP, T0 + GAP - 1));
    }

    @Test
    public void adAllowedAgainExactlyAt90s() {
        AdRules.Pacer p = new AdRules.Pacer();
        p.closed(T0);
        assertTrue(p.isDue(GAP, T0 + GAP));
        assertTrue(p.isDue(GAP, T0 + GAP + 5_000));
    }

    @Test
    public void appOpenAdWaits10MinutesAfterAnyFullScreenAd() {
        AdRules.Pacer p = new AdRules.Pacer();
        p.closed(T0); // e.g. an interstitial just closed
        assertTrue(p.isDue(GAP, T0 + GAP)); // interstitial allowed after 90 s
        assertFalse(p.isDue(AdRules.APP_OPEN_GAP_MS, T0 + GAP)); // app-open still blocked
        assertTrue(p.isDue(AdRules.APP_OPEN_GAP_MS, T0 + AdRules.APP_OPEN_GAP_MS));
    }

    @Test
    public void failedShowFreesTheSlotWithoutStartingTheGap() {
        AdRules.Pacer p = new AdRules.Pacer();
        p.started();
        p.failed();
        assertTrue(p.isDue(GAP, T0)); // user saw nothing, so the next chance is not wasted
    }

    @Test
    public void failedShowKeepsTheEarlierGap() {
        AdRules.Pacer p = new AdRules.Pacer();
        p.closed(T0);
        p.started();
        p.failed();
        assertFalse(p.isDue(GAP, T0 + 1_000));
        assertTrue(p.isDue(GAP, T0 + GAP));
    }

    @Test
    public void clockAtZeroStillWorks() {
        // SystemClock.elapsedRealtime() can be small right after boot; 0 must not mean "never shown".
        AdRules.Pacer p = new AdRules.Pacer();
        p.closed(0);
        assertFalse(p.isDue(GAP, 1_000));
        assertTrue(p.isDue(GAP, GAP));
    }

    // ---------- Interstitial load retry ----------

    @Test
    public void retryBacksOff30s_1m_2m_4m_8m() {
        assertEquals(30_000, AdRules.retryDelayMs(0));
        assertEquals(60_000, AdRules.retryDelayMs(1));
        assertEquals(120_000, AdRules.retryDelayMs(2));
        assertEquals(240_000, AdRules.retryDelayMs(3));
        assertEquals(480_000, AdRules.retryDelayMs(4));
    }

    @Test
    public void stopsRetryingAfter5Failures() {
        assertEquals(-1, AdRules.retryDelayMs(5));
        assertEquals(-1, AdRules.retryDelayMs(100));
    }

    @Test
    public void badRetryCountNeverRetries() {
        assertEquals(-1, AdRules.retryDelayMs(-1));
    }

    // ---------- Free unlock (watch-only) ----------

    @Test
    public void defaultRemoteValueMeansTwoVideos() {
        assertEquals(2, AdRules.requiredVideos(1));
    }

    @Test
    public void remoteZeroMeansOneVideo() {
        assertEquals(1, AdRules.requiredVideos(0));
    }

    @Test
    public void brokenRemoteValueStillNeedsAtLeastOneVideo() {
        assertEquals(1, AdRules.requiredVideos(-5));
    }

    @Test
    public void videosLeftCountsDown() {
        assertEquals(2, AdRules.videosLeft(2, 0));
        assertEquals(1, AdRules.videosLeft(2, 1));
    }

    @Test
    public void videosLeftNeverShowsZeroOrNegative() {
        assertEquals(1, AdRules.videosLeft(2, 2));
        assertEquals(1, AdRules.videosLeft(2, 7));
    }

    @Test
    public void closingVideoEarlyGivesNoCredit() {
        assertEquals(WATCH_AGAIN_NOT_FINISHED, AdRules.afterVideoClosed(false, 0, 2));
        assertEquals(WATCH_AGAIN_NOT_FINISHED, AdRules.afterVideoClosed(false, 1, 2));
    }

    @Test
    public void closingEarlyNeverUnlocksEvenIfCountLooksDone() {
        assertEquals(WATCH_AGAIN_NOT_FINISHED, AdRules.afterVideoClosed(false, 5, 2));
    }

    @Test
    public void firstOfTwoVideosAsksForTheNext() {
        assertEquals(WATCH_NEXT, AdRules.afterVideoClosed(true, 1, 2));
    }

    @Test
    public void lastVideoUnlocks() {
        assertEquals(UNLOCK, AdRules.afterVideoClosed(true, 2, 2));
        assertEquals(UNLOCK, AdRules.afterVideoClosed(true, 1, 1));
    }

    @Test
    public void fullUnlockJourneyTwoVideos() {
        int required = AdRules.requiredVideos(1);
        int watched = 0;
        assertEquals(WATCH_AGAIN_NOT_FINISHED, AdRules.afterVideoClosed(false, watched, required)); // skipped
        watched++;
        assertEquals(WATCH_NEXT, AdRules.afterVideoClosed(true, watched, required));
        assertEquals(1, AdRules.videosLeft(required, watched));
        watched++;
        assertEquals(UNLOCK, AdRules.afterVideoClosed(true, watched, required));
    }

    @Test
    public void noVideoFirstTimeAsksToRetry() {
        assertFalse(AdRules.unlockWhenNoVideo(1));
    }

    @Test
    public void noVideoTwiceInARowUnlocksSoUserIsNeverStuck() {
        assertTrue(AdRules.unlockWhenNoVideo(2));
        assertTrue(AdRules.unlockWhenNoVideo(3));
    }

    @Test
    public void noFailuresNeverUnlocks() {
        assertFalse(AdRules.unlockWhenNoVideo(0));
    }
}
