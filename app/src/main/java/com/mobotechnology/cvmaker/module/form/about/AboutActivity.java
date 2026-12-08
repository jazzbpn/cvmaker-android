package com.mobotechnology.cvmaker.module.form.about;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;

import com.mobotechnology.cvmaker.R;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.FileUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;
import com.mobotechnology.cvmaker.app_utils.date_utils.DateUtils;
import com.mobotechnology.cvmaker.app_utils.view_utils.AppProminantDialogs;
import com.mobotechnology.cvmaker.app_utils.view_utils.GistRoundedImageView;
import com.mobotechnology.cvmaker.database.MySQLiteAdapter;
import com.mobotechnology.cvmaker.module.form.about.model.AboutModel;
import com.mobotechnology.cvmaker.singleton.AppSingleton;
import com.mobotechnology.cvmaker.singleton.UserJsonObject;
import com.mobotechnology.cvmaker.templates.model_utils.CvUtils;
import com.mobotechnology.cvmaker.user_data.model.UserDetailsModel;
import com.yalantis.ucrop.UCrop;
import com.yalantis.ucrop.UCropActivity;

import java.io.File;
import java.io.InputStream;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

//import android.support.annotation.NonNull;
//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import android.support.design.widget.Snackbar;
//import android.support.v4.app.ActivityCompat;
//import android.support.v4.content.ContextCompat;
//import android.support.v7.app.AlertDialog;
//import androidx.appcompat.widget.Toolbar;

public class AboutActivity extends AboutBaseActivity {

    private static final String TAG = AboutActivity.class.getSimpleName();

    @BindView(R.id.toolbar)
    Toolbar toolbar;

    @BindView(R.id.firstName)
    EditText name;

    @BindView(R.id.lastName)
    EditText lastName;

    @BindView(R.id.profession)
    EditText profession;

    @BindView(R.id.phone)
    EditText phone;

    @BindView(R.id.email)
    EditText email;

    @BindView(R.id.country)
    EditText country;

    @BindView(R.id.city)
    EditText city;

    @BindView(R.id.streetAddress)
    EditText streetAddress;

    @BindView(R.id.day)
    EditText day;

    @BindView(R.id.month)
    EditText month;

    @BindView(R.id.year)
    EditText year;

    @BindView(R.id.about_yourself)
    EditText aboutYourself;

    @BindView(R.id.profileImage)
    ImageView profileImage;

    @BindView(R.id.uploadProfilePicture)
    RelativeLayout uploadProfilePicture;

    @BindView(R.id.coordinator_layout)
    CoordinatorLayout coordinatorLayout;

    @BindView(R.id.delete_image)
    ImageView delete_image;

    private static final int IMAGE_PICKER_REQUEST = 1001;
    public static AboutModel aboutModel;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        LanguageUtils.setLocaleLanguage(getBaseContext());
        setContentView(R.layout.activity_about);
        ButterKnife.bind(this);
        String hint = getResources().getString(R.string.birth) + ": " + getResources().getString(R.string.day);
        day.setHint(hint);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_activity_about);
        }

        editUserDetailsTask();

        setUpProfileImageDelTask();


        AppSingleton.getInstance().showBannedAd(this, coordinatorLayout);
        AppSingleton.getInstance().showInterestitialAdsAfterShowcaseEnds(this);


        AppProminantDialogs.showLeaveFieldsDialog(this);

    }

    private void setUpProfileImageDelTask() {
        String profileBitmapString = AppUtils.getDataFromPreferences(this, AppConstants.PROFILE_PIC_BITMAP);
        if (profileBitmapString != null && !profileBitmapString.trim().isEmpty()) {
            delete_image.setVisibility(View.VISIBLE);
        } else {
            delete_image.setVisibility(View.GONE);
        }
    }


    private void getEditTextDataAndSetToModel() {

        aboutModel = new AboutModel(
                name.getText().toString().trim(),
                lastName.getText().toString().trim(),
                profession.getText().toString(),
                phone.getText().toString(),
                email.getText().toString(),
                country.getText().toString(),
                city.getText().toString(),
                streetAddress.getText().toString(),
                day.getText().toString(),
                DateUtils.convertMonthInWordFormat(month.getText().toString()),
                year.getText().toString(),
                aboutYourself.getText().toString(),
                AppUtils.getDataFromPreferences(this, AppConstants.PROFILE_PIC_FILE_NAME)
        );

        checkIfAllFieldsAreValidForIndicator();
        AppUtils.saveDataInPreferences(this, AppConstants.COVER_LETTER_FOOTER,
                aboutModel.getName() + " " + aboutModel.getLastName());

    }

    private void isValidProfilePictureString() {
        if (aboutModel.getUserProfilePicUri().equals(getResources().getString(R.string.upload_profile_pic))) {
            aboutModel.setUserProfilePicUri("");
        }
    }

    /**
     * Use saved user details
     */
    private void editUserDetailsTask() {

        if (MySQLiteAdapter.checkIfUserDataExists()) {

            UserDetailsModel userDetailsModel = UserJsonObject.getUserDetailDetainModelJson(MySQLiteAdapter.getUserDataFromTable(), AppConstants.ABOUT_MODEL);
            AboutModel aboutModel = userDetailsModel.getAboutModel();

            if (aboutModel != null) {
                name.setText(aboutModel.getName());
                lastName.setText(aboutModel.getLastName());
                profession.setText(aboutModel.getProfession());
                phone.setText(aboutModel.getPhone());
                email.setText(aboutModel.getEmail());
                country.setText(aboutModel.getCountry());
                city.setText(aboutModel.getCity());
                streetAddress.setText(aboutModel.getStreetAddress());
                day.setText(aboutModel.getDay());
                month.setText(aboutModel.getMonth());
                year.setText(aboutModel.getYear());
                aboutYourself.setText(aboutModel.getAboutYourself());
//                if (aboutModel.getUserProfilePicUri().isEmpty()) {
//                    uploadProfilePicture.setText(getResources().getString(R.string.upload_profile_pic));
//                } else {
//                    uploadProfilePicture.setText(AppUtils.getDataFromPreferences(this, AppConstants.PROFILE_PIC_FILE_NAME));
//                }

                String bitmapString = AppUtils.getDataFromPreferences(this, AppConstants.PROFILE_PIC_BITMAP);
                if (!bitmapString.isEmpty() && !bitmapString.equals("-1")) {
                    Bitmap profileBitmap = FileUtils.stringToBitMap(bitmapString);
                    setBitmapToProfilePic(profileBitmap);
                }

                /** Setting up profile bitmap if user logged in before creating resume */
//                if (aboutModel.getUserProfilePicUri().isEmpty() && bitmapString.isEmpty()) {
//                    if(SigningUtils.isUserSignedIn(this)){
//
//                        SigningUtils.loadSigningUserImage(this , profileImage);
//
//                    }
//                }

            }

//            if(!SigningUtils.isUserSignedIn(this)){
//
//                if (SigningUtils.isUserSignedIn(this)) {
//                    name.setText(SigningUtils.getSignedUserFirstName(this));
//                    lastName.setText(SigningUtils.getSignedUserLastName(this));
//                    email.setText(SigningUtils.getSignedUserEmail(this));
//                }
//
//            }


        }

    }

    @OnClick(R.id.uploadProfilePicture)
    public void onUploadPictureButtonClick(View view) {

        pickProfilePictureTask();

    }

    @OnClick(R.id.delete_image)
    public void onDeleteProfileImageClick() {

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this,
                R.style.CustomAlertDialogTheme);
        alertDialogBuilder.setTitle(getResources().getString(R.string.alert) + "!!");
        alertDialogBuilder.setMessage(getResources().getString(R.string.delete_pic_image) + "?");
        alertDialogBuilder.setCancelable(true);
        alertDialogBuilder.setPositiveButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                dialog.dismiss();
                AppUtils.removeSingleSharedPreference(AboutActivity.this, AppConstants.PROFILE_PIC_BITMAP);
                profileImage.setImageResource(R.drawable.ic_account);
                setUpProfileImageDelTask();

            }
        });
        alertDialogBuilder.show();


    }

    private void pickProfilePictureTask() {

        pickFromGallery();

    }


    private void pickFromGallery() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT)
                .setType("image/*")
                .addCategory(Intent.CATEGORY_OPENABLE);

        String[] mimeTypes = {"image/jpeg", "image/png"};
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);

        startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_picture)), IMAGE_PICKER_REQUEST);
    }


    private void startCrop(@NonNull Uri uri) {
        String destinationFileName = "asaa.jpg";


        UCrop uCrop = UCrop.of(uri, Uri.fromFile(new File(getCacheDir(), destinationFileName)));
        uCrop = advancedConfig(uCrop);
        uCrop = uCrop.withMaxResultSize(1000, 1000); // a full camera photo (50 MP = 200 MB decoded) crashed with OutOfMemoryError

        uCrop.start(this);

    }

    /**
     * Sometimes you want to adjust more options, it's done via {@link com.yalantis.ucrop.UCrop.Options} class.
     *
     * @param uCrop - ucrop builder instance
     * @return - ucrop builder instance
     */
    private UCrop advancedConfig(@NonNull UCrop uCrop) {
        UCrop.Options options = new UCrop.Options();

        /** If you want to configure how gestures work for all UCropActivity tabs */

        options.setAllowedGestures(UCropActivity.SCALE, UCropActivity.ROTATE, UCropActivity.ALL);
        options.setMaxBitmapSize(840);
        options.setToolbarColor(ContextCompat.getColor(this, R.color.primary));
        options.setStatusBarColor(ContextCompat.getColor(this, R.color.primary_dark));


       /*
        Tune everything (ﾉ◕ヮ◕)ﾉ*:･ﾟ✧

        options.setMaxScaleMultiplier(5);
        options.setImageToCropBoundsAnimDuration(666);
        options.setDimmedLayerColor(Color.CYAN);
        options.setCircleDimmedLayer(true);
        options.setShowCropFrame(false);
        options.setCropGridStrokeWidth(20);
        options.setCropGridColor(Color.GREEN);
        options.setCropGridColumnCount(2);
        options.setCropGridRowCount(1);
        options.setToolbarCropDrawable(R.drawable.your_crop_icon);
        options.setToolbarCancelDrawable(R.drawable.your_cancel_icon);

        // Color palette
        options.setToolbarColor(ContextCompat.getColor(this, R.color.your_color_res));
        options.setStatusBarColor(ContextCompat.getColor(this, R.color.your_color_res));
        options.setActiveWidgetColor(ContextCompat.getColor(this, R.color.your_color_res));
        options.setToolbarWidgetColor(ContextCompat.getColor(this, R.color.your_color_res));
        options.setRootViewBackgroundColor(ContextCompat.getColor(this, R.color.your_color_res));

        // Aspect ratio options
        options.setAspectRatioOptions(1,
            new AspectRatio("WOW", 1, 2),
            new AspectRatio("MUCH", 3, 4),
            new AspectRatio("RATIO", CropImageView.DEFAULT_ASPECT_RATIO, CropImageView.DEFAULT_ASPECT_RATIO),
            new AspectRatio("SO", 16, 9),
            new AspectRatio("ASPECT", 1, 1));

       */

        return uCrop.withOptions(options);
    }

    private void handleCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {

            handleUriTask(resultUri);

        } else {
            Toast.makeText(this, R.string.toast_cannot_retrieve_cropped_image, Toast.LENGTH_SHORT).show();
        }
    }

    @SuppressWarnings("ThrowableResultOfMethodCallIgnored")
    private void handleCropError(@NonNull Intent result) {
        final Throwable cropError = UCrop.getError(result);
        if (cropError != null) {
            Log.e(TAG, "handleCropError: ", cropError);
            Toast.makeText(this, cropError.getMessage(), Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, R.string.toast_unexpected_error, Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == IMAGE_PICKER_REQUEST) {
                final Uri selectedUri = data.getData();
                if (selectedUri != null) {
                    startCrop(selectedUri);
                } else {
                    Toast.makeText(this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
                }
            } else if (requestCode == UCrop.REQUEST_CROP) {
                handleCropResult(data);
            }
        }
        if (resultCode == UCrop.RESULT_ERROR) {
            handleCropError(data);
        }

    }

    private void handleUriTask(Uri profilePicUri) {

        try {

            // Decode at most ~1000px: the photo is used at 500px, and a full-size photo runs out of memory
            Bitmap bitmap = FileUtils.decodeSampled(getContentResolver(), profilePicUri, 1000);
            if (bitmap == null) {
                Toast.makeText(this, R.string.toast_cannot_retrieve_cropped_image, Toast.LENGTH_SHORT).show();
                return;
            }
            bitmap = cropBitmap(bitmap);
            setBitmapToProfilePic(bitmap);

            String bitmapString = FileUtils.bitMapToString(bitmap);
            AppUtils.saveDataInPreferences(this, AppConstants.PROFILE_PIC_BITMAP, bitmapString);


            /** After saving bitmap in external storage storage we should do this **/
            File file = new File(FileUtils.getFileNameFromURI(this, profilePicUri));
            String imageName = file.getPath();
//                    uploadProfilePicture.setText(imageName);
            AppUtils.saveDataInPreferences(this, AppConstants.PROFILE_PIC_FILE_NAME, imageName);
            setUpProfileImageDelTask();

        } catch (Exception e) {

            e.printStackTrace();
            AppUtils.showToast(this, e.getMessage());

        }

    }

    private void setBitmapToProfilePic(Bitmap bitmap) {
        profileImage.setImageBitmap(bitmap);
        profileImage.setColorFilter(null);
        profileImage.clearColorFilter();
    }


    private Bitmap cropBitmap(Bitmap bitmap) {
        bitmap = CvUtils.centerCrop(bitmap, 500, 500);
        bitmap = Bitmap.createScaledBitmap(bitmap, 500, 500, false); // TODO OUT OF MEMORY ERROR
        return GistRoundedImageView.getCroppedBitmap(bitmap, 250);
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_form, menu);
        return true;
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == android.R.id.home || id == R.id.action_done) {

            finishTask();

        }

        return super.onOptionsItemSelected(item);
    }

    private void finishTask() {

        AppUtils.hideKeyboard(this);
        getEditTextDataAndSetToModel();
        Intent intent = new Intent();
        intent.putExtra(AppConstants.ABOUT_MODEL, aboutModel);
        setResult(RESULT_OK, intent);
        finish();
        overridePendingTransition(R.anim.trans_right_in, R.anim.trans_right_out);

    }

    public void checkIfAllFieldsAreValidForIndicator() {
        isValidProfilePictureString(); // TODO it's never gonna happen
        if (!aboutModel.isAnyFieldsEmpty()) {
            AppUtils.saveDataInPreferences(this, AppConstants.ABOUT_SECTION_VALID, true + "");
            return;
        }
        AppUtils.saveDataInPreferences(this, AppConstants.ABOUT_SECTION_VALID, false + "");
    }

    @Override
    public void onBackPressed() {
        finishTask();
        super.onBackPressed();
    }
}
