package com.mobotechnology.cvmaker.sku_utils.billing_client;

import static com.android.billingclient.api.BillingClient.ProductType.INAPP;
import static com.android.billingclient.api.BillingClient.ProductType.SUBS;

import android.app.Activity;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.AcknowledgePurchaseResponseListener;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.ProductDetailsResponseListener;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesResponseListener;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryProductDetailsResult;
import com.android.billingclient.api.QueryPurchasesParams;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.module.resume_home.send_resume.utils.SkuConstants;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class _IAPHelper {

    @NonNull
    static List<String> getSkuList(boolean isSukIsSubs) {

        if (isSukIsSubs) {
            List<String> subsSkuList = new ArrayList<>();
            subsSkuList.add(SkuConstants.SKU_MONTHLY);
            subsSkuList.add(SkuConstants.SKU_YEARLY);
            subsSkuList.add(SkuConstants.SKU_MONTHLY_NEW);
            subsSkuList.add(SkuConstants.SKU_YEARLY_NEW);
            return subsSkuList;
        } else {
            List<String> inAppSkuList = new ArrayList<>();
            inAppSkuList.add(SkuConstants.sku3);
            inAppSkuList.add(SkuConstants.sku4);
            inAppSkuList.add(SkuConstants.sku5);
            inAppSkuList.add(SkuConstants.sku6);
            inAppSkuList.add(SkuConstants.sku7);
            inAppSkuList.add(SkuConstants.sku8);
            inAppSkuList.add(SkuConstants.sku9);
            inAppSkuList.add(SkuConstants.sku10);
            inAppSkuList.add(SkuConstants.sku11);
            inAppSkuList.add(SkuConstants.sku12);
            inAppSkuList.add(SkuConstants.sku13);
            inAppSkuList.add(SkuConstants.sku14);
            inAppSkuList.add(SkuConstants.sku15);
            inAppSkuList.add(SkuConstants.sku16);
            inAppSkuList.add(SkuConstants.sku17);
            inAppSkuList.add(SkuConstants.sku18);
            inAppSkuList.add(SkuConstants.sku19);
            inAppSkuList.add(SkuConstants.sku20);
            return inAppSkuList;
        }
    }

    public boolean isBillingAvailable = true;
    public static List<String> inAppIdList = getSkuList(false);
    public static List<String> subsIdList = getSkuList(true);

    private final String TAG = _IAPHelper.class.getSimpleName();
    private BillingClient mBillingClient;
    private final IABHelperListener iABHelperListener;

    /**
     * To instantiate the object
     *
     * @param context           It will be used to get an application context to bind to the in-app billing service.
     * @param iABHelperListener Your listener to get the response for your query.
     */
    public _IAPHelper(Context context, IABHelperListener iABHelperListener) {
        this.iABHelperListener = iABHelperListener;
        this.mBillingClient = BillingClient.newBuilder(context)
                .enablePendingPurchases(com.android.billingclient.api.PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
                .setListener(new PurchasesUpdatedListener() {
                    @Override
                    public void onPurchasesUpdated(@NonNull BillingResult billingResult, @Nullable List<Purchase> list) {

                        /** if item newly purchased */
                        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && list != null) {
                            handleInAppPurchases(list);
                            handleSubscriptionPurchases(list);
                        }
                        /** if item already purchased then check and reflect changes */
                        else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
                            queryPurchasesAsync(BillingClient.ProductType.INAPP);
                            queryPurchasesAsync(BillingClient.ProductType.SUBS);
                        }
                        /** if purchase cancelled */
                        else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {
                            iABHelperListener.OnUserCancelPurchase();
                        } else
                        /** Handle any other error msgs */ {
                            iABHelperListener.OnBillingErrorResponse("Error " + billingResult.getDebugMessage());
                        }
                    }
                })
                .build();
        if (!mBillingClient.isReady()) {
            startBillingConnection(context, iABHelperListener);
        }
    }

    void handleInAppPurchases(List<Purchase> purchases) {
        for (int i = 0; i < purchases.size(); i++) {
            /** handle purchase for non consumable items */
            for (int j = 0; j < _IAPHelper.inAppIdList.size(); j++) {
                /** if item is purchased */
                if (purchases.get(i).getProducts().contains(_IAPHelper.inAppIdList.get(j))) {
                    if (purchases.get(i).getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                        if (!_IAPHelper.verifyValidSignature(purchases.get(i).getOriginalJson(), purchases.get(i).getSignature())) {
                            /** Invalid purchase - show error to user */
                            iABHelperListener.OnBillingErrorResponse("Error : Invalid Purchase");
                            continue;//skip current iteration only because other items in purchase list must be checked if present
                        }
                        if (!purchases.get(i).isAcknowledged()) {
                            acknowledgePurchase(purchases.get(i),
                                    _IAPHelper.inAppIdList.get(j));
                        }
                        /** else item is purchased and also acknowledged */
                        else {/** Grant entitlement to the user on item purchase */
                        }
                    } else if (purchases.get(i).getPurchaseState() == Purchase.PurchaseState.PENDING) {
                        iABHelperListener.OnBillingErrorResponse("Purchase Item " + _IAPHelper.inAppIdList.get(j)
                                + " Purchase is Pending. Please complete Transaction and try again.");
                    } else if (purchases.get(i).getPurchaseState() == Purchase.PurchaseState.UNSPECIFIED_STATE) {
                        iABHelperListener.OnBillingErrorResponse("Purchase Item " + _IAPHelper.inAppIdList.get(j)
                                + " Purchase Status Unknown");
                    }
                }
            }
        }
    }


    void handleSubscriptionPurchases(List<Purchase> purchases) {
        for (int i = 0; i < purchases.size(); i++) {
            /** handle purchase for subscribe items */
            for (int j = 0; j < _IAPHelper.subsIdList.size(); j++) {
                /** if item is purchased */
                if (purchases.get(i).getProducts().contains(_IAPHelper.subsIdList.get(j))) {
                    if (purchases.get(i).getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                        if (!_IAPHelper.verifyValidSignature(purchases.get(i).getOriginalJson(), purchases.get(i).getSignature())) {
                            /** Invalid purchase-show error to user */
                            iABHelperListener.OnBillingErrorResponse("Error : Invalid Purchase");
                            continue;/** skip current iteration only because other items in purchase list must be checked if present */
                        }
                        if (!purchases.get(i).isAcknowledged()) {
                            acknowledgePurchase(purchases.get(i),
                                    _IAPHelper.subsIdList.get(j));
                        }
                        /** else item is purchased and also acknowledged */
                        else {/** Grant entitlement to the user on item purchase */
                        }
                    } else if (purchases.get(i).getPurchaseState() == Purchase.PurchaseState.PENDING) {
                        iABHelperListener.OnBillingErrorResponse("Subscribe Item " + _IAPHelper.subsIdList.get(j) + " Purchase is Pending. Please complete the Transaction.");
                    } else if (purchases.get(i).getPurchaseState() == Purchase.PurchaseState.UNSPECIFIED_STATE) {
                        iABHelperListener.OnBillingErrorResponse("Subscribe Item " + _IAPHelper.subsIdList.get(j) + " Purchase Status Unknown");
                    }
                }
            }
        }
    }

    public void startBillingConnection(Context context, IABHelperListener iABHelperListener) {
        mBillingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingServiceDisconnected() {
                iABHelperListener.OnBillingErrorResponse("Billing service disconnected.");
            }

            @Override
            public void onBillingSetupFinished(@NonNull BillingResult billingResult) {
                AppUtils.showLog(TAG, "onBillingSetupFinished: ");
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    queryPurchasesAsync(BillingClient.ProductType.INAPP);
                    queryPurchasesAsync(BillingClient.ProductType.SUBS);
                    querySubscriptionDetailsAndSave(context);
                } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.BILLING_UNAVAILABLE) {
                    iABHelperListener.OnBillingErrorResponse("Billing service unavailable.");
                    isBillingAvailable = false;
                }
            }
        });
    }

    public void queryPurchasesAsync(String productType) {
        mBillingClient.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(productType).build(),
                new PurchasesResponseListener() {
                    @Override
                    public void onQueryPurchasesResponse(@NonNull BillingResult billingResult, @NonNull List<Purchase> list) {
                        AppUtils.showLog(TAG, "onQueryPurchasesResponse: " + list.size());
                        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                            if (list.size() > 0) {
                                List<Purchase> pList = getOnlyPurchasedStateItem(list);
                                if (productType.equals(INAPP)) {
                                    iABHelperListener.onInAppPurchasedHistoryResponse(pList);
                                } else {
                                    AppUtils.showLog(TAG, "onBillingSetupFinished: " + pList.size());
                                    iABHelperListener.onSubsPurchasedHistoryResponse(pList);
                                }
                            }
                        }
                    }
                });
    }

    /**
     * To enable pending purchases, call enablePendingPurchases() as part of initializing your app.
     * <p>
     * When your app receives a new purchase, either through your PurchasesUpdatedListener or as a result of calling
     * queryPurchases(), use the getPurchaseState() method to determine whether the purchase state is
     * PURCHASED or PENDING. Note that you should grant entitlement only when the state is PURCHASED.
     * If your app is running when the user completes the purchase, your PurchasesUpdatedListener is called again,
     * and the PurchaseState is now PURCHASED. At this point, your app can process the purchase using the
     * standard method for processing one-time purchases. Your app should also call queryPurchases() in your
     * app's onResume() and onCreate() methods to handle purchases that have transitioned to the PURCHASED state
     * while your app was not running.
     */
    List<Purchase> getOnlyPurchasedStateItem(@NonNull List<Purchase> items) {
        List<Purchase> purchaseList = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                if (!_IAPHelper.verifyValidSignature(items.get(i).getOriginalJson(), items.get(i).getSignature())) {
                    /** Invalid purchase - show error to user */
                    // TODO Error : Invalid Purchase
                    /** skip current iteration only because other items in purchase list must be checked if present */
                    continue;
                }
                purchaseList.add(items.get(i));
            } else if (items.get(i).getPurchaseState() == Purchase.PurchaseState.PENDING) {
                // TODO work for PENDING item
                iABHelperListener.OnBillingErrorResponse("Error: " + "Purchase in pending state");
            } else if (items.get(i).getPurchaseState() == Purchase.PurchaseState.UNSPECIFIED_STATE) {
                // TODO work for UNSPECIFIED_STATE item
                iABHelperListener.OnBillingErrorResponse("Error: " + "Purchase in unspecified state.");
            }
        }
        return purchaseList;
    }

    /**
     * callback from activity class
     */
    public void queryProductDetailsAsync(final Activity activity, final String PRODUCT_ID, String type) {
        List<QueryProductDetailsParams.Product> queryProductDetailsParamsList = new ArrayList<>();

        QueryProductDetailsParams.Product param1 = QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_ID)
                .setProductType(type)
                .build();

        queryProductDetailsParamsList.add(param1);

        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(queryProductDetailsParamsList)
                .build();

        mBillingClient.queryProductDetailsAsync(params, new ProductDetailsResponseListener() {
            @Override
            public void onProductDetailsResponse(@NonNull BillingResult billingResult, @NonNull com.android.billingclient.api.QueryProductDetailsResult queryProductDetailsResult) {
                List<ProductDetails> list = queryProductDetailsResult != null ? queryProductDetailsResult.getProductDetailsList() : new java.util.ArrayList<>();
                AppUtils.showLog(TAG, "queryProductDetailsAsync" + list.size());
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    if (list.size() > 0) {
                        /** Launch the billing flow */
                        launchBillingFlow(activity, type, list);
                    } else {
                        iABHelperListener.OnBillingErrorResponse("Purchase Item " + PRODUCT_ID + " not Found");
                    }
                } else {
                    iABHelperListener.OnBillingErrorResponse(" Error " + billingResult.getDebugMessage());
                }
            }
        });
    }

    public void acknowledgePurchase(Purchase purchase, String purchaseKey) {
        AcknowledgePurchaseParams acknowledgePurchaseParams =
                AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.getPurchaseToken())
                        .build();

        mBillingClient.acknowledgePurchase(acknowledgePurchaseParams, new AcknowledgePurchaseResponseListener() {
            @Override
            public void onAcknowledgePurchaseResponse(@NonNull BillingResult billingResult) {
                if (iABHelperListener != null)
                    iABHelperListener.onPurchaseCompleted(purchase);
            }
        });
    }

    /**
     * Initiate the billing flow for an in-app purchase or subscription.
     * callback from activity class
     */
    public void launchBillingFlow(@NonNull Activity activity, String type, List<ProductDetails> productDetailsList) {
        // in the billing flow creating separate productDetailsParamsList variable
        List<BillingFlowParams.ProductDetailsParams> productDetailsParamsList = new ArrayList<>();

        BillingFlowParams.ProductDetailsParams productDetailsParams = null;
        if (type.equals(SUBS)) {
            /**
             * Retrieve a value for "productDetails" by calling queryProductDetailsAsync()
             * Get the offerToken of the selected offer
             * */
            String offerToken = productDetailsList.get(0)
                    .getSubscriptionOfferDetails().get(0)
                    .getOfferToken();
            /** Set the parameters for the offer that will be presented */
            productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(productDetailsList.get(0))
                    .setOfferToken(offerToken)
                    .build();
        } else {
            productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(productDetailsList.get(0))
                    .build();
        }

        productDetailsParamsList.add(productDetailsParams);
        BillingFlowParams billingFlowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(productDetailsParamsList)
                .build();
        if (mBillingClient.isReady()) {
            mBillingClient.launchBillingFlow(activity, billingFlowParams);
        }
    }

    /**
     * Call this method once you are done with this BillingClient reference.
     */
    public void endConnection() {
        if (mBillingClient != null && mBillingClient.isReady()) {
            mBillingClient.endConnection();
            mBillingClient = null;
        }
    }

    /**
     * Verifies that the purchase was signed correctly for this developer's public key.
     */
    public static boolean verifyValidSignature(String signedData, String signature) {
        try {
            return _Security.verifyPurchase(SkuConstants.PUBLIC_API_KEY, signedData, signature);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Listener interface for handling the various responses of the Purchase helper util
     */
    public interface IABHelperListener {


//        void onIABProductDetailsResponse(@NonNull BillingResult billingResult,
//                                         @NonNull List<ProductDetails> productDetailsList, String PRODUCT_ID, String type);
//        void onIABPurchasesUpdated(@NonNull BillingResult billingResult, @Nullable List<Purchase> list);
//        void onIABHelperQueryPurchasesResponse(@NonNull BillingResult billingResult, @NonNull List<Purchase> queryPurchases, String productType);
//
//        // startConn -> onBillingSetupFinished ok -> onSkuDetailsResponse ->
//        void onSubsSkuListResponse(HashMap<String, String> subsSkuDetailsHashMap);

//        // startConn -> onBillingSetupFinished ok -> onSkuDetailsResponse ->
//        void onInAppSkuListResponse(HashMap<String, String> inAppSkuDetailsHashMap);

        void onSubsPurchasedHistoryResponse(List<Purchase> purchasedSubsItems);

        void onInAppPurchasedHistoryResponse(List<Purchase> purchasedInAppItems);

        void onPurchaseCompleted(Purchase purchase);

        void OnUserCancelPurchase();

        void OnBillingErrorResponse(String message);

        void OnSubscriptionPriceSaved();

    }

    /**
     * Save Subscription Information
     */
    private void querySubscriptionDetailsAndSave(Context context) {
        AppUtils.showLog(TAG, "querySubscriptionDetailsAndSave");
        List<QueryProductDetailsParams.Product> productList = Arrays.asList(
                QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(SkuConstants.SKU_MONTHLY_NEW)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(), QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(SkuConstants.SKU_YEARLY_NEW)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
        );

        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(productList)
                .build();

        mBillingClient.queryProductDetailsAsync(params, (billingResult, queryProductDetailsResult) -> {
            List<ProductDetails> productDetailsList = queryProductDetailsResult != null ? queryProductDetailsResult.getProductDetailsList() : null;
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && productDetailsList != null) {
                for (ProductDetails productDetails : productDetailsList) {
                    String price = getSubscriptionPrice(productDetails);
                    SubsUtil subUtil = new SubsUtil();
                    if (productDetails.getProductId().contains(SkuConstants.SKU_MONTHLY_NEW)) {
                        AppUtils.showLog(TAG, "queryProductDetailsAsync: MONTHLY NEW: " + price);
                        AppUtils.saveDataInPreferences(context, subUtil.prefsSubscriptionMonthlySavedCurrency, price);
                    } else if (productDetails.getProductId().contains(SkuConstants.SKU_YEARLY_NEW)) {
                        AppUtils.showLog(TAG, "queryProductDetailsAsync: YEARLY NEW: " + price);
                        AppUtils.saveDataInPreferences(context, subUtil.prefsSubscriptionYearlySavedCurrency, price);
                    }
                    AppUtils.showLog(TAG, "queryProductDetailsAsync: OTHER: " + price);

                    // ✅ Show in UI

                }
                iABHelperListener.OnSubscriptionPriceSaved();
            }

        });
    }

    private String getSubscriptionPrice(ProductDetails productDetails) {
        if (productDetails.getSubscriptionOfferDetails() != null &&
                !productDetails.getSubscriptionOfferDetails().isEmpty()) {

            ProductDetails.SubscriptionOfferDetails offerDetails = productDetails.getSubscriptionOfferDetails().get(0);

            ProductDetails.PricingPhase pricingPhase = offerDetails.getPricingPhases().getPricingPhaseList().get(0);
            return pricingPhase.getFormattedPrice(); // e.g., "$4.99"
        }
        return "$2.99";
    }
}

