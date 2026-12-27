package com.iamfaizankhalid.hysabkytab;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Vibrator;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricPrompt;
import com.chaos.view.PinView;
import com.iamfaizankhalid.hysabkytab.activity.AccountDeleteActivity;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.ui.MaterialDialog;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import java.util.concurrent.Executors;

public class PasscodeActivity extends AppCompatActivity {

    private PinView passcodePinView;
    private TextView textView;
    private TextView twoTextView;
    private TextView threeTextView;
    private TextView fourTextView;
    private TextView fiveTextView;
    private TextView sixTextView;
    private TextView sevenTextView;
    private TextView eightTextView;
    private TextView nineTextView;
    private TextView zeroTextView;
    private TextView setPinTextView;
    private ImageView imageView;
    private PrefManager prefManager;
    private ImageView backImageView;
    private TextView forgotPassTextView;
    private TextView fingerprintTextView;
    private TextView cancelTextView;
    ProgressDialog dialog;

    private void confirmPasscode() {
        if (this.passcodePinView.getText().toString().length() != 0) {
            this.passcodePinView.setText(formatText(this.passcodePinView.getText().toString()));
        }
    }

    private void savePasscode() {
            if (!Utils.checkEditText(PasscodeActivity.this.passcodePinView) || PasscodeActivity.this.passcodePinView.length() != 4) {
                SnackBarUtils.showWarningSnackbar(PasscodeActivity.this.findViewById(android.R.id.content), "4 digit code required", -1);
                return;
            }
            if (PasscodeActivity.this.getIntent().getExtras().getString("setting").equalsIgnoreCase("settings")) {
                PasscodeActivity.this.prefManager.setPasscode(PasscodeActivity.this.passcodePinView.getText().toString());
                SnackBarUtils.showSuccessSnackbar(PasscodeActivity.this.findViewById(android.R.id.content), "Passcode update : " + PasscodeActivity.this.passcodePinView.getText().toString(), -1);
                PasscodeActivity.this.prefManager.setPinSet(Boolean.TRUE);
                PasscodeActivity.this.finish();
                return;
            }
            if (PasscodeActivity.this.getIntent().getExtras().getString("setting").equalsIgnoreCase("remove")) {
                if (PasscodeActivity.this.prefManager.getPasscode() == null) {
                    return;
                }
                if (!PasscodeActivity.this.prefManager.getPasscode().equalsIgnoreCase(PasscodeActivity.this.passcodePinView.getText().toString())) {
                    SnackBarUtils.showWarningSnackbar(PasscodeActivity.this.findViewById(android.R.id.content), "Passcode did not match", -1);
                    return;
                }
                SnackBarUtils.showSuccessSnackbar(PasscodeActivity.this.findViewById(android.R.id.content), "Passcode turned off", -1);
                PasscodeActivity.this.prefManager.setPinSet(Boolean.FALSE);
                PasscodeActivity.this.prefManager.setPasscode(null);
                PasscodeActivity.this.finish();
                return;
            }
            if (!PasscodeActivity.this.getIntent().getExtras().getString("setting").equalsIgnoreCase("account_delete")) {
                return;
            }
            if (PasscodeActivity.this.prefManager.getPasscode() == null) {
                SnackBarUtils.showWarningSnackbar(PasscodeActivity.this.findViewById(android.R.id.content), "Passcode did not match", -1);
                return;
            }
            if (!PasscodeActivity.this.prefManager.getPasscode().equalsIgnoreCase(PasscodeActivity.this.passcodePinView.getText().toString())) {
                SnackBarUtils.showWarningSnackbar(PasscodeActivity.this.findViewById(android.R.id.content), "Passcode did not match", -1);
            } else {
                SnackBarUtils.showSuccessSnackbar(PasscodeActivity.this.findViewById(android.R.id.content), "Account deletion is local only", -1);
                PasscodeActivity.this.finish();
            }
    }

    private void showForgotPasscodeDialog() {
        MaterialDialog.MaterialDialogBuilder materialDialogBuilder = new MaterialDialog.MaterialDialogBuilder(this);
        materialDialogBuilder.setTitle("Forgot Password");
        materialDialogBuilder.setContent("Code will be send to " + this.prefManager.getMobile());
        materialDialogBuilder.setPositiveText("YES");
        materialDialogBuilder.setPositiveCallback((materialDialog, positive) -> {
        });
        materialDialogBuilder.setNegativeText("NO");
        materialDialogBuilder.setTypefaces(Typeface.createFromAsset(getAssets(), "fonts/Montserrat-Regular.ttf"), Typeface.createFromAsset(getAssets(), "fonts/Montserrat-Regular.ttf"));
        materialDialogBuilder.getMaterialDialog();
    }

class BiometricAuthenticationCallback extends BiometricPrompt.AuthenticationCallback {


        BiometricAuthenticationCallback() {
        }

        @Override
        public void onAuthenticationError(int errorCode, CharSequence charSequence) {
            super.onAuthenticationError(errorCode, charSequence);
            if (errorCode != 13 && errorCode == 11) {
                PasscodeActivity.this.runOnUiThread(() -> PasscodeActivity.this.fingerprintTextView.setVisibility(View.GONE));
            }
        }


        @Override
        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult authResult) {
            super.onAuthenticationSucceeded(authResult);
            PasscodeActivity.this.startActivity(new Intent(PasscodeActivity.this, (Class<?>) MainActivity.class));
            PasscodeActivity.this.finish();
        }
    }


    class PasscodeTextWatcher implements TextWatcher {
        PasscodeTextWatcher() {
        }

        @Override
        public void afterTextChanged(Editable editable) {
        }

        @Override
        public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
            if (PasscodeActivity.this.passcodePinView.length() == 4) {
                if (PasscodeActivity.this.passcodePinView.getText().toString().equals(PasscodeActivity.this.prefManager.getPasscode())) {
                    PasscodeActivity.this.startActivity(new Intent(PasscodeActivity.this, (Class<?>) MainActivity.class));
                    PasscodeActivity.this.finish();
                } else {
                    ((Vibrator) PasscodeActivity.this.getSystemService("vibrator")).vibrate(new long[]{0, 200, 100, 200}, -1);
                    PasscodeActivity.this.passcodePinView.startAnimation(AnimationUtils.loadAnimation(PasscodeActivity.this, R.anim.shake_animation));
                    PasscodeActivity.this.passcodePinView.setText("");
                    SnackBarUtils.showWarningSnackbar(PasscodeActivity.this.findViewById(android.R.id.content), "Wrong passcode, please try again", -1);
                }
            }
        }
    }

    private void initializeLoadingDialog() {
        this.prefManager = new PrefManager(getApplicationContext());
        ProgressDialog progressDialog = new ProgressDialog(this);
        this.dialog = progressDialog;
        progressDialog.setMessage("loading");
        this.dialog.setCancelable(false);
    }

    private void initializeViews() {
        this.textView = (TextView) findViewById(R.id.tv_one);
        this.twoTextView = (TextView) findViewById(R.id.tv_two);
        this.threeTextView = (TextView) findViewById(R.id.tv_three);
        this.fourTextView = (TextView) findViewById(R.id.tv_four);
        this.fiveTextView = (TextView) findViewById(R.id.tv_five);
        this.sixTextView = (TextView) findViewById(R.id.tv_six);
        this.sevenTextView = (TextView) findViewById(R.id.tv_seven);
        this.eightTextView = (TextView) findViewById(R.id.tv_eight);
        this.nineTextView = (TextView) findViewById(R.id.tv_nine);
        this.zeroTextView = (TextView) findViewById(R.id.tv_zero);
        this.imageView = (ImageView) findViewById(R.id.tv_done);
        this.passcodePinView = (PinView) findViewById(R.id.pin_view);
        this.setPinTextView = (TextView) findViewById(R.id.tv_set_pin);
        this.backImageView = (ImageView) findViewById(R.id.iv_back);
        this.forgotPassTextView = (TextView) findViewById(R.id.tv_forgot_pass);
        this.fingerprintTextView = (TextView) findViewById(R.id.btn_fingerprint);
        this.cancelTextView = (TextView) findViewById(R.id.btn_cancel);
    }

    private void setupKeypadListeners() {
        bindDigitKey(this.textView, "1");
        bindDigitKey(this.twoTextView, "2");
        bindDigitKey(this.threeTextView, this.threeTextView.getText().toString());
        bindDigitKey(this.fourTextView, this.fourTextView.getText().toString());
        bindDigitKey(this.fiveTextView, this.fiveTextView.getText().toString());
        bindDigitKey(this.sixTextView, this.sixTextView.getText().toString());
        bindDigitKey(this.sevenTextView, this.sevenTextView.getText().toString());
        bindDigitKey(this.eightTextView, this.eightTextView.getText().toString());
        bindDigitKey(this.nineTextView, this.nineTextView.getText().toString());
        bindDigitKey(this.zeroTextView, this.zeroTextView.getText().toString());
        this.imageView.setOnClickListener(clickedView -> confirmPasscode());
        this.cancelTextView.setOnClickListener(clickedView -> finish());
        this.setPinTextView.setOnClickListener(clickedView -> savePasscode());
        this.backImageView.setOnClickListener(clickedView -> finish());
        this.forgotPassTextView.setOnClickListener(clickedView -> showForgotPasscodeDialog());
        this.fingerprintTextView.setOnClickListener(clickedView -> showBiometricPrompt());
    }

    private void bindDigitKey(TextView keyView, String digit) {
        keyView.setOnClickListener(clickedView -> this.passcodePinView.setText(String.valueOf(this.passcodePinView.getText()) + digit));
    }

    public void showBiometricPrompt() {
        try {
            this.fingerprintTextView.setVisibility(View.VISIBLE);
            BiometricPrompt biometricPrompt = new BiometricPrompt(this, Executors.newSingleThreadExecutor(), new BiometricAuthenticationCallback());
            BiometricPrompt.PromptInfo.Builder builder = new BiometricPrompt.PromptInfo.Builder();
            builder.setTitle("Biometric authentication required");
            builder.setNegativeButtonText("dismiss");
            biometricPrompt.authenticate(builder.build());
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public String formatText(String passcodePinText) {
        return passcodePinText.replace(passcodePinText.substring(passcodePinText.length() - 1), "");
    }

    private void getSetting() {
        Bundle extras = getIntent().getExtras();
        if (extras == null || extras.getString("setting") == null) {
            showBiometricPrompt();
            this.passcodePinView.addTextChangedListener(new PasscodeTextWatcher());
            this.forgotPassTextView.setVisibility(View.GONE);
            return;
        }
        if (extras.getString("setting").equalsIgnoreCase("settings")) {
            this.setPinTextView.setVisibility(View.VISIBLE);
            this.backImageView.setVisibility(View.VISIBLE);
            if (this.prefManager.getPasscode() != null) {
                this.setPinTextView.setText("Change pin");
                return;
            }
            return;
        }
        if (extras.getString("setting").equalsIgnoreCase("remove")) {
            this.setPinTextView.setVisibility(View.VISIBLE);
            this.backImageView.setVisibility(View.VISIBLE);
            if (this.prefManager.getPasscode() != null) {
                this.setPinTextView.setText("Remove pin");
                return;
            }
            return;
        }
        if (extras.getString("setting").equalsIgnoreCase("account_delete")) {
            this.setPinTextView.setVisibility(View.VISIBLE);
            this.backImageView.setVisibility(View.VISIBLE);
            this.setPinTextView.setText("CONFIRM AND DELETE ACCOUNT");
            this.cancelTextView.setVisibility(View.VISIBLE);
        }
    }

    public void scheduleAccountDeletion(int passcodeValue) {
        new Handler().postDelayed(() -> {
            PasscodeActivity.this.finish();
            PasscodeActivity.this.finish();
            PasscodeActivity.this.startActivity(new Intent(PasscodeActivity.this, (Class<?>) AccountDeleteActivity.class));
        }, passcodeValue);
    }

@Override
    public void onBackPressed() {
        Bundle extras = getIntent().getExtras();
        if (extras == null) {
            finish();
        } else {
            if (extras.getString("setting").equalsIgnoreCase("account_delete")) {
                return;
            }
            super.onBackPressed();
        }
    }

    @Override
    protected void onCreate(Bundle bundle) {
        try {
            super.onCreate(bundle);
            setContentView(R.layout.activity_passcode);
            initializeLoadingDialog();
            initializeViews();
            getSetting();
            setupKeypadListeners();
        } catch (Exception exception) {
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ProgressDialog progressDialog = this.dialog;
        if (progressDialog != null) {
            progressDialog.dismiss();
        }
    }
}
