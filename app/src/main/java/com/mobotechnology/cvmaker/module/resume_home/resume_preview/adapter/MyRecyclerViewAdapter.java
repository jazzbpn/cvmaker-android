package com.mobotechnology.cvmaker.module.resume_home.resume_preview.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.resume_home.resume_preview.model.ResumeChooserModel;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;

import java.util.List;

//import android.support.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;

public class MyRecyclerViewAdapter extends RecyclerView.Adapter<MyRecyclerViewAdapter.ViewHolder> {

    private List<ResumeChooserModel> modelList;
    private LayoutInflater mInflater;
    private ItemClickListener mClickListener;
    private Context context;

    // data is passed into the constructor
    public MyRecyclerViewAdapter(Context context, List<ResumeChooserModel> chooserModelList) {
        this.mInflater = LayoutInflater.from(context);
        this.modelList = chooserModelList;
        this.context = context;
    }

    @Override
    @NonNull
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.single_row_theme_chooser, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Bitmap savedBitmap = MySQLiteAdapter.checkAndGetBitmapExists((position) + "");
        String val = (position + 1) + "";
        holder.textView.setText(val);
        if (savedBitmap != null) {
            try {
                holder.imageView.setImageBitmap(savedBitmap);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        } else {
            Target target = new Target() {
                @Override
                public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
                    try {
                        holder.imageView.setImageBitmap(bitmap);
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
                        .load(modelList.get(position).getImageId())
                        .resize(260, 340)
                        .placeholder(R.drawable.place_holder)
                        .into(target);
            } catch (Exception ex) {
                ex.printStackTrace();
            }

        }

//        Picasso.with(context) // TODO OUT OF MEMORY ERROR
//                .load(modelList.get(position).getImageId())
//                .placeholder(R.drawable.place_holder)
//                .resize(260, 340).into(holder.imageView);

    }

    @Override
    public int getItemCount() {
        return modelList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private ImageView imageView;
        private TextView textView;

        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.image_view);
            textView = itemView.findViewById(R.id.textView);
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {
            if (mClickListener != null) mClickListener.onItemClick(view, getAdapterPosition());
        }
    }


    public void setClickListener(ItemClickListener itemClickListener) {
        this.mClickListener = itemClickListener;
    }

    public interface ItemClickListener {
        void onItemClick(View view, int position);
    }
}