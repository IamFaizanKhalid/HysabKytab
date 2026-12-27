package com.iamfaizankhalid.hysabkytab.helper;

import android.graphics.Color;
import android.graphics.PorterDuff;
import android.view.View;
import com.iamfaizankhalid.hysabkytab.R;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

final class ToolbarStyles {

    private static final Map<String, ToolbarStyle> STYLES = createStyles();

    private ToolbarStyles() {
    }

    static ToolbarStyle forKey(String key) {
        return STYLES.get(key);
    }

    private static Map<String, ToolbarStyle> createStyles() {
        Map<String, ToolbarStyle> styles = new HashMap<>();
        styles.put("edit_budget", ToolbarStyle.builder()
                .leftVisibility(View.INVISIBLE)
                .leftIcon(R.drawable.ic_menu_black_24dp)
                .title("Edit Budget")
                .backgroundColor(R.color.colorPrimaryDark)
                .build());
        styles.put("choose_option", ToolbarStyle.builder()
                .rightVisibility(View.INVISIBLE)
                .rightIcon(R.drawable.ic_more_vert_white_24dp)
                .rightColorFilter(R.color.white, PorterDuff.Mode.MULTIPLY)
                .title("Choose Category")
                .backgroundColor(R.color.colorPrimaryDark)
                .build());
        styles.put("create_budget", ToolbarStyle.builder()
                .leftVisibility(View.INVISIBLE)
                .leftIcon(R.drawable.ic_menu_black_24dp)
                .title("Create Budget")
                .backgroundColor(R.color.colorPrimaryDark)
                .build());
        styles.put("history", ToolbarStyle.builder()
                .rightIcon(R.drawable.export)
                .middleVisibility(View.VISIBLE)
                .title("History")
                .build());
        styles.put("saving_goal_detail", ToolbarStyle.builder()
                .leftIcon(R.drawable.hamburger)
                .rightVisibility(View.INVISIBLE)
                .rightIcon(R.drawable.ic_search_white_24dp)
                .title("Saving Goals")
                .tabVisibility(View.VISIBLE)
                .cardVisibility(View.VISIBLE)
                .build());
        styles.put("dashboard", ToolbarStyle.builder()
                .leftIcon(R.drawable.hamburger)
                .rightVisibility(View.INVISIBLE)
                .rightIcon(R.drawable.ic_search_black_24dp)
                .title("Hysab Kytab")
                .tabVisibility(View.VISIBLE)
                .cardVisibility(View.VISIBLE)
                .build());
        styles.put("add_transaction", ToolbarStyle.builder()
                .leftVisibility(View.INVISIBLE)
                .leftIcon(R.drawable.ic_menu_black_24dp)
                .noLeftColorFilter()
                .title("Add Transaction")
                .build());
        styles.put("about", ToolbarStyle.builder()
                .rightIcon(R.drawable.ic_search_white_24dp)
                .title("About")
                .build());
        styles.put("saving_goal_transactions", ToolbarStyle.builder()
                .rightVisibility(View.INVISIBLE)
                .rightIcon(R.drawable.ic_search_white_24dp)
                .title("Goal: Honda City")
                .build());
        styles.put("manage_categories", ToolbarStyle.builder()
                .rightVisibility(View.INVISIBLE)
                .rightIcon(R.drawable.ic_notifications_none_black_24dp)
                .title("Manage Categories")
                .build());
        styles.put("transaction_detail_editable", ToolbarStyle.builder()
                .rightIcon(R.drawable.ic_delete_white_24dp)
                .middleVisibility(View.VISIBLE)
                .middleIcon(R.drawable.ic_mode_edit_black_24dp)
                .title("Detail")
                .build());
        styles.put("settings", ToolbarStyle.builder()
                .rightVisibility(View.INVISIBLE)
                .rightIcon(R.drawable.ic_notifications_none_black_24dp)
                .title("Settings")
                .build());
        styles.put("edit_profile", ToolbarStyle.builder()
                .rightIcon(R.drawable.ic_mode_edit_black_24dp)
                .title("Edit Profile")
                .build());
        styles.put("all_accounts", ToolbarStyle.builder()
                .rightVisibility(View.INVISIBLE)
                .rightIcon(R.drawable.ic_notifications_none_black_24dp)
                .title("All Accounts")
                .build());
        styles.put("delete_account", ToolbarStyle.builder()
                .rightVisibility(View.GONE)
                .rightIcon(R.drawable.ic_mode_edit_black_24dp)
                .build());
        styles.put("add_saving_goal", ToolbarStyle.builder()
                .leftVisibility(View.INVISIBLE)
                .title("Add Goal")
                .backgroundColor(R.color.colorPrimaryDark)
                .build());
        styles.put("add_saving_transaction", ToolbarStyle.builder()
                .leftVisibility(View.INVISIBLE)
                .leftColorFilter(R.color.hk_black, PorterDuff.Mode.SRC_IN)
                .rightColorFilter(R.color.hk_black, PorterDuff.Mode.MULTIPLY)
                .title("Add Saving Transaction")
                .titleColor(Color.BLACK)
                .backgroundColor(R.color.background_color)
                .build());
        styles.put("budget", ToolbarStyle.builder()
                .rightVisibility(View.INVISIBLE)
                .rightIcon(R.drawable.ic_notifications_none_black_24dp)
                .title("Budget")
                .build());
        styles.put("category_expense_breakdown", ToolbarStyle.builder()
                .rightVisibility(View.INVISIBLE)
                .rightIcon(R.drawable.export)
                .title("Breakdown")
                .build());
        styles.put("add_account", ToolbarStyle.builder()
                .leftVisibility(View.INVISIBLE)
                .leftColorFilter(R.color.hk_black, PorterDuff.Mode.SRC_IN)
                .rightColorFilter(R.color.hk_black, PorterDuff.Mode.MULTIPLY)
                .title("Add Account")
                .titleColor(Color.BLACK)
                .backgroundColor(R.color.background_color)
                .build());
        styles.put("backup_restore", ToolbarStyle.builder()
                .rightVisibility(View.INVISIBLE)
                .rightIcon(R.drawable.ic_notifications_none_black_24dp)
                .title("Backup")
                .build());
        styles.put("travel_mode", ToolbarStyle.builder()
                .rightVisibility(View.INVISIBLE)
                .rightIcon(R.drawable.ic_notifications_none_black_24dp)
                .title("Travel Mode")
                .build());
        styles.put("charts_and_reports", ToolbarStyle.builder()
                .leftIcon(R.drawable.hamburger)
                .rightVisibility(View.INVISIBLE)
                .rightIcon(R.drawable.ic_notifications_none_black_24dp)
                .title("Charts & Reports")
                .tabVisibility(View.VISIBLE)
                .cardVisibility(View.VISIBLE)
                .build());
        styles.put("reminder_list", ToolbarStyle.builder()
                .rightVisibility(View.GONE)
                .rightIcon(R.drawable.ic_notifications_none_black_24dp)
                .title("Reminder")
                .build());
        styles.put("add_reminder", ToolbarStyle.builder()
                .leftVisibility(View.INVISIBLE)
                .title("Add Reminder")
                .backgroundColor(R.color.colorPrimaryDark)
                .build());
        styles.put("in_app_notification", ToolbarStyle.builder()
                .leftVisibility(View.INVISIBLE)
                .leftColorFilter(R.color.hk_black, PorterDuff.Mode.SRC_IN)
                .rightColorFilter(R.color.hk_black, PorterDuff.Mode.MULTIPLY)
                .titleColor(Color.BLACK)
                .backgroundColor(R.color.background_color)
                .build());
        styles.put("events", ToolbarStyle.builder()
                .rightVisibility(View.INVISIBLE)
                .rightIcon(R.drawable.ic_notifications_none_black_24dp)
                .title("Events")
                .build());
        styles.put("add_event", ToolbarStyle.builder()
                .leftVisibility(View.INVISIBLE)
                .leftColorFilter(R.color.hk_black, PorterDuff.Mode.SRC_IN)
                .rightColorFilter(R.color.hk_black, PorterDuff.Mode.MULTIPLY)
                .title("Add Event")
                .titleColor(Color.BLACK)
                .backgroundColor(R.color.background_color)
                .build());
        styles.put("event_learn_more", ToolbarStyle.builder()
                .leftVisibility(View.INVISIBLE)
                .leftColorFilter(R.color.hk_black, PorterDuff.Mode.SRC_IN)
                .rightColorFilter(R.color.hk_black, PorterDuff.Mode.MULTIPLY)
                .title("Events")
                .titleColor(Color.BLACK)
                .backgroundColor(R.color.background_color)
                .build());
        styles.put("opening_balance", ToolbarStyle.builder()
                .leftVisibility(View.INVISIBLE)
                .leftColorFilter(R.color.hk_black, PorterDuff.Mode.SRC_IN)
                .rightColorFilter(R.color.hk_black, PorterDuff.Mode.MULTIPLY)
                .title("Cash Account")
                .titleColor(Color.BLACK)
                .backgroundColor(R.color.background_color)
                .build());
        styles.put("add_person", ToolbarStyle.builder()
                .leftVisibility(View.INVISIBLE)
                .leftColorFilter(R.color.hk_black, PorterDuff.Mode.SRC_IN)
                .rightColorFilter(R.color.hk_black, PorterDuff.Mode.MULTIPLY)
                .title("Add Person")
                .titleColor(Color.BLACK)
                .backgroundColor(R.color.background_color)
                .build());
        styles.put("choose_currency", ToolbarStyle.builder()
                .leftVisibility(View.INVISIBLE)
                .leftColorFilter(R.color.hk_black, PorterDuff.Mode.SRC_IN)
                .rightColorFilter(R.color.hk_black, PorterDuff.Mode.MULTIPLY)
                .title("Choose Currency")
                .titleColor(Color.BLACK)
                .backgroundColor(R.color.background_color)
                .build());
        styles.put("choose_bank", ToolbarStyle.builder()
                .leftVisibility(View.INVISIBLE)
                .leftColorFilter(R.color.hk_black, PorterDuff.Mode.SRC_IN)
                .rightColorFilter(R.color.hk_black, PorterDuff.Mode.MULTIPLY)
                .title("Choose Bank")
                .titleColor(Color.BLACK)
                .backgroundColor(R.color.background_color)
                .build());
        styles.put("money_dashboard", ToolbarStyle.builder()
                .leftIcon(R.drawable.hamburger)
                .rightIcon(R.drawable.ic_search_white_24dp)
                .title("Money")
                .tabVisibility(View.VISIBLE)
                .cardVisibility(View.VISIBLE)
                .build());
        styles.put("savings_goals_info", ToolbarStyle.builder()
                .leftVisibility(View.INVISIBLE)
                .leftColorFilter(R.color.hk_black, PorterDuff.Mode.SRC_IN)
                .rightColorFilter(R.color.hk_black, PorterDuff.Mode.MULTIPLY)
                .title("Savings Goals")
                .titleColor(Color.BLACK)
                .backgroundColor(R.color.background_color)
                .build());
        styles.put("event_transactions", ToolbarStyle.builder()
                .rightVisibility(View.INVISIBLE)
                .rightIcon(R.drawable.ic_search_white_24dp)
                .title("Dubai Trip")
                .build());
        styles.put("transaction_detail_view", ToolbarStyle.builder()
                .title("Detail")
                .build());
        styles.put("apply_filter", ToolbarStyle.builder()
                .leftVisibility(View.INVISIBLE)
                .leftColorFilter(R.color.hk_black, PorterDuff.Mode.SRC_IN)
                .rightIcon(R.drawable.clear_all)
                .rightColorFilter(R.color.colorPrimaryDark, PorterDuff.Mode.MULTIPLY)
                .title("Apply Filter")
                .titleColor(Color.BLACK)
                .backgroundColor(R.color.background_color)
                .build());
        styles.put("flyers", ToolbarStyle.builder()
                .rightIcon(R.drawable.wishlist)
                .middleVisibility(View.VISIBLE)
                .title("Flyers")
                .build());
        styles.put("wishlist", ToolbarStyle.builder()
                .rightVisibility(View.INVISIBLE)
                .rightIcon(R.drawable.ic_search_white_24dp)
                .title("My Wishlist")
                .build());
        styles.put("deal_detail", ToolbarStyle.builder()
                .rightIcon(R.drawable.wishlist)
                .middleVisibility(View.VISIBLE)
                .title("Deals")
                .build());
        styles.put("overview_search", ToolbarStyle.builder()
                .leftIcon(R.drawable.ic_menu_black_24dp)
                .rightIcon(R.drawable.ic_search_white_24dp)
                .title("Overview")
                .barVisibility(View.GONE)
                .build());
        styles.put("choose_brand", ToolbarStyle.builder()
                .leftVisibility(View.INVISIBLE)
                .leftColorFilter(R.color.hk_black, PorterDuff.Mode.SRC_IN)
                .rightColorFilter(R.color.hk_black, PorterDuff.Mode.MULTIPLY)
                .title("Choose Brand")
                .titleColor(Color.BLACK)
                .backgroundColor(R.color.background_color)
                .build());
        styles.put("all_deals", ToolbarStyle.builder()
                .rightIcon(R.drawable.ic_search_white_24dp)
                .title("All Deals")
                .build());
        styles.put("all_flyers", ToolbarStyle.builder()
                .rightIcon(R.drawable.ic_search_white_24dp)
                .title("All Flyer")
                .build());
        styles.put("flyer_details", ToolbarStyle.builder()
                .rightIcon(R.drawable.ic_search_white_24dp)
                .title("All Flyer")
                .build());
        styles.put("flyer_deal", ToolbarStyle.builder()
                .rightIcon(R.drawable.wishlist)
                .title("All Deals")
                .build());
        styles.put("add_category", ToolbarStyle.builder()
                .rightVisibility(View.INVISIBLE)
                .rightIcon(R.drawable.ic_notifications_none_black_24dp)
                .title("Add Category")
                .build());
        styles.put("places", ToolbarStyle.builder()
                .title("Places")
                .build());
        styles.put("transaction_detail_read_only", ToolbarStyle.builder()
                .rightVisibility(View.INVISIBLE)
                .title("Detail")
                .build());
        styles.put("nit_details", ToolbarStyle.builder()
                .rightVisibility(View.INVISIBLE)
                .rightIcon(R.drawable.ic_notifications_none_black_24dp)
                .title("Nit")
                .build());
        return Collections.unmodifiableMap(styles);
    }
}
