package com.iamfaizankhalid.hysabkytab.activity;

import android.app.Activity;
import android.view.Menu;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.models.partner.PartnersResponse;
import java.util.List;

class MainDrawerToggle extends ActionBarDrawerToggle {

    private final NavigationView navView;
    private final List<PartnersResponse> partnersResponseList;

    MainDrawerToggle(
            Activity activity,
            DrawerLayout drawerLayout,
            Toolbar toolbar,
            NavigationView navView,
            List<PartnersResponse> partnersResponseList) {
        super(activity, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        this.navView = navView;
        this.partnersResponseList = partnersResponseList;
    }


    @Override
    public void onDrawerClosed(android.view.View drawerView) {
        super.onDrawerClosed(drawerView);
        Menu menu = this.navView.getMenu();
        menu.findItem(R.id.investment).setActionView(R.layout.layout_dropdown);
        for (int index = 0; index < this.partnersResponseList.size(); index++) {
            menu.removeItem(index);
        }
    }
}
