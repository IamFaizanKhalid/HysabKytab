package com.iamfaizankhalid.hysabkytab.helper;

import android.app.Activity;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import com.google.android.material.tabs.TabLayout;
import com.iamfaizankhalid.hysabkytab.R;

public class ToolbarController {

    public static ImageView imageView;

    public static ImageView rightImageView;

    public static ImageView middleImageView;

    private static RelativeLayout relativeLayout;

    private static TextView textView;

    private static RelativeLayout toolbarRelativeLayout;
    private static TabLayout tabLayout;
    private static CardView cardView;

    public static void setTitle(String partnerResponseTitle) {
        textView.setText(partnerResponseTitle);
    }

    public static TabLayout getBottomTabLayout(Activity activity) {
        View bottomBar = activity.findViewById(R.id.ll_tab_layout);
        if (bottomBar != null) {
            return (TabLayout) bottomBar.findViewById(R.id.tab_layout);
        }
        return (TabLayout) activity.findViewById(R.id.tab_layout);
    }

    public static void configureToolbar(Activity activity, String toolbarControllerText) {
        imageView = (ImageView) activity.findViewById(R.id.icon_left);
        rightImageView = (ImageView) activity.findViewById(R.id.icon_right);
        middleImageView = (ImageView) activity.findViewById(R.id.icon_middle);
        relativeLayout = (RelativeLayout) activity.findViewById(R.id.toggle_button);
        textView = (TextView) activity.findViewById(R.id.toolbar_title);
        toolbarRelativeLayout = (RelativeLayout) activity.findViewById(R.id.toolbar);
        cardView = (CardView) activity.findViewById(R.id.btn_add);
        tabLayout = getBottomTabLayout(activity);

        ToolbarStyle style = ToolbarStyles.forKey(toolbarControllerText);
        if (style != null) {
            applyStyle(activity, style);
        }
    }

    private static void applyStyle(Activity activity, ToolbarStyle style) {
        imageView.setVisibility(style.leftVisibility);
        imageView.setImageResource(style.leftIcon);

        rightImageView.setVisibility(style.rightVisibility);
        rightImageView.setImageResource(style.rightIcon);

        middleImageView.setVisibility(style.middleVisibility);
        middleImageView.setImageResource(style.middleIcon);

        relativeLayout.setVisibility(style.toggleVisibility);

        textView.setVisibility(style.titleVisibility);
        textView.setText(style.title);

        toolbarRelativeLayout.setVisibility(style.barVisibility);
        if (style.backgroundDrawable != 0) {
            toolbarRelativeLayout.setBackground(ContextCompat.getDrawable(activity, style.backgroundDrawable));
        } else {
            toolbarRelativeLayout.setBackgroundColor(ContextCompat.getColor(activity, style.backgroundColor));
        }

        textView.setTextColor(style.titleColor);

        if (style.rightColorFilterEnabled) {
            rightImageView.setColorFilter(
                    ContextCompat.getColor(activity, style.rightColorFilterColor),
                    style.rightColorFilterMode);
        }
        if (style.leftColorFilterEnabled) {
            imageView.setColorFilter(
                    ContextCompat.getColor(activity, style.leftColorFilterColor),
                    style.leftColorFilterMode);
        }

        tabLayout.setVisibility(style.tabVisibility);
        cardView.setVisibility(style.cardVisibility);
    }
}
