package com.mobotechnology.cvmaker.module.other.app_feedback.adapter;

import android.content.Context;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.module.other.app_feedback.model.NPSModel;

import java.util.ArrayList;

//import androidx.recyclerview.widget.RecyclerView;

public class RecyclerViewAdapter extends RecyclerView.Adapter<RecyclerViewAdapter.ItemRowHolder> {

    private ArrayList<NPSModel> dataList;
    private Context mContext;
    private com.mobotechnology.cvmaker.module.other.app_feedback.event_bus.RecyclerListItemClick onListClick;

    int previouslyClickedAt = -1;

    public RecyclerViewAdapter(Context context, ArrayList<NPSModel> dataList) {
        this.dataList = dataList;
        this.mContext = context;
        onListClick = (com.mobotechnology.cvmaker.module.other.app_feedback.event_bus.RecyclerListItemClick) context;

    }

    @Override
    public ItemRowHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ItemRowHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.single_row_nps, null));

    }

    @Override
    public void onBindViewHolder(ItemRowHolder itemRowHolder, int i) {

        DisplayMetrics displayMetrics = new DisplayMetrics();
        WindowManager windowmanager = (WindowManager) mContext.getApplicationContext().getSystemService(Context.WINDOW_SERVICE);
        assert windowmanager != null;
        windowmanager.getDefaultDisplay().getMetrics(displayMetrics);
        int deviceWidth = displayMetrics.widthPixels;

        itemRowHolder.itemTitle.setWidth(deviceWidth / 13);
        itemRowHolder.itemTitle.setText(dataList.get(i).getNumber());
        itemRowHolder.itemTitle.setBackgroundColor(dataList.get(i).getBackgroundColor());
        itemRowHolder.itemTitle.setTextColor(dataList.get(i).getTextColor());

    }

    @Override
    public int getItemCount() {
        return (null != dataList ? dataList.size() : 0);
    }

    public class ItemRowHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private TextView itemTitle;


        private ItemRowHolder(View view) {
            super(view);

            this.itemTitle = view.findViewById(R.id.itemTitle);
            this.itemTitle.setOnClickListener(this);

        }

        @Override
        public void onClick(View v) {

            onListClick.onRecyclerItemClicked(getAdapterPosition());
            itemTitle.setVisibility(View.VISIBLE);

            /** Task for saved NPS(Net Promoter Score) */
            try {
                String savedNPS = AppUtils.getDataFromPreferences(mContext, AppConstants.APP_NPS);
                if (!savedNPS.isEmpty()) {
                    dataList.get(Integer.parseInt(savedNPS)).setTextColor(mContext.getResources().getColor(R.color.dark_grey));
                    dataList.get(Integer.parseInt(savedNPS)).setBackgroundColor(mContext.getResources().getColor(R.color.white));

                }
            }catch (Exception ex){
                ex.printStackTrace();
            }


            if (previouslyClickedAt == -1) {

                dataList.get(getAdapterPosition()).setTextColor(mContext.getResources().getColor(R.color.white));
                dataList.get(getAdapterPosition()).setBackgroundColor(mContext.getResources().getColor(R.color.accent));

            } else {

                dataList.get(previouslyClickedAt).setTextColor(mContext.getResources().getColor(R.color.dark_grey));
                dataList.get(previouslyClickedAt).setBackgroundColor(mContext.getResources().getColor(R.color.white));

                dataList.get(getAdapterPosition()).setTextColor(mContext.getResources().getColor(R.color.white));
                dataList.get(getAdapterPosition()).setBackgroundColor(mContext.getResources().getColor(R.color.accent));

            }


            AppUtils.saveDataInPreferences(mContext, AppConstants.APP_NPS, getAdapterPosition() + "");
            previouslyClickedAt = getAdapterPosition();
            notifyDataSetChanged();

        }
    }

}