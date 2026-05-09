package com.mobotechnology.cvmaker.module.premium;

import static com.android.billingclient.api.BillingClient.ProductType.SUBS;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SimpleAdapter;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatRatingBar;
import androidx.appcompat.widget.Toolbar;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import com.android.billingclient.api.SkuDetails;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_analytics.FirebaseUserAnalytics;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.SkuUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.hack_utils.DetectHackerAppNameAsyncTask;
import com.mobotechnology.cvmaker.app_utils.hack_utils.HackConstants;
import com.mobotechnology.cvmaker.app_utils.hack_utils.HackableUtilities;
import com.mobotechnology.cvmaker.module.premium.adapter.SubscribeAdapter;
import com.mobotechnology.cvmaker.module.premium.adapter.ViewPagerAdapter;
import com.mobotechnology.cvmaker.module.premium.event_listener.BuyButtonClick;
import com.mobotechnology.cvmaker.module.premium.model.SubscribeModel;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.utils.SkuConstants;
import com.mobotechnology.cvmaker.sku_utils.billing_client.SubsUtil;
import com.mobotechnology.cvmaker.sku_utils.billing_client._IAPHelper;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class SubscribeActivity extends AppCompatActivity implements BuyButtonClick, _IAPHelper.IABHelperListener {

    private static final String TAG = SubscribeActivity.class.getSimpleName();
    @BindView(R.id.fab)
    FloatingActionButton fab;

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.recyclerView)
    RecyclerView recyclerView;

    @BindView(R.id.list_view)
    ListView list_view;

    @BindView(R.id.rating_bar)
    AppCompatRatingBar ratingBar;

    @BindView(R.id.viewPager)
    ViewPager viewPager;

    @BindView(R.id.tabDots)
    TabLayout tabLayout;

    @BindView(R.id.scroll_view)
    NestedScrollView scrollView;

    @BindView(R.id.image_scroll)
    ImageView image_scroll;

    List<SubscribeModel> modelArrayList = new ArrayList<>();

    /***
     * Detect Hacker app name in the beginning of activity lifecycle
     */
    private String hackerApp = "";
    private String hackerPackageName = "";
    private ProgressDialog progressDialog;

    private boolean reloadPurchaseItem = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subscribe); // TODO OUT OF MEMORY ERROR
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        initListView();
        recyclerViewTask();
        initializeBillingV3();


        detectForHackerApps();

        if (!AppUtils.checkGooglePlayServices(this)) {
            AppUtils.showOpenWebsiteDialog(this, getResources().getString(R.string.inappBillingNotSupported), "https://play.google.com/store/apps/details?id=com.google.android.gms", getResources().getString(R.string.update));
        }

    }

    private void detectForHackerApps() {

        if (SkuUtils.checkIfTemplateIsAlreadyFree(this)) return;
        if (AppUtils.isCountryPoor(this)) return;
        if (SkuUtils.checkIfAlreadySubscribed(this)) return;

        progressDialogTask();
        new DetectHackerAppNameAsyncTask(this, new DetectHackerAppNameAsyncTask.OnFetchFinishedListener() {
            @Override
            public void onFetchFinished(String result) {
                try {
                    String[] appNameAndPackageName = result.split(HackConstants.SPLITTER);
                    hackerApp = appNameAndPackageName[0];
                    hackerPackageName = appNameAndPackageName[1];
                } catch (Exception ex) {
                    ex.printStackTrace();
                } finally {
                    progressDialog.dismiss();
                }
            }
        }).execute();


    }

    private void progressDialogTask() {

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage(getResources().getString(R.string.loadingPlzWait));
        progressDialog.setCancelable(false);
        progressDialog.show();

    }

    private void initListView() {

        String[] listViewTitle = new String[]{getString(R.string.unlimitedDownload), getString(R.string.noAdsEver), getString(R.string.unlockAllResumeTemplate), getString(R.string.unlockAllCoverLetters), getString(R.string.unlockAllResignationLetters), getString(R.string.unlockAllPromotionLetters), getString(R.string.no_watermark), getString(R.string.customize_your_own), getString(R.string.unlockAllNewFeatures),};


        int[] listviewImage = new int[]{R.drawable.ic_check, R.drawable.ic_check, R.drawable.ic_check, R.drawable.ic_check, R.drawable.ic_check, R.drawable.ic_check, R.drawable.ic_check, R.drawable.ic_check,};


        List<HashMap<String, String>> aList = new ArrayList<>();
        String[] from = {"listview_image", "listview_title"}; // these
        int[] to = {R.id.listview_image, R.id.listview_item_title};

        for (int i = 0; i < 8; i++) {
            HashMap<String, String> hm = new HashMap<>();
            hm.put("listview_title", listViewTitle[i]);
            hm.put("listview_image", Integer.toString(listviewImage[i]));
            aList.add(hm);
        }

        SimpleAdapter simpleAdapter = new SimpleAdapter(getBaseContext(), aList, R.layout.simple_list_with_image, from, to);
        ListView androidListView = findViewById(R.id.list_view);
        androidListView.setAdapter(simpleAdapter);


        /** Rating view task*/
        ratingBar.setRating(4.7f);
        ratingBar.setStepSize(0.1f);
        ratingBar.setIsIndicator(true);


        /** ViewPager task*/
        List<String> shortMessageList = new ArrayList<>();
        shortMessageList.add(getResources().getString(R.string.mszAwsmExp));
        shortMessageList.add(getResources().getString(R.string.mszHiRecom));
        shortMessageList.add(getResources().getString(R.string.mszExQuAp));
        shortMessageList.add(getResources().getString(R.string.mszProDesgn));
        shortMessageList.add(getResources().getString(R.string.mszBstEvr));

        List<String> userList = new ArrayList<>();
        userList.add("Kevin David");
        userList.add("Muhammad Arshad");
        userList.add("Molatelo Rapola");
        userList.add("Jorge Osores");
        userList.add("Cassandra Marchiano");

        List<String> contentList = new ArrayList<>();
        contentList.add("Incredible app with amazing templates and awesome looking CV's. This is a much needed app for everyone and I hope I get the job. I had an awesome experience with this app. Amazing work by the developers\uD83D\uDD25\uD83D\uDD25\uD83D\uDD25 Very helpful.");
        contentList.add("Great app for having tried several I can assure you that this one is one of the best, I highly recommend. I made a similar CV in Photoshop dedicating about 8 hours without knowing that this app existed that in minutes your CV arms. it's good. ... thank you to the designers.");
        contentList.add("Frankly it's a good application of excellent quality. It saves time and it makes a lot of things easier. I love it \uD83D\uDE18\uD83D\uDE18\uD83D\uDE18\uD83D\uDE18\uD83D\uDE18 I love it \uD83D\uDE18\uD83D\uDE18\uD83D\uDE18\uD83D\uDE18\uD83D\uDE18, God bless you creators \uD83D\uDC77\uD83D\uDEE0️\uD83D\uDC69\uD83D\uDD27 of this application the inescapable \uD83D\uDCAA\uD83D\uDCAA\uD83D\uDCAA\uD83D\uDCAA\uD83D\uDCAA. Thanks!");
        contentList.add("Really good, Complete and Easy app. Quick to fill up your data it drives you through several wizard and at the end, you got beautifully professional designed Resume. It's really helpful for me to a sign and get a new job.. keep improving.. ");
        contentList.add("Awesome App, Very Easy Too Use...Actually the Best Resume app I've Ever Used....Love that you Only have type your info in 1 time. Then it can Automatically be put into the other Resumes and Absolutely Live that Any resume can be Changed to Any Color of the Rainbow. I will recommend to my friends. \uD83D\uDE0A\uD83D\uDE0A");

        ViewPager viewPager = findViewById(R.id.viewPager);
        tabLayout.setupWithViewPager(viewPager, true);
        viewPager.setAdapter(new ViewPagerAdapter(this, shortMessageList, userList, contentList));


        scrollView.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {

//                if (!SkuUtils.checkIfAlreadySubscribed(SubscribeActivity.this)) {

                if (AppUtils.checkIfDeviceIsTablet(SubscribeActivity.this)) {

                    // Todo-Test: This given value should be dynamic, wont work for very hing and low end devices
                    setImageScrollVisibility(scrollY, 2000);

                } else {

                    setImageScrollVisibility(scrollY, 4000);

                }
//                }
            }
        });


        image_scroll.setOnClickListener(v -> scrollView.post(() -> {
            scrollView.setSmoothScrollingEnabled(true);
            scrollView.fullScroll(View.FOCUS_DOWN);
        }));
    }

    private void setImageScrollVisibility(int scrollY, int givenValue) {

        if (scrollY < givenValue) {
            image_scroll.setVisibility(View.VISIBLE);
        } else {
            image_scroll.setVisibility(View.GONE);
        }

    }

    private void recyclerViewTask() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setHasFixedSize(true);
        SubscribeAdapter sectionAdapter = new SubscribeAdapter(this, getInterviewItemDataSource());
        recyclerView.setAdapter(sectionAdapter);
        recyclerView.setNestedScrollingEnabled(false);

    }


    private List<SubscribeModel> getInterviewItemDataSource() {

        SubsUtil subUtil = new SubsUtil();
        String monthlyPrice = subUtil.getSavedCurrencyMonthly(SubscribeActivity.this);
        String monthlyPricePrevious = subUtil.getSavedCurrencyMonthlyPrevious(SubscribeActivity.this);
        String yearlyPrice = subUtil.getSavedCurrencyYearly(SubscribeActivity.this);
        String yearlyPricePrevious = subUtil.getSavedCurrencyYearlyPrevious(SubscribeActivity.this);
        String monthlyPricePerDay = subUtil.getPerDaySubsMonthly(SubscribeActivity.this);
        String yearlyPricePerDay = subUtil.getPerDaySubsYearly(SubscribeActivity.this);


//        modelArrayList.add(new SubscribeModel(monthlyPremium, "$9.39", "Only $0.09/day", "Monthly Subscription", SkuConstants.SKU_MONTHLY_NEW, getResources().getString(R.string.unlock), "Save 70%", true));
//        modelArrayList.add(new SubscribeModel("$9.10", "$19.89", "Only $0.02/day", "Yearly Subscription", SkuConstants.SKU_YEARLY_NEW, getResources().getString(R.string.unlock), "Best offer: Save $26 Yearly", true));
        modelArrayList.add(new SubscribeModel(monthlyPrice, monthlyPricePrevious, "Only " + monthlyPricePerDay + "/day", "Monthly Subscription", SkuConstants.SKU_MONTHLY_NEW, getResources().getString(R.string.unlock), "Save 33%", true));
        modelArrayList.add(new SubscribeModel(yearlyPrice, yearlyPricePrevious, "Only " + yearlyPricePerDay + "/day", "Yearly Subscription", SkuConstants.SKU_YEARLY_NEW, getResources().getString(R.string.unlock), "Best Offer: Save 50%", true));


        return modelArrayList;
    }


    @OnClick(R.id.fab)
    public void onFabButtonClick(View view) {

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_empty, menu);
        return true;
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == android.R.id.home) {

            finishActivity();

        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finishActivity();
    }

    private void finishActivity() {
        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);
    }

    @Override
    public void onBuyButtonCLicked(String skuSubscriptionName, boolean clickable) {

        if (clickable) {

            if (HackableUtilities.isHackableFlagIsTrue(SubscribeActivity.this)) {

                purchaseTask(skuSubscriptionName);

            } else {

                if (!HackableUtilities.isHackerAppInstalled(this, hackerApp, hackerPackageName)
//                    && !HackableUtilities.isDeviceRooted(this)
                ) {

                    purchaseTask(skuSubscriptionName);

                }

            }
        } else {
            AppUtils.openUrlLink(this, AppConstants.SUBSCRIPTION_URL);
        }

    }

    private void purchaseTask(String skuSubscriptionName) {

        FirebaseUserAnalytics.logFirebaseEvent(FirebaseUserAnalytics.CLICK_SUBSCRIBE, skuSubscriptionName);
        onSubscribeButtonClick(skuSubscriptionName);

    }

    @Override
    protected void onResume() {
        super.onResume();
        /** To handle some critical situations, be sure that your app calls BillingClient.queryPurchases()
         * in your onResume() and onCreate() methods to ensure that all purchases are successfully processed
         * as described in processing purchases.
         * */

        if (reloadPurchaseItem) {
//            iapHelper.getPurchasedItems();
        } else {
            reloadPurchaseItem = true;
        }


    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (iapHelper != null) iapHelper.endConnection();
    }


    /**
     * OnBuyButtonClicked
     */
    public void onSubscribeButtonClick(String selectedSkuSubscription) {

        FirebaseUserAnalytics.logFirebaseEvent(FirebaseUserAnalytics.CLICK_PURCHASE, selectedSkuSubscription);
        AppUtils.showLog(TAG, "Launching purchase flow for PRODUCT.");

        if (!iapHelper.isBillingAvailable) {
            AppUtils.showOpenWebsiteDialog(this, getResources().getString(R.string.inappBillingNotSupported), "https://play.google.com/store/apps/details?id=com.google.android.gms", getResources().getString(R.string.update));
            return;
        }

        try {
            launch(selectedSkuSubscription);
        } catch (Exception e) {
            e.printStackTrace();
            AppUtils.showLog(TAG, "Error launching purchase flow. Another async operation in progress.");
        }


    }


    /**
     * TODO PAYMENT STUFFS STARTED -----------------------------------------------------------
     * Google Play Library V3.0.0   Updating...!!
     **/


    private HashMap<String, SkuDetails> mSkuDetailsHashMap = new HashMap<>();
    private _IAPHelper iapHelper;

    private void initializeBillingV3() {
        iapHelper = new _IAPHelper(this, this);
    }

//    void putSkuDetailsInHashMap(HashMap<String, SkuDetails> hashMap) {
//        for (Map.Entry<String, SkuDetails> entry : hashMap.entrySet()) {
//            String key = entry.getKey();
//            SkuDetails value = entry.getValue();
//            mSkuDetailsHashMap.put(key, value);
//        }
//        AppUtils.showLog("", "");
//    }

    private void launch(String sku) {
        /** Query the Product details and listen to onIABProductDetailsResponse to launch the billing */
        iapHelper.queryProductDetailsAsync(this, sku, SUBS);

//        if (!mSkuDetailsHashMap.isEmpty() && mSkuDetailsHashMap.containsKey(sku)) {
////            iapHelper.launchBillingFLow(mSkuDetailsHashMap.get(sku));
//        } else {
//            AppUtils.showLog("", "Dev Message: No SKU contains in the SkuDetailsHashMap. ");
//        }
    }

//    @Override
//    public void onSubsSkuListResponse(HashMap<String, SkuDetails> subsSkuDetailsHashMap) {
//        putSkuDetailsInHashMap(subsSkuDetailsHashMap);
//
//    }
//
//    @Override
//    public void onInAppSkuListResponse(HashMap<String, SkuDetails> inAppSkuDetailsHashMap) {
//        putSkuDetailsInHashMap(inAppSkuDetailsHashMap);
//    }

    @Override
    public void onSubsPurchasedHistoryResponse(List<com.android.billingclient.api.Purchase> purchasedSubsItems) {
        AppUtils.showLog(TAG, "onSubsPurchasedHistoryResponse: " + purchasedSubsItems.size());
        if (purchasedSubsItems != null && purchasedSubsItems.size() > 0) {
            for (com.android.billingclient.api.Purchase purchase : purchasedSubsItems) {

                String sku = purchase.getProducts().get(0);
                AppUtils.saveDataInPreferences(SubscribeActivity.this, SkuConstants.PURCHASED_SUBSCRIPTION, sku);

                SubscribeActivity.this.runOnUiThread(new Runnable() {
                    @SuppressLint("NotifyDataSetChanged")
                    public void run() {
                        updateUiTask(sku);
                    }
                });

            }
        } else {
            /** If nothing is subscribed than set prefs is empty*/
            AppUtils.saveDataInPreferences(SubscribeActivity.this, SkuConstants.PURCHASED_SUBSCRIPTION, "");

            SubscribeActivity.this.runOnUiThread(new Runnable() {
                @SuppressLint("NotifyDataSetChanged")
                public void run() {
                    modelArrayList.get(0).setClickable(true);
                    modelArrayList.get(1).setClickable(true);
                    if (recyclerView.getAdapter() != null)
                        recyclerView.getAdapter().notifyDataSetChanged();
                }
            });


        }

    }

    @SuppressLint("NotifyDataSetChanged")
    void updateDataAt(int position) {

        modelArrayList.get(position).setBtnTitle(getResources().getString(R.string.purchased));
        modelArrayList.get(position).setClickable(false);
        if (recyclerView.getAdapter() != null) recyclerView.getAdapter().notifyDataSetChanged();

    }


    @Override
    public void onInAppPurchasedHistoryResponse(List<com.android.billingclient.api.Purchase> purchasedInAppItems) {
        JSONArray purchasedSkuArrayList = new JSONArray();

        if (purchasedInAppItems != null && purchasedInAppItems.size() > 0) {
            for (com.android.billingclient.api.Purchase purchase : purchasedInAppItems) {
//                String sku = purchase.getSku();
                String sku = purchase.getProducts().get(0);
                purchasedSkuArrayList.put(sku);
            }
            AppUtils.saveDataInPreferences(SubscribeActivity.this, AppConstants.PURCHASED_TEMPLATE_JSON_STRING_ARRAY, purchasedSkuArrayList.toString());

        }
    }

    // TODO acknowledge rives false after successful purchase. Need to figure that out
    @Override
    public void onPurchaseCompleted(com.android.billingclient.api.Purchase purchase) {

        if (purchase != null) {
            SubscribeActivity.this.runOnUiThread(new Runnable() {
                public void run() {

                    if (purchase.getProducts().get(0).equals(SkuConstants.SKU_MONTHLY) || purchase.getProducts().get(0).equals(SkuConstants.SKU_MONTHLY_NEW) || purchase.getProducts().get(0).equals(SkuConstants.SKU_YEARLY) || purchase.getProducts().get(0).equals(SkuConstants.SKU_YEARLY_NEW)) {

                        AppUtils.saveDataInPreferences(SubscribeActivity.this, SkuConstants.PURCHASED_SUBSCRIPTION, purchase.getProducts().get(0));
                        AppUtils.showAlertDialog(SubscribeActivity.this, getResources().getString(R.string.subscription_successful), getResources().getString(R.string.subscription_successful_message)); // TODO make description message fancy
                        updateUiTask(purchase.getProducts().get(0));
                    }

                }
            });


        }
    }

    void updateUiTask(String sku) {
        if (sku.equals(SkuConstants.SKU_MONTHLY) || sku.equals(SkuConstants.SKU_MONTHLY_NEW)) {
            updateDataAt(0);
        }

        if (sku.equals(SkuConstants.SKU_YEARLY) || sku.equals(SkuConstants.SKU_YEARLY_NEW)) {
            updateDataAt(1);
        }
    }

    @Override
    public void OnUserCancelPurchase() {

        FirebaseUserAnalytics.logFirebaseEvent(FirebaseUserAnalytics.CANCLE_SUBSCRIPTION, "OnUserCancelPurchase");

        SubscribeActivity.this.runOnUiThread(new Runnable() {
            public void run() {

                String greetingMessage = getResources().getString(R.string.dontMissSpecialOffer);
                AlertDialog.Builder builder = new AlertDialog.Builder(SubscribeActivity.this, R.style.MyDialogTheme).setTitle(getResources().getString(R.string.limitedTimeOffer) + "!!").setMessage("\n" + greetingMessage + getResources().getString(R.string.getAll50Templates) + "\n").setCancelable(false).setNegativeButton(getResources().getString(R.string.cancel), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                        AppUtils.showAlertDialog(SubscribeActivity.this, getResources().getString(R.string.free) + "!!", "\n" + getResources().getString(R.string.pleasePurchaseMessage) + "\n");

                    }
                }).setPositiveButton(getResources().getString(R.string.get), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        onSubscribeButtonClick(SkuConstants.SKU_MONTHLY_NEW);
                    }
                });

                AlertDialog dialog = builder.create();
                dialog.show();

                dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(getResources().getColor(R.color.light_white));
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(getResources().getColor(R.color.white));
                return;

            }
        });
    }

    @Override
    public void OnBillingErrorResponse(String message) {

        SubscribeActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                AppUtils.showToast(SubscribeActivity.this, message);
            }
        });

    }

    @Override
    public void OnSubscriptionPriceSaved() {
        AppUtils.showLog(TAG, "OnSubscriptionPriceSaved");
        // TODO NOW Update UI
    }
}
