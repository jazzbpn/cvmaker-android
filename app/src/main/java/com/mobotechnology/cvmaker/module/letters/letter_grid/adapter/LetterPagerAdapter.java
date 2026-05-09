package com.mobotechnology.cvmaker.module.letters.letter_grid.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatSeekBar;
import androidx.viewpager.widget.PagerAdapter;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.date_utils.DateUtils;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.form.about.model.AboutModel;
import com.mobotechnology.cvmaker.module.letters.letter_grid.model.LetterListModel;
import com.mobotechnology.cvmaker.singleton.UserJsonObject;

import java.util.ArrayList;

//import android.support.v4.view.PagerAdapter;
//import androidx.appcompat.widget.AppCompatSeekBar;

public class LetterPagerAdapter extends PagerAdapter {

    private Context context;
    private LayoutInflater layoutInflater;
    private ArrayList<LetterListModel> arrayList;
    private AboutModel aboutModel;

    public LetterPagerAdapter(Context context, ArrayList<LetterListModel> arrayList) {
        this.context = context;
        this.arrayList = arrayList;
        layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        aboutModel = UserJsonObject.getUserDetailDetainModelJson(
                MySQLiteAdapter.getUserDataFromTable(), AppConstants.ABOUT_MODEL).getAboutModel();

    }

    @Override
    public int getCount() {
        return arrayList.size();
    }

    @Override
    public boolean isViewFromObject(View view, Object object) {
        return view == object;
    }

    @Override
    public Object instantiateItem(ViewGroup container, final int position) {
        View itemView = layoutInflater.inflate(R.layout.slider_item_letter, container, false);

        TextView title = itemView.findViewById(R.id.title);
        final TextView content = itemView.findViewById(R.id.content);
        AppCompatSeekBar seekBar = itemView.findViewById(R.id.seekbar);
        title.setText(arrayList.get(position).getTitle());
        title.setBackgroundColor(arrayList.get(position).getBackgroundColor());
        String contentString = getAboutModelStringFromDatabase() + "\n\n" +
                arrayList.get(position).getContent() + "\n\n" +
                getCoverLetterFooter();
        content.setText(contentString);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                content.setTextSize(8 + progress / 18);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        container.addView(itemView);
        return itemView;
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        container.removeView((LinearLayout) object);
    }

    private String getAboutModelStringFromDatabase() {

        String aboutMe = aboutModel.getName() + " " + aboutModel.getLastName() + "\n" +
                aboutModel.getPhone() + "\n" +
                aboutModel.getEmail() + "\n\n" +
                DateUtils.getCurrentDateWithMonthName();


        return aboutMe;

    }

    private String getCoverLetterFooter() {

        String fullName = aboutModel.getName() + " " + aboutModel.getLastName();

        return fullName;

    }
}