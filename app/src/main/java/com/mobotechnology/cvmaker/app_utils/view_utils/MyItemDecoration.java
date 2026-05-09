package com.mobotechnology.cvmaker.app_utils.view_utils;

import android.content.Context;
import android.graphics.Rect;
import android.os.Build;
import android.view.View;

import androidx.annotation.DimenRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

//import android.support.annotation.DimenRes;
//import android.support.annotation.DrawableRes;
//import android.support.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;

public class MyItemDecoration extends RecyclerView.ItemDecoration {

    private Context context;
    private List<Integer> colorList = new ArrayList<>();
    private int mItemOffset;
    private int mOddBackground;
    private int mEvenBackground;

    public MyItemDecoration(int itemOffset) {
        mItemOffset = itemOffset;
    }

    /**
     * Highlight and UnHighlight ListRow
     **/
    public MyItemDecoration(@DrawableRes int oddBackground, @DrawableRes int evenBackground) {
        mOddBackground = oddBackground;
        mEvenBackground = evenBackground;
    }


    /**
     * Grid Spacing Decoration
     **/

    public MyItemDecoration(@NonNull Context context, @DimenRes int itemOffsetId) {
        this(context.getResources().getDimensionPixelSize(itemOffsetId));
        this.context = context;
    }

    /**
     * Grid Item Tint Color Decoration. It works but doing task in next way.
     **/
//    public MyItemDecoration(Context context, List<Integer> colorList) {
//        this.colorList = colorList;
//        this.context = context;
//    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent,
                               RecyclerView.State state) {
        super.getItemOffsets(outRect, view, parent, state);

        /**Grid Spacing Decoration**/
        outRect.set(mItemOffset, mItemOffset, mItemOffset, mItemOffset);

        /**Highlight and UnHighlight ListRow**/
        int position = parent.getChildAdapterPosition(view);
        view.setBackgroundResource(position % 2 == 0 ? mEvenBackground : mOddBackground);

        /**Grid Item Tint Color Decoration**/
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!colorList.isEmpty())
                view.setForeground(context.getResources().getDrawable(colorList.get(position)));

        }
    }

}