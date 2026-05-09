package com.mobotechnology.cvmaker.module.settings.settings_fonts.adapter;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.event.FontListClickEvent;
import com.mobotechnology.cvmaker.module.settings.settings_fonts.model.FontModel;

import java.util.List;

//import androidx.cardview.widget.CardView;
//import androidx.recyclerview.widget.RecyclerView;

public class FontListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<FontModel> fontModelList;
    private FontListClickEvent fontListClickEvent;
    private Context context;
    private Dialog dialog;

    public FontListAdapter(Context context, List<FontModel> fontModelList, Dialog dialog) {
        this.fontModelList = fontModelList;
        this.context = context;
        this.dialog = dialog;
        fontListClickEvent = (FontListClickEvent) context;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = null;

        itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.single_row_font_style, parent, false);
        return new MyViewHolder(itemView);
    }


    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {

        FontModel fontModel = fontModelList.get(position);
        String title = fontModel.getTitle();
        ((MyViewHolder) holder).title.setText(title);
        ((MyViewHolder) holder).message.setText(fontModel.getMessage());
//        if (fontModel.getTitle().equalsIgnoreCase("Default")
//                || fontModel.getFontStyle().trim().isEmpty()
//                || position == 0) {
//            ((MyViewHolder) holder).message.setTypeface(Typeface.DEFAULT);
//
//        } else {
//            try {
//                Typeface typeface = Typeface.createFromAsset(context.getAssets(), fontModel.getFontStyle());
//                ((MyViewHolder) holder).message.setTypeface(typeface);
//            } catch (Exception ex) {
//                ex.printStackTrace();
//            }
//        }
        try {
            Typeface typeface = Typeface.createFromAsset(context.getAssets(), fontModel.getFontStyle());
            ((MyViewHolder) holder).message.setTypeface(typeface);
        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }

    @Override
    public int getItemCount() {
        return fontModelList.size();
    }


    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        public TextView title, message;
        public CardView card_view;

        public MyViewHolder(View view) {
            super(view);
            title = view.findViewById(R.id.title);
            message = view.findViewById(R.id.message);
            card_view = view.findViewById(R.id.card_view);
            card_view.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {

            fontListClickEvent.onFontSelectedAt(fontModelList.get(getAdapterPosition()));
            dialog.dismiss();

        }
    }
}