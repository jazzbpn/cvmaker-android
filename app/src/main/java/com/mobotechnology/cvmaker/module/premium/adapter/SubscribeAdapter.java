package com.mobotechnology.cvmaker.module.premium.adapter;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.module.premium.event_listener.BuyButtonClick;
import com.mobotechnology.cvmaker.module.premium.model.SubscribeModel;

import java.util.List;

//import androidx.cardview.widget.CardView;
//import android.support.v7.widget.RecyclerView;

public class SubscribeAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<SubscribeModel> modelList;
    private BuyButtonClick buyButtonClick;
    private Context context;

    public SubscribeAdapter(Context context, List<SubscribeModel> modelList) {
        this.modelList = modelList;
        this.context = context;
        buyButtonClick = (BuyButtonClick) context;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.single_row_subscribe, parent, false);
        return new MyViewHolder(itemView);
    }


    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        SubscribeModel interviewModel = modelList.get(position);
        ((MyViewHolder) holder).price.setText(interviewModel.getTitle());
        ((MyViewHolder) holder).price2.setText(interviewModel.getTitle2());
        ((MyViewHolder) holder).price2.setPaintFlags(((MyViewHolder) holder).price2.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);

        ((MyViewHolder) holder).message.setText(interviewModel.getMessage());
        ((MyViewHolder) holder).message2.setText(interviewModel.getMessage2());
        ((MyViewHolder) holder).buyNow.setText(interviewModel.getBtnTitle());
        ((MyViewHolder) holder).discount.setText(interviewModel.getDiscount());

        if (interviewModel.getDiscount().isEmpty()) {
            ((MyViewHolder) holder).discount_layout.setVisibility(View.GONE);
        } else {
            ((MyViewHolder) holder).discount_layout.setVisibility(View.VISIBLE);
        }

        if (!interviewModel.isClickable()) {
//            ((MyViewHolder) holder).buyNow.setEnabled(false);
            ((MyViewHolder) holder).buyNow.setBackgroundColor(context.getResources().getColor(R.color.primary_dark));
            ((MyViewHolder) holder).cardView.setCardBackgroundColor(context.getResources().getColor(R.color.primary_dark));
            ((MyViewHolder) holder).cardViewMain.setCardBackgroundColor(context.getResources().getColor(R.color.transparent_light_white3));

            String val = context.getResources().getString(R.string.purchased);
            val = val.substring(0, 1) + val.substring(1).toLowerCase();
            val = interviewModel.getMessage2() + ": " + val;
            ((MyViewHolder) holder).message2.setText(val);
            ((MyViewHolder) holder).discount.setBackground(ContextCompat.getDrawable(context, R.drawable.drawable_border_transparent));
            ((MyViewHolder) holder).discount.setTextColor(ContextCompat.getColor(context, R.color.transparent_light_white4));
            ((MyViewHolder) holder).price2.setTextColor(ContextCompat.getColor(context, R.color.accent_transparent));


        }
    }

    @Override
    public int getItemCount() {
        return modelList.size();
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private TextView price, price2, message, message2, discount;
        private Button buyNow;
        private CardView cardView, cardViewMain;
        private RelativeLayout discount_layout;

        private MyViewHolder(View view) {
            super(view);
            price = view.findViewById(R.id.title);
            price2 = view.findViewById(R.id.title2);
            message = view.findViewById(R.id.message);
            message2 = view.findViewById(R.id.message2);
            discount = view.findViewById(R.id.discount);
            buyNow = view.findViewById(R.id.buy_now); // visibility - gone
            cardView = view.findViewById(R.id.cardView); // visibility - gone
            cardViewMain = view.findViewById(R.id.card_view);
            discount_layout = view.findViewById(R.id.discount_layout);

//            buyNow.setOnClickListener(this);
            view.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            AppUtils.showLog("", "");
            AppUtils.showLog("", "");
            buyButtonClick.onBuyButtonCLicked(modelList.get(getAdapterPosition()).getSkuSubscriptionName(),
                    modelList.get(getAdapterPosition()).isClickable());
            AppUtils.showLog("", "");

        }
    }
}