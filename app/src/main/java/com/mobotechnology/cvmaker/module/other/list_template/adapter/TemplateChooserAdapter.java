package com.mobotechnology.cvmaker.module.other.list_template.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.other.list_template.event_bus.OnTemplatesListClicked;
import com.mobotechnology.cvmaker.module.other.list_template.model.SingleTemplateModel;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;

import java.util.ArrayList;

//import androidx.recyclerview.widget.RecyclerView;


public class TemplateChooserAdapter extends RecyclerView.Adapter<TemplateChooserAdapter.ViewHolder> {

    private static final String TAG = TemplateChooserAdapter.class.getSimpleName();
    private Context context;
    private ArrayList<SingleTemplateModel> templateModelArrayList;
    private String sectionName = "";
    private OnTemplatesListClicked onListClick;
    private Integer selectedItem = -1;

    public TemplateChooserAdapter(Context context, ArrayList<SingleTemplateModel> templateModelArrayList, String sectionName) {
        this.context = context;
        this.templateModelArrayList = templateModelArrayList;
        this.sectionName = sectionName;
        onListClick = (OnTemplatesListClicked) context;
        AppUtils.showLog(TAG, "CorporateUserAdapter");

    }


    @Override
    public TemplateChooserAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ViewHolder(
                LayoutInflater.from(parent.getContext()).inflate(R.layout.single_row_template_chooser, parent, false)
        );
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, int position) {

//        holder.templateView.setImageResource(templateModelArrayList.get(position).getImage());

        String val = (position + 1) + "";
        holder.textView.setText(val);
        Bitmap savedBitmap = MySQLiteAdapter.checkAndGetBitmapExists((position) + "");
        if (savedBitmap != null) {
            try {
                holder.templateView.setImageBitmap(savedBitmap);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        } else {
            Target target = new Target() {
                @Override
                public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
                    try {
                        holder.templateView.setImageBitmap(bitmap);
                        MySQLiteAdapter.insertImageToTable((position) + "", bitmap);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                }

                @Override
                public void onBitmapFailed(Drawable errorDrawable) {
                    AppUtils.showLog("", "onBitmapFailed");
                }

                @Override
                public void onPrepareLoad(Drawable placeHolderDrawable) {
                    AppUtils.showLog("", "onPrepareLoad");
                }
            };

            try {

                Picasso.with(context) // TODO OUT OF MEMORY ERROR
                        .load(templateModelArrayList.get(position).getImage())
                        .resize(600, 1000)
                        .placeholder(R.drawable.place_holder)
                        .into(target);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

//        Picasso.with(context) // TODO OUT OF MEMORY ERROR
//                .load(templateModelArrayList.get(position).getImage())
//                .resize(600, 1000)
//                .placeholder(R.drawable.place_holder)
//                .into(holder.templateView);

//        if(SkuUtils.checkIfTemplateIsAlreadyBought(context , templateModelArrayList.get(position).getSkuName())){
//            holder.templateViewTag.setVisibility(View.VISIBLE);
//        }else{
//            holder.templateViewTag.setVisibility(View.GONE);
//        }
    }


    @Override
    public int getItemCount() {
        return templateModelArrayList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        ImageView templateView, templateViewTag;
        TextView textView;

        public ViewHolder(View itemView) {
            super(itemView);
            templateView = itemView.findViewById(R.id.template_view);
            templateViewTag = itemView.findViewById(R.id.template_view_tag);
            textView = itemView.findViewById(R.id.textView);
            itemView.setOnClickListener(this);

            if (AppUtils.checkIfDeviceIsTable(context)) {
                templateView.getLayoutParams().height = 1180;
            }
        }

        @Override
        public void onClick(View view) {

            try {

                templateModelArrayList.get(getAdapterPosition()).setShowIndicator(true);

                if (selectedItem != -1 && selectedItem != getAdapterPosition()) {
                    templateModelArrayList.get(selectedItem).setShowIndicator(false);
                }

                selectedItem = getAdapterPosition();

                saveTemplateInfoToPrefs();
                onListClick.onTemplateClick(templateModelArrayList.get(getAdapterPosition())); // TODO send model when item clicked
                notifyDataSetChanged();

            } catch (Exception ex) {
                ex.printStackTrace();
                AppUtils.showToast(context, ex.getLocalizedMessage());
            }

        }

        private void saveTemplateInfoToPrefs() {
            String selectedTemplate = templateModelArrayList.get(getAdapterPosition()).getTitle();
            Integer templateNamePosition = getAdapterPosition() + 1;
            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_TEMPLATE_POSITION, getAdapterPosition() + "");
            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_TEMPLATE_NAME, selectedTemplate);
            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_MODEL_NAME, sectionName + " - " + templateNamePosition);
            AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_SKU_NAME, templateModelArrayList.get(getAdapterPosition()).getSkuName());
        }


    }


}
