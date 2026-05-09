package com.mobotechnology.cvmaker.module.other.tutorial.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.module.other.tutorial.model.VideoModel;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.listener.OnListItemClicked;

import java.util.List;

//import androidx.recyclerview.widget.RecyclerView;

public class DataAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    private List<VideoModel> modelList;
    private Context context;
    private OnListItemClicked onListItemClicked;

    public DataAdapter(Context context, List<VideoModel> interviewModelList) {
        this.context = context;
        this.modelList = interviewModelList;
        onListItemClicked = (OnListItemClicked) context;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = null;
        if (viewType == TYPE_HEADER) {
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.header_video_view, parent, false);
            return new HeaderViewHolder(itemView);
        } else {
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.single_row_video_tutorial, parent, false);
            return new ItemViewHolder(itemView);
        }
    }


    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {

        } else {

            VideoModel videoModel = modelList.get(position - 1);
            String title = videoModel.getTitle();
            ((ItemViewHolder) holder).title.setText(title);
            ((ItemViewHolder) holder).counter.setText(position + "");

        }

    }

    @Override
    public int getItemCount() {
        return modelList.size() + 1;
    }

    @Override
    public int getItemViewType(int position) {
        if (position == 0) {
            return TYPE_HEADER;
        } else {
            return TYPE_ITEM;
        }
    }

    public class ItemViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        public TextView title, counter;

        public ItemViewHolder(View view) {
            super(view);
            title = view.findViewById(R.id.title);
            counter = view.findViewById(R.id.text_view_counter);
            title.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            onListItemClicked.onSectionListItemClick(getAdapterPosition());
        }
    }

    class HeaderViewHolder extends RecyclerView.ViewHolder {

        public HeaderViewHolder(View itemView) {
            super(itemView);

        }
    }
}