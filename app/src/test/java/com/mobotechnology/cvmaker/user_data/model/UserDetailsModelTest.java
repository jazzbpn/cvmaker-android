package com.mobotechnology.cvmaker.user_data.model;

import android.app.Application;
import android.content.Context;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.module.form.about.model.AboutModel;
import com.mobotechnology.cvmaker.module.form.education.model.EducationModel;
import com.mobotechnology.cvmaker.module.form.experience.model.WorkExperienceModel;
import com.mobotechnology.cvmaker.module.form.other_info.model.OtherModel;
import com.mobotechnology.cvmaker.module.form.projects.model.ProjectModel;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Collections;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = 35)
public class UserDetailsModelTest {

    @Test
    public void emptyLastNameGetsPlaceholderWithoutOverwritingFirstName() {
        Context ctx = RuntimeEnvironment.getApplication();
        AboutModel about = new AboutModel("Ann", "", "", "", "", "", "", "", "", "", "", "", "");
        new UserDetailsModel(ctx, about,
                new ArrayList<>(Collections.singletonList(new EducationModel("", "", "", "", ""))),
                new ArrayList<>(Collections.singletonList(new WorkExperienceModel("", "", "", "", ""))),
                new ArrayList<>(Collections.singletonList(new ProjectModel("", "", "", "", ""))),
                new OtherModel("", "", "", "", "", "", "", "", "", ""));

        assertEquals("Ann", about.getName());
        assertEquals(ctx.getString(R.string.yourLastName), about.getLastName());
    }
}
