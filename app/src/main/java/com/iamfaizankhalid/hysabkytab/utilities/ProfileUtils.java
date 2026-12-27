package com.iamfaizankhalid.hysabkytab.utilities;

import com.iamfaizankhalid.hysabkytab.models.DescribeModel;
import java.util.ArrayList;
import java.util.List;

public class ProfileUtils {
    public static int calculateText(String profileText) {
        List<DescribeModel> listB = getTextList("male");
        for (int index = 0; index < listB.size(); index++) {
            if (listB.get(index).getText().equalsIgnoreCase(profileText)) {
                return listB.get(index).getValue();
            }
        }
        return 0;
    }

    public static List<DescribeModel> getTextList(String gender) {
        if (gender.equalsIgnoreCase("male") && gender != null) {
            List<DescribeModel> profiles = new ArrayList<>();
            profiles.add(new DescribeModel(1, "Student", "#2196f3", "@drawable/student"));
            profiles.add(new DescribeModel(2, "Professional", "#795548", "@drawable/professional"));
            profiles.add(new DescribeModel(5, "Self Employed", "#795548", "@drawable/self_employed"));
            profiles.add(new DescribeModel(4, "Retired", "#e91e63", "@drawable/retired"));
            return profiles;
        }
        List<DescribeModel> list = new ArrayList<>();
        list.add(new DescribeModel(1, "Student", "#2196f3", "@drawable/female_student"));
        list.add(new DescribeModel(2, "Professional", "#795548", "@drawable/female_professional"));
        list.add(new DescribeModel(5, "Self Employed", "#795548", "@drawable/female_selfemployed"));
        list.add(new DescribeModel(3, "Housewife", "#33691e", "@drawable/housewife"));
        list.add(new DescribeModel(4, "Retired", "#e91e63", "@drawable/female_retired"));
        return list;
    }

    public static String formatValue(int userValue, String userGender) {
        List<DescribeModel> listB = getTextList(userGender);
        for (int index = 0; index < listB.size(); index++) {
            if (listB.get(index).getValue() == userValue) {
                return listB.get(index).getText();
            }
        }
        return "";
    }
}
