package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.github.sundeepk.compactcalendarview.CompactCalendarView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.adapters.ReminderAdapter;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_reminder;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.orm.SugarRecord;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class FragmentReminder extends BaseFragment implements View.OnClickListener, SharedPreferences.OnSharedPreferenceChangeListener {

    private Activity activity;
    private RecyclerView recyclerView;
    private CompactCalendarView compactCalendarView;
    private TextView textView;
    private ImageView imageView;
    private ImageView nextMonthImageView;
    private TextView noReminderTextView;
    private TextView addReminderTextView;
    private int[] reminderValueArray;
    private PrefManager prefManager;
    Date reminderDate = new Date();

    class CompactCalendarViewListenerHandler implements CompactCalendarView.CompactCalendarViewListener {

        final Date compactDate;

        CompactCalendarViewListenerHandler(Date date) {
            this.compactDate = date;
        }

        @Override
        public void onDayClick(Date date) {
            if (date.compareTo(this.compactDate) > 0) {
                FragmentReminder.this.addReminderTextView.setVisibility(View.VISIBLE);
                return;
            }
            if (date.compareTo(this.compactDate) < 0) {
                FragmentReminder.this.addReminderTextView.setVisibility(View.GONE);
                return;
            }
            if (date.compareTo(this.compactDate) == 0) {
                FragmentReminder.this.addReminderTextView.setVisibility(View.VISIBLE);
            }
        }

        @Override
        public void onMonthScroll(Date date) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            FragmentReminder.this.textView.setText(String.format("%s %d", FormatUtils.formatValue(calendar.get(2)), Integer.valueOf(calendar.get(1))));
        }
    }

    private void initializeReminderScreen() {
        Calendar calendar = Calendar.getInstance();
        this.reminderValueArray = getResources().getIntArray(R.array.mdcolor_700);
        ToolbarController.configureToolbar(this.activity, "reminder_list");
        this.textView.setText(FormatUtils.formatValue(calendar.get(2)) + " " + calendar.get(1));
    }

    private void setRecyclerView(View viewInflate) {
        this.recyclerView = (RecyclerView) viewInflate.findViewById(R.id.recycler_view);
        this.compactCalendarView = (CompactCalendarView) viewInflate.findViewById(R.id.calender_view);
        this.textView = (TextView) viewInflate.findViewById(R.id.tv_month);
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_previous_month);
        this.nextMonthImageView = (ImageView) viewInflate.findViewById(R.id.iv_next_month);
        this.noReminderTextView = (TextView) viewInflate.findViewById(R.id.tv_no_reminder);
        this.addReminderTextView = (TextView) viewInflate.findViewById(R.id.btn_add_reminder);
    }

    private void setupClickListeners() {
        this.nextMonthImageView.setOnClickListener(this);
        this.imageView.setOnClickListener(this);
        this.addReminderTextView.setOnClickListener(this);
    }

    public static Date createDateFromDate(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        return calendar.getTime();
    }

    private void loadRemindersForDate() {
        this.compactCalendarView.setListener(new CompactCalendarViewListenerHandler(createDateFromDate(this.reminderDate)));
        this.compactCalendarView.displayOtherMonthDays(false);
        List<Hkb_reminder> reminders = SugarRecord.find(Hkb_reminder.class, "isexpense  = 1", new String[0]);
        for (Hkb_reminder reminder : reminders) {
            Calendar calendar = Calendar.getInstance();
            calendar.clear();
            calendar.set(Calendar.MONTH, reminder.getRmmonth());
            calendar.set(Calendar.YEAR, reminder.getRmyear());
            calendar.set(Calendar.DAY_OF_MONTH, reminder.getRmday());
            calendar.set(Calendar.HOUR_OF_DAY, reminder.getRmhours());
            calendar.set(Calendar.MINUTE, reminder.getRmminutes());
            calendar.set(Calendar.SECOND, 0);
            this.compactCalendarView.setFirstDayOfWeek(2);
            this.compactCalendarView.addEvent(new com.github.sundeepk.compactcalendarview.domain.Event(-16711936, calendar.getTimeInMillis(), "Some extra data that I want to store."));
        }
    }

    private void loadReminderList() {
        List<Hkb_reminder> listFindWithQuery = SugarRecord.findWithQuery(Hkb_reminder.class, "select * from hkbreminder where isexpense = 1 order by rmdate desc", new String[0]);
        if (listFindWithQuery.size() > 0) {
            this.recyclerView.setVisibility(View.VISIBLE);
            this.noReminderTextView.setVisibility(View.GONE);
        } else {
            this.recyclerView.setVisibility(View.GONE);
            this.noReminderTextView.setVisibility(View.VISIBLE);
        }
        ReminderAdapter reminderAdapter = new ReminderAdapter(listFindWithQuery, this.activity, this.reminderValueArray);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(this.activity));
        this.recyclerView.setAdapter(reminderAdapter);
    }

    private void showReminderHelp() {
        Utils.showReminderHelp(getActivity(), getString(R.string.reminder_help), "Reminder", new View(getContext()));
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        this.activity = (Activity) context;
    }

    @Override
    public void onClick(View clickedView) {
        switch (clickedView.getId()) {
            case R.id.btn_add_reminder:
                BaseActivity.pushFragment(new FragmentAddReminder());
                break;
            case R.id.icon_right:
                showReminderHelp();
                break;
            case R.id.iv_next_month:
                this.compactCalendarView.scrollRight();
                break;
            case R.id.iv_previous_month:
                this.compactCalendarView.scrollLeft();
                break;
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_reminder, viewGroup, false);
        setRecyclerView(viewInflate);
        initializeReminderScreen();
        setupClickListeners();
        loadReminderList();
        loadRemindersForDate();
        this.prefManager = new PrefManager(getActivity());
        return viewInflate;
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        loadReminderList();
    }

    @Override
    public void onStart() {
        super.onStart();
        this.prefManager.initializePreferences(getActivity(), this);
    }

    @Override
    public void onStop() {
        super.onStop();
        this.prefManager.registerPreferenceChangeListener(getActivity(), this);
    }
}
