package com.mobotechnology.cvmaker.module.main.model;

import android.content.Context;

import com.google.gson.Gson;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;


public class MessageAdModel {

   Context context;
   public MessageAdModel(Context context){
      this.context = context;
   }

    public MessageAdsObj getMessageAds(){
      try {
         String json = AppUtils.getDataFromPreferences(context, AppConstants.message_ad);
         json = json.substring(1, json.length() - 1);
         json = json.replaceAll("\\\\\"", "\"");

         Gson gson = new Gson();
         MessageAdsObj dataObj = gson.fromJson(json, MessageAdsObj.class);
         if(!dataObj.active)return null;
         return dataObj;
      }catch (Exception ex){
         ex.printStackTrace();
      }
      return null;
   }

   public class MessageBox {
      public String title;
      public String message;
      public String note;
   }


   public class MessageAdsObj{
      public boolean active;
      public MessageBox complete;
      public MessageBox incomplete;
      public MessageBox incomplete_rewarded;
      public String install_button_title;
      public String tuto_link;
      public String dialog_cancel_message;
   }
}
