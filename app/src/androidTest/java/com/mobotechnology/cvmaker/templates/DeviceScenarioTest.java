package com.mobotechnology.cvmaker.templates;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Build;
import android.util.Log;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.FileUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.singleton.UserJsonObject;
import com.mobotechnology.cvmaker.templates.letter.MyLetter;
import com.mobotechnology.cvmaker.templates.model_utils.CvUtils;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static com.mobotechnology.cvmaker.templates.Scenarios.COLORS;
import static com.mobotechnology.cvmaker.templates.Scenarios.LANGUAGES;
import static com.mobotechnology.cvmaker.templates.Scenarios.TEXT;
import static com.mobotechnology.cvmaker.templates.Scenarios.applyPrefs;
import static com.mobotechnology.cvmaker.templates.Scenarios.diff;
import static com.mobotechnology.cvmaker.templates.Scenarios.languageModel;
import static com.mobotechnology.cvmaker.templates.Scenarios.missingLetters;
import static com.mobotechnology.cvmaker.templates.Scenarios.pick;
import static com.mobotechnology.cvmaker.templates.Scenarios.randomUser;
import static com.mobotechnology.cvmaker.templates.Scenarios.renderProblem;
import static com.mobotechnology.cvmaker.templates.Scenarios.shape;
import static com.mobotechnology.cvmaker.templates.Scenarios.userJson;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * The JVM scenario tests, run on a real phone/emulator: real ART, real Skia bitmaps, APK font loading, real
 * SQLite, real memory limits and CPU speed. Wipes the debug app's prefs and saved resume: back them up first.
 * Run: ./gradlew connectedProDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.scenarios=20
 * Timings go to logcat, tag DEVICE_TEST.
 */
@RunWith(AndroidJUnit4.class)
public class DeviceScenarioTest {

    static final String TAG = "DEVICE_TEST";
    static final long SLOW_MS = 10_000; // a user staring at "Generating PDF..." this long assumes it is broken
    Context ctx;

    @Before
    public void setUp() {
        ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Scenarios.timeoutMs = 120_000;
        try {
            FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(false); // no test noise in Crashlytics
        } catch (Throwable ignored) {
        }
        new MySQLiteAdapter(ctx);
    }

    String device() {
        return Build.MANUFACTURER + " " + Build.MODEL + " API " + Build.VERSION.SDK_INT
                + " heap " + Runtime.getRuntime().maxMemory() / (1024 * 1024) + "MB";
    }

    @Test
    public void allTemplatesArePresent() {
        assertEquals(56, Scenarios.templateNames().size());
    }

    @Test
    public void everyTemplateRendersOnThisDevice() throws Exception {
        int scenarios = Integer.parseInt(InstrumentationRegistry.getArguments().getString("scenarios", "20"));
        List<String> failures = new ArrayList<>();
        List<Long> times = new ArrayList<>();
        for (String template : Scenarios.templateNames()) {
            Class<?> cls = Class.forName("com.mobotechnology.cvmaker.templates." + template);
            for (int i = 0; i < scenarios; i++) {
                Random r = new Random(i);
                String desc = applyPrefs(ctx, r, i);
                String json = userJson(r, i);
                String color = pick(r, COLORS);
                UserDetailsModel model = UserJsonObject.getUserDetailDetainModelJson(json);
                long start = System.currentTimeMillis();
                String problem = renderProblem(new File(ctx.getFilesDir(), "dev.pdf"), fos -> cls.getConstructor(
                        UserDetailsModel.class, FileOutputStream.class, Context.class, String.class).newInstance(model, fos, ctx, color));
                long ms = System.currentTimeMillis() - start;
                times.add(ms);
                if (problem != null && problem.startsWith("slow ")) problem = null;
                if (problem == null && ms > SLOW_MS) problem = "too slow for a user: " + ms + "ms";
                if (ms > 3000) Log.i(TAG, template + " #" + i + " " + ms + "ms " + shape(json));
                if (problem != null) failures.add(template + " #" + i + " [" + desc + ", " + shape(json) + "] " + problem);
            }
        }
        Collections.sort(times);
        Log.i(TAG, device() + ": " + times.size() + " resumes, median " + times.get(times.size() / 2) + "ms, p95 "
                + times.get(times.size() * 95 / 100) + "ms, max " + times.get(times.size() - 1) + "ms, failures " + failures.size());
        assertTrue(device() + ": " + failures.size() + " failed:\n" + String.join("\n", failures), failures.isEmpty());
    }

    @Test
    public void coverLettersRender() throws Exception {
        List<String> failures = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            Random r = new Random(10_000 + i);
            applyPrefs(ctx, r, i);
            String header = pick(r, TEXT), body = pick(r, TEXT), footer = pick(r, TEXT), color = pick(r, COLORS);
            String problem = renderProblem(new File(ctx.getFilesDir(), "letter.pdf"),
                    fos -> new MyLetter(ctx, fos, header, body, footer, color));
            if (problem != null && !problem.startsWith("slow ")) failures.add("#" + i + " " + problem);
        }
        assertTrue(device() + ":\n" + String.join("\n", failures), failures.isEmpty());
    }

    @Test
    public void everyLanguageShowsUp() throws Exception {
        List<String> failures = new ArrayList<>();
        for (String[] lang : LANGUAGES) {
            boolean rtl = !lang[5].isEmpty();
            for (String template : rtl ? new String[]{"ar.model_free.Model_free_1_ar", "ar.model_paid.Model_13_ar"}
                    : new String[]{"model_free.Model_free_1", "model_paid.Model_13"}) {
                ctx.getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE).edit().clear().commit();
                AppUtils.saveDataInPreferences(ctx, AppConstants.SELECTED_FONT_STYLE, lang[1]);
                File out = new File(ctx.getFilesDir(), "lang.pdf");
                try (FileOutputStream fos = new FileOutputStream(out)) {
                    Class.forName("com.mobotechnology.cvmaker.templates." + template)
                            .getConstructor(UserDetailsModel.class, FileOutputStream.class, Context.class, String.class)
                            .newInstance(languageModel(lang), fos, ctx, "");
                }
                String missing = missingLetters(out, lang[2] + lang[3] + lang[4]);
                if (!missing.isEmpty()) failures.add(lang[0] + " in " + template + ": missing " + missing);
            }
        }
        assertTrue(device() + ":\n" + String.join("\n", failures), failures.isEmpty());
    }

    @Test
    public void savedResumeComesBackUnchanged() throws Exception {
        List<String> failures = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            UserDetailsModel typed = randomUser(new Random(20_000 + i));
            UserJsonObject.getInstance().saveUserDetailModelToDatabaseMakingJsonObject(ctx, typed, "template_1", false);
            String d = diff(typed, UserJsonObject.getUserDetailDetainModelJson(MySQLiteAdapter.getUserDataFromTable()));
            if (!d.isEmpty()) failures.add("#" + i + ": " + d);
        }
        assertTrue(device() + ":\n" + String.join("\n", failures), failures.isEmpty());
    }

    /** A normal user (5 jobs, 2 schools, 3 projects, photo, default settings) must get every template quickly. */
    @Test
    public void typicalResumeIsQuickOnThisDevice() throws Exception {
        ctx.getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE).edit().clear().commit();
        android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(500, 500, android.graphics.Bitmap.Config.ARGB_8888);
        b.eraseColor(android.graphics.Color.rgb(200, 150, 120));
        com.mobotechnology.cvmaker.app_utils.AppUtils.saveDataInPreferences(ctx, com.mobotechnology.cvmaker.app_utils.constants.AppConstants.PROFILE_PIC_BITMAP,
                com.mobotechnology.cvmaker.app_utils.FileUtils.bitMapToString(b));
        String bullets = "- Led a team of 6 engineers to ship the new checkout flow\n- Cut page load time by 40% by caching product data\n"
                + "- Built the release pipeline used by 30 developers\n- Mentored 3 junior developers\n- Worked with design on the 2024 app redesign";
        org.json.JSONObject j = new org.json.JSONObject();
        j.put("template_name", "template_1").put("name", "Priya").put("lastName", "Sharma").put("profession", "Senior Software Engineer")
                .put("phone", "+91 98765 43210").put("email", "priya.sharma@example.com").put("country", "India").put("city", "Bengaluru")
                .put("streetAddress", "12 MG Road").put("day", "14").put("month", "3").put("year", "1992")
                .put("aboutYourself", "Software engineer with 9 years of experience building mobile and web apps used by millions. I enjoy turning messy problems into simple products.")
                .put("userProfilePicUri", "content://media/external/images/media/1")
                .put("skills", "Java, Kotlin, Android, SQL, React, AWS").put("language", "English, Hindi, Kannada")
                .put("certification", "AWS Certified Developer").put("interest", "Running, chess, photography").put("other", "")
                .put("awards", "Employee of the Year 2022").put("linkedInProfile", "https://linkedin.com/in/priya").put("facebookProfile", "")
                .put("twitterProfile", "").put("personalWebsite", "https://priya.dev");
        org.json.JSONArray work = new org.json.JSONArray(), edu = new org.json.JSONArray(), proj = new org.json.JSONArray();
        for (int k = 0; k < 5; k++) work.put(new org.json.JSONObject().put("companyName", "Company " + (k + 1)).put("jobTitle", "Software Engineer")
                .put("startDate", "Jan 20" + (10 + k * 2)).put("endDate", k == 0 ? "Present" : "Dec 20" + (11 + k * 2)).put("summary", bullets));
        for (int k = 0; k < 2; k++) edu.put(new org.json.JSONObject().put("collegeName", "National Institute of Technology").put("degreeName", k == 0 ? "B.Tech Computer Science" : "Higher Secondary")
                .put("startDate", "2008").put("endDate", "2012").put("summary", "Graduated with 8.7 CGPA"));
        for (int k = 0; k < 3; k++) proj.put(new org.json.JSONObject().put("companyName", "Personal").put("projectTitle", "Expense tracker app " + k)
                .put("startDate", "2021").put("endDate", "2022").put("summary", "An Android app with 50k downloads that tracks spending and shows monthly charts."));
        j.put("work_experience", work).put("education", edu).put("projects", proj);
        UserDetailsModel model = UserJsonObject.getUserDetailDetainModelJson(j.toString());
        List<String> slow = new ArrayList<>();
        List<Long> times = new ArrayList<>();
        for (String template : Scenarios.templateNames()) {
            long start = System.currentTimeMillis();
            String problem = renderProblem(new File(ctx.getFilesDir(), "typical.pdf"), fos ->
                    Class.forName("com.mobotechnology.cvmaker.templates." + template)
                            .getConstructor(UserDetailsModel.class, FileOutputStream.class, Context.class, String.class)
                            .newInstance(model, fos, ctx, "#1565C0"));
            long ms = System.currentTimeMillis() - start;
            times.add(ms);
            Log.i(TAG, "typical " + template + " " + ms + "ms");
            if (problem != null && !problem.startsWith("slow ")) slow.add(template + ": " + problem);
            else if (ms > 5000) slow.add(template + ": " + ms + "ms");
        }
        java.util.Collections.sort(times);
        Log.i(TAG, device() + ": typical resume, 56 templates: median " + times.get(times.size() / 2) + "ms, max " + times.get(times.size() - 1) + "ms");
        assertTrue(device() + " typical resume:\n" + String.join("\n", slow), slow.isEmpty());
    }

    /** After generating, the app draws the PDF into a preview image (CvUtils.pdfToBitmap, Android's PdfRenderer). */
    @Test
    public void previewWorksForTheHeaviestResumes() throws Exception {
        // the 3 largest of the first 40 scenarios: tallest pages, biggest preview bitmaps
        List<Integer> heavy = new ArrayList<>();
        List<Integer> sizes = new ArrayList<>();
        for (int i = 0; i < 40; i++) {
            Random r = new Random(i);
            applyPrefs(ctx, r, i);
            sizes.add(userJson(r, i).length());
            heavy.add(i);
        }
        heavy.sort((a, b) -> sizes.get(b) - sizes.get(a));
        List<String> failures = new ArrayList<>();
        for (String template : Scenarios.templateNames()) {
            for (int i : heavy.subList(0, 3)) {
                Random r = new Random(i);
                applyPrefs(ctx, r, i);
                UserDetailsModel model = UserJsonObject.getUserDetailDetainModelJson(userJson(r, i));
                String color = pick(r, COLORS);
                File out = new File(ctx.getFilesDir(), "preview.pdf");
                try (FileOutputStream fos = new FileOutputStream(out)) {
                    Class.forName("com.mobotechnology.cvmaker.templates." + template)
                            .getConstructor(UserDetailsModel.class, FileOutputStream.class, Context.class, String.class)
                            .newInstance(model, fos, ctx, color);
                }
                long start = System.currentTimeMillis();
                com.mobotechnology.cvmaker.templates.model_utils.PDFImageModel preview = CvUtils.pdfToBitmap(ctx, out);
                long ms = System.currentTimeMillis() - start;
                if (preview == null || preview.getBitmap() == null) failures.add(template + " #" + i + ": no preview (blank screen)");
                else {
                    if (ms > 3000) Log.i(TAG, template + " #" + i + " preview " + ms + "ms " + preview.getBitmap().getWidth() + "x" + preview.getBitmap().getHeight());
                    preview.getBitmap().recycle();
                }
            }
        }
        assertTrue(device() + ":\n" + String.join("\n", failures), failures.isEmpty());
    }

    /** Account restore stores the server's photo as-is: a full camera-size photo must not run the phone out of memory. */
    @Test
    public void fullSizeRestoredPhotoDoesNotRunOutOfMemory() throws Exception {
        for (int side : new int[]{500, 2000, 4000}) {
            ctx.getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE).edit().clear().commit();
            Bitmap b = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
            b.eraseColor(Color.rgb(90, 140, 200));
            AppUtils.saveDataInPreferences(ctx, AppConstants.PROFILE_PIC_BITMAP, FileUtils.bitMapToString(b));
            b.recycle();
            UserDetailsModel m = UserJsonObject.getUserDetailDetainModelJson(userJson(new Random(5), 5));
            m.getAboutModel().setUserProfilePicUri("content://restored");
            long start = System.currentTimeMillis();
            String problem = renderProblem(new File(ctx.getFilesDir(), "photo.pdf"),
                    fos -> new com.mobotechnology.cvmaker.templates.model_paid.Model_13(m, fos, ctx, ""));
            Log.i(TAG, device() + ": photo " + side + "px rendered in " + (System.currentTimeMillis() - start) + "ms " + problem);
            assertTrue(device() + " photo " + side + "px: " + problem, problem == null || problem.startsWith("slow "));
        }
    }
}
