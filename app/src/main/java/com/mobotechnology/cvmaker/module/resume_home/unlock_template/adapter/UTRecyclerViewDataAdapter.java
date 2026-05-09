package com.mobotechnology.cvmaker.module.resume_home.unlock_template.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.view_utils.SpacesItemDecoration;
import com.mobotechnology.cvmaker.module.resume_home.unlock_template.bus.RecyclerListItemClick;
import com.mobotechnology.cvmaker.module.resume_home.unlock_template.model.UTSectionDataModel;
import com.mobotechnology.cvmaker.module.resume_home.unlock_template.model.UTSingleTemplateModel;

import java.util.ArrayList;

//import android.support.v7.widget.GridLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;

public class UTRecyclerViewDataAdapter extends RecyclerView.Adapter<UTRecyclerViewDataAdapter.ItemRowHolder> {

    private ArrayList<UTSectionDataModel> dataList;
    private Context mContext;
    private RecyclerListItemClick onListClick;


    public UTRecyclerViewDataAdapter(Context context, ArrayList<UTSectionDataModel> dataList) {
        this.dataList = dataList;
        this.mContext = context;
        onListClick = (RecyclerListItemClick) context;

    }

    @Override
    public ItemRowHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ItemRowHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.single_row_ut_section, null));

    }

    @Override
    public void onBindViewHolder(final ItemRowHolder itemRowHolder, int i) {

        ArrayList<UTSingleTemplateModel> templateModelArrayList = dataList.get(i).getTemplateModelArrayList();
        String sectionName = dataList.get(i).getHeaderTitle();

        itemRowHolder.itemTitle.setText(sectionName.toUpperCase());
        UTTemplateChooserAdapter itemListDataAdapter = new UTTemplateChooserAdapter(mContext, templateModelArrayList , dataList.get(i).getHeaderTitle());

        itemRowHolder.recycler_view_list.setAdapter(itemListDataAdapter);

        // TODO for previous selected item
//        itemRowHolder.recycler_view_list.post(new Runnable() {
//            @Override
//            public void run() {
//                // Call smooth scroll
//                itemRowHolder.recycler_view_list.smoothScrollToPosition(1);
//            }
//        });

    }

    @Override
    public int getItemCount() {
        return (null != dataList ? dataList.size() : 0);
    }

    public class ItemRowHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private TextView itemTitle;
        private RecyclerView recycler_view_list;


        private ItemRowHolder(View view) {
            super(view);

            this.itemTitle = view.findViewById(R.id.itemTitle);
            this.recycler_view_list = view.findViewById(R.id.recycler_view_list);
            this.recycler_view_list.setOnClickListener(this);
            this.recycler_view_list.setHasFixedSize(true);
            this.recycler_view_list.setLayoutManager(new GridLayoutManager(mContext, 2));
            this.recycler_view_list.addItemDecoration(new SpacesItemDecoration(2 , 25 , false));
            this.recycler_view_list.setDrawingCacheEnabled(true);
            this.recycler_view_list.setDrawingCacheQuality(View.DRAWING_CACHE_QUALITY_HIGH);

        }

        @Override
        public void onClick(View v) {

            onListClick.onRecyclerItemClicked(dataList.get(getAdapterPosition()).getHeaderTitle());

        }
    }

}