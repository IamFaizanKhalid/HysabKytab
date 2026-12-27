package com.iamfaizankhalid.hysabkytab.utilities;

import com.iamfaizankhalid.hysabkytab.BuildConfig;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import androidx.core.content.FileProvider;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.iamfaizankhalid.hysabkytab.helper.Constants;
import com.orm.SugarRecord;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import jxl.Workbook;
import jxl.write.Label;
import jxl.write.WritableSheet;
import jxl.write.WritableWorkbook;

/* Excel export utility. All data stays on the device. */
public class ExcelExporter {
    private static File exportTarget(Context context, String prefix) {
        String stamp = DateUtils.formatDate(DateUtils.getDate());
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues contentValues = new ContentValues();
            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, prefix + " " + stamp);
            contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/vnd.ms-excel");
            contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/HysabKytab/Excel");
            Uri uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
            if (uri != null) {
                try {
                    String resolved = Utils.formatContext(context, uri);
                    if (resolved != null && !resolved.isEmpty()) {
                        return new File(resolved);
                    }
                } catch (Throwable exception) {
                }
            }
        }
        File dir = new File(Constants.excelDirectory);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new File(dir, prefix + " " + stamp + ".xls");
    }

    private static WritableWorkbook openWorkbook(File target) throws IOException {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        jxl.WorkbookSettings settings = new jxl.WorkbookSettings();
        settings.setLocale(new Locale("en", "EN"));
        return Workbook.createWorkbook(target, settings);
    }

    public static File createFileFromContext(Context context) {
        File target = exportTarget(context, "Hysab Kytab_ExportAll");
        WritableWorkbook workbook = null;
        try {
            workbook = openWorkbook(target);
            WritableSheet activities = workbook.createSheet("ACTIVITIES", 0);
            WritableSheet accounts = workbook.createSheet("ACCOUNT", 1);
            WritableSheet categories = workbook.createSheet("CATEGORY", 2);

            String[] activityHeaders = {"Voucher Type", "Voucher Date", "Voucher Amount", "Description", "Category Name", "Account Name", "Tags", "Events", "Place", "Travel Currency Rate", "Travel Currency Symbol", "Travel Currency Amount", "Travel Location", "Travel Date"};
            for (int index = 0; index < activityHeaders.length; index++) {
                activities.addCell(new Label(index, 0, activityHeaders[index]));
            }
            List<Hkb_voucher> vouchers = SugarRecord.find(Hkb_voucher.class, "active = 1");
            for (int row = 0; row < vouchers.size(); row++) {
                Hkb_voucher voucher = vouchers.get(row);
                Hkb_category category = SugarRecord.findById(Hkb_category.class, Long.valueOf(voucher.getCategory_id()));
                Hkb_account account = SugarRecord.findById(Hkb_account.class, Long.valueOf(voucher.getAccount_id()));
                int excelExporterValue = row + 1;
                activities.addCell(new Label(0, excelExporterValue, voucher.getVch_type()));
                activities.addCell(new Label(1, excelExporterValue, voucher.getVch_date()));
                activities.addCell(new Label(2, excelExporterValue, String.valueOf(voucher.getVch_amount())));
                activities.addCell(new Label(3, excelExporterValue, voucher.getDescription()));
                activities.addCell(new Label(4, excelExporterValue, category != null ? category.getTitile() : "No Category"));
                activities.addCell(new Label(5, excelExporterValue, account != null ? account.getTitle() : "No Account"));
                activities.addCell(new Label(6, excelExporterValue, voucher.getTag()));
                activities.addCell(new Label(7, excelExporterValue, voucher.getEventname()));
                activities.addCell(new Label(8, excelExporterValue, voucher.getFlex1()));
                activities.addCell(new Label(9, excelExporterValue, voucher.getFcrate()));
                activities.addCell(new Label(10, excelExporterValue, voucher.getFccurrency()));
                activities.addCell(new Label(11, excelExporterValue, String.valueOf(voucher.getFcamount())));
                activities.addCell(new Label(12, excelExporterValue, voucher.getTravelmodeplace()));
                activities.addCell(new Label(13, excelExporterValue, voucher.getTravelmodelocation()));
            }

            accounts.addCell(new Label(0, 0, "Title"));
            accounts.addCell(new Label(1, 0, "Opening Balance"));
            accounts.addCell(new Label(2, 0, "Balance Amount"));
            accounts.addCell(new Label(3, 0, "Closing Balance"));
            List<Hkb_account> accountList = SugarRecord.find(Hkb_account.class, "active = 1");
            for (int row = 0; row < accountList.size(); row++) {
                Hkb_account account = accountList.get(row);
                double balance = QueryUtils.calculateIncomeForPeriod(account.getId(), 0L, 0, "ALL_TIME", "", "", "", "", "", "", "") + QueryUtils.calculateExpenseForPeriod(account.getId(), 0L, 0, "ALL_TIME", "", "", "", "", "", "", "");
                int accountRow = row + 1;
                accounts.addCell(new Label(0, accountRow, account.getTitle()));
                accounts.addCell(new Label(1, accountRow, String.valueOf(account.getOpeningbalance())));
                accounts.addCell(new Label(2, accountRow, String.valueOf(balance)));
                accounts.addCell(new Label(3, accountRow, String.valueOf(account.getOpeningbalance() + balance)));
            }

            categories.addCell(new Label(0, 0, "Title"));
            categories.addCell(new Label(1, 0, "Balance Amount"));
            categories.addCell(new Label(2, 0, "Category Type"));
            List<Hkb_category> categoryList = SugarRecord.find(Hkb_category.class, "active=1");
            for (int row = 0; row < categoryList.size(); row++) {
                Hkb_category category = categoryList.get(row);
                double balance = QueryUtils.calculateIncomeForPeriod(0L, category.getId(), 0, "ALL_TIME", "", "", "", "", "", "", "") + QueryUtils.calculateExpenseForPeriod(0L, category.getId(), 0, "ALL_TIME", "", "", "", "", "", "", "");
                int categoryRow = row + 1;
                categories.addCell(new Label(0, categoryRow, category.getTitile()));
                categories.addCell(new Label(1, categoryRow, String.valueOf(Math.abs(balance))));
                categories.addCell(new Label(2, categoryRow, category.getIs_expense() == 1 ? "Expense" : "Income"));
            }
            workbook.write();
        } catch (Exception exception) {
        } finally {
            if (workbook != null) {
                try {
                    workbook.close();
                } catch (Exception excelExporterException) {
                }
            }
        }
        return target;
    }

    public static void exportTransactions(Context context, String budgetInterval, String monthlyMonth, String monthlyYear, List<Hkb_voucher> list, long selectedAccountId, long selectedCategoryId, String detailsTextInfo, String selectedPositionText, String detailsTextData, String detailsTextState) {
        List<Hkb_voucher> vouchers = QueryUtils.getTextList("", selectedAccountId, selectedCategoryId, Long.parseLong(detailsTextInfo), Integer.parseInt(selectedPositionText), budgetInterval, monthlyYear, monthlyMonth, monthlyYear, monthlyMonth, monthlyYear, monthlyMonth, monthlyYear, "", detailsTextData, detailsTextState);
        File target = exportTarget(context, "Hysab Kytab Transaction");
        WritableWorkbook workbook = null;
        try {
            workbook = openWorkbook(target);
            WritableSheet activities = workbook.createSheet("ACTIVITIES", 0);
            String[] headers = {"Voucher Type", "Voucher Date", "Voucher Amount", "Description", "Category Name", "Account Name", "Tags", "Event", "Place", "Travel Currency Rate", "Travel Currency Symbol", "Travel Currency Amount", "Travel Location", "Travel Date"};
            for (int index = 0; index < headers.length; index++) {
                activities.addCell(new Label(index, 0, headers[index]));
            }
            for (int row = 0; row < vouchers.size(); row++) {
                Hkb_voucher voucher = vouchers.get(row);
                Hkb_category category = SugarRecord.findById(Hkb_category.class, Long.valueOf(voucher.getCategory_id()));
                Hkb_account account = SugarRecord.findById(Hkb_account.class, Long.valueOf(voucher.getAccount_id()));
                int excelExporterValue = row + 1;
                activities.addCell(new Label(0, excelExporterValue, voucher.getVch_type()));
                activities.addCell(new Label(1, excelExporterValue, voucher.getVch_date()));
                activities.addCell(new Label(2, excelExporterValue, String.valueOf(voucher.getVch_amount())));
                activities.addCell(new Label(3, excelExporterValue, voucher.getDescription()));
                activities.addCell(new Label(4, excelExporterValue, category != null ? category.getTitile() : "No Category"));
                activities.addCell(new Label(5, excelExporterValue, account != null ? account.getTitle() : "No Account"));
                activities.addCell(new Label(6, excelExporterValue, voucher.getTag()));
                activities.addCell(new Label(7, excelExporterValue, voucher.getEventname()));
                activities.addCell(new Label(8, excelExporterValue, voucher.getFlex1()));
                activities.addCell(new Label(9, excelExporterValue, voucher.getFcrate()));
                activities.addCell(new Label(10, excelExporterValue, voucher.getFccurrency()));
                activities.addCell(new Label(11, excelExporterValue, String.valueOf(voucher.getFcamount())));
                activities.addCell(new Label(12, excelExporterValue, voucher.getTravelmodeplace()));
                activities.addCell(new Label(13, excelExporterValue, voucher.getTravelmodelocation()));
            }
            workbook.write();
        } catch (Exception exception) {
        } finally {
            if (workbook != null) {
                try {
                    workbook.close();
                } catch (Exception excelExporterException) {
                }
            }
        }
        try {
            Uri uri = Build.VERSION.SDK_INT >= 30 ? FileProvider.getUriForFile(BaseActivity.getAppContext(), BuildConfig.APPLICATION_ID + ".provider", target) : Uri.fromFile(target);
            Utils.shareFileViaEmail(uri, context);
        } catch (Exception exportException) {
        }
    }
}
