package com.mobotechnology.cvmaker.module.sign_in.login;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

//import com.facebook.AccessToken;
//import com.facebook.CallbackManager;
//import com.facebook.FacebookCallback;
//import com.facebook.FacebookException;
//import com.facebook.GraphRequest;
//import com.facebook.login.LoginManager;
//import com.facebook.login.LoginResult;
//import com.facebook.login.widget.LoginButton;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCanceledListener;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FacebookAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppUrlConstants;
import com.mobotechnology.cvmaker.app_utils.view_utils.UserUtils;
import com.mobotechnology.cvmaker.module.sign_in.utils.SigningUtils;

import org.json.JSONObject;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = LoginActivity.class.getSimpleName();

    @BindView(R.id.fab)
    FloatingActionButton fab;

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.buttonGmailLogin)
    LinearLayout buttonGmailLogin;

//    @BindView(R.id.button_facebook_login)
//    LoginButton button_facebook_login;

    @BindView(R.id.textViewMessage)
    TextView textViewMessage;

    @BindView(R.id.terms_of_use)
    TextView terms_of_use;

    @BindView(R.id.privacy_policy)
    TextView privacy_policy;

    private ProgressDialog progressDialog;

    /**
     * Init Google Variables
     */
    private static final int GOOGLE_SIGN_IN_CODE = 1001;
    private GoogleSignInClient mGoogleSignInClient;

    /**
     * Init Firebase Variables
     */
    private FirebaseAuth mAuth;
    private FirebaseAuth.AuthStateListener mAuthListener;


    /**
     * Init Facebook Variables
     */
//    private CallbackManager mCallbackManager;

    int loginProviderId;

    /**
     * Here 1 means Google and 2 means Facebook
     */

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);  // TODO OUT OF MEMORY ERROR
        ButterKnife.bind(this);
        setSupportActionBar(toolbar);
        AppUtils.showLog(TAG, "onCreate");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");

        }

        mAuth = FirebaseAuth.getInstance();
        AppUtils.getKeyHash(this);

        initializingVars();

        firebaseAuthListener();
        initGoogleSignInVariables();

    }

    private void progressDialogTask() {
        AppUtils.showLog(TAG, "progressDialogTask");
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage(getResources().getString(R.string.loading) + "...");
        progressDialog.setCancelable(true);
    }


    /**
     * Views initialization
     */
    @SuppressLint("CutPasteId")
    private void initializingVars() {
        AppUtils.showLog(TAG, "initializingVars");

        /**
         * Init other views
         * */
        progressDialogTask();

        initFacebookViewAndCallbackManager();

    }

    private void initFacebookViewAndCallbackManager() {

//        mCallbackManager = CallbackManager.Factory.create();
//        initFacebookLoginManager();

    }

    @OnClick(R.id.buttonGmailLogin)
    public void onGoogleLoginButtonClicked() {
        AppUtils.showLog(TAG, "onGoogleLoginButtonClicked");

        googleSignInButtonClickedTask();

    }


    @OnClick(R.id.terms_of_use)
    public void onTermsOfUseClicked() {

        AppUtils.openUrlLink(this, AppUrlConstants.URL_TERMS_CONDITIONS);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

    }

    @OnClick(R.id.privacy_policy)
    public void onPrivacyAndPolicyClicked() {

        AppUtils.openUrlLink(this, AppUrlConstants.URL_PRIVACY_TERMS);
        overridePendingTransition(R.anim.activity_in, R.anim.activity_out);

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

            finishTask();

        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finishTask();
    }

    private void finishTask() {

        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);
        finish();

    }

    /**
     * callback method called if user already signIn
     */
    private void firebaseAuthListener() {
        AppUtils.showLog(TAG, "firebaseAuthListener");

        progressDialog.show();
        mAuthListener = firebaseAuth -> {
            AppUtils.showLog(TAG, "onAuthStateChanged");

            progressDialog.dismiss();
            FirebaseUser user = firebaseAuth.getCurrentUser();
            if (user != null) {
                // User is signed in
                Log.d(TAG, "onAuthStateChanged:signed_in:" + user.getUid());
            } else {
                // User is signed out
                Log.d(TAG, "onAuthStateChanged:signed_out");
            }
            // ...
        };
    }


    /**
     * Initializing GoogleSignIn Variables
     */
    private void initGoogleSignInVariables() {
        AppUtils.showLog(TAG, "initGoogleSignInVariables");

        /** Configure Google Sign In*/
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);


    }


    /**
     * Click to signIn with Google
     */
    private void googleSignInButtonClickedTask() {
        progressDialog.show();
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, GOOGLE_SIGN_IN_CODE);
    }


    /**
     * Click to signIn with Facebook
     */
//    private void initFacebookLoginManager() {
//
////        button_facebook_login.setReadPermissions("email", "public_profile");
//
//        button_facebook_login.registerCallback(mCallbackManager, new FacebookCallback<LoginResult>() {
//            @Override
//            public void onSuccess(LoginResult loginResult) {
//                AppUtils.showLog(TAG, "onSuccess");
//                handleFacebookAccessToken(loginResult.getAccessToken());
//            }
//
//            @Override
//            public void onCancel() {
//                AppUtils.showToast(LoginActivity.this, getString(R.string.cancelLoginDataLost));
//                progressDialog.dismiss();
//            }
//
//            @Override
//            public void onError(FacebookException error) {
//                AppUtils.showToast(LoginActivity.this, "Facebook error: " + error.getLocalizedMessage());
//                Log.d(TAG, "facebook:onError", error);
//                progressDialog.dismiss();
//            }
//        });
//
//    }


    /**
     * Handling facebook access token after getting success Result
     */
//    private void handleFacebookAccessToken(AccessToken token) {
//        progressDialog.show();
//
//        AuthCredential credential = FacebookAuthProvider.getCredential(token.getToken());
//        mAuth.signInWithCredential(credential)
//                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
//                    @Override
//                    public void onComplete(@NonNull Task<AuthResult> task) {
//                        if (task.isSuccessful()) {
//                            // Sign in success, update UI with the signed-in user's information
//                            FirebaseUser user = mAuth.getCurrentUser();
//
//
//                            GraphRequest request = GraphRequest.newMeRequest(
//                                    token,
//                                    (object, response) -> {
//                                        progressDialog.dismiss();
//                                        AppUtils.showLog(
//                                                "", object.toString());
//                                        try {
//                                            if (user != null)
//                                                filterJsonResponse(object, user.getUid());
//                                        } catch (Exception ex) {
//                                            ex.printStackTrace();
//                                        }
//
//                                    });
//                            Bundle parameters = new Bundle();
//                            parameters.putString("fields", "id,name,link,email");
//                            request.setParameters(parameters);
//                            request.executeAsync();
//
//                        } else if (task.getException() instanceof FirebaseAuthUserCollisionException) {
//                            progressDialog.dismiss();
//                            showAccountCollisionDialog(task.getException().getLocalizedMessage());
//                        } else {
//                            progressDialog.dismiss();
//                            if (task.getException() != null) {
//                                Toast.makeText(LoginActivity.this, "Authentication failed: " + task.getException().getLocalizedMessage(),
//                                        Toast.LENGTH_SHORT).show();
//                            }
//                        }
//
//                    }
//                });
//    }

    void filterJsonResponse(JSONObject data, String uId) {

        try {
            AppUtils.showLog(TAG, data.toString());
            String name = "", firstname = "", lastName = "", email = "", pic_url = "";

            final FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (data.has("email")) {
                email = data.getString("email");
            }

            if (data.has("name")) {
                name = data.getString("name");

                try {
                    String[] nameArray = name.split(" ");
                    if (nameArray.length > 1) {

                        firstname = nameArray[0];
                        lastName = nameArray[1];

                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    AppUtils.showLog(TAG, ex.toString());
                }
            }
            pic_url = "https://graph.facebook.com/" + data.getString("id") + "/picture?type=large";


            // todo name and email fields are compulsory
            SigningUtils.saveSigningConstants(LoginActivity.this,
                    uId,
                    name,
                    firstname,
                    lastName,
                    email,
                    pic_url
            );

        } catch (Exception e) {
            e.printStackTrace();
            AppUtils.showLog(TAG, e.toString());
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Result returned from launching the Intent from GoogleSignInApi.getSignInIntent(...);
        if (requestCode == GOOGLE_SIGN_IN_CODE) {
            loginProviderId = 1;
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                // Google Sign In was successful, authenticate with Firebase
                GoogleSignInAccount account = task.getResult(ApiException.class);
                Log.d(TAG, "firebaseAuthWithGoogle:" + account.getId());
                firebaseAuthWithGoogleAfterGettingResult(account);
            } catch (ApiException e) {
                if (progressDialog.isShowing()) progressDialog.dismiss();
                // Google Sign In failed, update UI appropriately
                Log.w(TAG, "Google sign in failed", e);
                // [START_EXCLUDE]
                AppUtils.showToast(this, getResources().getString(R.string.loginFailed)+" "+e.toString());
                // [END_EXCLUDE]
            }
        }
        /**
         * facebook login result
         * */
        else {
            loginProviderId = 2;
//            mCallbackManager.onActivityResult(requestCode,
//                    resultCode, data);

        }

//        progressDialog.dismiss();

    }


    /**
     * Firebase authentication after onActivityResult
     *
     * @param acct GoogleSignInAccount
     */
    private void firebaseAuthWithGoogleAfterGettingResult(final GoogleSignInAccount acct) {

        progressDialog.show();
        AuthCredential credential = GoogleAuthProvider.getCredential(acct.getIdToken(), null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    AppUtils.showLog(TAG, "onComplete");
                    AppUtils.showLog(TAG, "signInWithCredential:onComplete:" + task.isSuccessful());

                    if (task.isSuccessful()) {
                        AppUtils.showLog(TAG, "signInWithCredential:success");
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {

                            try {
                                SigningUtils.saveSigningConstants(LoginActivity.this,
                                        user.getUid(),
                                        acct.getDisplayName(),
                                        acct.getGivenName(),
                                        acct.getFamilyName(),
                                        acct.getEmail(),
                                        user.getPhotoUrl() + ""
                                );
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                        }
                    } else if (task.getException() instanceof FirebaseAuthUserCollisionException) {

                        showAccountCollisionDialog(task.getException().getLocalizedMessage());
                    } else {
                        AppUtils.showLog(TAG, "signInWithCredential:failure" + task.getException().getLocalizedMessage());
                        AppUtils.showToast(LoginActivity.this, getString(R.string.authenticationFailed));
                    }
                    progressDialog.dismiss();

                });

        mAuth.signInWithCredential(credential).addOnCanceledListener(new OnCanceledListener() {
            @Override
            public void onCanceled() {
                progressDialog.dismiss();
                AppUtils.showToast(LoginActivity.this, getString(R.string.cancelLoginDataLost));

            }
        });

        mAuth.signInWithCredential(credential).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                progressDialog.dismiss();
                if (SigningUtils.isDeveloperEmail(LoginActivity.this)) {
                    AppUtils.showToast(LoginActivity.this, e.getMessage() + " : ");
                } else {
                    AppUtils.showToast(LoginActivity.this, e.getLocalizedMessage());
                }
                AppUtils.logFirebaseNoFatalException(e);
            }
        });
    }

    void showAccountCollisionDialog(String message) {
        String providerName = "";
        if (loginProviderId == 1) {
            providerName = "Facebook"; /** if it is from Google-Provider then, try sign in with Google */
        } else {
//            LoginManager.getInstance().logOut(); // this will resolve UnFinished SignIn case
            providerName = "Google";
        }
        message = "Account already created using another option. So, Please login via " + providerName + ".";
        AppUtils.showAlertDialog(LoginActivity.this, "Alert!", message);

    }


    /**
     * Add auth when start
     */
    @Override
    public void onStart() {
        super.onStart();
        mAuth.addAuthStateListener(mAuthListener);
    }


    /**
     * Remove auth when stop
     */
    @Override
    public void onStop() {
        super.onStop();
        if (mAuthListener != null) {
            mAuth.removeAuthStateListener(mAuthListener);
        }
    }

    private void logoutTask() {
        FirebaseAuth.getInstance().signOut();
        progressDialog.dismiss();
    }

    @OnClick(R.id.fab)
    public void onFabButtonClick() {

        logoutTask();

    }

}
