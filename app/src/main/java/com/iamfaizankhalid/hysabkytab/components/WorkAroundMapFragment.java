package com.iamfaizankhalid.hysabkytab.components;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.fragment.app.Fragment;
import com.iamfaizankhalid.hysabkytab.R;

/* Local placeholder fragment retained for source compatibility. */
public class WorkAroundMapFragment extends Fragment {
    private Callback workCallback;

    public interface Callback {
        void onMapTouchInteraction();
    }

    public class MapFrameLayout extends FrameLayout {
        public MapFrameLayout(Context context) {
            super(context);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent motionEvent) {
            int action = motionEvent.getAction();
            if ((action == 0 || action == 1) && WorkAroundMapFragment.this.workCallback != null) {
                WorkAroundMapFragment.this.workCallback.onMapTouchInteraction();
            }
            return super.dispatchTouchEvent(motionEvent);
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        MapFrameLayout mapFrameLayout = new MapFrameLayout(requireContext());
        mapFrameLayout.setBackgroundColor(getResources().getColor(R.color.transparent));
        return mapFrameLayout;
    }
}
