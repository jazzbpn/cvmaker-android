package com.mobotechnology.cvmaker.module.main.adapter;

import android.content.Context;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.FileUtils;
import com.mobotechnology.cvmaker.app_utils.FileUtilsQ;
import com.mobotechnology.cvmaker.app_utils.view_utils.RippleBackground;
import com.mobotechnology.cvmaker.module.main.constants.MainConstants;
import com.mobotechnology.cvmaker.module.main.constants.MainPrefsConstants;
import com.mobotechnology.cvmaker.module.main.event.RecyclerListItemClick;
import com.mobotechnology.cvmaker.module.main.model.MainGridModel;
import com.mobotechnology.cvmaker.module.resume_home.section.model.SectionHeaderModel;

import java.util.ArrayList;

//import androidx.recyclerview.widget.RecyclerView;

/**
 * Created by Dell on 4/8/2016.
 */
public class MainGridAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public static final int TYPE_HEADER = 0;
    public static final int TYPE_ITEM = 1;

    private static final String TAG = MainGridAdapter.class.getSimpleName();
    private Context context;
    private ArrayList<Object> objectList;
    private RecyclerListItemClick exportRecyclerListItemClick;

    public MainGridAdapter(Context context, ArrayList<Object> objectList) {
        this.context = context;
        this.objectList = objectList;
        exportRecyclerListItemClick = (RecyclerListItemClick) context;
        AppUtils.showLog(TAG, "TopicListAdapter");

    }


    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        if (viewType == TYPE_HEADER) {
            return new HeaderViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.header_layout_main, parent, false));
        } else if (viewType == TYPE_ITEM) {
            return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.single_row_main_grid, parent, false));
        } else {
            return null;
        }


    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {

        try {

            switch (holder.getItemViewType()) {
                case 0:
                    if (holder instanceof MainGridAdapter.HeaderViewHolder) {
                        SectionHeaderModel sectionHeaderModel = (SectionHeaderModel) objectList.get(position);
                        ((MainGridAdapter.HeaderViewHolder) holder).sectionHeaderTitle.setText(sectionHeaderModel.getTitle());
                        ((MainGridAdapter.HeaderViewHolder) holder).sectionHeaderButton.setText(sectionHeaderModel.getButtonText());
                    }

                    break;
                case 1:
                    if (holder instanceof MainGridAdapter.ViewHolder) {

                        MainGridModel model = (MainGridModel) objectList.get(position);
                        ((MainGridAdapter.ViewHolder) holder).title.setText(model.getTitle());
                        ((MainGridAdapter.ViewHolder) holder).title.setBackgroundColor(model.getBackground());
                        if (model.getTitle().equals(context.getResources().getString(R.string.downloads))) {
                            try {
                                int counter;
                                if (Build.VERSION.SDK_INT > 28) {
                                    counter = FileUtilsQ.getExternalPDFFileList(context).size();
                                } else {
                                    counter = Integer.parseInt(FileUtils.getExportedFileListSize());
                                }
                                if (counter > 0) {
                                    ((ViewHolder) holder).counter.setText(counter + "");
                                    ((ViewHolder) holder).counter.setVisibility(View.VISIBLE);
                                }
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }


                        } else {
                            ((ViewHolder) holder).counter.setVisibility(View.GONE);
                        }
                        try {
                            ((MainGridAdapter.ViewHolder) holder).imageView.setImageResource(model.getIcon());
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }

                        if (!Boolean.parseBoolean(AppUtils.getDataFromPreferences(context, MainPrefsConstants.IS_RESUME_RIPPLE_SHOWN))) {
                            if (model.getViewId().equals(MainConstants.ID_RESUME)) {
                                ((MainGridAdapter.ViewHolder) holder).rippleBackground.startRippleAnimation();
                            }
                        }

                    }
                    break;
            }

        } catch (Exception ex) {
            ex.printStackTrace();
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
        } else if (objectList.get(position) instanceof MainGridModel) {
            return TYPE_ITEM;
        } else {
            return TYPE_ITEM;
        }
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private RippleBackground rippleBackground;
        private TextView title, counter;
        private ImageView imageView;

        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.name);
            counter = itemView.findViewById(R.id.counter);
            imageView = itemView.findViewById(R.id.image_view);
            rippleBackground = itemView.findViewById(R.id.rippleBackground);
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {

            exportRecyclerListItemClick.onListItemClick(getAdapterPosition());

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
