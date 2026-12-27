package com.iamfaizankhalid.hysabkytab.utilities;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public final class DateUtils {

    private DateUtils() {
    }

    public static int calculateText(String dob) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy");
        Calendar calendar = Calendar.getInstance();
        int utilsValue = 1;
        try {
            calendar.setTime(simpleDateFormat.parse(dob));
            utilsValue = calendar.get(5);
            return utilsValue;
        } catch (ParseException exception) {
            exception.printStackTrace();
            return utilsValue;
        }
    }

    public static int getDayFromTimestamp(String dob) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar calendar = Calendar.getInstance();
        int utilsValue = 1;
        try {
            calendar.setTime(simpleDateFormat.parse(dob));
            utilsValue = calendar.get(5);
            return utilsValue;
        } catch (ParseException exception) {
            exception.printStackTrace();
            return utilsValue;
        }
    }

    public static int getMonthFromDate(String dob) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy");
        Calendar calendar = Calendar.getInstance();
        int utilsValue = 8;
        try {
            calendar.setTime(simpleDateFormat.parse(dob));
            utilsValue = calendar.get(2);
            return utilsValue;
        } catch (ParseException exception) {
            exception.printStackTrace();
            return utilsValue;
        }
    }

    public static int getMonthFromTimestamp(String dob) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar calendar = Calendar.getInstance();
        int utilsValue = 8;
        try {
            calendar.setTime(simpleDateFormat.parse(dob));
            utilsValue = calendar.get(2);
            return utilsValue;
        } catch (ParseException exception) {
            exception.printStackTrace();
            return utilsValue;
        }
    }

    public static String getMonthAbbreviation(int rmmonth, String defaultValue) {
        int utilsValue = Calendar.getInstance().get(2);
        defaultValue.hashCode();
        switch (defaultValue) {
            case "DEFAULT":
                String[] textarray = {"JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"};
                if (rmmonth >= 0 && rmmonth <= 11) {
                    return textarray[rmmonth];
                }
                return "wrong";
            case "HALF_YEARLY":
                return utilsValue < 7 ? new String[]{"JAN", "FEB", "MAR", "APR", "MAY", "JUN"}[rmmonth] : new String[]{"JUL", "AUG", "SEP", "OCT", "NOV", "DEC"}[rmmonth];
            case "QUARTERLY":
                if (utilsValue >= 0 && utilsValue < 3) {
                    return new String[]{"JAN", "FEB", "MAR"}[rmmonth];
                }
                if (utilsValue > 2 && utilsValue < 6) {
                    return new String[]{"APR", "MAY", "JUN"}[rmmonth];
                }
                if (utilsValue > 5 && utilsValue < 9) {
                    return new String[]{"JUL", "AUG", "SEP"}[rmmonth];
                }
                if (utilsValue > 8 && utilsValue <= 11) {
                    return new String[]{"OCT", "NOV", "DEC"}[rmmonth];
                }
                return "wrong";
            default:
                return "wrong";
        }
    }

    public static int getYearFromDate(String dob) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy");
        Calendar calendar = Calendar.getInstance();
        int utilsValue = 2017;
        try {
            calendar.setTime(simpleDateFormat.parse(dob));
            utilsValue = calendar.get(1);
            return utilsValue;
        } catch (ParseException exception) {
            exception.printStackTrace();
            return utilsValue;
        }
    }

    public static Date createDateFromText(String startDate) {
        try {
            return new SimpleDateFormat("dd/MM/yyyy").parse(startDate);
        } catch (Exception unused) {
            return getDate();
        }
    }

    public static int getYearFromTimestamp(String dob) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar calendar = Calendar.getInstance();
        int utilsValue = 2017;
        try {
            calendar.setTime(simpleDateFormat.parse(dob));
            utilsValue = calendar.get(1);
            return utilsValue;
        } catch (ParseException exception) {
            exception.printStackTrace();
            return utilsValue;
        }
    }

    public static String formatDate(Date date) {
        return new SimpleDateFormat("yyyy-M-dd HH-mm-ss").format(date);
    }

    public static boolean checkDate(Date date, Date startDate, Date endDate) {
        return (date.before(startDate) || date.after(endDate)) ? false : true;
    }

    public static String formatDateDayMonthYear(Date date) {
        return new SimpleDateFormat("dd/MM/yyyy").format(date);
    }

    public static String addOrdinalSuffix(int utilsValue) {
        String[] textarray = {"th", "st", "nd", "rd", "th", "th", "th", "th", "th", "th"};
        switch (utilsValue % 100) {
            case 11:
            case 12:
            case 13:
                return utilsValue + "th";
            default:
                return utilsValue + textarray[utilsValue % 10];
        }
    }

    public static String formatTimestampForDisplay(String utilsText) {
        Date date;
        try {
            date = new SimpleDateFormat("yyyy-M-dd HH-mm-ss").parse(utilsText);
        } catch (ParseException exception) {
            exception.printStackTrace();
            date = null;
        }
        return new SimpleDateFormat("dd-MMM-yyyy hh:mm a").format(date);
    }

    public static String formatDateFromTimestamp(String dob) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String utilsText = "";
        try {
            utilsText = new SimpleDateFormat("dd MMM yyyy").format(simpleDateFormat.parse(dob));
            return utilsText;
        } catch (Exception unused) {
            return utilsText;
        }
    }

    public static String formatDateToDayMonthYear(String vchDate) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy");
        String utilsText = "";
        try {
            utilsText = new SimpleDateFormat("dd MMM yyyy").format(simpleDateFormat.parse(vchDate));
            return utilsText;
        } catch (Exception unused) {
            return utilsText;
        }
    }

    public static String formatDateToDayMonthWeekday(String vchDate) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy");
        String utilsText = "";
        try {
            utilsText = new SimpleDateFormat("dd MMM, EEE").format(simpleDateFormat.parse(vchDate));
            return utilsText;
        } catch (Exception unused) {
            return utilsText;
        }
    }

    public static String formatTime12Hour(String rmtime) {
        Date date;
        try {
            date = new SimpleDateFormat("HH:mm").parse(rmtime);
        } catch (ParseException exception) {
            exception.printStackTrace();
            date = null;
        }
        return new SimpleDateFormat("hh:mm a").format(date);
    }

public static Date getDate() {
        return Calendar.getInstance().getTime();
    }

    public static String parseDateByMode(String travelModeText, String travelText, int utilsValue) {
        Date date = null;
        SimpleDateFormat simpleDateFormat = utilsValue == 1 ? new SimpleDateFormat("yyyy-M-dd HH:mm:ss") : new SimpleDateFormat("dd/M/yyyy");
        Date utilsDate = null;
        try {
            date = simpleDateFormat.parse(travelModeText);
        } catch (ParseException exception) {
            exception.printStackTrace();
        }
        try {
            utilsDate = simpleDateFormat.parse(travelText);
        } catch (ParseException exceptionParseException) {
            exceptionParseException.printStackTrace();
        }
        if (date == null || utilsDate == null) {
            return "";
        }
        long time = date.getTime() - utilsDate.getTime();
        long parseValue = time / 86400000;
        long remainingMillisAfterDays = time % 86400000;
        long hours = remainingMillisAfterDays / 3600000;
        long remainingMillisAfterHours = remainingMillisAfterDays % 3600000;
        long minutes = remainingMillisAfterHours / 60000;
        if (parseValue != 0) {
            if (utilsValue != 1) {
                return "" + parseValue;
            }
            return "" + parseValue + " day(s) ago";
        }
        if (hours != 0) {
            return "" + hours + " hr(s) ago";
        }
        if (minutes == 0 || minutes <= 3) {
            return "Just Now";
        }
        return "" + minutes + " mins ago";
    }

    public static long currentTimeMillis() {
        return System.currentTimeMillis();
    }

    public static String formatText(String utilsText, String createdOn, int utilsValue) {
        Date date = null;
        SimpleDateFormat simpleDateFormat = utilsValue == 1 ? new SimpleDateFormat("yyyy-M-dd HH-mm-ss") : new SimpleDateFormat("dd/M/yyyy");
        Date utilsDate = null;
        try {
            date = simpleDateFormat.parse(utilsText);
        } catch (ParseException exception) {
            exception.printStackTrace();
        }
        try {
            utilsDate = simpleDateFormat.parse(createdOn);
        } catch (ParseException exceptionParseException) {
            exceptionParseException.printStackTrace();
        }
        if (date == null || utilsDate == null) {
            return "";
        }
        long time = date.getTime() - utilsDate.getTime();
        long days = time / 86400000;
        long remainingMillisAfterDays = time % 86400000;
        long hours = remainingMillisAfterDays / 3600000;
        long remainingMillisAfterHours = remainingMillisAfterDays % 3600000;
        long minutes = remainingMillisAfterHours / 60000;
        if (days != 0) {
            if (utilsValue == 1) {
                return "" + days + " day(s) ";
            }
            return "" + days + " day(s) ";
        }
        if (hours != 0) {
            return "" + hours + " hr(s) ";
        }
        if (minutes == 0 || minutes <= 3) {
            return "Just Now";
        }
        return "" + minutes + " mins ";
    }
}
