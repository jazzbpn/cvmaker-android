package com.mobotechnology.cvmaker.module.sign_in.account.adapter;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.listener.OnListItemClicked;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.model.SendSectionHeaderModel;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.model.SendSectionItemModel;
import com.mobotechnology.cvmaker.module.sign_in.account.model.AccountItemModel;

import java.util.List;

//import androidx.cardview.widget.CardView;
//import androidx.recyclerview.widget.RecyclerView;

/**
 * Created by bpn on 12/18/17.
 */

public class AccountAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final String TAG = AccountAdapter.class.getSimpleName();
    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;
    private List<Object> objectList;
    private Context context;
    private OnListItemClicked onListClick;
    private Activity sendActivity;

    public AccountAdapter(Activity sendActivity, List<Object> objectList, Context context) {
        this.objectList = objectList;
        this.context = context;
        onListClick = (OnListItemClicked) context;
        this.sendActivity = sendActivity;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View layoutView = LayoutInflater.from(parent.getContext()).inflate(R.layout.section_header_layout_small, parent, false);
            return new HeaderViewHolder(layoutView);
        } else if (viewType == TYPE_ITEM) {
            View layoutView = LayoutInflater.from(parent.getContext()).inflate(R.layout.send_item_layout_small, parent, false);
            return new ItemViewHolder(layoutView);
        } else {
            return null;
        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        switch (holder.getItemViewType()) {
            case 0:
                if (holder instanceof HeaderViewHolder) {
                    SendSectionHeaderModel sectionHeaderModel = (SendSectionHeaderModel) objectList.get(position);
                    ((HeaderViewHolder) holder).sectionHeaderTitle.setText(sectionHeaderModel.getTitle());
                    ((HeaderViewHolder) holder).sectionHeaderButton.setText(sectionHeaderModel.getButtonText());
                }
                break;
            case 1:
                if (holder instanceof ItemViewHolder) {
                    AccountItemModel sectionItemModel = (AccountItemModel) objectList.get(position);
                    ((ItemViewHolder) holder).sectionItemTitle.setText(sectionItemModel.getTitle());
                    ((ItemViewHolder) holder).itemCounter.setText(sectionItemModel.getSubTitle());
                    ((ItemViewHolder) holder).item_icon.setImageResource(sectionItemModel.getImageIcon()); // TODO OUT OF MEMORY ERROR
                }
                break;

        }

    }

    @Override
    public int getItemCount() {
        return objectList.size();
    }

    @Override
    public int getItemViewType(int position) {
        if (objectList.get(position) instanceof SendSectionHeaderModel) {
            return TYPE_HEADER;
        } else if (objectList.get(position) instanceof SendSectionItemModel) {
            return TYPE_ITEM;
        } else {
            return TYPE_ITEM;
        }
    }

    class ItemViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private TextView sectionItemTitle, itemCounter;
        private CardView sectionRelativeLayout;
        private ImageView item_icon;

        ItemViewHolder(View itemView) {
            super(itemView);
            sectionItemTitle = itemView.findViewById(R.id.item_title);
            itemCounter = itemView.findViewById(R.id.item_counter);
            sectionRelativeLayout = itemView.findViewById(R.id.card_view);
            item_icon = itemView.findViewById(R.id.item_icon);
            sectionRelativeLayout.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {

            onListClick.onSectionListItemClick(getAdapterPosition());

        }
    }

    class HeaderViewHolder extends RecyclerView.ViewHolder {

        private TextView sectionHeaderTitle;
        private Button sectionHeaderButton;

        HeaderViewHolder(View itemView) {
            super(itemView);
            sectionHeaderTitle = itemView.findViewById(R.id.header_title);
            sectionHeaderButton = itemView.findViewById(R.id.header_button);
        }
    }
}




