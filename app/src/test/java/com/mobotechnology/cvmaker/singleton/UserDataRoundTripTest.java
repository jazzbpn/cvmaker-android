package com.mobotechnology.cvmaker.singleton;

import android.app.Application;
import android.content.Context;

import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.form.about.model.AboutModel;
import com.mobotechnology.cvmaker.module.form.education.model.EducationModel;
import com.mobotechnology.cvmaker.module.form.experience.model.WorkExperienceModel;
import com.mobotechnology.cvmaker.module.form.other_info.model.OtherModel;
import com.mobotechnology.cvmaker.module.form.projects.model.ProjectModel;
import com.mobotechnology.cvmaker.templates.model_free.Model_free_1;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.File;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import static com.mobotechnology.cvmaker.templates.ResumeScenarioMatrixTest.TEXT;
import static com.mobotechnology.cvmaker.templates.ResumeScenarioMatrixTest.pick;
import static com.mobotechnology.cvmaker.templates.ResumeScenarioMatrixTest.renderProblem;
import static com.mobotechnology.cvmaker.templates.ResumeScenarioMatrixTest.userJson;
import static org.junit.Assert.assertTrue;

/**
 * What the user typed must come back unchanged after save -> SQLite -> load, and data saved by older app
 * versions or restored from the account (missing keys) must still load and render.
 */
@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = 35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class UserDataRoundTripTest {

    Context ctx;

    @Before
    public void setUp() {
        ctx = RuntimeEnvironment.getApplication();
        new MySQLiteAdapter(ctx); // opens the app database, as the Application does
    }

    @Test
    public void everythingTypedComesBackAfterSaveAndLoad() throws Exception {
        List<String> failures = new ArrayList<>();
        for (int i = 0; i < 300; i++) {
            UserDetailsModel typed = randomUser(new Random(20_000 + i));
            UserJsonObject.getInstance().saveUserDetailModelToDatabaseMakingJsonObject(ctx, typed, "template_1", false);
            UserDetailsModel loaded = UserJsonObject.getUserDetailDetainModelJson(MySQLiteAdapter.getUserDataFromTable());
            String diff = diff(typed, loaded);
            if (!diff.isEmpty()) failures.add("#" + i + ": " + diff);
        }
        assertTrue(failures.size() + "/300 users lost data:\n" + String.join("\n", failures), failures.isEmpty());
    }

    @Test
    public void dataWithAMissingKeyStillLoadsAndRenders() throws Exception {
        String full = userJson(new Random(7), 7);
        List<String> failures = new ArrayList<>();
        for (Iterator<String> it = new JSONObject(full).keys(); it.hasNext(); ) {
            String key = it.next();
            JSONObject j = new JSONObject(full);
            j.remove(key);
            UserDetailsModel m = UserJsonObject.getUserDetailDetainModelJson(j.toString());
            if (m.getAboutModel() == null || m.getOtherModel() == null || m.getEducationModelArrayList() == null
                    || m.getWorkExperienceModelArrayList() == null || m.getProjectModelArrayList() == null) {
                failures.add("without '" + key + "': whole resume lost (load gave empty sections)");
                continue;
            }
            String problem = renderProblem(new File(ctx.getFilesDir(), "k.pdf"), fos -> new Model_free_1(m, fos, ctx, ""));
            if (problem != null && !problem.startsWith("slow ")) failures.add("without '" + key + "': " + problem);
        }
        assertTrue(String.join("\n", failures), failures.isEmpty());
    }

    static UserDetailsModel randomUser(Random r) {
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

    static String t(Random r) {
        return pick(r, TEXT);
    }

    /** Field-by-field differences between two users, via their String getters. */
    static String diff(UserDetailsModel a, UserDetailsModel b) throws Exception {
        StringBuilder out = new StringBuilder();
        diffObj("about", a.getAboutModel(), b.getAboutModel(), out);
        diffObj("other", a.getOtherModel(), b.getOtherModel(), out);
        diffList("education", a.getEducationModelArrayList(), b.getEducationModelArrayList(), out);
        diffList("experience", a.getWorkExperienceModelArrayList(), b.getWorkExperienceModelArrayList(), out);
        diffList("projects", a.getProjectModelArrayList(), b.getProjectModelArrayList(), out);
        return out.toString();
    }

    static void diffList(String name, List<?> a, List<?> b, StringBuilder out) throws Exception {
        // empty rows are dropped on load by design ("if (json.length() != 0)"), rows with all-empty strings are kept
        if (b == null || a.size() != b.size()) {
            out.append(name).append(" count ").append(a.size()).append("->").append(b == null ? "null" : b.size()).append("; ");
            return;
        }
        for (int i = 0; i < a.size(); i++) diffObj(name + "[" + i + "]", a.get(i), b.get(i), out);
    }

    static void diffObj(String name, Object a, Object b, StringBuilder out) throws Exception {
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

    static String clip(Object o) {
        String s = String.valueOf(o);
        return s.length() > 30 ? s.substring(0, 30) + "…" : s;
    }
}
