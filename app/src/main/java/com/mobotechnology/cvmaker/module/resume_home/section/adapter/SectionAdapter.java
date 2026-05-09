package com.mobotechnology.cvmaker.module.resume_home.section.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.module.resume_home.section.SectionActivity;
import com.mobotechnology.cvmaker.module.resume_home.section.event_bus.OnListItemClicked;
import com.mobotechnology.cvmaker.module.resume_home.section.event_bus.ViewCreatedEvent;
import com.mobotechnology.cvmaker.module.resume_home.section.model.SectionHeaderModel;
import com.mobotechnology.cvmaker.module.resume_home.section.model.SectionItemModel;

import java.util.List;

//import androidx.cardview.widget.CardView;
//import androidx.recyclerview.widget.RecyclerView;

/**
 * Created by bpn on 12/18/17.
 */

public class SectionAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final String TAG = SectionAdapter.class.getSimpleName();
    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;
    private List<Object> objectList;
    private Context context;
    private OnListItemClicked onListClick;
    private ViewCreatedEvent viewCreatedEvent;
    private SectionActivity sectionActivity;

    public SectionAdapter(SectionActivity sectionActivity, List<Object> objectList, Context context) {
        this.objectList = objectList;
        this.context = context;
        onListClick = (OnListItemClicked) context;
        viewCreatedEvent = (ViewCreatedEvent) context;
        this.sectionActivity = sectionActivity;

    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View layoutView = LayoutInflater.from(parent.getContext()).inflate(R.layout.section_header_layout, parent, false);
            return new HeaderViewHolder(layoutView);
        } else if (viewType == TYPE_ITEM) {
            View layoutView = LayoutInflater.from(parent.getContext()).inflate(R.layout.section_item_layout, parent, false);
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
                    SectionHeaderModel sectionHeaderModel = (SectionHeaderModel) objectList.get(position);
                    ((HeaderViewHolder) holder).sectionHeaderTitle.setText(sectionHeaderModel.getTitle());
                    ((HeaderViewHolder) holder).sectionHeaderButton.setText(sectionHeaderModel.getButtonText());
                }
                break;
            case 1:
                if (holder instanceof ItemViewHolder) {
                    SectionItemModel sectionItemModel = (SectionItemModel) objectList.get(position);
                    ((ItemViewHolder) holder).sectionItemTitle.setText(sectionItemModel.getTitle());

                    /**
                     * Done pager indicator
                     * */
                    if (sectionItemModel.isShowDoneIndicator() == 0) {
                        ((ItemViewHolder) holder).sectionItemDoneIndicator.setVisibility(View.GONE);
                    } else {
                        ((ItemViewHolder) holder).sectionItemDoneIndicator.setVisibility(View.VISIBLE);
                    }

                    /**
                     * Spotlight Tasks todo position are hardcoded so if position changed we need to refactor
                     * */
                    if (position == 1) {
                        viewCreatedEvent.onTemplateSelectionViewCreated(((ItemViewHolder) holder).sectionArrowhead);
                    }

                    if (position == 9) {
                        viewCreatedEvent.onCoverLetterViewCreated(((ItemViewHolder) holder).sectionArrowhead);
                    }

                    if (position == 3) {
                        viewCreatedEvent.onPersonalInfoViewCreated(((ItemViewHolder) holder).sectionArrowhead);
                    }

                    if(position == 10){
                        viewCreatedEvent.onAddSignatureViewCreated(((ItemViewHolder) holder).sectionArrowhead);
                    }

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
        if (objectList.get(position) instanceof SectionHeaderModel) {
            return TYPE_HEADER;
        } else if (objectList.get(position) instanceof SectionItemModel) {
            return TYPE_ITEM;
        } else {
            return TYPE_ITEM;
        }
    }
    
    class ItemViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private TextView sectionItemTitle;
        private ImageButton sectionItemDoneIndicator;
        private CardView sectionRelativeLayout;
        private ImageView sectionArrowhead;

        ItemViewHolder(View itemView) {
            super(itemView);
            sectionItemTitle = itemView.findViewById(R.id.item_title);
            sectionItemDoneIndicator = itemView.findViewById(R.id.item_done_indicator);
            sectionArrowhead = itemView.findViewById(R.id.item_arrow);
            sectionRelativeLayout = itemView.findViewById(R.id.card_view);
            sectionRelativeLayout.setOnClickListener(this);
            sectionItemTitle.setOnClickListener(this);
            sectionItemDoneIndicator.setOnClickListener(this);
            sectionArrowhead.setOnClickListener(this);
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




