package com.iamfaizankhalid.hysabkytab.helper;

import android.graphics.Color;
import android.graphics.PorterDuff;
import android.view.View;
import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.annotation.ColorRes;
import com.iamfaizankhalid.hysabkytab.R;

final class ToolbarStyle {

    final int leftVisibility;
    final int leftIcon;
    final boolean leftColorFilterEnabled;
    final int leftColorFilterColor;
    final PorterDuff.Mode leftColorFilterMode;

    final int rightVisibility;
    final int rightIcon;
    final boolean rightColorFilterEnabled;
    final int rightColorFilterColor;
    final PorterDuff.Mode rightColorFilterMode;

    final int middleVisibility;
    final int middleIcon;

    final int toggleVisibility;
    final int titleVisibility;
    final String title;
    final int titleColor;

    final int barVisibility;
    final int backgroundDrawable;
    final int backgroundColor;

    final int tabVisibility;
    final int cardVisibility;

    private ToolbarStyle(Builder builder) {
        this.leftVisibility = builder.leftVisibility;
        this.leftIcon = builder.leftIcon;
        this.leftColorFilterEnabled = builder.leftColorFilterEnabled;
        this.leftColorFilterColor = builder.leftColorFilterColor;
        this.leftColorFilterMode = builder.leftColorFilterMode;

        this.rightVisibility = builder.rightVisibility;
        this.rightIcon = builder.rightIcon;
        this.rightColorFilterEnabled = builder.rightColorFilterEnabled;
        this.rightColorFilterColor = builder.rightColorFilterColor;
        this.rightColorFilterMode = builder.rightColorFilterMode;

        this.middleVisibility = builder.middleVisibility;
        this.middleIcon = builder.middleIcon;

        this.toggleVisibility = builder.toggleVisibility;
        this.titleVisibility = builder.titleVisibility;
        this.title = builder.title;
        this.titleColor = builder.titleColor;

        this.barVisibility = builder.barVisibility;
        this.backgroundDrawable = builder.backgroundDrawable;
        this.backgroundColor = builder.backgroundColor;

        this.tabVisibility = builder.tabVisibility;
        this.cardVisibility = builder.cardVisibility;
    }

    static Builder builder() {
        return new Builder();
    }

    static final class Builder {
        private int leftVisibility = View.VISIBLE;
        private int leftIcon = R.drawable.md_nav_back;
        private boolean leftColorFilterEnabled = true;
        private int leftColorFilterColor = R.color.white;
        private PorterDuff.Mode leftColorFilterMode = PorterDuff.Mode.SRC_IN;

        private int rightVisibility = View.VISIBLE;
        private int rightIcon = R.drawable.ic_clear_black_24dp;
        private boolean rightColorFilterEnabled = true;
        private int rightColorFilterColor = R.color.white;
        private PorterDuff.Mode rightColorFilterMode = PorterDuff.Mode.SRC_IN;

        private int middleVisibility = View.INVISIBLE;
        private int middleIcon = R.drawable.ic_search_black_24dp;

        private int toggleVisibility = View.GONE;
        private int titleVisibility = View.VISIBLE;
        private String title = "";
        private int titleColor = Color.WHITE;

        private int barVisibility = View.VISIBLE;
        private int backgroundDrawable = R.drawable.toolbar_gradient;
        private int backgroundColor = 0;

        private int tabVisibility = View.GONE;
        private int cardVisibility = View.GONE;

        Builder leftVisibility(int visibility) {
            this.leftVisibility = visibility;
            return this;
        }

        Builder leftIcon(@DrawableRes int icon) {
            this.leftIcon = icon;
            return this;
        }

        Builder leftColorFilter(@ColorRes int color, PorterDuff.Mode mode) {
            this.leftColorFilterEnabled = true;
            this.leftColorFilterColor = color;
            this.leftColorFilterMode = mode;
            return this;
        }

        Builder noLeftColorFilter() {
            this.leftColorFilterEnabled = false;
            return this;
        }

        Builder rightVisibility(int visibility) {
            this.rightVisibility = visibility;
            return this;
        }

        Builder rightIcon(@DrawableRes int icon) {
            this.rightIcon = icon;
            return this;
        }

        Builder rightColorFilter(@ColorRes int color, PorterDuff.Mode mode) {
            this.rightColorFilterEnabled = true;
            this.rightColorFilterColor = color;
            this.rightColorFilterMode = mode;
            return this;
        }

        Builder middleVisibility(int visibility) {
            this.middleVisibility = visibility;
            return this;
        }

        Builder middleIcon(@DrawableRes int icon) {
            this.middleIcon = icon;
            return this;
        }

        Builder titleVisibility(int visibility) {
            this.titleVisibility = visibility;
            return this;
        }

        Builder title(String title) {
            this.title = title;
            return this;
        }

        Builder titleColor(@ColorInt int color) {
            this.titleColor = color;
            return this;
        }

        Builder barVisibility(int visibility) {
            this.barVisibility = visibility;
            return this;
        }

        Builder backgroundColor(@ColorRes int color) {
            this.backgroundColor = color;
            this.backgroundDrawable = 0;
            return this;
        }

        Builder backgroundDrawable(@DrawableRes int drawable) {
            this.backgroundDrawable = drawable;
            this.backgroundColor = 0;
            return this;
        }

        Builder tabVisibility(int visibility) {
            this.tabVisibility = visibility;
            return this;
        }

        Builder cardVisibility(int visibility) {
            this.cardVisibility = visibility;
            return this;
        }

        ToolbarStyle build() {
            return new ToolbarStyle(this);
        }
    }
}
