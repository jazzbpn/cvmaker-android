package com.mobotechnology.cvmaker.module.premium.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatRatingBar;
import androidx.viewpager.widget.PagerAdapter;

import com.mobotechnology.cvmaker.R;

import java.util.List;

//import android.support.v4.view.PagerAdapter;
//import androidx.appcompat.widget.AppCompatRatingBar;

public class ViewPagerAdapter extends PagerAdapter {

    private Context mContext;
    private List<String> titleList;
    private List<String> userList;
    private List<String> contentList;

    public ViewPagerAdapter(Context context, List<String> titleList, List<String> userList, List<String> contentList) {
        mContext = context;
        this.titleList = titleList;
        this.userList = userList;
        this.contentList = contentList;
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        container.removeView((View) object);
    }

    @Override
    public int getCount() {
        return titleList.size();
    }

    @Override
    public boolean isViewFromObject(View view, Object object) {
        return view == object;
    }

    @Override
    public Object instantiateItem(ViewGroup container, final int position) {
        LayoutInflater inflater = LayoutInflater.from(mContext);
        ViewGroup view = (ViewGroup) inflater.inflate(R.layout.rating_pager_single, container, false);

        TextView short_message = view.findViewById(R.id.short_message);
        TextView user_name = view.findViewById(R.id.user_name);
        TextView user_message = view.findViewById(R.id.user_message);
        AppCompatRatingBar rating_bar = view.findViewById(R.id.rating_bar);

        if(position == 3){
            rating_bar.setRating(4.5f);
        }else {
            rating_bar.setRating(5);
        }
        rating_bar.setIsIndicator(true);
        rating_bar.setStepSize(0.1f);
        short_message.setText(titleList.get(position));
        user_name.setText(userList.get(position));
        user_message.setText(contentList.get(position));

        container.addView(view);
        return view;
    }
}