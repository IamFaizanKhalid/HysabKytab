package com.iamfaizankhalid.hysabkytab.listeners;

import com.iamfaizankhalid.hysabkytab.database.Hkb_goal;

public interface SavingItemClickListener {
    void setGoal(Hkb_goal hkb_goal);

    void onSavingGoalAction(Hkb_goal hkb_goal);
}
