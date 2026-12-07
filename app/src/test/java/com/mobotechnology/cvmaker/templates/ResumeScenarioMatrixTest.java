package com.mobotechnology.cvmaker.templates;

import android.app.Application;
import android.content.Context;

import com.mobotechnology.cvmaker.singleton.UserJsonObject;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.ParameterizedRobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;

import static com.mobotechnology.cvmaker.templates.Scenarios.COLORS;
import static com.mobotechnology.cvmaker.templates.Scenarios.applyPrefs;
import static com.mobotechnology.cvmaker.templates.Scenarios.pick;
import static com.mobotechnology.cvmaker.templates.Scenarios.renderProblem;
import static com.mobotechnology.cvmaker.templates.Scenarios.shape;
import static com.mobotechnology.cvmaker.templates.Scenarios.userJson;
import static org.junit.Assert.assertTrue;

/**
 * Renders every resume template against SCENARIOS realistic user profiles, through the same path
 * the app uses (saved JSON -> UserJsonObject -> template -> PDF), and checks each output is a
 * readable PDF. Templates swallow their own errors, so a failure shows up as a blank/broken PDF
 * or as a stack trace on stderr; both are caught here.
 *
 * Data, settings and checks live in Scenarios (shared with the on-device test, DeviceScenarioTest).
 * 56 templates x 90 scenarios = 5,040 renders. Run: ./gradlew testProDebugUnitTest --tests '*ScenarioMatrix*'
 */
@RunWith(ParameterizedRobolectricTestRunner.class)
@Config(application = Application.class, sdk = 35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ResumeScenarioMatrixTest {

    static final int SCENARIOS = Integer.getInteger("scenarios", 90);
    static final int ONLY = Integer.getInteger("only", -1); // replay one scenario: -Donly=19

    @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
    public static Collection<Object[]> templates() {
        List<Object[]> params = new ArrayList<>();
        for (String t : Scenarios.templateNames()) params.add(new Object[]{t});
        return params;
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
}
