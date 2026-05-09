package com.mobotechnology.cvmaker.module.other.interview_qn.adapter;

//import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.module.other.interview_qn.model.InterviewModel;

import java.util.List;

public class InterviewQnAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    private List<InterviewModel> interviewModelList;

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView title, message;

        public MyViewHolder(View view) {
            super(view);
            title = view.findViewById(R.id.title);
            message = view.findViewById(R.id.message);
        }
    }


    public InterviewQnAdapter(List<InterviewModel> interviewModelList) {
        this.interviewModelList = interviewModelList;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = null;
        if (viewType == TYPE_HEADER) {
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.header_interview_qn, parent, false); // TODO OUT OF MEMORY ERROR
            return new HeaderViewHolder(itemView);
        } else {
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.single_row_interview_qn, parent, false);
            return new MyViewHolder(itemView);
        }
    }


    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {

        } else {

            InterviewModel interviewModel = interviewModelList.get(position - 1);
            String title = position + ". " + interviewModel.getTitle();
            ((MyViewHolder) holder).title.setText(title);
            ((MyViewHolder) holder).message.setText(interviewModel.getMessage());

        }

    }

    @Override
    public int getItemCount() {
        return interviewModelList.size() + 1;
    }

    @Override
    public int getItemViewType(int position) {
        if (position == 0) {
            return TYPE_HEADER;
        } else {
            return TYPE_ITEM;
        }
    }

    class HeaderViewHolder extends RecyclerView.ViewHolder {

        public HeaderViewHolder(View itemView) {
            super(itemView);

        }
    }
}