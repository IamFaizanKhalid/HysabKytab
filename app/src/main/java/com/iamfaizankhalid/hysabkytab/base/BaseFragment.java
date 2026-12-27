package com.iamfaizankhalid.hysabkytab.base;

import androidx.fragment.app.Fragment;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;

public abstract class BaseFragment extends Fragment {
    @Override
    public void onResume() {
        super.onResume();
        int backStackEntryCount = getActivity().getSupportFragmentManager().getBackStackEntryCount();
        MainActivity.mutablelivedata.postValue(Integer.valueOf(backStackEntryCount));
    }
}
