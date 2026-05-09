package com.mobotechnology.cvmaker.app_utils;

/**
 * Created by bpn on 12/17/16.
 */
public class SocialLinkConverter {

    private static final String TAG = SocialLinkConverter.class.getSimpleName();

    public static String linkedInUrlInCustomFormat(String linkedInUrl) {

        linkedInUrl = linkedInUrl.toLowerCase();
        if (linkedInUrl.contains("linkedin")) {

            AppUtils.showLog(TAG, linkedInUrl.substring(linkedInUrl.indexOf("linkedin"), linkedInUrl.length()));
            return linkedInUrl.substring(linkedInUrl.indexOf("linkedin"), linkedInUrl.length());

        } else {
            return linkedInUrl;
        }
    }


    public static String facebookUrlInCustomFormat(String facebookUrl) {

        facebookUrl = facebookUrl.toLowerCase();
        if (facebookUrl.contains("facebook")) {

            AppUtils.showLog(TAG, facebookUrl.substring(facebookUrl.indexOf("facebook"), facebookUrl.length()));
            return facebookUrl.substring(facebookUrl.indexOf("facebook"), facebookUrl.length());

        } else {
            return facebookUrl;
        }
    }

    public static String twitterUrlInCustomFormat(String twitterUrl) {

        twitterUrl = twitterUrl.toLowerCase();
        if (twitterUrl.contains("twitter")) {

            AppUtils.showLog(TAG, twitterUrl.substring(twitterUrl.indexOf("twitter"), twitterUrl.length()));
            return twitterUrl.substring(twitterUrl.indexOf("twitter"), twitterUrl.length());

        } else {
            return twitterUrl;
        }
    }
}
