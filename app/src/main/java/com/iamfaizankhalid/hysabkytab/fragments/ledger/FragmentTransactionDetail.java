package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import com.iamfaizankhalid.hysabkytab.BuildConfig;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.activity.TransactionActivity;
import com.iamfaizankhalid.hysabkytab.app.MyApplication;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.components.TagsEditText;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.database.Hkb_event;
import com.iamfaizankhalid.hysabkytab.database.Hkb_reminder;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.iamfaizankhalid.hysabkytab.dialogs.EventDialog;
import com.iamfaizankhalid.hysabkytab.dialogs.OneButtonDialog;
import com.iamfaizankhalid.hysabkytab.dialogs.ReminderDialog;
import com.iamfaizankhalid.hysabkytab.dialogs.TagDialog;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.ButtonClickListener;
import com.iamfaizankhalid.hysabkytab.listeners.EventIncomeExpenseClickListener;
import com.iamfaizankhalid.hysabkytab.listeners.RecurringReminderListener;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.TravelModel;
import com.iamfaizankhalid.hysabkytab.services.DataSyncService;
import com.iamfaizankhalid.hysabkytab.utilities.AlarmUtils;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.GradientUtils;
import com.iamfaizankhalid.hysabkytab.utilities.QueryUtils;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.iamfaizankhalid.hysabkytab.utilities.UriUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.orm.SugarRecord;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.Calendar;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class FragmentTransactionDetail extends BaseFragment implements View.OnClickListener {
    private static int transactionValue = -1;
    private long transactionDetailValue;
    private long parentCategoryId;
    private int expenseType;
    private String accountName;
    private String categoryName;
    private PrefManager prefManager;
    private TextView categoryNameTextView;
    private TextView accountNameTextView;
    private TextView amountTextView;
    private ImageView imageView;
    private View typeView;
    private TextView dateTextView;
    private TextView placeTextView;
    private String useCase;
    private String transactionText;
    private long eventid;
    private TextView eventNameTextView;
    private String transactionDetailText;
    private ProgressDialog dialog;
    private Hkb_voucher voucher;
    private Hkb_voucher transactionVoucher;
    private ImageView middleImageView;
    private ImageView rightImageView;
    private boolean isEdit;
    private LinearLayout linearLayout;
    private TextView removeTextView;
    private TextView previewTextView;
    private TravelModel travelModel;

    private TextView finishTextView;
    private TextView reminderTextView;
    private RelativeLayout relativeLayout;
    private FloatingActionButton button;
    private RelativeLayout descriptionRelativeLayout;
    private String reminderDateText;
    private RelativeLayout eventRelativeLayout;
    private String reminderTimeText;
    private RelativeLayout reminderRelativeLayout;
    private String reminderIntervalText;
    private RelativeLayout placesRelativeLayout;
    private RelativeLayout receiptRelativeLayout;
    private String vchDate;
    private File transactionFile;
    private String vchImage;
    private String selectedImageUri;
    private TagsEditText editText;
    private ImageView sampleImageImageView;
    RelativeLayout addTagRelativeLayout;
    private EditText descriptionEditText;
    private TextView addAnotherTransactionTextView;
    private double transactionAmount;
    private long selectedAccountId;
    int imagePickerRequestCode = 1;
    TagsEditText.Callback transactionTagsCallback = new TagsEditText.Callback() {
        @Override
        public void onTagsChanged(Collection<String> collection) {
            try {
                FragmentTransactionDetail.this.editText.setTags((String[]) collection.toArray(new String[collection.size()]));
            } catch (Exception exception) {
            }
        }

        @Override
        public void onTagAdded() {
        }

        @Override
        public void onTagClicked(String source) {
        }
    };
    EventIncomeExpenseClickListener eventIncomeExpenseClickListener = new EventIncomeExpenseClickListener() {
        @Override
        public void onAddNewEventRequested() {
            BaseActivity.pushFragment(new FragmentAddEvent(FragmentTransactionDetail.this.eventIncomeExpenseClickListener));
        }

        @Override
        public void onEventSelected(String clickCheckBoxText, long eventValue) {
            FragmentTransactionDetail.this.transactionText = clickCheckBoxText;
            FragmentTransactionDetail.this.eventid = eventValue;
            new Handler().postDelayed(() -> FragmentTransactionDetail.this.eventNameTextView.setText(clickCheckBoxText), 100L);
        }
    };
    WebServiceResponseInterface webServiceResponseHandler = new WebServiceResponseInterface() {
        @Override
        public void onWebServiceError(String errorMessage) {
            FragmentTransactionDetail.this.dialog.dismiss();
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            if (FragmentTransactionDetail.this.dialog != null) {
                FragmentTransactionDetail.this.dialog.dismiss();
            }
            Intent intent = new Intent();
            intent.putExtra("refresh", true);
            FragmentTransactionDetail.this.getActivity().setResult(-1, intent);
            FragmentTransactionDetail.this.getActivity().finish();
            return null;
        }
    };
    ButtonClickListener buttonClickListener = () -> {
        int sync = FragmentTransactionDetail.this.voucher.getSync();
        FragmentTransactionDetail.this.voucher.setSync(0);
        FragmentTransactionDetail.this.voucher.setActive(0);
        Hkb_voucher[] hkb_voucherArr = {FragmentTransactionDetail.this.voucher};
        boolean savingFlag = QueryUtils.getCategorySyncState(hkb_voucherArr[0].getCategory_id()) == 1 && QueryUtils.getAccountSyncState(hkb_voucherArr[0].getAccount_id()) == 1 && QueryUtils.getEventSyncState(hkb_voucherArr[0].getEventid()) == 1;
        if (FragmentTransactionDetail.this.voucher.getVch_type().equalsIgnoreCase("Transfer")) {
            Hkb_voucher hkb_voucher = (Hkb_voucher) SugarRecord.findById(Hkb_voucher.class, Long.valueOf(FragmentTransactionDetail.this.voucher.getRef_no()));
            hkb_voucher.setActive(0);
            hkb_voucher.setSync(0);
            hkb_voucherArr = new Hkb_voucher[]{FragmentTransactionDetail.this.voucher, hkb_voucher};
            if (QueryUtils.getCategorySyncState(hkb_voucherArr[0].getCategory_id()) == 1 && QueryUtils.getAccountSyncState(hkb_voucherArr[0].getAccount_id()) == 1 && QueryUtils.getEventSyncState(hkb_voucherArr[0].getEventid()) == 1 && QueryUtils.getCategorySyncState(hkb_voucherArr[1].getCategory_id()) == 1 && QueryUtils.getAccountSyncState(hkb_voucherArr[1].getAccount_id()) == 1 && QueryUtils.getEventSyncState(hkb_voucherArr[1].getEventid()) == 1) {
                savingFlag = true;
            }
        }
        if (savingFlag) {
            DataSyncService.saveVouchersAndNotify(FragmentTransactionDetail.this.prefManager, true, sync, new WebServiceResponseInterface() {
                @Override
                public void onWebServiceError(String errorMessage) {
                }

                @Override
                public <T> T[] onWebServiceResult(T hkbCategory) {
                    if (FragmentTransactionDetail.this.getActivity().getSupportFragmentManager() == null) {
                        return null;
                    }
                    FragmentTransactionDetail.this.getActivity().getSupportFragmentManager().popBackStack();
                    return null;
                }
            }, hkb_voucherArr);
            return;
        }
        for (Hkb_voucher hkbVoucher : hkb_voucherArr) {
            hkbVoucher.save();
            MainActivity.mutableLiveData.setValue(Boolean.FALSE);
        }
        FragmentTransactionDetail.this.getActivity().getSupportFragmentManager().popBackStack();
    };
    RecurringReminderListener recurringReminderListener = (monthly, reminderText, reminderValue) -> {
        FragmentTransactionDetail.this.reminderDateText = reminderValue;
        FragmentTransactionDetail.this.reminderTimeText = reminderText;
        FragmentTransactionDetail.this.reminderIntervalText = monthly;
        FragmentTransactionDetail host = FragmentTransactionDetail.this;
        host.updateReminderRepeatLabel(0, AlarmUtils.createCalendarFromText(host.reminderDateText, FragmentTransactionDetail.this.reminderTimeText), FragmentTransactionDetail.this.reminderIntervalText);
    };

    private void applyTypefaces() {
        this.descriptionEditText.setTypeface(MyApplication.getMyApplication().createTypefaceFromValue(2));
        this.editText.setTypeface(MyApplication.getMyApplication().createTypefaceFromValue(2));
    }

    private void openTransactionImage() {
        if (Build.VERSION.SDK_INT < 24) {
            Intent intent = new Intent();
            intent.setAction("android.intent.action.VIEW");
            intent.setDataAndType(Uri.parse("file://" + this.vchImage), "image/*");
            startActivity(intent);
            return;
        }
        try {
            Hkb_voucher hkb_voucher = this.voucher;
            if (hkb_voucher != null) {
                this.vchImage = hkb_voucher.getVch_image();
            } else if (this.vchImage != null && this.selectedImageUri != null) {
                this.vchImage = this.transactionFile.getAbsolutePath();
            }
            Intent transactionDetailIntent = new Intent();
            transactionDetailIntent.setAction("android.intent.action.VIEW");
            File file = new File(Uri.parse(this.vchImage).getPath());
            try {
                this.sampleImageImageView.setImageBitmap(BitmapFactory.decodeStream(new FileInputStream(file)));
            } catch (Exception exception) {
                exception.printStackTrace();
            }
            transactionDetailIntent.setDataAndType(Build.VERSION.SDK_INT >= 30 ? FileProvider.getUriForFile(BaseActivity.getAppContext(), BuildConfig.APPLICATION_ID + ".provider", file) : Uri.fromFile(file), "image/*");
            transactionDetailIntent.addFlags(1);
            startActivity(transactionDetailIntent);
        } catch (Exception unused) {
        }
    }

    public void requestStoragePermissions() {
        requestPermissions(new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE"}, 101);
    }

    private void saveTransactionImageWithSync() {
        File file = this.transactionFile;
        if (file != null) {
            this.vchImage = file.getAbsolutePath();
        }
        Hkb_voucher[] hkb_voucherArr = new Hkb_voucher[2];
        Hkb_voucher hkb_voucher = (Hkb_voucher) SugarRecord.findById(Hkb_voucher.class, Long.valueOf(this.voucher.getRef_no()));
        int sync = hkb_voucher.getSync();
        this.voucher.setVch_amount(this.transactionAmount * (-1.0d));
        this.voucher.setAccount_id(this.transactionDetailValue);
        this.voucher.setMonth(Integer.parseInt(this.vchDate.substring(3, 5)));
        this.voucher.setVch_date(this.vchDate);
        this.voucher.setVchday(DateUtils.calculateText(this.vchDate));
        this.voucher.setVchyear(DateUtils.getYearFromDate(this.vchDate));
        this.voucher.setVch_image(this.vchImage);
        this.voucher.setUpdatedon(DateUtils.formatDate(DateUtils.getDate()));
        this.voucher.setDescription(this.descriptionEditText.getText().toString());
        this.voucher.setFlex1(this.placeTextView.getText().toString());
        this.voucher.setFlex3("0");
        this.voucher.setUse_case(this.useCase);
        this.voucher.setAccountname(this.categoryName);
        this.voucher.setEventid(this.eventid);
        this.voucher.setEventname(this.eventNameTextView.getText().toString());
        if (this.editText.getTags().size() > 0) {
            this.voucher.setTag(TextUtils.join("`", this.editText.getTags()));
        }
        this.voucher.setVchtrxplace(String.valueOf(this.placeTextView.getContentDescription()));
        hkb_voucherArr[0] = this.voucher;
        hkb_voucher.setVch_amount(this.transactionAmount);
        hkb_voucher.setAccount_id(this.selectedAccountId);
        hkb_voucher.setUse_case(this.useCase);
        hkb_voucher.setMonth(Integer.parseInt(this.vchDate.substring(3, 5)));
        hkb_voucher.setVch_date(this.vchDate);
        hkb_voucher.setVchday(DateUtils.calculateText(this.vchDate));
        hkb_voucher.setVchyear(DateUtils.getYearFromDate(this.vchDate));
        hkb_voucher.setVch_image(this.vchImage);
        hkb_voucher.setUpdatedon(DateUtils.formatDate(DateUtils.getDate()));
        hkb_voucher.setDescription(this.descriptionEditText.getText().toString());
        hkb_voucher.setFlex1(this.placeTextView.getText().toString());
        hkb_voucher.setFlex3("0");
        hkb_voucher.setAccountname(this.accountName);
        hkb_voucher.setEventid(this.eventid);
        hkb_voucher.setEventname(this.eventNameTextView.getText().toString());
        if (this.editText.getTags().size() > 0) {
            hkb_voucher.setTag(TextUtils.join("`", this.editText.getTags()));
        }
        hkb_voucher.setVchtrxplace(String.valueOf(this.placeTextView.getContentDescription()));
        hkb_voucherArr[1] = hkb_voucher;
        DataSyncService.saveVouchersAndNotify(this.prefManager, true, sync, this.webServiceResponseHandler, hkb_voucherArr);
    }

    private void saveTransactionImage() {
        File file = this.transactionFile;
        if (file != null) {
            this.vchImage = file.getAbsolutePath();
        }
        int sync = this.voucher.getSync();
        if (this.expenseType >= 2) {
            saveTransactionImageWithSync();
            return;
        }
        this.voucher.setVch_amount(this.transactionAmount);
        this.voucher.setAccount_id(this.selectedAccountId);
        this.voucher.setCategory_id(this.transactionDetailValue);
        this.voucher.setMonth(Integer.parseInt(this.vchDate.substring(3, 5)));
        this.voucher.setVch_date(this.vchDate);
        this.voucher.setVchday(DateUtils.calculateText(this.vchDate));
        this.voucher.setVchyear(DateUtils.getYearFromDate(this.vchDate));
        this.voucher.setVch_image(this.vchImage);
        this.voucher.setUpdatedon(DateUtils.formatDate(DateUtils.getDate()));
        this.voucher.setDescription(this.descriptionEditText.getText().toString());
        this.voucher.setFlex1(this.placeTextView.getText().toString());
        this.voucher.setFlex3("0");
        this.voucher.setCategroryname(this.categoryName);
        this.voucher.setAccountname(this.accountName);
        this.voucher.setEventid(this.eventid);
        this.voucher.setEventname(this.eventNameTextView.getText().toString());
        createVoucherFromVoucher(this.voucher);
        if (this.editText.getTags().size() > 0) {
            this.voucher.setTag(TextUtils.join("`", this.editText.getTags()));
        }
        this.voucher.setVchtrxplace(String.valueOf(this.placeTextView.getContentDescription()));
        this.voucher.setParent_category_id(this.parentCategoryId);
        if (QueryUtils.getAccountSyncState(this.selectedAccountId) == 1 && QueryUtils.getEventSyncState(this.eventid) == 1 && QueryUtils.getCategorySyncState(this.transactionDetailValue) == 1) {
            DataSyncService.saveVouchersAndNotify(this.prefManager, true, sync, this.webServiceResponseHandler, this.voucher);
        } else {
            this.voucher.setSync(0);
            this.voucher.save();
            this.webServiceResponseHandler.onWebServiceResult("");
            MainActivity.mutableLiveData.setValue(Boolean.FALSE);
        }
        if (this.reminderIntervalText != null) {
            loadReminderSchedule();
        }
    }

    public void captureTransactionImage() {
        File file;
        Intent intent = new Intent("android.media.action.IMAGE_CAPTURE");
        if (intent.resolveActivity(getActivity().getPackageManager()) != null) {
            int sdkInt = Build.VERSION.SDK_INT;
            if (sdkInt >= 30) {
                file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getPath() + "/HysabKytab/Pictures/");
            } else {
                file = new File(Environment.getExternalStorageDirectory(), "HysabKytab");
            }
            if (!file.exists()) {
                file.mkdirs();
            }
            File transactionDetailFile = new File(file, "/" + UUID.randomUUID().toString().replaceAll("-", "") + ".jpg");
            this.transactionFile = transactionDetailFile;
            intent.putExtra("output", sdkInt >= 30 ? FileProvider.getUriForFile(BaseActivity.getAppContext(), BuildConfig.APPLICATION_ID + ".provider", this.transactionFile) : Uri.fromFile(transactionDetailFile));
            intent.setFlags(1);
            startActivityForResult(intent, 102);
        }
    }

    public boolean checkState() {
        int readPermission = ContextCompat.checkSelfPermission(BaseActivity.getAppContext(), "android.permission.READ_EXTERNAL_STORAGE");
        int writePermission = ContextCompat.checkSelfPermission(BaseActivity.getAppContext(), "android.permission.WRITE_EXTERNAL_STORAGE");
        return readPermission == 0 && writePermission == 0;
    }

    private Hkb_voucher createVoucherFromVoucher(Hkb_voucher hkb_voucher) {
        if (this.voucher == null) {
            if (this.prefManager.getTravelMode() != null) {
                if (DateUtils.checkDate(DateUtils.createDateFromText(this.vchDate), DateUtils.createDateFromText(this.travelModel.getText()), DateUtils.createDateFromText(this.travelModel.getEndDate()))) {
                    hkb_voucher.setFcamount(this.transactionAmount);
                    hkb_voucher.setFccurrency(this.travelModel.getToCurrency());
                    hkb_voucher.setFcrate(String.valueOf(this.travelModel.getAmount()));
                    hkb_voucher.setVch_amount(hkb_voucher.getVch_amount() * this.travelModel.getAmount());
                    hkb_voucher.setTravelmode(1);
                    hkb_voucher.setTravelmodeplace(this.travelModel.getPlace());
                    hkb_voucher.setTravelmodelocation(this.travelModel.getText() + "~" + this.travelModel.getEndDate());
                }
            }
        } else {
            if (hkb_voucher.getTravelmode() == 1) {
                hkb_voucher.setFcamount(this.transactionAmount);
                hkb_voucher.setVch_amount(hkb_voucher.getVch_amount() * Double.parseDouble(hkb_voucher.getFcrate()));
            }
        }
        return hkb_voucher;
    }

    private void setTitle() {
        Bundle bundle = new Bundle();
        bundle.putString("title", "Delete this transaction?");
        bundle.putString("desc", "This will delete the following transaction and all its data from your transaction history");
        bundle.putString("action", "DELETE TRANSACTION");
        bundle.putBoolean("is_delete", true);
        OneButtonDialog oneButtonDialog = new OneButtonDialog(this.buttonClickListener);
        oneButtonDialog.setArguments(bundle);
        oneButtonDialog.show(getFragmentManager(), "");
    }

    private void hasValue() {
        if (this.voucher.getDescription() != null) {
            this.descriptionEditText.setText(this.voucher.getDescription());
        } else {
            this.descriptionEditText.setText("");
        }
        if (this.voucher.getTag() != null) {
            if (this.voucher.getTag().contains("`")) {
                this.editText.setTags(this.voucher.getTag().split("`"));
            } else {
                this.editText.setTags(this.voucher.getTag());
            }
        }
        if (this.isEdit) {
            this.addTagRelativeLayout.setVisibility(View.VISIBLE);
        } else {
            this.addTagRelativeLayout.setVisibility(View.GONE);
        }
        if (this.prefManager.getLocationAddress().isEmpty()) {
            this.placeTextView.setText(this.voucher.getFlex1());
        } else {
            this.placeTextView.setText(this.prefManager.getLocationAddress());
        }
        this.eventid = this.voucher.getEventid();
        List<Hkb_event> events = SugarRecord.findWithQuery(Hkb_event.class, "SELECT * FROM HKBEVENT WHERE ID=" + this.eventid, new String[0]);
        for (Hkb_event event : events) {
            this.eventNameTextView.setText(event.getName());
        }
        this.vchDate = this.voucher.getVch_date();
        this.dateTextView.setText(DateUtils.formatDateToDayMonthYear(this.voucher.getVch_date()));
        if (this.voucher.getVch_image() == null || this.voucher.getVch_image().isEmpty()) {
            this.linearLayout.setVisibility(View.GONE);
        } else {
            this.vchImage = this.voucher.getVch_image();
            this.linearLayout.setVisibility(View.VISIBLE);
        }
        if (!this.isEdit) {
            resetTransactionDetail();
            this.finishTextView.setVisibility(View.GONE);
            this.addAnotherTransactionTextView.setVisibility(View.GONE);
            this.removeTextView.setVisibility(View.GONE);
        }
        for (Hkb_reminder hkb_reminder : SugarRecord.findWithQuery(Hkb_reminder.class, "SELECT * FROM HKBREMINDER WHERE AMOUNT=" + this.voucher.getVch_amount() + " AND ACCOUNTID=" + this.voucher.getAccount_id(), new String[0])) {
            String date = hkb_reminder.getDate();
            String time = hkb_reminder.getTime();
            String recurring = hkb_reminder.getRecurring();
            updateReminderRepeatLabel(0, AlarmUtils.createCalendarFromText(date, time), recurring);
        }
    }

    public void pickTransactionImage() {
        if (Build.VERSION.SDK_INT < 19) {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction("android.intent.action.GET_CONTENT");
            intent.addFlags(1);
            startActivityForResult(Intent.createChooser(intent, "Select File"), 103);
            return;
        }
        Intent transactionDetailIntent = new Intent();
        transactionDetailIntent.setType("image/*");
        transactionDetailIntent.setAction("android.intent.action.OPEN_DOCUMENT");
        transactionDetailIntent.addCategory("android.intent.category.OPENABLE");
        transactionDetailIntent.addFlags(1);
        startActivityForResult(Intent.createChooser(transactionDetailIntent, "Select File"), 103);
    }

    private void getAccountName() {
        if (getArguments() != null) {
            this.transactionAmount = getArguments().getDouble("amount", 0.0d);
            long jLongValue = new Double(getArguments().getDouble("account_id", 0.0d)).longValue();
            this.selectedAccountId = jLongValue;
            this.accountName = getArguments().getString("account_name", "");
            this.categoryName = getArguments().getString("category_name", "");
            this.transactionDetailValue = new Double(getArguments().getDouble("category_id", 0.0d)).longValue();
            this.expenseType = getArguments().getInt("is_expense", 0);
            this.useCase = getArguments().getString("use_case", "");
            this.parentCategoryId = getArguments().getLong("parent_category_id", 0L);
            this.voucher = (Hkb_voucher) new Gson().fromJson(getArguments().getString("voucher", ""), Hkb_voucher.class);
            this.transactionVoucher = (Hkb_voucher) new Gson().fromJson(getArguments().getString("voucherTo", ""), Hkb_voucher.class);
            this.isEdit = getArguments().getBoolean("is_edit", false);
            this.travelModel = (TravelModel) new Gson().fromJson(getArguments().getString("travel_mode", ""), TravelModel.class);
            this.transactionDetailText = getArguments().getString("systemFlex4", "0");
            if (!this.isEdit) {
                resetTransactionDetail();
                this.finishTextView.setVisibility(View.GONE);
                this.addAnotherTransactionTextView.setVisibility(View.GONE);
                this.removeTextView.setVisibility(View.GONE);
                this.placesRelativeLayout.setOnClickListener(null);
                this.receiptRelativeLayout.setOnClickListener(null);
            }
            if (this.isEdit) {
                this.addTagRelativeLayout.setVisibility(View.VISIBLE);
            } else {
                this.addTagRelativeLayout.setVisibility(View.GONE);
            }
        }
    }

    private void initializeTransactionDetailScreen() {
        if (this.isEdit) {
            ToolbarController.configureToolbar(getActivity(), "transaction_detail_view");
        } else {
            String initializeText = this.transactionDetailText;
            if (initializeText != null) {
                if (this.transactionDetailText.equals("1")) {
                    ToolbarController.configureToolbar(getActivity(), "transaction_detail_read_only");
                    this.reminderRelativeLayout.setVisibility(View.GONE);
                } else {
                    ToolbarController.configureToolbar(getActivity(), "transaction_detail_editable");
                }
            }
        }
        this.editText.setRemoved(false);
        this.button.setScaleType(ImageView.ScaleType.CENTER);
        if (this.prefManager.getTravelMode() != null) {
            TravelModel qVarTravelModel = (TravelModel) new Gson().fromJson(this.prefManager.getTravelMode(), TravelModel.class);
            this.travelModel = qVarTravelModel;
        }
    }

    private void initPrefManager() {
        this.prefManager = new PrefManager(getActivity());
    }

    private void bindViews(View viewInflate) {
        this.addTagRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_add_tag);
        this.sampleImageImageView = (ImageView) viewInflate.findViewById(R.id.sample_image);
        this.finishTextView = (TextView) viewInflate.findViewById(R.id.btn_finish);
        this.relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_date);
        this.descriptionRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_description);
        this.eventRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_event);
        this.reminderRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_reminder);
        this.placesRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_places);
        this.receiptRelativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.rl_receipt);
        this.editText = (TagsEditText) viewInflate.findViewById(R.id.et_tag);
        this.descriptionEditText = (EditText) viewInflate.findViewById(R.id.et_description);
        this.addAnotherTransactionTextView = (TextView) viewInflate.findViewById(R.id.btn_add_another_transaction);
        this.categoryNameTextView = (TextView) viewInflate.findViewById(R.id.tv_category_name);
        this.accountNameTextView = (TextView) viewInflate.findViewById(R.id.tv_account_name);
        this.amountTextView = (TextView) viewInflate.findViewById(R.id.tv_amount);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_category_image);
        this.typeView = viewInflate.findViewById(R.id.view_type);
        this.dateTextView = (TextView) viewInflate.findViewById(R.id.tv_date);
        this.placeTextView = (TextView) viewInflate.findViewById(R.id.tv_place);
        this.eventNameTextView = (TextView) viewInflate.findViewById(R.id.tv_event_name);
        this.middleImageView = (ImageView) getActivity().findViewById(R.id.icon_middle);
        this.rightImageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.linearLayout = (LinearLayout) viewInflate.findViewById(R.id.ll_preview_remove);
        this.previewTextView = (TextView) viewInflate.findViewById(R.id.btn_preview);
        this.removeTextView = (TextView) viewInflate.findViewById(R.id.btn_remove);
        this.reminderTextView = (TextView) viewInflate.findViewById(R.id.tv_reminder);
        this.button = (FloatingActionButton) viewInflate.findViewById(R.id.btn_add_tag);
        this.prefManager = new PrefManager(getContext());
        if (this.prefManager.getLocationAddress() != null) {
            this.placeTextView.setText(this.prefManager.getLocationAddress());
        } else {
            this.placeTextView.setHint("Select Location");
        }
    }

    private void displayTransactionImage() {
        String path = this.transactionFile.getPath();
        this.vchImage = path;
        this.transactionFile = new File(Uri.parse(this.vchImage).getPath());
        try {
            this.sampleImageImageView.setImageBitmap(BitmapFactory.decodeStream(new FileInputStream(this.transactionFile)));
            transactionValue = 1;
            this.linearLayout.setVisibility(View.VISIBLE);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private void applyTransactionImageResult(Intent intent) {
        if (intent == null) {
            Toast.makeText(getActivity(), "No image selected", 0).show();
            return;
        }
        this.vchImage = intent.getData().toString();
        this.selectedImageUri = intent.getData().toString();
        try {
            this.transactionFile = new File(UriUtils.getPathFromUri(getActivity(), Uri.parse(this.vchImage)));
            this.sampleImageImageView.setImageBitmap(BitmapFactory.decodeStream(new FileInputStream(this.transactionFile)));
            transactionValue = 1;
            this.linearLayout.setVisibility(View.VISIBLE);
        } catch (FileNotFoundException exception) {
            exception.printStackTrace();
        } catch (Exception unused) {
            Toast.makeText(getActivity(), "Select picture from internal storage", 0).show();
        }
    }

    private void setAmount() {
        File file = this.transactionFile;
        if (file != null) {
            this.vchImage = file.getAbsolutePath();
        }
        Hkb_voucher[] hkb_voucherArr = new Hkb_voucher[2];
        Hkb_voucher hkb_voucher = new Hkb_voucher("Transfer", "0", this.vchDate, this.transactionAmount, this.descriptionEditText.getText().toString(), "0", this.selectedAccountId, DateUtils.getYearFromDate(this.vchDate), DateUtils.calculateText(this.vchDate), 1, DateUtils.formatDate(DateUtils.getDate()), Integer.valueOf(this.vchDate.substring(3, 5)).intValue());
        hkb_voucher.setVch_image(this.vchImage);
        hkb_voucher.setFlex3("0");
        hkb_voucher.setFlex1(this.placeTextView.getText().toString());
        hkb_voucher.setVch_currency(this.prefManager.getUserCurrecny());
        hkb_voucher.setAccountname(this.accountName);
        hkb_voucher.setUse_case(this.useCase);
        hkb_voucher.setEventname(this.transactionText);
        hkb_voucher.setEventid(this.eventid);
        hkb_voucher.setId(Long.valueOf(Utils.generateRecordId()));
        if (this.editText.getTags().size() > 0) {
            hkb_voucher.setTag(TextUtils.join("`", this.editText.getTags()));
        }
        long jSave = hkb_voucher.save();
        Hkb_voucher hkbVoucher = new Hkb_voucher("Transfer", "1", this.vchDate, this.transactionAmount * (-1.0d), this.descriptionEditText.getText().toString(), String.valueOf(jSave), this.transactionDetailValue, DateUtils.getYearFromDate(this.vchDate), DateUtils.calculateText(this.vchDate), 1, DateUtils.formatDate(DateUtils.getDate()), Integer.valueOf(this.vchDate.substring(3, 5)).intValue());
        hkbVoucher.setVch_image(this.vchImage);
        hkbVoucher.setFlex3("0");
        hkbVoucher.setVch_currency(this.prefManager.getUserCurrecny());
        if (this.editText.getTags().size() > 0) {
            hkbVoucher.setTag(TextUtils.join("`", this.editText.getTags()));
        }
        hkbVoucher.setAccountname(this.categoryName);
        hkbVoucher.setUse_case(this.useCase);
        hkbVoucher.setFlex1(this.placeTextView.getText().toString());
        hkbVoucher.setRef_no(String.valueOf(jSave));
        hkbVoucher.setEventname(this.transactionText);
        hkbVoucher.setEventid(this.eventid);
        hkbVoucher.setId(Long.valueOf(Utils.generateRecordId()));
        hkb_voucher.setRef_no(String.valueOf(hkbVoucher.save()));
        hkb_voucherArr[0] = hkb_voucher;
        hkb_voucherArr[1] = hkbVoucher;
        DataSyncService.saveVouchersAndNotify(this.prefManager, false, hkb_voucher.getSync(), this.webServiceResponseHandler, hkb_voucherArr);
        if (this.reminderIntervalText != null) {
            loadReminderSchedule();
        }
    }

    private void saveTransactionForm() {
        this.dialog = ProgressDialog.show(getActivity(), "", "Please wait");
        String expenseType = Utils.getTransactionModeLabel(this.expenseType);
        File file = this.transactionFile;
        if (file != null && this.vchImage == null) {
            this.vchImage = file.getAbsolutePath();
        }
        if (this.expenseType >= 2) {
            setAmount();
            return;
        }
        Hkb_voucher hkb_voucher = new Hkb_voucher(expenseType, "1", 1, this.vchDate, this.transactionAmount, this.descriptionEditText.getText().toString(), "1", this.transactionDetailValue, this.selectedAccountId, 0, this.vchImage, 1, DateUtils.formatDate(DateUtils.getDate()), 0, Integer.valueOf(this.vchDate.substring(3, 5)).intValue(), DateUtils.getYearFromDate(this.vchDate), DateUtils.calculateText(this.vchDate), this.placeTextView.getText().toString(), this.parentCategoryId);
        if (this.editText.getTags().size() > 0) {
            hkb_voucher.setTag(TextUtils.join("`", this.editText.getTags()));
        }
        hkb_voucher.setCategroryname(this.categoryName);
        hkb_voucher.setId(Long.valueOf(Utils.generateRecordId()));
        hkb_voucher.setAccountname(this.accountName);
        hkb_voucher.setVch_currency(this.prefManager.getUserCurrecny());
        hkb_voucher.setUse_case(expenseType);
        hkb_voucher.setEventname(this.transactionText);
        hkb_voucher.setEventid(this.eventid);
        createVoucherFromVoucher(hkb_voucher);
        int sync = hkb_voucher.getSync();
        if (QueryUtils.getAccountSyncState(this.selectedAccountId) == 1 && QueryUtils.getEventSyncState(this.eventid) == 1 && QueryUtils.getCategorySyncState(this.transactionDetailValue) == 1) {
            DataSyncService.saveVouchersAndNotify(new PrefManager(getContext()), false, sync, this.webServiceResponseHandler, hkb_voucher);
        } else {
            hkb_voucher.setSync(0);
            hkb_voucher.save();
            this.webServiceResponseHandler.onWebServiceResult("");
            MainActivity.mutableLiveData.setValue(Boolean.FALSE);
        }
        if (this.reminderIntervalText != null) {
            loadReminderSchedule();
        }
    }

    private void resetTransactionDetail() {
        this.descriptionRelativeLayout.setOnClickListener(null);
        this.eventRelativeLayout.setOnClickListener(null);
        this.reminderRelativeLayout.setOnClickListener(null);
        this.placesRelativeLayout.setOnClickListener(null);
        this.receiptRelativeLayout.setOnClickListener(null);
        this.relativeLayout.setOnClickListener(null);
        this.addAnotherTransactionTextView.setOnClickListener(null);
        this.finishTextView.setOnClickListener(null);
        this.button.setOnClickListener(null);
        this.descriptionEditText.setOnClickListener(null);
        this.descriptionEditText.setEnabled(false);
    }

    private void showImageSourceDialog(Activity activity) {
        CharSequence[] items = {"Take Photo", "Choose from Library", "Cancel"};
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Add Photo!");
        builder.setItems(items, (dialogInterface, clickValue) -> {
            if (items[clickValue].equals("Take Photo")) {
                if (this.checkState()) {
                    captureTransactionImage();
                } else {
                    requestStoragePermissions();
                }
                return;
            }
            if (!items[clickValue].equals("Choose from Library")) {
                if (items[clickValue].equals("Cancel")) {
                    dialogInterface.dismiss();
                }
            } else {
                if (this.checkState()) {
                    pickTransactionImage();
                } else {
                    requestStoragePermissions();
                }
            }
        });
        builder.show();
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(getActivity(), R.style.DialogTheme, (datePicker, year, monthOfYear, dayOfMonth) -> {
            String onDateSetText = String.valueOf(monthOfYear + 1);
            String onDateSetValue = String.valueOf(dayOfMonth);
            if (onDateSetText.length() == 1) {
                onDateSetText = "0" + onDateSetText;
            }
            if (String.valueOf(dayOfMonth).length() == 1) {
                onDateSetValue = "0" + onDateSetValue;
            }
            this.vchDate = onDateSetValue + "/" + onDateSetText + "/" + year;
            this.dateTextView.setText(DateUtils.formatDateToDayMonthYear(this.vchDate));
        }, calendar.get(1), calendar.get(2), calendar.get(5)).show();
    }

    private void applyFinishButtonGradient() {
        GradientUtils.applyHorizontalGradient(getActivity(), this.finishTextView, 3);
    }

    private void setupClickListeners() {
        this.descriptionRelativeLayout.setOnClickListener(this);
        this.eventRelativeLayout.setOnClickListener(this);
        this.reminderRelativeLayout.setOnClickListener(this);
        this.placesRelativeLayout.setOnClickListener(this);
        this.receiptRelativeLayout.setOnClickListener(this);
        this.relativeLayout.setOnClickListener(this);
        this.addAnotherTransactionTextView.setOnClickListener(this);
        this.finishTextView.setOnClickListener(this);
        this.button.setOnClickListener(this);
        this.previewTextView.setOnClickListener(this);
        this.removeTextView.setOnClickListener(this);
        if (this.isEdit) {
            return;
        }
        this.middleImageView.setOnClickListener(this);
        this.rightImageView.setOnClickListener(this);
    }

    private void loadReminderSchedule() {
        this.reminderDateText = TransactionReminderScheduler.scheduleNextReminder(
                this.reminderDateText, this.reminderTimeText, this.reminderIntervalText,
                this.expenseType, this.transactionAmount, this.selectedAccountId,
                this.transactionDetailValue, getActivity());
    }

    public void updateReminderRepeatLabel(int reminderValue, Calendar calendar, String recurring) {
        String label = TransactionReminderScheduler.repeatLabel(calendar, recurring);
        if (label == null) {
            this.reminderTextView.setText("Repeat Never");
            this.reminderDateText = null;
            this.reminderTimeText = null;
            this.reminderIntervalText = null;
            return;
        }
        this.reminderTextView.setText(label);
    }

    private void loadTransactionData() {
        this.accountNameTextView.setText(this.accountName);
        if (this.prefManager.getTravelMode() != null) {
            TravelModel travelModelLocal = (TravelModel) new Gson().fromJson(this.prefManager.getTravelMode(), TravelModel.class);
            this.travelModel = travelModelLocal;
            if (DateUtils.checkDate(DateUtils.createDateFromText(DateUtils.formatDateDayMonthYear(DateUtils.getDate())), DateUtils.createDateFromText(travelModelLocal.getText()), DateUtils.createDateFromText(this.travelModel.getEndDate()))) {
                this.amountTextView.setText(String.format("%s %s", this.travelModel.getToCurrency(), FormatUtils.formatAmount(this.transactionAmount, this.prefManager.getFormatLimit().intValue(), false)));
            }
        } else {
            this.amountTextView.setText(String.format("%s %s", this.prefManager.getUserCurrecny(), FormatUtils.formatAmount(this.transactionAmount, this.prefManager.getFormatLimit().intValue(), false)));
        }
        this.categoryNameTextView.setText(this.categoryName);
        int expenseType = this.expenseType;
        if (expenseType == 0) {
            this.amountTextView.setTextColor(ContextCompat.getColor(getActivity(), R.color.colorPrimaryDark));
        } else if (expenseType >= 2) {
            this.categoryNameTextView.setText(Utils.getTransactionTypeLabel(this.useCase));
            if (this.isEdit) {
                this.accountNameTextView.setText(String.format("%s > %s", this.categoryName, this.accountName));
            } else {
                this.accountNameTextView.setText(String.format("%s > %s", this.accountName, this.transactionVoucher.getAccountname()));
            }
            this.typeView.setBackgroundColor(ContextCompat.getColor(getActivity(), R.color.colorPrimaryDark));
        } else {
            this.amountTextView.setTextColor(ContextCompat.getColor(getActivity(), R.color.softRed));
        }
        String currentMonth = String.valueOf(Calendar.getInstance().get(2) + 1);
        String currentDay = String.valueOf(Calendar.getInstance().get(5));
        if (currentMonth.length() == 1) {
            currentMonth = "0" + currentMonth;
        }
        if (String.valueOf(Calendar.getInstance().get(5)).length() == 1) {
            currentDay = "0" + currentDay;
        }
        String currentDate = currentDay + "/" + currentMonth + "/" + Calendar.getInstance().get(1);
        this.vchDate = currentDate;
        this.dateTextView.setText(DateUtils.formatDateToDayMonthYear(currentDate));
        if (this.expenseType >= 2) {
            this.imageView.setImageResource(R.drawable.icon_transfer);
            this.amountTextView.setText(String.format("%s %s", this.prefManager.getUserCurrecny(), FormatUtils.formatAmount(this.transactionAmount, this.prefManager.getFormatLimit().intValue(), false)).replace("-", ""));
            return;
        }
        Hkb_category hkb_category = (Hkb_category) SugarRecord.findById(Hkb_category.class, Long.valueOf(this.transactionDetailValue));
        if (hkb_category != null && hkb_category.getBox_icon() != null) {
            this.imageView.setImageResource(Utils.hasDrawable(hkb_category.getBox_icon(), getActivity()));
            return;
        }
        try {
            this.imageView.setImageResource(Utils.hasDrawable(DataSyncService.createCategoryFromValue(this.voucher.getCategory_id()).getBox_icon(), getContext()));
        } catch (Exception unused) {
        }
    }

    public void openLocationPicker() {
        if (Build.VERSION.SDK_INT < 23 || ContextCompat.checkSelfPermission(getContext(), "android.permission.ACCESS_FINE_LOCATION") == 0) {
            BaseActivity.pushFragment(new FragmentLocation());
        } else {
            requestPermissions(new String[]{"android.permission.ACCESS_FINE_LOCATION"}, 99);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);
        if (requestCode == this.imagePickerRequestCode) {
            return;
        }
        if (requestCode == 103) {
            if (resultCode == -1) {
                applyTransactionImageResult(intent);
                return;
            } else {
                this.linearLayout.setVisibility(View.GONE);
                return;
            }
        }
        if (requestCode == 102) {
            try {
                if (resultCode == -1) {
                    displayTransactionImage();
                } else {
                    this.selectedImageUri = null;
                    this.linearLayout.setVisibility(View.GONE);
                }
            } catch (Exception exception) {
            }
        }
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.btn_add_another_transaction:
                this.finishTextView.performClick();
                break;
            case R.id.btn_add_tag:
                Bundle bundle = new Bundle();
                bundle.putInt("isExpense", this.expenseType);
                bundle.putLong("category_id", this.transactionDetailValue);
                bundle.putStringArray("tags", (String[]) this.editText.getTags().toArray(new String[this.editText.getTags().size()]));
                TagDialog tagDialog = new TagDialog(this.transactionTagsCallback);
                tagDialog.setArguments(bundle);
                tagDialog.show(getFragmentManager(), "");
                break;
            case R.id.btn_finish:
                if (this.editText.getText().toString().length() >= 170) {
                    SnackBarUtils.showWarningSnackbar(getActivity().findViewById(android.R.id.content), "Max number of character length exceeded", -1);
                } else if (this.descriptionEditText.getText().toString().length() <= 250) {
                    if (this.voucher == null) {
                        saveTransactionForm();
                    } else {
                        saveTransactionImage();
                    }
                    this.prefManager.clearLocationAddress();
                    this.transactionFile = null;
                } else {
                    SnackBarUtils.showWarningSnackbar(getActivity().findViewById(android.R.id.content), "Max number of description reached", -1);
                }
                break;
            case R.id.btn_preview:
                openTransactionImage();
                break;
            case R.id.btn_remove:
                this.linearLayout.setVisibility(View.GONE);
                this.vchImage = null;
                this.transactionFile = null;
                transactionValue = -1;
                break;
            case R.id.icon_middle:
                Intent intent = new Intent(getActivity(), (Class<?>) TransactionActivity.class);
                intent.putExtra("transaction_type", QueryUtils.getVoucherTypeIndex(this.voucher.getVch_type(), this.voucher.getUse_case()));
                intent.putExtra("use_case", this.voucher.getUse_case());
                intent.putExtra("voucher", new Gson().toJson(this.voucher));
                intent.putExtra("voucherTo", new Gson().toJson(this.transactionVoucher));
                getActivity().startActivityForResult(intent, 100);
                break;
            case R.id.icon_right:
                setTitle();
                break;
            case R.id.rl_date:
                if (this.isEdit) {
                    showDatePicker();
                    break;
                }
                break;
            case R.id.rl_event:
                if (this.isEdit) {
                    new EventDialog(this.eventIncomeExpenseClickListener, this.eventid, this.eventNameTextView.getText().toString()).show(getFragmentManager(), "tag");
                    break;
                }
                break;
            case R.id.rl_places:
                try {
                    if (this.isEdit) {
                        openLocationPicker();
                    }
                } catch (Exception exception) {
                    exception.printStackTrace();
                    return;
                }
                break;
            case R.id.rl_receipt:
                if (this.isEdit) {
                    showImageSourceDialog(getActivity());
                    break;
                }
                break;
            case R.id.rl_reminder:
                if (this.isEdit) {
                    new ReminderDialog(this.recurringReminderListener).show(getFragmentManager(), "");
                    break;
                }
                break;
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_transaction_detail, viewGroup, false);
        bindViews(viewInflate);
        getAccountName();
        initPrefManager();
        initializeTransactionDetailScreen();
        setupClickListeners();
        applyFinishButtonGradient();
        applyTypefaces();
        loadTransactionData();
        this.editText.setKeyListener(null);
        if (this.voucher != null) {
            hasValue();
        }
        this.descriptionEditText.requestFocus();
        this.descriptionEditText.setCursorVisible(true);
        return viewInflate;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        TextView textView = this.placeTextView;
        if (textView != null) {
            textView.setText("");
        }
        transactionValue = -1;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == 99) {
            if (grantResults.length <= 0 || grantResults[0] != 0) {
                Toast.makeText(getContext(), "Not Allowed", 0).show();
                return;
            } else {
                BaseActivity.pushFragment(new FragmentLocation());
                return;
            }
        }
        if (requestCode != 101) {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        } else {
            if (grantResults.length <= 0 || grantResults[0] != 0) {
                return;
            }
            showImageSourceDialog(getActivity());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        try {
            if (transactionValue != 1) {
                this.linearLayout.setVisibility(View.GONE);
            } else {
                this.linearLayout.setVisibility(View.VISIBLE);
            }
            Hkb_voucher hkb_voucher = this.voucher;
            if (hkb_voucher != null) {
                if (hkb_voucher.getVch_image() == null || this.voucher.getVch_image().isEmpty()) {
                    this.linearLayout.setVisibility(View.GONE);
                } else {
                    this.linearLayout.setVisibility(View.VISIBLE);
                }
            }
            String resumeText = this.transactionText;
            if (resumeText != null) {
                this.eventNameTextView.setText(resumeText);
            }
        } catch (Exception unused) {
            Toast.makeText(getActivity(), "Something went wrong", 0).show();
        }
    }
}
