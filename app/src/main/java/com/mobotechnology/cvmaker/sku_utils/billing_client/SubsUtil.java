package com.mobotechnology.cvmaker.sku_utils.billing_client;

import android.content.Context;

import com.mobotechnology.cvmaker.app_utils.AppUtils;

import java.text.DecimalFormat;

public class SubsUtil {
    String prefsSubscriptionMonthlySavedCurrency = "prefsSubscriptionMonthlySavedCurrency";
    String prefsSubscriptionYearlySavedCurrency = "prefsSubscriptionYearlySavedCurrency";

    void saveSubscriptionCurrency(Context context, String prefsKey, String currency) {
        AppUtils.saveDataInPreferences(context, prefsKey, currency);
    }

    public String getSavedCurrencyMonthly(Context context) {
        String value = AppUtils.getDataFromPreferences(context, prefsSubscriptionMonthlySavedCurrency);
        if (value.isEmpty()) {
            return "$2.79";
        }
        return value;
    }

    public String getSavedCurrencyYearly(Context context) {
        String value = AppUtils.getDataFromPreferences(context, prefsSubscriptionYearlySavedCurrency);
        if (value.isEmpty()) {
            return "$9.49";
        }
        return value;
    }

    String getPriceWithoutCurrency(String priceWithCurrency) {
//        String rawPrice = "$4.99 USD";
        return priceWithCurrency.replaceAll("[^\\d.]", ""); // => "4.99"
    }

    String getOnlyCurrency(String priceWithCurrency) {
        return priceWithCurrency.replaceAll(getPriceWithoutCurrency(priceWithCurrency), "").trim();
    }

    public String getPerDaySubsMonthly(Context context) {
        try {
            String priceWithCurrency = getSavedCurrencyMonthly(context);
            String currency = getOnlyCurrency(priceWithCurrency);
            String price = getPriceWithoutCurrency(priceWithCurrency);
            double priceDouble = Double.parseDouble(price);
            double perDay = priceDouble / 30;
            DecimalFormat df = new DecimalFormat("#0.###");  // always show 3 digits
            return currency + df.format(perDay);
        } catch (Exception ex) {
            return "$0.09";
        }
    }

    public String getPerDaySubsYearly(Context context) {
        try {
            String priceWithCurrency = getSavedCurrencyMonthly(context);
            String currency = getOnlyCurrency(priceWithCurrency);
            String price = getPriceWithoutCurrency(priceWithCurrency);
            double priceDouble = Double.parseDouble(price);
            double perDay = priceDouble / 365;
            DecimalFormat df = new DecimalFormat("#0.###");  // always show 3 digits
            return currency + df.format(perDay);
        } catch (Exception ex) {
            return "$0.02";
        }
    }

    public String getSavedCurrencyMonthlyPrevious(Context context) {
        try {
            String priceWithCurrency = getSavedCurrencyMonthly(context);
            String currency = getOnlyCurrency(priceWithCurrency);
            String price = getPriceWithoutCurrency(priceWithCurrency);
            double priceDouble = Double.parseDouble(price) * 1.5;
            return currency + priceDouble;
        } catch (Exception ex) {
            return "$3.99";
        }
    }

    public String getSavedCurrencyYearlyPrevious(Context context) {
        try {
            String priceWithCurrency = getSavedCurrencyYearly(context);
            String currency = getOnlyCurrency(priceWithCurrency);
            String price = getPriceWithoutCurrency(priceWithCurrency);
            double priceDouble = Double.parseDouble(price) * 2;
            return currency + priceDouble;
        } catch (Exception ex) {
            return "$19.99";
        }
    }
}
