package com.iamfaizankhalid.hysabkytab.fragments;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.adapters.UserTypeAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.helper.Validation;
import com.iamfaizankhalid.hysabkytab.ui.DialogAction;
import com.iamfaizankhalid.hysabkytab.ui.MaterialDialog;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.ProfileUtils;
import com.iamfaizankhalid.hysabkytab.utilities.UriUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.UUID;

public class FragmentEditProfile extends BaseFragment implements View.OnClickListener {


    private TextView textView;
    private TextView maleTextView;
    private TextView femaleTextView;
    private TextView dobTextView;
    private EditText editText;
    private EditText emailEditText;
    private String gender;
    private String dob;
    private EditText phoneNoEditText;
    private PrefManager prefManager;
    private EditText userTypeEditText;
    private String describe;
    private ImageView imageView;
    private String editProfileText;
    private TextView nameTextView;
    private File editFile;
    private String path;
    private ImageView rightImageView;
    private LinearLayout linearLayout;






    





    public void launchCameraCapture() {
        Intent intent = new Intent("android.media.action.IMAGE_CAPTURE");
        if (intent.resolveActivity(getActivity().getPackageManager()) != null) {
            File file = new File(Environment.getExternalStorageDirectory(), "HysabKytab");
            if (!file.exists()) {
                file.mkdirs();
            }
            File editProfile = new File(file, "/" + UUID.randomUUID().toString().replaceAll("-", "") + ".jpg");
            this.editFile = editProfile;
            intent.putExtra("output", Uri.fromFile(editProfile));
            intent.setFlags(1);
            startActivityForResult(intent, androidx.appcompat.R.styleable.AppCompatTheme_textAppearanceListItem);
        }
    }

    private void saveProfile() {
        this.prefManager.setUserProfile(this.editText.getText().toString(), "", this.emailEditText.getText().toString(), this.gender);
        this.prefManager.setDescribe(this.describe);
        this.prefManager.setDob(this.dob);
        try {
            MainActivity.userNameText = this.editText.getText().toString();
            MainActivity.setDefaultUserName();
        } catch (Exception ignored) {
        }
        if (getActivity() != null) {
            Toast.makeText(getActivity(), "Profile updated", Toast.LENGTH_SHORT).show();
            getActivity().getSupportFragmentManager().popBackStack();
        }
    }

    private void hasValue() {
        this.dobTextView.setText(DateUtils.formatDateFromTimestamp(this.prefManager.getDob()));
        if (this.dobTextView.getText().toString() == null || this.dobTextView.getText().toString().length() == 0) {
            this.dobTextView.setVisibility(View.VISIBLE);
            if (this.prefManager.getDob().contains("/")) {
                try {
                    String editProfileValue = new SimpleDateFormat("dd MMM yyyy").format(new SimpleDateFormat("dd/MM/yyyy").parse(this.prefManager.getDob()));
                    this.dobTextView.setText(editProfileValue);
                } catch (Exception unused) {
                }
            }
        }
        this.emailEditText.setText(this.prefManager.getName().get("email"));
        this.editText.setText(this.prefManager.getName().get("name"));
        this.phoneNoEditText.setText(this.prefManager.getName().get("mobile"));
        this.femaleTextView.setOnClickListener(this);
        this.maleTextView.setOnClickListener(this);
        if (this.prefManager.getName().get("gender").equalsIgnoreCase("male")) {
            this.maleTextView.performClick();
        } else {
            this.femaleTextView.performClick();
        }
        this.femaleTextView.setOnClickListener(null);
        this.maleTextView.setOnClickListener(null);
        this.userTypeEditText.setText(this.prefManager.getDescribe());
        this.describe = this.prefManager.getDescribe();
        this.dob = this.prefManager.getDob();
        this.gender = this.prefManager.getName().get("gender");
        this.nameTextView.setText(this.prefManager.getName().get("name"));
        if (this.prefManager.getUserImage() != null) {
            ImageCompat.createRequestForContext(getActivity()).createRequestFromValues(Utils.createValuesFromText(this.prefManager.getUserImage())).loadInto(this.imageView);
        }
    }


    public void pickProfileImage() {
        if (Build.VERSION.SDK_INT < 19) {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction("android.intent.action.GET_CONTENT");
            intent.addFlags(1);
            startActivityForResult(Intent.createChooser(intent, "Select File"), 100);
            return;
        }
        Intent editProfileIntent = new Intent();
        editProfileIntent.setType("image/*");
        editProfileIntent.setAction("android.intent.action.OPEN_DOCUMENT");
        editProfileIntent.addCategory("android.intent.category.OPENABLE");
        editProfileIntent.addFlags(1);
        startActivityForResult(Intent.createChooser(editProfileIntent, "Select File"), 100);
    }

    private void configureToolbarAndViews() {
        ToolbarController.configureToolbar(getActivity(), "edit_profile");
        this.textView.setVisibility(View.GONE);
    }

    private void initPrefManager() {
        this.prefManager = new PrefManager(getActivity());
    }

    private void bindViews(View viewInflate) {
        this.textView = (TextView) viewInflate.findViewById(R.id.btn_save_changes);
        this.editText = (EditText) viewInflate.findViewById(R.id.et_name);
        this.emailEditText = (EditText) viewInflate.findViewById(R.id.et_email);
        this.dobTextView = (TextView) viewInflate.findViewById(R.id.et_dob);
        this.maleTextView = (TextView) viewInflate.findViewById(R.id.tv_male);
        this.femaleTextView = (TextView) viewInflate.findViewById(R.id.tv_female);
        this.phoneNoEditText = (EditText) viewInflate.findViewById(R.id.et_phone_no);
        this.userTypeEditText = (EditText) viewInflate.findViewById(R.id.et_user_type);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_user_image);
        this.nameTextView = (TextView) viewInflate.findViewById(R.id.tv_name);
        this.rightImageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.linearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_deals);
    }

    private void saveCapturedProfileImage(Intent intent, int requestCode) {
        if (requestCode == 101) {
            this.path = this.editFile.getPath();
        }
        Uri uriFromFile = Uri.fromFile(this.editFile);
        this.path = uriFromFile.toString();
        Bitmap bitmapDecodeStream = null;
        try {
            bitmapDecodeStream = BitmapFactory.decodeStream(getActivity().getContentResolver().openInputStream(Uri.parse(this.path)));
        } catch (FileNotFoundException exception) {
            exception.printStackTrace();
        }
        try {
            UriUtils.createBitmapFromContext(getActivity(), bitmapDecodeStream, uriFromFile);
        } catch (IOException exceptionIoException) {
            exceptionIoException.printStackTrace();
        }
        try {
            if (this.path != null) {
                Bitmap bitmapExtractThumbnail = ThumbnailUtils.extractThumbnail(bitmapDecodeStream, 500, 500);
                try {
                    FileOutputStream fileOutputStream = new FileOutputStream(this.editFile);
                    bitmapExtractThumbnail.compress(Bitmap.CompressFormat.JPEG, 40, fileOutputStream);
                    fileOutputStream.flush();
                    fileOutputStream.close();
                } catch (Exception editProfileException) {
                    Log.e(getClass().getSimpleName(), "Error writing bitmap", editProfileException);
                }
                if (bitmapExtractThumbnail != null) {
                    this.prefManager.setUserImage(Utils.formatBitmap(bitmapExtractThumbnail));
                }
                this.imageView.setImageBitmap(bitmapExtractThumbnail);
            }
        } catch (Exception unused) {
        }
    }

    private void applyProfileImageResult(Intent intent) {
        if (intent == null) {
            Toast.makeText(getActivity(), "No image selected", 0).show();
            return;
        }
        Uri editProfileUri = intent.getData();
        Bitmap bitmapDecodeStream = null;
        this.path = editProfileUri.toString();
        try {
            InputStream inputStreamOpenInputStream = getActivity().getContentResolver().openInputStream(Uri.parse(this.path));
            bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpenInputStream);
        } catch (FileNotFoundException exception) {
            exception.printStackTrace();
        }
        if (bitmapDecodeStream != null) {
            this.prefManager.setUserImage(Utils.formatBitmap(bitmapDecodeStream));
        }
        this.imageView.setImageBitmap(bitmapDecodeStream);
    }

    private void showImageSourceDialog(Activity activity) {
        CharSequence[] charSequenceArr = {"Take Photo", "Choose from Library", "Cancel"};
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Add Photo!");
        builder.setItems(charSequenceArr, (dialogInterface, clickValue) -> {
            boolean clickFlag = Utils.hasStoragePermission(activity);
            if (charSequenceArr[clickValue].equals("Take Photo")) {
                editProfileText = "Take Photo";
                if (clickFlag) {
                    launchCameraCapture();
                    return;
                } else {
                    requestPermissions(new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE"}, androidx.appcompat.R.styleable.AppCompatTheme_windowMinWidthMinor);
                    return;
                }
            }
            if (!charSequenceArr[clickValue].equals("Choose from Library")) {
                if (charSequenceArr[clickValue].equals("Cancel")) {
                    dialogInterface.dismiss();
                }
            } else {
                editProfileText = "Choose from Library";
                if (clickFlag) {
                    pickProfileImage();
                } else {
                    requestPermissions(new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE"}, androidx.appcompat.R.styleable.AppCompatTheme_windowMinWidthMinor);
                }
            }
        });
        builder.show();
    }

    private void showBirthDatePicker() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(getActivity(), R.style.DialogTheme, (datePicker, year, monthOfYear, dayOfMonth) -> {
            String dateSetText = String.valueOf(monthOfYear + 1);
            String dateSetValue = String.valueOf(dayOfMonth);
            if (dateSetText.length() == 1) {
                dateSetText = "0" + dateSetText;
            }
            if (String.valueOf(dayOfMonth).length() == 1) {
                dateSetValue = "0" + dateSetValue;
            }
            this.dob = dateSetValue + "/" + dateSetText + "/" + year;
            this.dobTextView.setText(DateUtils.formatDateToDayMonthYear(this.dob));
        }, calendar.get(1), calendar.get(2), calendar.get(5)).show();
    }

    private void showDateOfBirthPicker(int day, int month, int year) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(), R.style.DialogTheme, (datePicker, pickerYear, pickerMonth, pickerDay) -> {
            String dateSetText = String.valueOf(pickerMonth + 1);
            String dateSetValue = String.valueOf(pickerDay);
            if (dateSetText.length() == 1) {
                dateSetText = "0" + dateSetText;
            }
            if (String.valueOf(pickerDay).length() == 1) {
                dateSetValue = "0" + dateSetValue;
            }
            this.dob = dateSetValue + "/" + dateSetText + "/" + pickerYear;
            this.dobTextView.setText(DateUtils.formatDateToDayMonthYear(this.dob));
        }, year, month, day);
        Calendar calendar = Calendar.getInstance();
        calendar.add(1, -12);
        datePickerDialog.getDatePicker().setMaxDate(calendar.getTimeInMillis());
        datePickerDialog.show();
    }

    private void setupClickListeners() {
        this.dobTextView.setOnClickListener(this);
        this.userTypeEditText.setOnClickListener(this);
        this.maleTextView.setOnClickListener(this);
        this.femaleTextView.setOnClickListener(this);
        this.imageView.setOnClickListener(this);
        this.textView.setOnClickListener(this);
        this.rightImageView.setOnClickListener(null);
        this.textView.setVisibility(View.VISIBLE);
        this.editText.setEnabled(true);
        this.emailEditText.setEnabled(true);
    }

    private void validateAndSaveProfile() {
        if (Validation.validateNameLength(getActivity(), this.editText.getText().toString(), "Username must be up to 20 characters") && Validation.validateName(getActivity(), this.editText.getText().toString(), "Please enter name") && Validation.checkActivity(getActivity(), this.editText.getText().toString(), "Special characters are not allowed") && Validation.validateEmail(getActivity(), this.emailEditText.getText().toString()) && Validation.validateName(getActivity(), this.dobTextView.getText().toString(), "Please enter date of birth") && Validation.validateName(getActivity(), this.gender, "Please Select gender") && Validation.validateName(getActivity(), this.describe, "Please select user type")) {
            saveProfile();
        }
    }

    public void disableProfileFields() {
        this.editText.setEnabled(false);
        this.dobTextView.setEnabled(false);
        this.userTypeEditText.setEnabled(false);
    }

    public void enableProfileFields() {
        this.editText.setEnabled(true);
        this.dobTextView.setEnabled(true);
        this.userTypeEditText.setEnabled(true);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);
        if (resultCode == 0 || resultCode != -1) {
            return;
        }
        if (requestCode == 100) {
            applyProfileImageResult(intent);
        } else if (requestCode == 101) {
            saveCapturedProfileImage(intent, requestCode);
        }
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.btn_save_changes:
                validateAndSaveProfile();
                break;
            case R.id.et_dob:
                if (this.prefManager.getDob() == null) {
                    showBirthDatePicker();
                } else if (!this.dob.contains("/")) {
                    showDateOfBirthPicker(DateUtils.getDayFromTimestamp(this.dob), DateUtils.getMonthFromTimestamp(this.dob), DateUtils.getYearFromTimestamp(this.dob));
                } else {
                    showDateOfBirthPicker(DateUtils.calculateText(this.dob), DateUtils.getMonthFromDate(this.dob), DateUtils.getYearFromDate(this.dob));
                }
                break;
            case R.id.et_user_type:
                UserTypeAdapter userTypeAdapter = new UserTypeAdapter(getActivity(), ProfileUtils.getTextList(this.gender));
                MaterialDialog.MaterialDialogBuilder materialDialogBuilder = new MaterialDialog.MaterialDialogBuilder(getActivity());
                materialDialogBuilder.setTitle("Select User Type");
                materialDialogBuilder.setAdapter(userTypeAdapter, new LinearLayoutManager(getActivity()));
                materialDialogBuilder.setPositiveCallback((materialDialog, positive) -> {
            UserTypeAdapter materialUserTypeAdapter = (UserTypeAdapter) materialDialog.getRecyclerView().getAdapter();
            this.describe = ProfileUtils.formatValue(materialUserTypeAdapter.getValue(), this.prefManager.getUserGender());
            this.userTypeEditText.setText(this.describe);
        });
                materialDialogBuilder.setPositiveText("select");
                materialDialogBuilder.getMaterialDialog();
                break;
            case R.id.icon_right:
                enableProfileFields();
                this.editText.requestFocus();
                this.linearLayout.setVisibility(View.GONE);
                setupClickListeners();
                this.rightImageView.setVisibility(View.INVISIBLE);
                break;
            case R.id.iv_user_image:
                showImageSourceDialog(getActivity());
                break;
            case R.id.tv_female:
                this.gender = "Female";
                this.femaleTextView.setTextColor(-1);
                ViewUtils.tintTextViewBackground(this.femaleTextView, ContextCompat.getColor(getActivity(), R.color.colorPrimaryDark));
                this.maleTextView.setTextColor(-16777216);
                ViewUtils.tintTextViewBackground(this.maleTextView, ContextCompat.getColor(getActivity(), R.color.gray));
                break;
            case R.id.tv_male:
                this.gender = "Male";
                this.maleTextView.setTextColor(-1);
                ViewUtils.tintTextViewBackground(this.maleTextView, ContextCompat.getColor(getActivity(), R.color.colorPrimaryDark));
                this.femaleTextView.setTextColor(-16777216);
                ViewUtils.tintTextViewBackground(this.femaleTextView, ContextCompat.getColor(getActivity(), R.color.gray));
                break;
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_edit_profile, viewGroup, false);
        initPrefManager();
        bindViews(viewInflate);
        configureToolbarAndViews();
        this.rightImageView.setOnClickListener(this);
        this.emailEditText.setOnClickListener(this);
        this.dobTextView.setOnClickListener(this);
        hasValue();
        this.userTypeEditText.setKeyListener(null);
        disableProfileFields();
        return viewInflate;
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == 123 && grantResults.length > 0 && grantResults[0] == 0) {
            if (this.editProfileText.equals("Take Photo")) {
                launchCameraCapture();
            } else if (this.editProfileText.equals("Choose from Library")) {
                pickProfileImage();
            }
        }
    }
}
