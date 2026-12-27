package com.iamfaizankhalid.hysabkytab.components;

import android.content.Context;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatEditText;
import com.iamfaizankhalid.hysabkytab.FontStyleable;
import com.iamfaizankhalid.hysabkytab.app.MyApplication;
import com.iamfaizankhalid.hysabkytab.helper.InputFilterEditText;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

public class ValueInputEditText extends AppCompatEditText {
    private NumberFormat numberFormat;
    private PrefManager prefManager;

    class ValueTextWatcher implements TextWatcher {


        final Context watcherContext;
        final AttributeSet watcherAttributeSet;

        ValueTextWatcher(Context context, AttributeSet attributeSet) {
            this.watcherContext = context;
            this.watcherAttributeSet = attributeSet;
        }

        @Override
        public void afterTextChanged(Editable editable) {
            String string = editable.toString();
            if (string.contains(",")) {
                string.replaceAll(",", "");
            }
            ValueInputEditText.this.removeTextChangedListener(this);
            try {
                String afterText = editable.toString();
                if (afterText.contains(",")) {
                    afterText = afterText.replaceAll(",", "");
                }
                Long lValueOf = Long.valueOf(Long.parseLong(afterText));
                ValueInputEditText.this.setText(((DecimalFormat) ValueInputEditText.this.numberFormat).format(lValueOf));
                ValueInputEditText valueInputEditText = ValueInputEditText.this;
                valueInputEditText.setSelection(valueInputEditText.getText().length());
            } catch (NumberFormatException exception) {
                exception.printStackTrace();
            } catch (Exception afterException) {
                afterException.printStackTrace();
            }
            ValueInputEditText.this.addTextChangedListener(this);
        }

        @Override
        public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
            ValueInputEditText.this.setTypeface(MyApplication.getMyApplication().createTypefaceFromValue(this.watcherContext.getTheme().obtainStyledAttributes(this.watcherAttributeSet, FontStyleable.fontValueArray, 0, 0).getInteger(0, 1)));
        }

        @Override
        public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
            ValueInputEditText.this.setTextLocale(ValueInputEditText.this.getResources().getConfiguration().locale);
            if (ValueInputEditText.this.prefManager.getFormatLimit().intValue() != 0) {
                String string = charSequence.toString();
                if (charSequence.length() - 1 >= 0) {
                    if (charSequence.charAt(charSequence.length() - 1) == '.') {
                        ValueInputEditText valueInputEditText = ValueInputEditText.this;
                        valueInputEditText.setFilters(new InputFilter[]{new InputFilterEditText(valueInputEditText.prefManager.getFormatLimit().intValue(), charSequence.length() + ValueInputEditText.this.prefManager.getFormatLimit().intValue() + 1, true, "")});
                    } else if (charSequence.charAt(charSequence.length() - 1) != '.' && charSequence.toString().contains(".")) {
                        ValueInputEditText host = ValueInputEditText.this;
                        host.setFilters(new InputFilter[]{new InputFilterEditText(host.prefManager.getFormatLimit().intValue(), charSequence.length() + ValueInputEditText.this.prefManager.getFormatLimit().intValue() + 1, true, "")});
                    } else if (string.length() == 9) {
                        ValueInputEditText changedValueInputEditText = ValueInputEditText.this;
                        changedValueInputEditText.setFilters(new InputFilter[]{new InputFilterEditText(changedValueInputEditText.prefManager.getFormatLimit().intValue(), charSequence.length() + ValueInputEditText.this.prefManager.getFormatLimit().intValue() + 1, false, "012345679 8,")});
                    } else if (string.length() < 9) {
                        if (charSequence.toString().contains(".")) {
                            ValueInputEditText textWatcherImplValueInputEditText = ValueInputEditText.this;
                            textWatcherImplValueInputEditText.setFilters(new InputFilter[]{new InputFilterEditText(textWatcherImplValueInputEditText.prefManager.getFormatLimit().intValue(), charSequence.length() + ValueInputEditText.this.prefManager.getFormatLimit().intValue() + 1, true, "")});
                        } else {
                            ValueInputEditText valueinputedittext = ValueInputEditText.this;
                            valueinputedittext.setFilters(new InputFilter[]{new InputFilterEditText(valueinputedittext.prefManager.getFormatLimit().intValue(), charSequence.length() + 11, true, "")});
                        }
                    }
                }
            }
            if (charSequence.toString().length() <= 0) {
                ValueInputEditText.this.setCursorVisible(false);
            } else {
                ValueInputEditText.this.setSelection(charSequence.length());
                ValueInputEditText.this.setCursorVisible(true);
            }
        }
    }

    public ValueInputEditText(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.numberFormat = NumberFormat.getNumberInstance(Locale.getDefault());
        setInputType(8194);
        this.prefManager = new PrefManager(context);
        setTypeface(MyApplication.getMyApplication().createTypefaceFromValue(context.getTheme().obtainStyledAttributes(attributeSet, FontStyleable.fontValueArray, 0, 0).getInteger(0, 1)));
        if (this.prefManager.getFormatLimit().intValue() != 0) {
            setFilters(new InputFilter[]{new InputFilterEditText(this.prefManager.getFormatLimit().intValue(), 11, true, "")});
        } else {
            setFilters(new InputFilter[]{new InputFilterEditText(0, 11, false, "~#^|$%&*!.")});
        }
        addTextChangedListener(new ValueTextWatcher(context, attributeSet));
    }
}
