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

import static com.mobotechnology.cvmaker.templates.Scenarios.LANGUAGES;
import static com.mobotechnology.cvmaker.templates.Scenarios.languageModel;
import static com.mobotechnology.cvmaker.templates.Scenarios.missingLetters;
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

    @Test
    public void everyLanguageShowsUpInEveryTemplate() throws Exception {
        Context ctx = RuntimeEnvironment.getApplication();
        List<String[]> templates = new ArrayList<>();
        for (String t : Scenarios.templateNames()) templates.add(new String[]{t});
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
                            .newInstance(languageModel(lang), fos, ctx, "");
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
}
