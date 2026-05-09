package com.mobotechnology.cvmaker.module.letters.letter_grid.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.module.letters.letter_grid.listener.RecyclerListItemClick;
import com.mobotechnology.cvmaker.module.letters.letter_grid.model.LetterListModel;

import java.util.ArrayList;

//import androidx.recyclerview.widget.RecyclerView;

/**
 * Created by Dell on 4/8/2016.
 */
public class LetterGridAdapter extends RecyclerView.Adapter<LetterGridAdapter.ViewHolder> {

    private static final String TAG = LetterGridAdapter.class.getSimpleName();
    private Context context;
    private ArrayList<LetterListModel> cvListModels;
    private RecyclerListItemClick exportRecyclerListItemClick;

    public LetterGridAdapter(Context context, ArrayList<LetterListModel> cvListModels) {
        this.context = context;
        this.cvListModels = cvListModels;
        exportRecyclerListItemClick = (RecyclerListItemClick) context;
        AppUtils.showLog(TAG, "TopicListAdapter");

    }


    @Override
    public LetterGridAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ViewHolder(
                LayoutInflater.from(parent.getContext()).inflate(R.layout.single_row_letter_list, parent, false)
        );
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        holder.title.setText(cvListModels.get(position).getTitle());
        holder.title.setBackgroundColor(cvListModels.get(position).getBackgroundColor());

    }


    @Override
    public int getItemCount() {
        return cvListModels.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        TextView title;

        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.name);
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {

            exportRecyclerListItemClick.onListItemClick(getAdapterPosition());

        }

    }
}
