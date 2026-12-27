package com.iamfaizankhalid.hysabkytab.models.investment;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class InvestmentPlan {


    @SerializedName("id")
    @Expose
    private long investmentValue;


    @SerializedName("attributes")
    @Expose
    private InvAttributes invAttributes;

    public InvAttributes getInvAttributes() {
        return this.invAttributes;
    }

    public long getValue() {
        return this.investmentValue;
    }

    public void setInvAttributes(InvAttributes invAttributes) {
        this.invAttributes = invAttributes;
    }

    public void setValue(long investmentPlanValue) {
        this.investmentValue = investmentPlanValue;
    }

    public String toString() {
        return "InvestmentPlan{id=" + this.investmentValue + ", attributes=" + this.invAttributes + '}';
    }
}
