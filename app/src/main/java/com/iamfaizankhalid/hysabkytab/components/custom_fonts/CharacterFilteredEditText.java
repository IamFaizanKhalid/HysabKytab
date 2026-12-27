package com.iamfaizankhalid.hysabkytab.components.custom_fonts;

import android.content.Context;
import android.text.InputFilter;
import android.text.Spanned;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatEditText;

public class CharacterFilteredEditText extends AppCompatEditText {

    class CharacterInputFilter implements InputFilter {
        CharacterInputFilter(CharacterFilteredEditText customEditText) {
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

    public CharacterFilteredEditText(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        configureInputFilters();
    }

    private void configureInputFilters() {
        setFilters(getFilter());
    }

    public InputFilter[] getFilter() {
        return new InputFilter[]{new CharacterInputFilter(this)};
    }

}
