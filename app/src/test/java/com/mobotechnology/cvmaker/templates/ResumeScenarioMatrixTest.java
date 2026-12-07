package com.mobotechnology.cvmaker.templates;

import android.app.Application;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;

import org.robolectric.RuntimeEnvironment;

import com.itextpdf.text.pdf.PdfReader;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.FileUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.utils.SettingConstants;
import com.mobotechnology.cvmaker.singleton.UserJsonObject;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.ParameterizedRobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.Assert.assertTrue;

/**
 * Renders every resume template against SCENARIOS realistic user profiles, through the same path
 * the app uses (saved JSON -> UserJsonObject -> template -> PDF), and checks each output is a
 * readable PDF. Templates swallow their own errors, so a failure shows up as a blank/broken PDF
 * or as a stack trace on stderr; both are caught here.
 *
 * Templates are found from the source tree, so new templates are covered automatically.
 * 56 templates x 90 scenarios = 5,040 renders. Run: ./gradlew testProDebugUnitTest --tests '*ScenarioMatrix*'
 */
@RunWith(ParameterizedRobolectricTestRunner.class)
@Config(application = Application.class, sdk = 35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ResumeScenarioMatrixTest {

    static final int SCENARIOS = Integer.getInteger("scenarios", 90);
    static final int ONLY = Integer.getInteger("only", -1); // replay one scenario: -Donly=19
    static final long TIMEOUT_MS = 30_000; // longer than this on a desktop JVM = a stuck spinner on a phone

    // ---- realistic field values: what people actually type or paste ----
    static final String LONG_WORD = repeat("A", 3000);
    static final String LONG_PARA = repeat("Led a team of 12 engineers to ship a payments platform used by 3M customers. ", 30);
    static final String MANY_LINES = repeat("• Improved conversion by 25% through A/B testing\n", 40);
    public static final String[] TEXT = {
            "", "   ", "John", "Mary-Jane O'Neil", "José Ñúñez Müller-Ståhl", "Иван Петров", "محمد علي",
            "王小明", "김민준", "राहुल शर्मा", "สมชาย ใจดี", "Ngọc Trần", "Emoji 😀👩‍💻🚀",
            "<b>Tom & Jerry</b> \"quoted\" \\ %s %d {0} ${x}", "line1\nline2\r\n\n• bullet\n- dash\ttab",
            "\u0000\u0007​﻿ zero-width", "null", "١٢٣ ٤٥٦", LONG_WORD, LONG_PARA, MANY_LINES,
    };
    static final String[] DATES = {"", "2015", "Jan 2015", "Present", "31/12/2099", "abc", "2015 - 2019 (part-time)"};
    static final String[] EMAILS = {"", "john@example.com", "not-an-email", "very.long." + repeat("x", 200) + "@example.com"};
    static final String[] PHONES = {"", "+1-541-754-3010", "(555) 555 5555 ext. 1234", "٠١٢٣٤٥٦٧٨٩", "abc"};
    static final String[] URLS = {"", "linkedin.com/in/john", "https://www.example.com/a?b=c&d=e#f", "javascript:alert(1)", "www." + repeat("long", 80) + ".com"};
    static final int[] LIST_SIZES = {0, 1, 2, 3, 5, 10, 20};
    // Company / job / degree names: no multi-paragraph text. 20 entries with 2,000-char *titles* take ~13s in the
    // narrow title columns of Model_11/12/19; real long resumes (48 entries, paragraph summaries) take ~0.2s.
    static final String[] SHORT_TEXT = Arrays.stream(TEXT).filter(t -> t != LONG_PARA && t != MANY_LINES).toArray(String[]::new);
    public static final String[] COLORS = {"", "#2196F3", "#000000", "#FFFFFF", "#80FF0000", "#ffc107"};
    static final String[] FONT_SIZE_DELTAS = {"", "0.0", "-5.0", "-6.0", "5.0", "6.0", "-1.0"}; // sliders: all -5..+5, each -6..+6
    static final String[] MARGINS = {"", "0", "36", "72", "100"};
    static final String[] FONTS; // what the app saves: "/assets/fonts/X.ttf"

    static {
        List<String> fonts = new ArrayList<>(Arrays.asList("", "-1"));
        for (String dir : new String[]{"fonts", "fonts/lang"}) {
            File[] files = new File("src/main/assets/" + dir).listFiles((d, n) -> n.endsWith(".ttf"));
            if (files != null) for (File f : files) fonts.add("/assets/" + dir + "/" + f.getName());
        }
        FONTS = fonts.toArray(new String[0]);
    }

    @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
    public static Collection<Object[]> templates() throws Exception {
        Path root = Paths.get("src/main/java/com/mobotechnology/cvmaker/templates");
        try (Stream<Path> files = Files.walk(root)) {
            return files.filter(p -> p.getFileName().toString().matches("Model_.*\\.java"))
                    .map(p -> root.relativize(p).toString().replace(".java", "").replace(File.separatorChar, '.'))
                    .sorted()
                    .map(n -> new Object[]{n})
                    .collect(Collectors.toList());
        }
    }

    private final String template;

    public ResumeScenarioMatrixTest(String template) {
        this.template = template;
    }

    @Test
    public void rendersReadablePdfForEveryScenario() throws Exception {
        Context ctx = RuntimeEnvironment.getApplication();
        Class<?> cls = Class.forName("com.mobotechnology.cvmaker.templates." + template);
        List<String> failures = new ArrayList<>();

        for (int i = 0; i < SCENARIOS; i++) {
            if (ONLY >= 0 && i != ONLY) continue;
            Random r = new Random(i); // same scenario #i for every template: reproducible
            String desc = applyPrefs(ctx, r, i);
            String json = userJson(r, i);
            String color = pick(r, COLORS);
            UserDetailsModel model = UserJsonObject.getUserDetailDetainModelJson(json);

            File out = new File(ctx.getFilesDir(), "s" + i + ".pdf");
            String problem = renderProblem(out, fos -> cls.getConstructor(UserDetailsModel.class, FileOutputStream.class,
                    Context.class, String.class).newInstance(model, fos, ctx, color));
            if (problem != null && problem.startsWith("slow ")) {
                System.out.println(template + " #" + i + " " + problem + " " + shape(json));
                problem = null;
            }
            if (problem != null) failures.add("#" + i + " [" + desc + ", color=" + color + ", " + shape(json) + "] " + problem);
            out.delete();
        }
        assertTrue(template + " failed " + failures.size() + "/" + SCENARIOS + " scenarios:\n" + String.join("\n", failures),
                failures.isEmpty());
    }

    public interface Render { void into(FileOutputStream fos) throws Exception; }

    /**
     * Runs one render with a time limit and checks the result. Templates swallow their own errors (log + toast +
     * Crashlytics), so stderr is captured too. Returns null if fine, "slow Nms" if fine but slow, else the problem.
     */
    public static String renderProblem(File out, Render render) throws Exception {
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        PrintStream realErr = System.err;
        System.setErr(new PrintStream(err, true, "UTF-8"));
        String problem = null;
        Throwable[] thrown = new Throwable[1];
        Thread thread = new Thread(() -> {
            try (FileOutputStream fos = new FileOutputStream(out)) {
                render.into(fos);
            } catch (Throwable t) {
                thrown[0] = t.getCause() != null ? t.getCause() : t;
            }
        });
        long start = System.currentTimeMillis();
        thread.start();
        thread.join(TIMEOUT_MS);
        if (thread.isAlive()) {
            stop(thread); // iText layout ignores interrupts
            problem = "hung > " + TIMEOUT_MS / 1000 + "s (never finishes)";
        } else if (thrown[0] != null) {
            problem = "threw " + thrown[0];
        }
        System.setErr(realErr);
        long ms = System.currentTimeMillis() - start;
        String logged = firstStackLine(err.toString("UTF-8"));
        if (problem == null) problem = logged;
        else if (logged != null) problem += " | first error: " + logged;
        if (problem == null) problem = unreadable(out);
        out.delete();
        return problem == null && ms > 5000 ? "slow " + ms + "ms" : problem;
    }

    /** Settings a user can change, randomised per scenario. Returns a short description. */
    public static String applyPrefs(Context ctx, Random r, int i) {
        ctx.getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE).edit().clear().commit();
        String font = pick(r, FONTS), size = pick(r, FONT_SIZE_DELTAS), margin = pick(r, MARGINS);
        boolean signature = r.nextInt(3) == 0;
        String pic = i % 7 == 3 ? (i % 2 == 0 ? "-1" : "garbage-not-base64!!") : (r.nextBoolean() ? "" : photo());
        AppUtils.saveDataInPreferences(ctx, AppConstants.SELECTED_FONT_STYLE, font);
        for (String k : new String[]{SettingConstants.SEEK_BAR_FONT_SIZE, SettingConstants.SEEK_BAR_FONT_SIZE_NAME,
                SettingConstants.SEEK_BAR_FONT_SIZE_TITLE, SettingConstants.SEEK_BAR_FONT_SIZE_SUB_TITLE,
                SettingConstants.SEEK_BAR_FONT_SIZE_PROFESSION, SettingConstants.SEEK_BAR_FONT_SIZE_DESC}) {
            AppUtils.saveDataInPreferences(ctx, k, r.nextBoolean() ? size : "");
        }
        AppUtils.saveDataInPreferences(ctx, SettingConstants.SEEK_BAR_PAGE_MARGIN, margin);
        AppUtils.saveDataInPreferences(ctx, AppConstants.SIGNATURE_RESUME_ENABLED, String.valueOf(signature));
        AppUtils.saveDataInPreferences(ctx, AppConstants.PROFILE_PIC_BITMAP, pic);
        boolean letter = r.nextInt(4) == 0; // "include cover letter" in the resume
        AppUtils.saveDataInPreferences(ctx, AppConstants.COVER_LETTER_SECTION_ENABLED, String.valueOf(letter));
        AppUtils.saveDataInPreferences(ctx, AppConstants.COVER_LETTER_HEADER, pick(r, TEXT));
        AppUtils.saveDataInPreferences(ctx, AppConstants.COVER_LETTER_BODY, pick(r, TEXT));
        AppUtils.saveDataInPreferences(ctx, AppConstants.COVER_LETTER_FOOTER, pick(r, TEXT));
        AppUtils.saveDataInPreferences(ctx, AppConstants.SIGNATURE_LETTER_ENABLED, String.valueOf(r.nextBoolean()));
        AppUtils.saveDataInPreferences(ctx, SettingConstants.SEEK_BAR_PAGE_MARGIN_LETTER, pick(r, MARGINS));
        return "letter=" + letter + " font=" + font + " size=" + size + " margin=" + margin + " sign=" + signature
                + " pic=" + (pic.isEmpty() ? "none" : pic.length() < 30 ? "corrupt" : "ok");
    }

    /** The JSON the app stores in SQLite (see UserJsonObject.saveUserDetailModelToDatabaseMakingJsonObject). */
    public static String userJson(Random r, int i) throws Exception {
        JSONObject j = new JSONObject();
        j.put("template_name", "template_1");
        if (i == 0) { // brand-new user: everything empty, one empty row per section
            for (String k : new String[]{"name", "lastName", "profession", "phone", "email", "country", "city", "streetAddress",
                    "day", "month", "year", "aboutYourself", "userProfilePicUri", "skills", "language", "certification", "interest",
                    "other", "linkedInProfile", "facebookProfile", "twitterProfile", "awards", "personalWebsite"}) j.put(k, "");
            j.put("education", new JSONArray().put(entry(new Random(0), 0, "collegeName", "degreeName")));
            j.put("work_experience", new JSONArray().put(entry(new Random(0), 0, "companyName", "jobTitle")));
            j.put("projects", new JSONArray().put(entry(new Random(0), 0, "companyName", "projectTitle")));
            return j.toString();
        }
        j.put("name", pick(r, TEXT)); j.put("lastName", pick(r, TEXT)); j.put("profession", pick(r, TEXT));
        j.put("phone", pick(r, PHONES)); j.put("email", pick(r, EMAILS));
        j.put("country", pick(r, TEXT)); j.put("city", pick(r, TEXT)); j.put("streetAddress", pick(r, TEXT));
        j.put("day", pick(r, new String[]{"", "1", "31", "99"})); j.put("month", pick(r, new String[]{"", "1", "12", "Dec"}));
        j.put("year", pick(r, new String[]{"", "1993", "2010", "0"}));
        j.put("aboutYourself", pick(r, TEXT));
        j.put("userProfilePicUri", r.nextBoolean() ? "" : "content://media/external/images/media/999");
        for (String k : new String[]{"skills", "language", "certification", "interest", "other", "awards"}) j.put(k, pick(r, TEXT));
        for (String k : new String[]{"linkedInProfile", "facebookProfile", "twitterProfile", "personalWebsite"}) j.put(k, pick(r, URLS));
        j.put("education", list(r, "collegeName", "degreeName"));
        j.put("work_experience", list(r, "companyName", "jobTitle"));
        j.put("projects", list(r, "companyName", "projectTitle"));
        return j.toString();
    }

    static JSONArray list(Random r, String a, String b) throws Exception {
        JSONArray arr = new JSONArray();
        int n = LIST_SIZES[r.nextInt(LIST_SIZES.length)];
        for (int k = 0; k < n; k++) arr.put(entry(r, 1, a, b));
        return arr;
    }

    static JSONObject entry(Random r, int filled, String a, String b) throws Exception {
        JSONObject e = new JSONObject();
        e.put(a, filled == 0 ? "" : pick(r, SHORT_TEXT)); e.put(b, filled == 0 ? "" : pick(r, SHORT_TEXT));
        e.put("startDate", filled == 0 ? "" : pick(r, DATES)); e.put("endDate", filled == 0 ? "" : pick(r, DATES));
        e.put("summary", filled == 0 ? "" : pick(r, TEXT));
        return e;
    }

    static String photoCache;

    static String photo() { // a real photo as the app stores it: base64 JPEG in prefs
        if (photoCache == null) {
            Bitmap b = Bitmap.createBitmap(400, 300, Bitmap.Config.ARGB_8888);
            b.eraseColor(Color.rgb(200, 120, 80));
            photoCache = FileUtils.bitMapToString(b);
        }
        return photoCache;
    }

    static String shape(String json) throws Exception {
        JSONObject j = new JSONObject(json);
        int longest = 0;
        for (String k : new String[]{"education", "work_experience", "projects"})
            for (int n = 0; n < j.getJSONArray(k).length(); n++)
                longest = Math.max(longest, j.getJSONArray(k).getJSONObject(n).toString().length());
        return "edu=" + j.getJSONArray("education").length() + " exp=" + j.getJSONArray("work_experience").length()
                + " proj=" + j.getJSONArray("projects").length() + " chars=" + json.length() + " biggestEntry=" + longest;
    }

    @SuppressWarnings({"deprecation", "removal"})
    static void stop(Thread t) throws InterruptedException {
        t.stop(); // ponytail: works on the JDK 17 test runtime; Thread.stop throws on JDK 20+
        t.join(5000);
    }

    static String firstStackLine(String stderr) {
        for (String line : stderr.split("\n")) {
            String t = line.trim();
            if (t.contains("bad base-64")) continue; // FileUtils.stringToBitMap logs it, then the default avatar is used
            if (!t.startsWith("at ") && (t.contains("Exception") || t.contains("Error"))) return "logged " + t;
        }
        return null;
    }

    static String unreadable(File pdf) {
        if (!pdf.exists() || pdf.length() == 0) return "empty PDF";
        try {
            PdfReader reader = new PdfReader(pdf.getAbsolutePath());
            int pages = reader.getNumberOfPages();
            reader.close();
            return pages > 0 ? null : "PDF has 0 pages";
        } catch (Exception e) {
            return "unreadable PDF: " + e;
        }
    }

    public static String pick(Random r, String[] a) {
        return a[r.nextInt(a.length)];
    }

    public static String repeat(String s, int n) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < n; i++) b.append(s);
        return b.toString();
    }
}
