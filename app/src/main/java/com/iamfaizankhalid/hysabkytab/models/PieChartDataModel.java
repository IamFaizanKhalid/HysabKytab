package com.iamfaizankhalid.hysabkytab.models;

import com.github.mikephil.charting.data.PieEntry;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import java.util.ArrayList;
import java.util.List;

public class PieChartDataModel {


    List<Hkb_category> categoryList;


    List<Float> amountList;


    List<PieEntry> pieEntryList;


    private ArrayList<Integer> valueList;

    public PieChartDataModel(ArrayList<Hkb_category> arrayList, List<Float> list, ArrayList<PieEntry> arrayListPieEntryList, ArrayList<Integer> arrayListValueList) {
        this.categoryList = arrayList;
        this.amountList = list;
        this.pieEntryList = arrayListPieEntryList;
        this.valueList = arrayListValueList;
    }

    public ArrayList<Integer> getValueList() {
        return this.valueList;
    }

    public List<Hkb_category> getCategoryList() {
        return this.categoryList;
    }

    public List<PieEntry> getPieEntryList() {
        return this.pieEntryList;
    }

    public List<Float> getAmountList() {
        return this.amountList;
    }
}
