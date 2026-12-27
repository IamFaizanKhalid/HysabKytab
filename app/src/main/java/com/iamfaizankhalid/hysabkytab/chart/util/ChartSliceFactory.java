package com.iamfaizankhalid.hysabkytab.chart.util;

import com.iamfaizankhalid.hysabkytab.chart.ChartViewModel;
import com.iamfaizankhalid.hysabkytab.chart.HsvColor;
import com.iamfaizankhalid.hysabkytab.chart.PieChartSlice;
import java.util.ArrayList;
import java.util.Iterator;

public class ChartSliceFactory {
    public static ArrayList<PieChartSlice> getArrayListList(ArrayList<ChartViewModel> arrayList, int mainColor) throws GenColorException {
        return createPieChartSlices(arrayList, ChartColorGenerator.getValueList(arrayList.size(), mainColor));
    }

    public static ArrayList<PieChartSlice> createPieChartSlices(ArrayList<ChartViewModel> arrayList, ArrayList<HsvColor> arrayListHsvColorList) throws GenColorException {
        ArrayList<PieChartSlice> arrayListPieChartSliceList = new ArrayList<>();
        Iterator<ChartViewModel> chartViewModelIterator = arrayList.iterator();
        float arrayAmount = 0.0f;
        while (chartViewModelIterator.hasNext()) {
            arrayAmount += chartViewModelIterator.next().getAmount();
        }
        double chartSliceFactoryAmount = 0.0d;
        int arrayValue = 0;
        for (ChartViewModel chartViewModel : arrayList) {
            double dFloor = Math.floor((chartViewModel.getAmount() / arrayAmount) * 100.0f);
            chartSliceFactoryAmount += dFloor;
            arrayListPieChartSliceList.add(new PieChartSlice(dFloor, chartViewModel.getValue() == -1 ? arrayListHsvColorList.get(arrayValue).getValue() : chartViewModel.getValue(), chartViewModel.getText(), arrayValue, chartViewModel.getChartBitmap()));
            arrayValue++;
        }
        if (chartSliceFactoryAmount < 100.0d) {
            double chartSliceFactoryValue = 100.0d - chartSliceFactoryAmount;
            int size = arrayListPieChartSliceList.size();
            for (int index = 0; index < size && chartSliceFactoryValue >= 1.0d; index++) {
                chartSliceFactoryValue -= 1.0d;
                arrayListPieChartSliceList.get(index).setAmount(arrayListPieChartSliceList.get(index).getAmount() + 1.0d);
            }
        }
        return arrayListPieChartSliceList;
    }
}
