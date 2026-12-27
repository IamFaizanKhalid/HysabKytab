package com.iamfaizankhalid.hysabkytab.services;

import com.iamfaizankhalid.hysabkytab.database.Hkb_event;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.orm.SugarRecord;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class EventWebService {
    public static long calculateText(String eventWebText) {
        try {
            return new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy").parse(eventWebText).getTime();
        } catch (ParseException exception) {
            exception.printStackTrace();
            return 0L;
        }
    }

    public static void loadActiveEvents(PrefManager prefManager, int eventValue, WebServiceResponseInterface responseHandler) {
        int prefValue = 0;
        if (eventValue != 0) {
            List<Hkb_event> events = SugarRecord.find(Hkb_event.class, "active = 1", new String[0]);
            ArrayList<Hkb_event> arrayList = new ArrayList<>();
            while (prefValue < events.size()) {
                Hkb_event event = events.get(prefValue);
                long eventWebValue = calculateText(DateUtils.getDate().toString());
                calculateText(DateUtils.createDateFromText(event.getStartdate()).toString());
                if (eventWebValue >= calculateText(DateUtils.createDateFromText(event.getEnddate()).toString())) {
                    arrayList.add(event);
                }
                prefValue++;
            }
            if (arrayList.size() > 0) {
                responseHandler.onWebServiceResult(arrayList);
                return;
            } else {
                responseHandler.onWebServiceError("");
                return;
            }
        }
        List<Hkb_event> events = SugarRecord.find(Hkb_event.class, "active = 1", new String[0]);
        ArrayList<Hkb_event> list = new ArrayList<>();
        while (prefValue < events.size()) {
            Hkb_event event = events.get(prefValue);
            long activeValue = calculateText(DateUtils.getDate().toString());
            long endDateValue = calculateText(DateUtils.createDateFromText(event.getEnddate()).toString());
            if (activeValue <= endDateValue) {
                list.add(event);
            }
            prefValue++;
        }
        if (list.size() > 0) {
            responseHandler.onWebServiceResult(list);
        } else {
            responseHandler.onWebServiceError("");
        }
    }
}
