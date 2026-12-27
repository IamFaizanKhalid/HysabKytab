package com.iamfaizankhalid.hysabkytab.components.custom_fonts;

import android.content.Context;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextWatcher;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatEditText;

public class AccountTitleEditText extends AppCompatEditText {

    class AccountTitleTextWatcher implements TextWatcher {
        AccountTitleTextWatcher() {
        }

        @Override
        public void afterTextChanged(Editable editable) {
            for (int index = 0; index < editable.toString().length(); index++) {
                if (!Character.isLetterOrDigit(editable.charAt(index)) && AccountTitleEditText.this.getText().charAt(index) != ' ') {
                    editable.replace(index, index + 1, "");
                }
            }
        }

        @Override
        public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
            AccountTitleEditText.this.setFilters(new InputFilter[]{new InputFilter.LengthFilter(50)});
        }
    }

    class TitleInputFilter implements InputFilter {
        TitleInputFilter(AccountTitleEditText accountTitleEditText) {
        }

        @Override
        public CharSequence filter(CharSequence charSequence, int start, int end, Spanned spanned, int destinationStart, int destinationEnd) {
            while (start < end) {
                int type = Character.getType(charSequence.charAt(start));
                if (type == 19 || type == 6 || type == 28) {
                    return "";
                }
                start++;
            }
            return null;
        }
    }

    public AccountTitleEditText(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        configureInputFilters();
    }

    private void configureInputFilters() {
        setFilters(getFilter());
        addTextChangedListener(new AccountTitleTextWatcher());
    }

    public InputFilter[] getFilter() {
        return new InputFilter[]{new TitleInputFilter(this)};
    }

}
