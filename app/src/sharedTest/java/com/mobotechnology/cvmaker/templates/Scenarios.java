package com.mobotechnology.cvmaker.templates;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;

import com.itextpdf.text.pdf.PdfReader;
import com.mobotechnology.cvmaker.module.form.about.model.AboutModel;
import com.mobotechnology.cvmaker.module.form.education.model.EducationModel;
import com.mobotechnology.cvmaker.module.form.experience.model.WorkExperienceModel;
import com.mobotechnology.cvmaker.module.form.other_info.model.OtherModel;
import com.mobotechnology.cvmaker.module.form.projects.model.ProjectModel;
import com.itextpdf.text.pdf.parser.PdfTextExtractor;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.FileUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.utils.SettingConstants;
import com.mobotechnology.cvmaker.singleton.UserJsonObject;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * Realistic user data, settings and the render check, shared by the JVM (Robolectric) tests in src/test and the
 * on-device tests in src/androidTest. Scenario #i is the same everywhere: new Random(i).
 */
public final class Scenarios {

    /** Render time limit. A phone is slower than a desktop JVM; device tests raise it. */
    public static long timeoutMs = 30_000;

    public static final String LONG_WORD = repeat("A", 3000);
    public static final String LONG_PARA = repeat("Led a team of 12 engineers to ship a payments platform used by 3M customers. ", 30);
    public static final String MANY_LINES = repeat("• Improved conversion by 25% through A/B testing\n", 40);
    public static final String[] TEXT = {
            "", "   ", "John", "Mary-Jane O'Neil", "José Ñúñez Müller-Ståhl", "Иван Петров", "محمد علي",
            "王小明", "김민준", "राहुल शर्मा", "สมชาย ใจดี", "Ngọc Trần", "Emoji 😀👩‍💻🚀",
            "<b>Tom & Jerry</b> \"quoted\" \\ %s %d {0} ${x}", "line1\nline2\r\n\n• bullet\n- dash\ttab",
            "\u0000\u0007​﻿ zero-width", "null", "١٢٣ ٤٥٦", LONG_WORD, LONG_PARA, MANY_LINES,
    };
    public static final String[] DATES = {"", "2015", "Jan 2015", "Present", "31/12/2099", "abc", "2015 - 2019 (part-time)"};
    public static final String[] EMAILS = {"", "john@example.com", "not-an-email", "very.long." + repeat("x", 200) + "@example.com"};
    public static final String[] PHONES = {"", "+1-541-754-3010", "(555) 555 5555 ext. 1234", "٠١٢٣٤٥٦٧٨٩", "abc"};
    public static final String[] URLS = {"", "linkedin.com/in/john", "https://www.example.com/a?b=c&d=e#f", "javascript:alert(1)", "www." + repeat("long", 80) + ".com"};
    public static final int[] LIST_SIZES = {0, 1, 2, 3, 5, 10, 20};
    // Company / job / degree names: no multi-paragraph text. 20 entries with 2,000-char *titles* take ~13s in the
    // narrow title columns of Model_11/12/19; real long resumes (48 entries, paragraph summaries) take ~0.2s.
    public static final String[] SHORT_TEXT = Arrays.stream(TEXT).filter(t -> t != LONG_PARA && t != MANY_LINES).toArray(String[]::new);
    public static final String[] COLORS = {"", "#2196F3", "#000000", "#FFFFFF", "#80FF0000", "#ffc107"};
    public static final String[] FONT_SIZE_DELTAS = {"", "0.0", "-5.0", "-6.0", "5.0", "6.0", "-1.0"}; // sliders: all -5..+5, each -6..+6
    public static final String[] MARGINS = {"", "0", "36", "72", "100"};
    private static String[] fonts;

    /** What the app saves for the font setting ("/assets/fonts/X.ttf"), sorted so every platform picks the same. */
    static String[] fonts(Context ctx) {
        if (fonts == null) {
            List<String> list = new ArrayList<>(Arrays.asList("", "-1"));
            try {
                for (String dir : new String[]{"fonts", "fonts/lang"}) {
                    String[] names = ctx.getAssets().list(dir);
                    Arrays.sort(names);
                    for (String n : names) if (n.endsWith(".ttf")) list.add("/assets/" + dir + "/" + n);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            fonts = list.toArray(new String[0]);
        }
        return fonts;
    }

    /** Every resume template class, found by name (works on a phone, where there is no source tree). */
    public static List<String> templateNames() {
        List<String> names = new ArrayList<>();
        for (String ar : new String[]{"", "ar."}) {
            String sfx = ar.isEmpty() ? "" : "_ar";
            for (int n = 1; n <= 30; n++) {
                for (String c : new String[]{"model_free.Model_free_" + n, "model_free.Model_Free_" + n, "model_paid.Model_" + n}) {
                    try {
                        Class.forName("com.mobotechnology.cvmaker.templates." + ar + c + sfx);
                        names.add(ar + c + sfx);
                    } catch (ClassNotFoundException ignored) {
                    }
                }
            }
        }
        return names;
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
        thread.join(timeoutMs);
        if (thread.isAlive()) {
            stop(thread); // iText layout ignores interrupts
            problem = "hung > " + timeoutMs / 1000 + "s (never finishes)";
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
        String font = pick(r, fonts(ctx)), size = pick(r, FONT_SIZE_DELTAS), margin = pick(r, MARGINS);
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
        try {
            t.stop(); // JDK 17 test runtime only; Android and JDK 20+ refuse, the thread then just keeps running
        } catch (Throwable ignored) {
        }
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

    // ---- languages: name and job title in each script, with the font the app saves for that language ----
    public static final String NOTO = "/assets/fonts/NotoSans.ttf", LANG = "/assets/fonts/lang/";

    // language, font the app picks, first name, last name, job title, rtl
    public static final String[][] LANGUAGES = {
            {"English", NOTO, "Mary-Jane", "O'Neil", "Software Engineer", ""},
            {"German", NOTO, "Jürgen", "Weiß", "Softwareentwickler", ""},
            {"Turkish", NOTO, "Çağrı", "Öztürk", "Yazılım Mühendisi", ""},
            {"Vietnamese", NOTO, "Nguyễn", "Văn An", "Kỹ sư phần mềm", ""},
            {"Russian", NOTO, "Иван", "Петров", "Инженер-программист", ""},
            {"Hindi", LANG + "hindi.ttf", "राहुल", "शर्मा", "सॉफ्टवेयर इंजीनियर", ""},
            {"Marathi", LANG + "marathi.ttf", "प्रिया", "पाटील", "शिक्षिका", ""},
            {"Bengali", LANG + "bengali.ttf", "অমিত", "দাস", "প্রকল্প ব্যবস্থাপক", ""},
            {"Tamil", LANG + "tamil.ttf", "கார்த்திக்", "ராஜா", "மென்பொருள் பொறியாளர்", ""},
            {"Telugu", LANG + "telugu.ttf", "శ్రీనివాస్", "రెడ్డి", "ఉపాధ్యాయుడు", ""},
            {"Thai", LANG + "thai.ttf", "สมชาย", "ใจดี", "วิศวกรซอฟต์แวร์", ""},
            {"Japanese", LANG + "japanese.ttf", "山田", "太郎", "ソフトウェアエンジニア", ""},
            {"Korean", LANG + "korean.ttf", "김", "민준", "소프트웨어 엔지니어", ""},
            {"Arabic", LANG + "arabic.ttf", "محمد", "علي", "مهندس برمجيات", "rtl"},
            {"Urdu", LANG + "arabic.ttf", "عمران", "خان", "سافٹ ویئر انجینئر", "rtl"},
            // English app language (NotoSans) but the name typed in another script: needs CvUtils font fallback
            {"Mixed-Chinese", NOTO, "王", "小明", "Engineer", ""},
            {"Mixed-Korean", NOTO, "김", "민준", "Engineer", ""},
            {"Mixed-Thai", NOTO, "สมชาย", "ใจดี", "Engineer", ""},
            {"Mixed-Tamil", NOTO, "கார்த்திக்", "ராஜா", "Engineer", ""},
            {"Mixed-Arabic-RTL", NOTO, "محمد", "علي", "Engineer", "rtl"},
            // a language font must still show Latin text (emails, company names)
            {"Mixed-Latin-in-Korean-font", LANG + "korean.ttf", "Mary", "Jürgen", "Google", ""},
            {"Mixed-Latin-in-Arabic-font", LANG + "arabic.ttf", "Mary", "Jürgen", "Google", "rtl"},
    };

    public static UserDetailsModel languageModel(String[] lang) throws Exception {
        JSONObject j = new JSONObject();
        j.put("template_name", "template_1");
        for (String k : new String[]{"phone", "email", "country", "city", "streetAddress", "day", "month", "year",
                "userProfilePicUri", "skills", "language", "certification", "interest", "other", "linkedInProfile",
                "facebookProfile", "twitterProfile", "awards", "personalWebsite"}) j.put(k, "");
        j.put("name", lang[2]); j.put("lastName", lang[3]); j.put("profession", lang[4]); j.put("aboutYourself", lang[4]);
        JSONObject job = new JSONObject();
        job.put("companyName", lang[3]); job.put("jobTitle", lang[4]); job.put("startDate", "2020"); job.put("endDate", "2024");
        job.put("summary", lang[4]);
        j.put("work_experience", new JSONArray().put(job));
        j.put("education", new JSONArray());
        j.put("projects", new JSONArray());
        return UserJsonObject.getUserDetailDetainModelJson(j.toString());
    }

    /** Letters of `expected` absent from the PDF text. NFKC folds Arabic presentation forms back to letters. */
    public static String missingLetters(File pdf, String expected) throws Exception {
        PdfReader reader = new PdfReader(pdf.getAbsolutePath());
        StringBuilder text = new StringBuilder();
        for (int p = 1; p <= reader.getNumberOfPages(); p++) text.append(PdfTextExtractor.getTextFromPage(reader, p));
        reader.close();
        String got = Normalizer.normalize(text.toString(), Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
        Set<String> missing = new LinkedHashSet<>();
        Normalizer.normalize(expected, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT).codePoints()
                .filter(Character::isLetter)
                .mapToObj(cp -> new String(Character.toChars(cp)))
                .filter(c -> !got.contains(c))
                .forEach(missing::add);
        return String.join("", missing);
    }

    // ---- save/load: a random user and a field-by-field comparison ----
    public static UserDetailsModel randomUser(Random r) {
        UserDetailsModel m = new UserDetailsModel();
        m.setAboutModel(new AboutModel(t(r), t(r), t(r), t(r), t(r), t(r), t(r), t(r), t(r), t(r), t(r), t(r), t(r)));
        m.setOtherModel(new OtherModel(t(r), t(r), t(r), t(r), t(r), t(r), t(r), t(r), t(r), t(r)));
        ArrayList<EducationModel> edu = new ArrayList<>();
        ArrayList<WorkExperienceModel> exp = new ArrayList<>();
        ArrayList<ProjectModel> proj = new ArrayList<>();
        for (int k = r.nextInt(6); k > 0; k--) edu.add(new EducationModel(t(r), t(r), t(r), t(r), t(r)));
        for (int k = r.nextInt(6); k > 0; k--) exp.add(new WorkExperienceModel(t(r), t(r), t(r), t(r), t(r)));
        for (int k = r.nextInt(6); k > 0; k--) proj.add(new ProjectModel(t(r), t(r), t(r), t(r), t(r)));
        m.setEducationModelArrayList(edu);
        m.setWorkExperienceModelArrayList(exp);
        m.setProjectModelArrayList(proj);
        return m;
    }

    public static String t(Random r) {
        return pick(r, TEXT);
    }

    /** Field-by-field differences between two users, via their String getters. */
    public static String diff(UserDetailsModel a, UserDetailsModel b) throws Exception {
        StringBuilder out = new StringBuilder();
        diffObj("about", a.getAboutModel(), b.getAboutModel(), out);
        diffObj("other", a.getOtherModel(), b.getOtherModel(), out);
        diffList("education", a.getEducationModelArrayList(), b.getEducationModelArrayList(), out);
        diffList("experience", a.getWorkExperienceModelArrayList(), b.getWorkExperienceModelArrayList(), out);
        diffList("projects", a.getProjectModelArrayList(), b.getProjectModelArrayList(), out);
        return out.toString();
    }

    public static void diffList(String name, List<?> a, List<?> b, StringBuilder out) throws Exception {
        // empty rows are dropped on load by design ("if (json.length() != 0)"), rows with all-empty strings are kept
        if (b == null || a.size() != b.size()) {
            out.append(name).append(" count ").append(a.size()).append("->").append(b == null ? "null" : b.size()).append("; ");
            return;
        }
        for (int i = 0; i < a.size(); i++) diffObj(name + "[" + i + "]", a.get(i), b.get(i), out);
    }

    public static void diffObj(String name, Object a, Object b, StringBuilder out) throws Exception {
        if (b == null) {
            out.append(name).append(" missing; ");
            return;
        }
        for (Method g : a.getClass().getMethods()) {
            if (!g.getName().startsWith("get") || g.getParameterCount() != 0 || g.getReturnType() != String.class) continue;
            Object va = g.invoke(a), vb = g.invoke(b);
            if (va == null ? vb != null : !va.equals(vb))
                out.append(name).append(".").append(g.getName().substring(3)).append(" '").append(clip(va)).append("'->'").append(clip(vb)).append("'; ");
        }
    }

    public static String clip(Object o) {
        String s = String.valueOf(o);
        return s.length() > 30 ? s.substring(0, 30) + "…" : s;
    }
}
