package com.mobotechnology.cvmaker.module.premium.adapter;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.main.constants.MainPrefsConstants;
import com.mobotechnology.cvmaker.module.premium.SubscribeActivity;
import com.mobotechnology.cvmaker.module.premium.model.StoreModel;
import com.mobotechnology.cvmaker.module.resume_home.section.SectionActivity;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;

import java.util.List;

//import android.support.v7.app.AlertDialog;
//import androidx.recyclerview.widget.RecyclerView;

public class StoreAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<StoreModel> modelList;
    private Activity context;

    public StoreAdapter(Activity context, List<StoreModel> modelList) {
        this.context = context;
        this.modelList = modelList;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.single_row_store, parent, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        StoreModel model = modelList.get(position);
        String title = model.getTitle();
        ((MyViewHolder) holder).title.setText(title);


//        Picasso.with(context) // TODO OUT OF MEMORY ERROR
//                .load(model.getImage_id())
//                .placeholder(R.drawable.place_holder)
//                .fit()
//                .into(((MyViewHolder) holder).imageView);

        Bitmap savedBitmap = MySQLiteAdapter.checkAndGetBitmapExists(model.getSaved_bitmap_id() + "");
        if (savedBitmap != null) {
            try {
                ((MyViewHolder) holder).imageView.setImageBitmap(savedBitmap);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        } else {
            Target target = new Target() {
                @Override
                public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
                    try {
                        ((MyViewHolder) holder).imageView.setImageBitmap(bitmap);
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
                        .load(model.getImage_id())
                        .fit()
                        .placeholder(R.drawable.place_holder)
                        .into(target);
            } catch (Exception ex) {
                ex.printStackTrace();
            }

        }

    }

    @Override
    public int getItemCount() {
        return modelList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView title;
        public ImageView imageView;

        public MyViewHolder(View view) {
            super(view);
            title = view.findViewById(R.id.title);
            imageView = view.findViewById(R.id.image_view);

            view.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_SKU_NAME, modelList.get(getAdapterPosition()).getSkuName());
                    AppUtils.saveDataInPreferences(context, AppConstants.SELECTED_TEMPLATE_NAME, modelList.get(getAdapterPosition()).getTitle());

                    String title =
                            modelList.get(getAdapterPosition()).getTitle() + " " +
                                    context.getResources().getString(R.string.selected) + "\n";
                    String message =
                            context.getResources().getString(R.string.createResumeConfirm) + " " +
                                    modelList.get(getAdapterPosition()).getTitle() + " " +
                                    context.getResources().getString(R.string.template) + "? \n";
                    showAlertDialog(context, title, message);

                }
            });
        }
    }

    private void showAlertDialog(final Activity context, String title, String message) {

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context,
                R.style.MyDialogTheme);
        alertDialogBuilder.setTitle(title);
        alertDialogBuilder.setMessage(message);
        alertDialogBuilder.setCancelable(true);
        alertDialogBuilder.setNeutralButton(context.getResources().getString(R.string.getAll), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                navigateSubscribeActivity();

            }
        });
//        alertDialogBuilder.setNegativeButton(context.getResources().getString(R.string.no_thanks), new DialogInterface.OnClickListener() {
//            @Override
//            public void onClick(DialogInterface dialog, int which) {
//
//                dialog.dismiss();
//
//            }
//        });

        alertDialogBuilder.setPositiveButton(context.getString(R.string.ok_sure), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                dialog.dismiss();
                navigateResumeActivity();
                context.finish();

            }
        });
        AlertDialog dialog = alertDialogBuilder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(context.getResources().getColor(R.color.light_white2));


    }

    private void navigateResumeActivity() {

        AppUtils.saveDataInPreferences(context, MainPrefsConstants.IS_RESUME_RIPPLE_SHOWN, "true");
        Intent intent = new Intent(context, SectionActivity.class);
        context.startActivity(intent);

    }


    public void navigateSubscribeActivity() {
        context.startActivity(new Intent(context, SubscribeActivity.class));
    }

}