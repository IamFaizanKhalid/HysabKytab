package com.iamfaizankhalid.hysabkytab.helper;

import android.text.InputFilter;
import android.text.Spanned;

public class InputFilterEditText implements InputFilter {


    private final int maxDecimalPlaces;


    private final int maxLength;


    private String blockedChars;


    private boolean ignoreBlockedChars;

    public InputFilterEditText(int maxDecimalPlaces, int maxLength, boolean ignoreBlockedChars, String blockedChars) {
        this.blockedChars = "";
        this.maxDecimalPlaces = maxDecimalPlaces;
        this.maxLength = maxLength;
        this.ignoreBlockedChars = ignoreBlockedChars;
        this.blockedChars = blockedChars;
    }

    @Override
    public CharSequence filter(CharSequence charSequence, int start, int end, Spanned spanned, int destinationStart, int destinationEnd) {
        if (!this.ignoreBlockedChars && charSequence != null) {
            if (this.blockedChars.contains("" + ((Object) charSequence))) {
                return "";
            }
        }
        int length = spanned.length();
        int dotIndex = 0;
        while (true) {
            if (dotIndex >= length) {
                dotIndex = -1;
                break;
            }
            if (spanned.charAt(dotIndex) == '.') {
                break;
            }
            dotIndex++;
        }
        if (dotIndex >= 0) {
            if (charSequence.toString().equals(".")) {
                return "";
            }
            if ((destinationEnd <= dotIndex && charSequence.length() >= this.maxLength) || length - dotIndex > this.maxDecimalPlaces) {
                return "";
            }
        }
        int allowedLength = this.maxLength - (spanned.length() - (destinationEnd - destinationStart));
        if (allowedLength <= 0) {
            return "";
        }
        if (allowedLength >= end - start) {
            return null;
        }
        int endIndex = allowedLength + start;
        return (Character.isHighSurrogate(charSequence.charAt(endIndex + (-1))) && (endIndex = endIndex + (-1)) == start) ? "" : charSequence.subSequence(start, endIndex);
    }
}
