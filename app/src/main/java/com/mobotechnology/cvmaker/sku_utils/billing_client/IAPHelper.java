//package com.mobotechnology.cvmaker.sku_utils.billing_client;
//
//import android.app.Activity;
//import android.content.Context;
//import android.util.Log;
//
//import androidx.annotation.NonNull;
//
//import com.android.billingclient.api.AcknowledgePurchaseParams;
//import com.android.billingclient.api.AcknowledgePurchaseResponseListener;
//import com.android.billingclient.api.BillingClient;
//import com.android.billingclient.api.BillingClientStateListener;
//import com.android.billingclient.api.BillingFlowParams;
//import com.android.billingclient.api.BillingResult;
//import com.android.billingclient.api.ConsumeParams;
//import com.android.billingclient.api.ConsumeResponseListener;
//import com.android.billingclient.api.Purchase;
//import com.android.billingclient.api.PurchasesUpdatedListener;
//import com.android.billingclient.api.SkuDetails;
//import com.android.billingclient.api.SkuDetailsParams;
//import com.android.billingclient.api.SkuDetailsResponseListener;
//import com.mobotechnology.cvmaker.BuildConfig;
//import com.mobotechnology.cvmaker.R;
//import com.mobotechnology.cvmaker.app_utils.AppUtils;
//import com.mobotechnology.cvmaker.module.resume_home.send_resume.utils.SkuConstants;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//
//
///**
// * Refs:
// * Medium: https://medium.com/@surabhichoudhary/in-app-purchasing-with-google-play-billing-library-6a72e289a78e
// * Stackoverflow: https://stackoverflow.com/questions/59735936/implement-google-play-billing-library-version-2
// */
//
//public class IAPHelper {
//
//    private String TAG = IAPHelper.class.getSimpleName();
//
//    private Context context;
//    private BillingClient mBillingClient;
//    private IAPHelperListener IAPHelperListener;
//    private List<String> subsSkuList;
//    private List<String> inAppSkuList;
//
//    public boolean isBillingAvailable = true;
//
//    /**
//     * To instantiate the object
//     *
//     * @param context           It will be used to get an application context to bind to the in-app billing service.
//     * @param IAPHelperListener Your listener to get the response for your query.
//     */
//    public IAPHelper(Context context, IAPHelperListener IAPHelperListener) {
//        this.context = context;
//        this.IAPHelperListener = IAPHelperListener;
//        this.subsSkuList = getSkuList(true);
//        this.inAppSkuList = getSkuList(false);
//        this.mBillingClient = BillingClient.newBuilder(context)
//                .setListener(getPurchaseUpdatedListener)
//                .enablePendingPurchases()
//                .build();
//        if (!mBillingClient.isReady()) {
//            Log.d(TAG, "BillingClient: Start connection...");
//            startConnection();
//        }
//    }
//
//    List<String> getSkuList(boolean isSukIsSubs) {
//
//        if (isSukIsSubs) {
//            List<String> subsSkuList = new ArrayList<>();
//
//            subsSkuList.add(SkuConstants.SKU_MONTHLY);
//            subsSkuList.add(SkuConstants.SKU_YEARLY);
//            subsSkuList.add(SkuConstants.SKU_MONTHLY_NEW);
//            subsSkuList.add(SkuConstants.SKU_YEARLY_NEW);
//            return subsSkuList;
//        } else {
//            List<String> inAppSkuList = new ArrayList<>();
//            inAppSkuList.add(SkuConstants.sku3);
//            inAppSkuList.add(SkuConstants.sku4);
//            inAppSkuList.add(SkuConstants.sku5);
//            inAppSkuList.add(SkuConstants.sku6);
//            inAppSkuList.add(SkuConstants.sku7);
//            inAppSkuList.add(SkuConstants.sku8);
//            inAppSkuList.add(SkuConstants.sku9);
//            inAppSkuList.add(SkuConstants.sku10);
//            inAppSkuList.add(SkuConstants.sku11);
//            inAppSkuList.add(SkuConstants.sku12);
//            inAppSkuList.add(SkuConstants.sku13);
//            inAppSkuList.add(SkuConstants.sku14);
//            inAppSkuList.add(SkuConstants.sku15);
//            inAppSkuList.add(SkuConstants.sku16);
//            inAppSkuList.add(SkuConstants.sku17);
//            inAppSkuList.add(SkuConstants.sku18);
//            inAppSkuList.add(SkuConstants.sku19);
//            inAppSkuList.add(SkuConstants.sku20);
//
//            return inAppSkuList;
//        }
//
//
//    }
//
//    /**
//     * To establish the connection with play library
//     * It will be used to notify that setup is complete and the billing
//     * client is ready. You can query whatever you want.
//     */
//    private void startConnection() {
//        mBillingClient.startConnection(new BillingClientStateListener() {
//            @Override
//            public void onBillingSetupFinished(BillingResult billingResult) {
//                int billingResponseCode = billingResult.getResponseCode();
//                AppUtils.showLog(TAG, "onBillingSetupFinished: " + billingResult.getResponseCode());
//                if (billingResponseCode == BillingClient.BillingResponseCode.OK) {
//                    getPurchasedItems();
//                    getSKUDetails(subsSkuList, true);
//                    getSKUDetails(inAppSkuList, false);
//                } else if (billingResponseCode == BillingClient.BillingResponseCode.BILLING_UNAVAILABLE) {
//                    AppUtils.showLog("", "");
//                    isBillingAvailable = false;
//                }
//            }
//
//            @Override
//            public void onBillingServiceDisconnected() {
//                // Try to restart the connection on the next request to
//                // Google Play by calling the startConnection() method.
//                AppUtils.showLog(TAG, "onBillingServiceDisconnected: ");
//            }
//        });
//    }
//
//    /**
//     * Get purchases details for all the items bought within your app.
//     *
//     * @read Your app might want to display a message in your app informing
//     * the user that their subscription was cancelled, such as "Your subscription will expire on _somedate.
//     * Your app can also deep link to the Google Play Store to let users restore their subscription.
//     */
//
//    /**
//     * Refs: https://developer.android.com/google/play/billing/subs
//     *
//     * @read Account hold
//     * Note: Supporting account hold is required for all developers after November 1, 2020.
//     * Account hold is a subscription state that begins when a user's form of payment fails and any
//     * associated grace period has ended without payment resolution. When a subscription enters into account hold,
//     * you should block access to your content or service. The account hold period lasts for up to 30 days.
//     * @read Grace period
//     * Note: By default, all subscriptions have grace period enabled. You can disable grace period for a SKU
//     * from the Google Play Console.
//     * If grace period is enabled, subscriptions enter grace period if there are payment issues at the
//     * end of a billing cycle. During this time, the user should still have access to the subscription while
//     * Google Play tries to renew the subscription. You can specify the length of a grace period from the in-app
//     * product settings in the Google Play Console.
//     * <p>
//     * If your app relies solely on queryPurchases() to check whether a user is entitled to a subscription,
//     * then your app should automatically handle grace period, as queryPurchases() continues to return
//     * cancelled purchases before their expiration dates.
//     * <p>
//     * When a user enters a grace period, you should display a message in your app that tells users how to
//     * fix their payment method. Otherwise, the user loses access to subscription when the grace period ends.
//     * This message can deep link to the Google Play Store to help the user manage their subscription.
//     * <p>
//     * As soon as the user fixes their payment method, the subscription renews, and your app can handle the
//     * renewal as described in renewals.
//     * <p>
//     * If the user does not fix their payment method during grace period, the subscription enters account hold
//     * if enabled. Otherwise, the subscription is cancelled.
//     * @read Paused subscriptions
//     * <p>
//     * Note: After November 1, 2020, all subscriptions will have pause enabled by default. You can disable
//     * pause from the Google Play Console.
//     * You can prevent voluntary churn by enabling users to pause their subscription. When you
//     * enable the pause feature, users can choose to pause their subscription for a period of time between
//     * one week and three months, depending on the recurring period. Once enabled, the pause option surfaces
//     * both in the subscriptions center and in the cancel flow. Note that annual subscriptions cannot be paused,
//     * and the pause limits of one week and three months are subject to change at any time.
//     * <p>
//     * Important: To enable pause, you must first enable account hold
//     *
//     * By checking pause state,  You should also provide a way for the user to manually resume the subscription
//     * by using a deep link to Google Play.
//     *
//     * @read Restoration CANCELLED purchased: If your app relies solely on queryPurchases() to determine whether
//     * a user is entitled to a subscription, then your app should automatically handle restorations,
//     * as queryPurchases() continues to return cancelled purchases before their expiration dates.
//     * A restored subscription continues to renew as if it was not cancelled.
//     *
//     */
//
//    //TODO subsPurchasesResult.getResponseCode MayBe we need to handle grace period and hold from here
//    public void getPurchasedItems() {
//        Purchase.PurchasesResult subsPurchasesResult = mBillingClient.queryPurchases(BillingClient.SkuType.SUBS);
//        if (IAPHelperListener != null && subsPurchasesResult.getPurchasesList() != null)
//            IAPHelperListener.onSubsPurchasedHistoryResponse(getOnlyPurchasedItem(subsPurchasesResult.getPurchasesList()));
//
//        Purchase.PurchasesResult inAppPurchasesResult = mBillingClient.queryPurchases(BillingClient.SkuType.INAPP);
//        if (IAPHelperListener != null && inAppPurchasesResult.getPurchasesList() != null)
//            IAPHelperListener.onInAppPurchasedHistoryResponse(getOnlyPurchasedItem(inAppPurchasesResult.getPurchasesList()));
//    }
//
//    /**
//     * To enable pending purchases, call enablePendingPurchases() as part of initializing your app.
//     * <p>
//     * When your app receives a new purchase, either through your PurchasesUpdatedListener or as a result of calling
//     * queryPurchases(), use the getPurchaseState() method to determine whether the purchase state is
//     * PURCHASED or PENDING. Note that you should grant entitlement only when the state is PURCHASED.
//     * If your app is running when the user completes the purchase, your PurchasesUpdatedListener is called again,
//     * and the PurchaseState is now PURCHASED. At this point, your app can process the purchase using the
//     * standard method for processing one-time purchases. Your app should also call queryPurchases() in your
//     * app's onResume() and onCreate() methods to handle purchases that have transitioned to the PURCHASED state
//     * while your app was not running.
//     */
//    List<Purchase> getOnlyPurchasedItem(@NonNull List<Purchase> items) {
//        List<Purchase> purchaseList = new ArrayList<>();
//        for (int i = 0; i < items.size(); i++) {
//            if (items.get(i).getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
//                purchaseList.add(items.get(i));
//            } else if (items.get(i).getPurchaseState() == Purchase.PurchaseState.PENDING) {
//                // TODO work for pending item
//                AppUtils.showLog("", "");
//            }
//        }
//        return purchaseList;
//    }
//
//    /**
//     * Perform a network query to get SKU details and return the result asynchronously.
//     */
//    public void getSKUDetails(List<String> skuList, boolean isSubs) {
//        String type;
//        if (isSubs) {
//            type = BillingClient.SkuType.SUBS;
//        } else {
//            type = BillingClient.SkuType.INAPP;
//        }
//        final HashMap<String, SkuDetails> skuDetailsHashMap = new HashMap<>();
//        SkuDetailsParams skuParams = SkuDetailsParams.newBuilder().setType(type).setSkusList(skuList).build();
//        mBillingClient.querySkuDetailsAsync(skuParams, new SkuDetailsResponseListener() {
//            @Override
//            public void onSkuDetailsResponse(BillingResult billingResult, List<SkuDetails> skuDetailsList) {
//                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && skuDetailsList != null) {
//                    for (SkuDetails skuDetails : skuDetailsList) {
//                        skuDetailsHashMap.put(skuDetails.getSku(), skuDetails);
//                    }
//                    if (isSubs) {
//                        if (IAPHelperListener != null)
//                            IAPHelperListener.onSubsSkuListResponse(skuDetailsHashMap);
//                    } else {
//                        if (IAPHelperListener != null)
//                            IAPHelperListener.onInAppSkuListResponse(skuDetailsHashMap);
//                    }
//
//                } else {
//                    showErrorLog(billingResult);
//
//                }
//            }
//        });
//    }
//
//    void showErrorLog(BillingResult billingResult) {
//
//        int responseCode = billingResult.getResponseCode();
//        String debugMessage = billingResult.getDebugMessage();
//        switch (responseCode) {
//            // These response codes are not expected.
//            case BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED:
//            case BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED:
//            case BillingClient.BillingResponseCode.ITEM_NOT_OWNED:
//            case BillingClient.BillingResponseCode.USER_CANCELED:
//            case BillingClient.BillingResponseCode.SERVICE_DISCONNECTED:
//            case BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE:
//            case BillingClient.BillingResponseCode.BILLING_UNAVAILABLE:
//            case BillingClient.BillingResponseCode.ITEM_UNAVAILABLE:
//            case BillingClient.BillingResponseCode.DEVELOPER_ERROR:
//            case BillingClient.BillingResponseCode.ERROR:
//            default:
//                AppUtils.showLog(TAG, "onSkuDetailsResponse: " + responseCode + " " + debugMessage);
//                if (BuildConfig.DEBUG)
//                    AppUtils.showToast(context, "Response Code: " + responseCode + ": " + debugMessage);
//        }
//
//    }
//
//    /**
//     * Initiate the billing flow for an in-app purchase or subscription.
//     *
//     * @param skuDetails skudetails of the product to be purchased
//     *                   Developer console.
//     *                   <p>
//     *                   Proration examples:
//     *                   Your app can offer users an upgrade or downgrade using the same steps as with launching a purchase flow.
//     *                   However, when upgrading or downgrading, you need to provide details for the current subscription,
//     *                   the future (upgraded or downgraded) subscription, and the proration mode to use, as shown in the following
//     *                   example:
//     *                   <p>
//     *                   BillingFlowParams billingFlowParams = BillingFlowParams.newBuilder()
//     *                   .setOldSku(previousSku, purchaseTokenOfOriginalSubscription)
//     *                   .setReplaceSkusProrationMode(desiredProrationMode)
//     *                   .setSkuDetails(upgradeOrDowngradeSkuDetails)
//     *                   .build();
//     */
//    public void launchBillingFLow(final SkuDetails skuDetails) {
//        if (skuDetails != null && mBillingClient.isReady()) {
//            BillingFlowParams mBillingFlowParams = BillingFlowParams.newBuilder()
//                    .setSkuDetails(skuDetails)
//                    .build();
//            mBillingClient.launchBillingFlow((Activity) context, mBillingFlowParams);
//        }
//    }
//
//    /**
//     * Your listener to get the response for purchase updates which happen when, the user buys
//     * something within the app or by initiating a purchase from Google Play Store.
//     * onPurchasesUpdated
//     */
//
//    PurchasesUpdatedListener getPurchaseUpdatedListener = new PurchasesUpdatedListener() {
//        @Override
//        public void onPurchasesUpdated(BillingResult billingResult, List<Purchase> purchases) {
//
//            int responseCode = billingResult.getResponseCode();
//            if (responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
//                //here when purchase completed
//                for (Purchase purchase : purchases) {
//
//                    if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
//
//                        /** Note:
//                         1. For non consumable or subscription we will acknowledge purchase
//                         2. For consumable we will consume purchase
//                         */
//
//                        /** @read if (purchase.getSku().equals("is_consumable"))
//                        consumePurchase(purchase);
//                        else
//                         */
//
//                        acknowledgePurchase(purchase);
//
//                    } else if (purchase.getPurchaseState() == Purchase.PurchaseState.PENDING) {
//                        // todo handling pending purchase
//                        AppUtils.showLog("", "");
//                    }
//
//
//                }
//            } else if (responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
//                // Handle an error caused by a user cancelling the purchase flow.
//                AppUtils.showLog(TAG, "user cancelled");
//                IAPHelperListener.OnUserCancelPurchase();
//            } else if (responseCode == BillingClient.BillingResponseCode.SERVICE_DISCONNECTED ||
//                    responseCode == BillingClient.BillingResponseCode.SERVICE_TIMEOUT) {
//                AppUtils.showLog(TAG, "service disconnected");
//                startConnection();
//                onPurchaseFlowDisconnect();
//            } else {
//                showErrorLog(billingResult);
//            }
//        }
//    };
//
//    /**
//     * Note: Subscription renewals do not need to be acknowledged.
//     * <p>
//     * Note: If you do not acknowledge a purchase within three days,
//     * the user automatically receives a refund, and Google Play revokes the purchase.
//     * Note: Acknowledgement is not required when using a version of the
//     * Google Play Billing Library prior(earlier) to 2.0
//     * <p>
//     * Subscriptions are handled similarly to non-consumables. You can acknowledge a subscription Acknowledgement
//     * using either BillingClient.acknowledgePurchase() from the Google Play Billing Library or Purchases.
//     * Subscriptions.Acknowledge from the Google Play Developer API. All initial subscription purchases need
//     * to be acknowledged.
//     */
//    public void acknowledgePurchase(Purchase purchase) {
//        if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED
//                && isSignatureValid(purchase)) {
//
//            if (!purchase.isAcknowledged()) {
//
//                //This is for Consumable product
//                AcknowledgePurchaseParams acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
//                        .setPurchaseToken(purchase.getPurchaseToken())
//                        .build();
//                mBillingClient.acknowledgePurchase(acknowledgePurchaseParams, new AcknowledgePurchaseResponseListener() {
//                    @Override
//                    public void onAcknowledgePurchaseResponse(BillingResult billingResult) {
//                        AppUtils.showLog("purchase", "Purchase Acknowledged");
//                        if (IAPHelperListener != null)
//                            IAPHelperListener.onPurchaseCompleted(purchase);
//                    }
//                });
//
//
//
//            }
//
//        }
//    }
//
//    /**
//     * For consumables, the consumeAsync() method fulfills the acknowledgement requirement and indicates
//     * that your app has granted entitlement to the user. This method also enables your app to make the
//     * one-time product available for purchase again.
//     */
//    public void consumePurchase(Purchase purchase) {
//        if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED
//                && isSignatureValid(purchase)) {
//
//            //This is for Consumable product
//            ConsumeParams consumeParams = ConsumeParams.newBuilder()
//                    .setPurchaseToken(purchase.getPurchaseToken())
//                    .build();
//            mBillingClient.consumeAsync(consumeParams, new ConsumeResponseListener() {
//                @Override
//                public void onConsumeResponse(BillingResult billingResult, String s) {
//                    AppUtils.showLog("purchase", "Purchase Consumed");
//                }
//            });
//
//            if (IAPHelperListener != null)
//                IAPHelperListener.onPurchaseCompleted(purchase);
//        }
//    }
//
//    private boolean isSignatureValid(Purchase purchase) {
//        boolean val = SecurityNew.verifyPurchase(SkuConstants.PUBLIC_API_KEY, purchase.getOriginalJson(), purchase.getSignature());
//        return val;
//    }
//
//    /**
//     * Call this method once you are done with this BillingClient reference.
//     */
//    public void endConnection() {
//        if (mBillingClient != null && mBillingClient.isReady()) {
//            mBillingClient.endConnection();
//            mBillingClient = null;
//        }
//    }
//
//    /**
//     * Listener interface for handling the various responses of the Purchase helper util
//     */
//    public interface IAPHelperListener {
//        void onSubsSkuListResponse(HashMap<String, SkuDetails> subsSkuDetailsHashMap);
//
//        void onInAppSkuListResponse(HashMap<String, SkuDetails> inAppSkuDetailsHashMap);
//
//        void onSubsPurchasedHistoryResponse(List<Purchase> purchasedSubsItems);
//
//        void onInAppPurchasedHistoryResponse(List<Purchase> purchasedInAppItems);
//
//        void onPurchaseCompleted(Purchase purchase);
//
//        void OnUserCancelPurchase();
//
//    }
//
//
//    /** UTILS*/
//    public void onPurchaseFlowDisconnect() {
//        AppUtils.showToast(context, context.getResources().getString(R.string.poor_internet_con));
//    }
//}