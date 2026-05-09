package com.mobotechnology.cvmaker.app_utils.date_utils;

import android.annotation.SuppressLint;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Created by bpn on 12/9/16.
 */
public class DateUtils {

    public static String convertMonthInWordFormat(String monthNo) {

        return getMonthName(monthNo);

    }

    private static String getMonthName(String monthName) {

        if (monthName.equalsIgnoreCase("Jan") ||
                monthName.equalsIgnoreCase("Feb") ||
                monthName.equalsIgnoreCase("Mar") ||
                monthName.equalsIgnoreCase("Apr") ||
                monthName.equalsIgnoreCase("May") ||
                monthName.equalsIgnoreCase("June") ||
                monthName.equalsIgnoreCase("July") ||
                monthName.equalsIgnoreCase("Aug") ||
                monthName.equalsIgnoreCase("Sept") ||
                monthName.equalsIgnoreCase("Oct") ||
                monthName.equalsIgnoreCase("Nov") ||
                monthName.equalsIgnoreCase("Dec")) {
            return monthName;
        }


        try {
            int month = Integer.parseInt(monthName);

            switch (month) {

                case 1:
                    return "Jan";
                case 2:
                    return "Feb";
                case 3:
                    return "Mar";
                case 4:
                    return "Apr";
                case 5:
                    return "May";
                case 6:
                    return "June";
                case 7:
                    return "July";
                case 8:
                    return "Aug";
                case 9:
                    return "Sept";
                case 10:
                    return "Oct";
                case 11:
                    return "Nov";
                case 12:
                    return "Dec";
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return "";
    }

    public static String getCurrentDateWithMonthName() {
        @SuppressLint("SimpleDateFormat") SimpleDateFormat currentDate = new SimpleDateFormat("MMM dd, yyyy");
        Date todayDate = new Date();
        return currentDate.format(todayDate);
    }

    public static String getCurrentDate() {
        @SuppressLint("SimpleDateFormat") SimpleDateFormat currentDate = new SimpleDateFormat("yyyy-MM-dd");
        Date todayDate = new Date();
        return currentDate.format(todayDate);
    }

    public static String getUnixEpochTimestamp() {

        // this will be around 100 sec unsure
        return String.valueOf(System.currentTimeMillis() / 100000L);

    }
}
