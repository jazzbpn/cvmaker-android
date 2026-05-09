package com.mobotechnology.cvmaker.module.main;
import android.content.Context;
import androidx.appcompat.app.AppCompatActivity;
import com.mobotechnology.cvmaker.app_utils.LanguageUtils;


public class BaseActivity extends AppCompatActivity {
    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(newBase);
        LanguageUtils.setLocaleLanguage(getBaseContext());
    }
}
