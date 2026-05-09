package com.mobotechnology.cvmaker.module.other.language;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.LanguageUtils;
import com.mobotechnology.cvmaker.module.main.fragment.LanguageDialogFragment;
import com.mobotechnology.cvmaker.singleton.AppSingleton;

import butterknife.BindView;
import butterknife.ButterKnife;

public class LanguageActivity extends AppCompatActivity {

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    @BindView(R.id.radio_group)
    RadioGroup radioGrp;

    @BindView(R.id.chooseButton)
    AppCompatButton chooseButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language);
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.selectLanguage);
        }
        AppSingleton.getInstance().showBannedAd(this,  coordinatorLayout);


        //get string array from source
        String[] languageArray = getResources().getStringArray(R.array.languageItems);
        selectedLanguage = languageArray[0];

        //create radio buttons
        for (int i = 0; i < languageArray.length; i++) {
            RadioButton radioButton = new RadioButton(this);
            radioButton.setPadding(50, 50, 50, 50);
            radioButton.setText(languageArray[i]);
            radioButton.setId(i);
            LinearLayout.LayoutParams param = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            radioButton.setLayoutParams(param);
            radioGrp.addView(radioButton);
        }

        //set listener to radio button group
        radioGrp.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                selectedLanguage = languageArray[checkedId];
            }
        });


        chooseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                LanguageUtils.onLanguageSelected(selectedLanguage, LanguageActivity.this);
            }
        });
    }
    String selectedLanguage =  "";

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_language, menu);
        return true;
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == android.R.id.home) {

            finish();
            overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);

        } else if (id == R.id.action_info) {
            LanguageDialogFragment.newInstance().show(getSupportFragmentManager(), "");
        }

        return super.onOptionsItemSelected(item);

    }

}