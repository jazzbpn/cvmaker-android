package com.mobotechnology.cvmaker.module.resume_home.unlock_template.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.module.resume_home.unlock_template.bus.UTOnTemplatesListClicked;
import com.mobotechnology.cvmaker.module.resume_home.unlock_template.model.UTSingleTemplateModel;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

//import android.support.v4.content.ContextCompat;
//import android.support.v4.graphics.drawable.DrawableCompat;
//import androidx.recyclerview.widget.RecyclerView;


public class UTTemplateChooserAdapter extends RecyclerView.Adapter<UTTemplateChooserAdapter.ViewHolder> {

    private static final String TAG = UTTemplateChooserAdapter.class.getSimpleName();
    private Context context;
    private ArrayList<UTSingleTemplateModel> templateModelArrayList;
    private String sectionName = "";
    private UTOnTemplatesListClicked onListClick;
    private Integer selectedItem = -1;

    public UTTemplateChooserAdapter(Context context, ArrayList<UTSingleTemplateModel> templateModelArrayList, String sectionName) {
        this.context = context;
        this.templateModelArrayList = templateModelArrayList;
        this.sectionName = sectionName;
        onListClick = (UTOnTemplatesListClicked) context;
        AppUtils.showLog(TAG, "CorporateUserAdapter");

    }


    @Override
    public UTTemplateChooserAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ViewHolder(
                LayoutInflater.from(parent.getContext()).inflate(R.layout.single_row_ut_body, parent, false)
        );
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, int position) {

//        holder.templateView.setImageResource(templateModelArrayList.get(position).getImage());
        Picasso.with(context) // TODO OUT OF MEMORY ERROR
                .load(templateModelArrayList.get(position).getImage())
                .placeholder(R.drawable.place_holder)
                .resize(502, 876).into(holder.templateView);

        /**
         *
         * get isUnlockedOrLocked data from previous saved cases like
         * Is already subscribed
         * If is already purchased
         * If already UnlockedUsing Ads
         *
         * */


//        if(SkuUtils.checkIfTemplateIsAlreadyBought(context , templateModelArrayList.get(position).getSkuName())){
//            holder.templateViewTag.setVisibility(View.VISIBLE);
//        }else{
//            holder.templateViewTag.setVisibility(View.GONE);
//        }

        if (templateModelArrayList.get(position).isUnlocked()) {
            holder.drawableView.getBackground().mutate();
            DrawableCompat.setTint(holder.drawableView.getBackground(), ContextCompat.getColor(context, R.color.primary));
            holder.unlockView.setBackgroundColor(ContextCompat.getColor(context, R.color.primary));
        } else {
            holder.drawableView.getBackground().mutate();
            DrawableCompat.setTint(holder.drawableView.getBackground(), ContextCompat.getColor(context, R.color.accent));
            holder.unlockView.setBackgroundColor(ContextCompat.getColor(context, R.color.accent));
        }
    }


    @Override
    public int getItemCount() {
        return templateModelArrayList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        ImageView templateView, templateViewTag;
        LinearLayout drawableView;
        TextView unlockView;

        public ViewHolder(View itemView) {
            super(itemView);
            templateView = itemView.findViewById(R.id.template_view);
            templateViewTag = itemView.findViewById(R.id.template_view_tag);
            drawableView = itemView.findViewById(R.id.drawableView);
            unlockView = itemView.findViewById(R.id.unlockView);
            itemView.setOnClickListener(this);

            if (AppUtils.checkIfDeviceIsTable(context)) {
                templateView.getLayoutParams().height = 1180;
            }


        }

        @Override
        public void onClick(View view) {

            onListClick.onTemplateClick(templateModelArrayList.get(getAdapterPosition())); // TODO send model when item clicked

//            try {
//
//                templateModelArrayList.get(getAdapterPosition()).setUnlocked(true);
//
//                if (selectedItem != -1 && selectedItem != getAdapterPosition()) {
//                    templateModelArrayList.get(selectedItem).setUnlocked(false);
//                }
//
//                selectedItem = getAdapterPosition();
//
//                saveTemplateInfoToPrefs();
//                onListClick.onTemplateClick(templateModelArrayList.get(getAdapterPosition())); // TODO send model when item clicked
//                notifyDataSetChanged();
//
//            } catch (Exception ex) {
//                ex.printStackTrace();
//                AppUtils.showToast(context, ex.getLocalizedMessage());
//            }

        }

//        private void saveTemplateInfoToPrefs() {
//            Integer templateNamePosition = getAdapterPosition() + 1;
//            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_TEMPLATE_POSITION, getAdapterPosition() + "");
//            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_TEMPLATE_NAME, sectionName + " - " + templateNamePosition);
////            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_MODEL_NAME, "model_" + templateNamePosition);
//            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_MODEL_NAME, sectionName + " - " + templateNamePosition);
//            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_SKU_NAME, templateModelArrayList.get(getAdapterPosition()).getSkuName());
//            AppUtils.saveDataInPreferences(context, AppConstants.TEMPLATE_SECTION_VALID, true + "");
//        }


    }


}
