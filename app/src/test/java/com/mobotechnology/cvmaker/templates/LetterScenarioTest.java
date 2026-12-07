package com.mobotechnology.cvmaker.templates;

import android.app.Application;
import android.content.Context;

import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.templates.letter.MyLetter;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.PdfTextExtractor;
import com.mobotechnology.cvmaker.singleton.UserJsonObject;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.mobotechnology.cvmaker.templates.ResumeScenarioMatrixTest.TEXT;
import static com.mobotechnology.cvmaker.templates.ResumeScenarioMatrixTest.applyPrefs;
import static com.mobotechnology.cvmaker.templates.ResumeScenarioMatrixTest.pick;
import static com.mobotechnology.cvmaker.templates.ResumeScenarioMatrixTest.renderProblem;
import static com.mobotechnology.cvmaker.templates.ResumeScenarioMatrixTest.repeat;
import static com.mobotechnology.cvmaker.templates.ResumeScenarioMatrixTest.userJson;
import static org.junit.Assert.assertTrue;

/** The standalone cover letter (LetterGeneratorService -> MyLetter) across 500 user/settings scenarios. */
@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = 35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class LetterScenarioTest {

    static final String REAL_LETTER = "Dear Hiring Manager,\n\nI am writing to apply for the Senior Engineer role. "
            + repeat("Over the last eight years I have led teams that shipped products used by millions. ", 25)
            + "\n\nI look forward to hearing from you.";

    @Test
    public void rendersReadableLetterForEveryScenario() throws Exception {
        Context ctx = RuntimeEnvironment.getApplication();
        List<String> failures = new ArrayList<>();
        int scenarios = 500;
        for (int i = 0; i < scenarios; i++) {
            Random r = new Random(10_000 + i);
            String desc = applyPrefs(ctx, r, i);
            boolean rtl = r.nextInt(5) == 0;
            AppUtils.saveDataInPreferences(ctx, AppConstants.SELECTED_LANGUAGE, rtl ? "ar" : "");
            String header = pick(r, TEXT), footer = pick(r, TEXT);
            String body = r.nextInt(3) == 0 ? REAL_LETTER : pick(r, TEXT);
            String color = pick(r, ResumeScenarioMatrixTest.COLORS);
            String problem = renderProblem(new File(ctx.getFilesDir(), "letter.pdf"),
                    fos -> new MyLetter(ctx, fos, header, body, footer, color));
            if (problem != null && !problem.startsWith("slow "))
                failures.add("#" + i + " [" + desc + " rtl=" + rtl + " body=" + body.length() + "] " + problem);
        }
        assertTrue(failures.size() + "/" + scenarios + " letters failed:\n" + String.join("\n", failures), failures.isEmpty());
    }

    /** "Include cover letter" must put the letter into the resume PDF, including with a page margin set. */
    @Test
    public void coverLetterInsideResumeIsInThePdf() throws Exception {
        Context ctx = RuntimeEnvironment.getApplication();
        List<String> failures = new ArrayList<>();
        // matrix scenarios where "include cover letter" + a page margin made iText log "Infinite table loop"
        for (int scenario : new int[]{1, 15, 17, 18, 27, 38, 58, 66, 72})
        for (String template : new String[]{"model_free.Model_free_1", "model_paid.Model_19", "ar.model_paid.Model_13_ar"}) {
            Random r = new Random(scenario);
            applyPrefs(ctx, r, scenario);
            String json = userJson(r, scenario);
            AppUtils.saveDataInPreferences(ctx, AppConstants.COVER_LETTER_SECTION_ENABLED, "true");
            AppUtils.saveDataInPreferences(ctx, AppConstants.COVER_LETTER_HEADER, "Dear Hiring Manager");
            UserDetailsModel m = UserJsonObject.getUserDetailDetainModelJson(json);
            File out = new File(ctx.getFilesDir(), "cl.pdf");
            try (FileOutputStream fos = new FileOutputStream(out)) {
                Class.forName("com.mobotechnology.cvmaker.templates." + template)
                        .getConstructor(UserDetailsModel.class, FileOutputStream.class, Context.class, String.class)
                        .newInstance(m, fos, ctx, "");
            }
            PdfReader reader = new PdfReader(out.getAbsolutePath());
            StringBuilder text = new StringBuilder();
            for (int p = 1; p <= reader.getNumberOfPages(); p++) text.append(PdfTextExtractor.getTextFromPage(reader, p));
            reader.close();
            if (!text.toString().contains("Hiring Manager")) failures.add(template + " scenario #" + scenario + ": cover letter missing");
        }
        assertTrue(String.join("\n", failures), failures.isEmpty());
    }
}
