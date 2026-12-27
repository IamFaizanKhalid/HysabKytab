package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.database.Hkb_reminder;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentAddReminder;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.utilities.AlarmUtils;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.viewholders.ActivitiesItemHolder;
import com.orm.SugarRecord;
import java.util.List;

public class ReminderAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    private final int[] reminderValueArray;


    private final Context reminderContext;


    private List<Hkb_reminder> reminderList;



    public ReminderAdapter(List<Hkb_reminder> list, Context context, int[] valuearray) {
        this.reminderList = list;
        this.reminderContext = context;
        this.reminderValueArray = valuearray;
    }


    public void showReminderOptionsMenu(ImageView imageView, Hkb_reminder hkb_reminder, PrefManager prefManager) {
        PopupMenu popupMenu = new PopupMenu(this.reminderContext, imageView);
        popupMenu.getMenuInflater().inflate(R.menu.menu_more_reminder, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(menuItem -> {
            if (menuItem.getItemId() != R.id.edit) {
                this.reminderList.remove(hkb_reminder);
                hkb_reminder.delete();
                notifyDataSetChanged();
                if (prefManager.getBooleanPreference("hasUpdate").equals("true")) {
                    prefManager.setBooleanPreference("hasUpdate", false);
                } else {
                    prefManager.setBooleanPreference("hasUpdate", true);
                }
            } else if (hkb_reminder.getFlex1().equalsIgnoreCase("false")) {
                Bundle bundle = new Bundle();
                bundle.putLong("reminder_id", hkb_reminder.getId().longValue());
                FragmentAddReminder fragmentAddReminder = new FragmentAddReminder();
                fragmentAddReminder.setArguments(bundle);
                BaseActivity.pushFragment(fragmentAddReminder);
            }
            return true;
        });
        popupMenu.show();
    }

    @Override
    public int getItemCount() {
        return this.reminderList.size();
    }

    @Override
    public int getItemViewType(int position) {
        return this.reminderList.get(position).getVchtype() != null ? 1 : 0;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder bindViewHolder, int bindValue) {
        PrefManager prefManager = new PrefManager(this.reminderContext);
        ActivitiesItemHolder activitiesItemHolder = (ActivitiesItemHolder) bindViewHolder;
        Hkb_reminder hkb_reminder = this.reminderList.get(bindValue);
        Hkb_category hkb_category = (Hkb_category) SugarRecord.findById(Hkb_category.class, Long.valueOf(hkb_reminder.getCategoryid()));
        activitiesItemHolder.amountTextView.setText(FormatUtils.formatAmount(hkb_reminder.getAmount(), prefManager.getFormatLimit().intValue(), true));
        if (hkb_reminder.getAmount() < 0.0d) {
            activitiesItemHolder.imageView.setVisibility(View.INVISIBLE);
            activitiesItemHolder.amountTextView.setTextColor(-65536);
        }
        if (hkb_reminder.getAmount() == 0.0d) {
            activitiesItemHolder.imageView.setVisibility(View.VISIBLE);
            activitiesItemHolder.amountTextView.setVisibility(View.INVISIBLE);
        }
        activitiesItemHolder.dayTextView.setText(String.valueOf(hkb_reminder.getRmday()));
        activitiesItemHolder.dateTextView.setText(DateUtils.getMonthAbbreviation(hkb_reminder.getRmmonth(), "DEFAULT"));
        activitiesItemHolder.categoryNameTextView.setText(hkb_reminder.getTitle());
        if (hkb_category != null) {
            activitiesItemHolder.descriptionTextView.setText(hkb_category.getTitile());
        }
        activitiesItemHolder.yearTextView.setText(String.valueOf(hkb_reminder.getRmyear()));
        activitiesItemHolder.yearTextView.setVisibility(View.VISIBLE);
        activitiesItemHolder.pkrTextView.setVisibility(View.INVISIBLE);
        activitiesItemHolder.relativeLayout.setBackgroundColor(this.reminderValueArray[bindValue]);
        if (!hkb_reminder.getRecurring().equals("")) {
            activitiesItemHolder.pkrTextView.setVisibility(View.VISIBLE);
            activitiesItemHolder.pkrTextView.setText(DateUtils.formatTime12Hour(hkb_reminder.getTime()));
            activitiesItemHolder.descriptionTextView.setText(hkb_reminder.getRecurring());
            if (hkb_reminder.getRecurring().equalsIgnoreCase("weekly")) {
                activitiesItemHolder.descriptionTextView.setText("Repeat Every " + Utils.getTexts()[AlarmUtils.createCalendarFromText(hkb_reminder.getDate(), hkb_reminder.getTime()).get(7) - 1]);
            } else if (hkb_reminder.getRecurring().equalsIgnoreCase("monthly")) {
                activitiesItemHolder.descriptionTextView.setText("Repeat every month on " + DateUtils.addOrdinalSuffix(AlarmUtils.createCalendarFromText(hkb_reminder.getDate(), hkb_reminder.getTime()).get(5)));
            }
        }
        activitiesItemHolder.activitiesView.setOnClickListener(clickedView -> {
            if (hkb_reminder.getRecurring().equalsIgnoreCase("false")) {
                Bundle bundle = new Bundle();
                bundle.putLong("reminder_id", hkb_reminder.getId().longValue());
                FragmentAddReminder fragmentAddReminder = new FragmentAddReminder();
                fragmentAddReminder.setArguments(bundle);
                BaseActivity.pushFragment(fragmentAddReminder);
            }
        });
        activitiesItemHolder.imageView.setOnClickListener(clickedView -> showReminderOptionsMenu(activitiesItemHolder.imageView, hkb_reminder, prefManager));
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int reminderValue) {
        return new ActivitiesItemHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_reminder_tranfer, viewGroup, false));
    }
}
