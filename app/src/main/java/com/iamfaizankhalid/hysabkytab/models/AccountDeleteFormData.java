package com.iamfaizankhalid.hysabkytab.models;

public class AccountDeleteFormData {


    private String leavingReason;


    private String otherReasonMessage;


    private float ratingValue;

    public AccountDeleteFormData(String accountDeleteFormDataText, String accountDeleteFormDataValue, float accountDeleteFormDataAmount) {
        this.leavingReason = accountDeleteFormDataText;
        this.otherReasonMessage = accountDeleteFormDataValue;
        this.ratingValue = accountDeleteFormDataAmount;
    }

    public String getText() {
        return this.leavingReason;
    }

    public String getOtherReasonMessage() {
        return this.otherReasonMessage;
    }

    public float getAmount() {
        return this.ratingValue;
    }

    public String toString() {
        return "AccountDeleteFormData{leaving_reason='" + this.leavingReason + "', other_reason_message='" + this.otherReasonMessage + "', ratingBar_value=" + this.ratingValue + '}';
    }
}
