package com.iamfaizankhalid.hysabkytab.components.custom_fonts;

import android.content.Context;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatTextView;

public class LoginNameEditText extends AppCompatTextView {
    private static Typeface typeface;

    class LoginNameTextWatcher implements TextWatcher {
        LoginNameTextWatcher() {
        }

        @Override
        public void afterTextChanged(Editable editable) {
            for (int index = 0; index < editable.toString().length(); index++) {
                if (!Character.isLetterOrDigit(editable.charAt(index)) && LoginNameEditText.this.getText().charAt(index) != ' ') {
                    editable.replace(index, index + 1, "");
                }
            }
        }

        @Override
        public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
            LoginNameEditText.this.setFilters(new InputFilter[]{new InputFilter.LengthFilter(50)});
        }
    }

    public LoginNameEditText(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
        configureInputFilters();
    }

    private void configureInputFilters() {
        addTextChangedListener(new LoginNameTextWatcher());
    }

    public LoginNameEditText(Context context, AttributeSet attributeSet, int defStyleAttr) {
        super(context, attributeSet, defStyleAttr);
        if (typeface == null) {
            typeface = Typeface.createFromAsset(context.getAssets(), "fonts/Poppins-Medium.otf");
        }
        setTypeface(typeface);
        configureInputFilters();
    }
}
