package com.mobotechnology.cvmaker.templates;

import android.app.Application;
import android.content.Context;

import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.PdfTextExtractor;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.singleton.UserJsonObject;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.File;
import java.io.FileOutputStream;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.junit.Assert.assertTrue;

/**
 * For each app language, with the font the app saves for it (LanguageUtils.saveFontAndStyleWithLanguageName),
 * a name and job title in that script must come out in the PDF text of every template. iText's FontSelector
 * silently drops characters no font covers, so a wrong font means a blank name, not a crash.
 * Set -DlangPdfDir=/some/dir to keep one PDF per language for a visual check.
 */
@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = 35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class LanguageCoverageTest {

    static final String NOTO = "/assets/fonts/NotoSans.ttf", LANG = "/assets/fonts/lang/";

    // language, font the app picks, first name, last name, job title, rtl
    static final String[][] LANGUAGES = {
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

    @Test
    public void everyLanguageShowsUpInEveryTemplate() throws Exception {
        Context ctx = RuntimeEnvironment.getApplication();
        List<String[]> templates = new ArrayList<>();
        for (Object[] t : ResumeScenarioMatrixTest.templates()) templates.add(new String[]{(String) t[0]});
        String keepDir = System.getProperty("langPdfDir", "");
        List<String> failures = new ArrayList<>();

        for (String[] lang : LANGUAGES) {
            boolean rtl = !lang[5].isEmpty();
            for (String[] t : templates) {
                if (t[0].startsWith("ar.") != rtl) continue; // the app uses the _ar templates for RTL languages
                ctx.getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE).edit().clear().commit();
                AppUtils.saveDataInPreferences(ctx, AppConstants.SELECTED_FONT_STYLE, lang[1]);
                File out = new File(ctx.getFilesDir(), "lang.pdf");
                try (FileOutputStream fos = new FileOutputStream(out)) {
                    Class.forName("com.mobotechnology.cvmaker.templates." + t[0])
                            .getConstructor(UserDetailsModel.class, FileOutputStream.class, Context.class, String.class)
                            .newInstance(model(lang), fos, ctx, "");
                }
                String missing = missingLetters(out, lang[2] + lang[3] + lang[4]);
                if (!missing.isEmpty()) failures.add(lang[0] + " in " + t[0] + ": missing " + missing);
                if (!keepDir.isEmpty() && t[0].matches("(ar\\.)?model_free\\.Model_free_1(_ar)?")) {
                    new File(keepDir).mkdirs();
                    java.nio.file.Files.copy(out.toPath(), new File(keepDir, lang[0] + ".pdf").toPath(),
                            java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
        assertTrue(failures.size() + " language/template pairs lose text:\n" + String.join("\n", failures), failures.isEmpty());
    }

    static UserDetailsModel model(String[] lang) throws Exception {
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
    static String missingLetters(File pdf, String expected) throws Exception {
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
}
