package com.mobotechnology.cvmaker.module.other.exported_resume.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.module.other.exported_resume.listener.ExportRecyclerListItemClick;
import com.mobotechnology.cvmaker.module.other.exported_resume.model.CvListModel;

import java.util.ArrayList;

//import androidx.recyclerview.widget.RecyclerView;

/**
 * Created by Dell on 4/8/2016.
 */
public class ExportedResumeGridAdapter extends RecyclerView.Adapter<ExportedResumeGridAdapter.ViewHolder> {

    private static final String TAG = ExportedResumeGridAdapter.class.getSimpleName();
    private Context context;
    private ArrayList<CvListModel> cvListModels;
    private ExportRecyclerListItemClick exportRecyclerListItemClick;

    public ExportedResumeGridAdapter(Context context, ArrayList<CvListModel> cvListModels) {
        this.context = context;
        this.cvListModels = cvListModels;
        exportRecyclerListItemClick = (ExportRecyclerListItemClick) context;
        AppUtils.showLog(TAG, "TopicListAdapter");

    }


    @Override
    public ExportedResumeGridAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ViewHolder(
                LayoutInflater.from(parent.getContext()).inflate(R.layout.single_row_file_list, parent, false)
        );
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        holder.fileName.setText(cvListModels.get(position).getFileName());
        if (holder.fileName.getText().toString().equals(AppConstants.FILE_CODE_EXTERNAL + ".pdf")) {
            holder.renameResume.setVisibility(View.INVISIBLE);
        } else {
            holder.renameResume.setVisibility(View.VISIBLE);
        }

    }


    @Override
    public int getItemCount() {
        return cvListModels.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        TextView fileName;
        ImageView renameResume;

        public ViewHolder(View itemView) {
            super(itemView);
            fileName = itemView.findViewById(R.id.fileName);
            renameResume = itemView.findViewById(R.id.rename_resume);
            renameResume.setOnClickListener(this);
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {

            if (view.getId() == R.id.rename_resume) {

                exportRecyclerListItemClick.onRenameIconClicked(getAdapterPosition(), view);

            } else {

                exportRecyclerListItemClick.onListItemClick(getAdapterPosition());

            }

        }

    }
}
