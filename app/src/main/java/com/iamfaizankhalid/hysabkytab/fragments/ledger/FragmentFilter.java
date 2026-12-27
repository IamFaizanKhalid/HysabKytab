package com.iamfaizankhalid.hysabkytab.fragments.ledger;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseFragment;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.database.Hkb_event;
import com.iamfaizankhalid.hysabkytab.helper.ToolbarController;
import com.iamfaizankhalid.hysabkytab.listeners.FilterListener;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.SnackBarUtils;
import com.orm.SugarRecord;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class FragmentFilter extends BaseFragment implements View.OnClickListener {

    private FilterListener filterListener;
    private ImageView imageView;
    private Spinner spinner;
    private Spinner categorySpinner;
    private Spinner typeSpinner;
    private EditText editText;
    private EditText amountToEditText;
    private TextView applyTextView;
    private Long categoryIdArgumentText = 0L;
    private Long accountIdArgumentText = 0L;
    private String amountFilter;
    private String filterText;
    private Spinner eventSpinner;
    private Long eventIdArgumentText;

    class ItemSelectedListener implements AdapterView.OnItemSelectedListener {

        final EventFilterAdapter selectedEventFilterAdapter;

        ItemSelectedListener(EventFilterAdapter eventFilterAdapter) {
            this.selectedEventFilterAdapter = eventFilterAdapter;
        }

        @Override
        public void onItemSelected(AdapterView<?> adapterView, View selectedView, int position, long itemId) {
            FragmentFilter.this.eventIdArgumentText = this.selectedEventFilterAdapter.getItem(position).getId();
        }

        @Override
        public void onNothingSelected(AdapterView<?> adapterView) {
        }
    }

    class CategorySelectionListener implements AdapterView.OnItemSelectedListener {

        final CategoryFilterAdapter categoryCategoryFilterAdapter;

        CategorySelectionListener(CategoryFilterAdapter categoryFilterAdapter) {
            this.categoryCategoryFilterAdapter = categoryFilterAdapter;
        }

        @Override
        public void onItemSelected(AdapterView<?> adapterView, View selectedView, int position, long itemId) {
            FragmentFilter.this.categoryIdArgumentText = this.categoryCategoryFilterAdapter.getItem(position).getId();
        }

        @Override
        public void onNothingSelected(AdapterView<?> adapterView) {
        }
    }

    class AccountSelectionListener implements AdapterView.OnItemSelectedListener {

        final AccountFilterAdapter accountAccountFilterAdapter;

        AccountSelectionListener(AccountFilterAdapter accountFilterAdapter) {
            this.accountAccountFilterAdapter = accountFilterAdapter;
        }

        @Override
        public void onItemSelected(AdapterView<?> adapterView, View selectedView, int position, long itemId) {
            FragmentFilter.this.accountIdArgumentText = this.accountAccountFilterAdapter.getItem(position).getId();
        }

        @Override
        public void onNothingSelected(AdapterView<?> adapterView) {
        }
    }

    public class AccountFilterAdapter extends ArrayAdapter<Hkb_account> {

        private final Context accountContext;
        private final List<Hkb_account> accountList;


        public AccountFilterAdapter(Context context, ArrayList<Hkb_account> arrayList) {
            super(context, R.layout.list_item_filter, R.id.tv_name, arrayList);
            this.accountContext = context;
            this.accountList = arrayList;
        }

        public int findAccountPosition(long accountFilterValue) {
            for (int index = 0; index < this.accountList.size(); index++) {
                if (accountFilterValue == this.accountList.get(index).getId().longValue()) {
                    return index;
                }
            }
            return 0;
        }

        @Override
        public View getDropDownView(int dropValue, View dropView, ViewGroup viewGroup) {
            FragmentFilter.hideSoftKeyboard(FragmentFilter.this.getActivity());
            if (dropView == null) {
                dropView = LayoutInflater.from(this.accountContext).inflate(R.layout.list_item_filter, viewGroup, false);
            }
            ((TextView) dropView.findViewById(R.id.tv_name)).setText(this.accountList.get(dropValue).getTitle());
            dropView.setOnClickListener(clickedView -> selectSpinner(FragmentFilter.this.spinner, dropValue));
            return dropView;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup viewGroup) {
            if (convertView == null) {
                convertView = LayoutInflater.from(this.accountContext).inflate(R.layout.list_item_filter, viewGroup, false);
            }
            TextView textView = (TextView) convertView.findViewById(R.id.tv_name);
            View viewFindViewById = convertView.findViewById(R.id.view);
            textView.setText(this.accountList.get(position).getTitle());
            convertView.findViewById(R.id.checkbox).setVisibility(View.GONE);
            viewFindViewById.setVisibility(View.GONE);
            return convertView;
        }
    }

    public class CategoryFilterAdapter extends ArrayAdapter<Hkb_category> {

        private final Context categoryContext;
        private final List<Hkb_category> categoryList;


        public CategoryFilterAdapter(Context context, ArrayList<Hkb_category> arrayList) {
            super(context, R.layout.list_item_filter, R.id.tv_name, arrayList);
            this.categoryContext = context;
            this.categoryList = arrayList;
        }

        public int findCategoryIndex(long categoryFilterValue) {
            for (int index = 0; index < this.categoryList.size(); index++) {
                if (categoryFilterValue == this.categoryList.get(index).getId().longValue()) {
                    return index;
                }
            }
            return 0;
        }

        @Override
        public View getDropDownView(int dropValue, View dropView, ViewGroup viewGroup) {
            FragmentFilter.hideSoftKeyboard(FragmentFilter.this.getActivity());
            if (dropView == null) {
                dropView = LayoutInflater.from(this.categoryContext).inflate(R.layout.list_item_filter, viewGroup, false);
            }
            ((TextView) dropView.findViewById(R.id.tv_name)).setText(this.categoryList.get(dropValue).getTitile());
            dropView.setOnClickListener(clickedView -> selectSpinner(FragmentFilter.this.categorySpinner, dropValue));
            return dropView;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup viewGroup) {
            if (convertView == null) {
                convertView = LayoutInflater.from(this.categoryContext).inflate(R.layout.list_item_filter, viewGroup, false);
            }
            TextView textView = (TextView) convertView.findViewById(R.id.tv_name);
            View viewFindViewById = convertView.findViewById(R.id.view);
            textView.setText(this.categoryList.get(position).getTitile());
            convertView.findViewById(R.id.checkbox).setVisibility(View.GONE);
            viewFindViewById.setVisibility(View.GONE);
            return convertView;
        }
    }

    public class EventFilterAdapter extends ArrayAdapter<Hkb_event> {

        private final Context eventContext;
        private final List<Hkb_event> eventList;


        public EventFilterAdapter(Context context, ArrayList<Hkb_event> arrayList) {
            super(context, R.layout.list_item_filter, R.id.tv_name, arrayList);
            this.eventContext = context;
            this.eventList = arrayList;
        }

        public int findEventIndex(long eventFilterValue) {
            for (int index = 0; index < this.eventList.size(); index++) {
                if (eventFilterValue == this.eventList.get(index).getId().longValue()) {
                    return index;
                }
            }
            return 0;
        }

        @Override
        public View getDropDownView(int dropValue, View dropView, ViewGroup viewGroup) {
            FragmentFilter.hideSoftKeyboard(FragmentFilter.this.getActivity());
            if (dropView == null) {
                dropView = LayoutInflater.from(this.eventContext).inflate(R.layout.list_item_filter, viewGroup, false);
            }
            ((TextView) dropView.findViewById(R.id.tv_name)).setText(this.eventList.get(dropValue).getName());
            dropView.setOnClickListener(clickedView -> selectSpinner(FragmentFilter.this.eventSpinner, dropValue));
            return dropView;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup viewGroup) {
            if (convertView == null) {
                convertView = LayoutInflater.from(this.eventContext).inflate(R.layout.list_item_filter, viewGroup, false);
            }
            TextView textView = (TextView) convertView.findViewById(R.id.tv_name);
            View viewFindViewById = convertView.findViewById(R.id.view);
            textView.setText(this.eventList.get(position).getName());
            convertView.findViewById(R.id.checkbox).setVisibility(View.GONE);
            viewFindViewById.setVisibility(View.GONE);
            return convertView;
        }
    }

    public class TextFilterAdapter extends ArrayAdapter<String> {

        private final Context filterContext;
        private final List<String> textList;


        public TextFilterAdapter(Context context, List<String> list) {
            super(context, R.layout.list_item_filter, R.id.tv_name, list);
            this.filterContext = context;
            this.textList = list;
        }

        @Override
        public View getDropDownView(int dropValue, View dropView, ViewGroup viewGroup) {
            FragmentFilter.hideSoftKeyboard(FragmentFilter.this.getActivity());
            if (dropView == null) {
                dropView = LayoutInflater.from(this.filterContext).inflate(R.layout.list_item_filter, viewGroup, false);
            }
            ((TextView) dropView.findViewById(R.id.tv_name)).setText(this.textList.get(dropValue));
            dropView.setOnClickListener(clickedView -> selectSpinner(FragmentFilter.this.typeSpinner, dropValue));
            return dropView;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup viewGroup) {
            if (convertView == null) {
                convertView = LayoutInflater.from(this.filterContext).inflate(R.layout.list_item_filter, viewGroup, false);
            }
            TextView textView = (TextView) convertView.findViewById(R.id.tv_name);
            View viewFindViewById = convertView.findViewById(R.id.view);
            textView.setText(this.textList.get(position));
            convertView.findViewById(R.id.checkbox).setVisibility(View.GONE);
            viewFindViewById.setVisibility(View.GONE);
            return convertView;
        }
    }

    @SuppressLint({"ValidFragment"})
    public FragmentFilter(FilterListener filterListener) {
        this.filterListener = filterListener;
    }

    private static void selectSpinner(Spinner spinner, int position) {
        spinner.setSelection(position);
        try {
            Method declaredMethod = Spinner.class.getDeclaredMethod("onDetachedFromWindow", new Class[0]);
            declaredMethod.setAccessible(true);
            declaredMethod.invoke(spinner, new Object[0]);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    private void getAmount() {
        if (getArguments() != null) {
            this.amountFilter = getArguments().getString("amount", "");
            this.accountIdArgumentText = Long.valueOf(getArguments().getLong("account_id", 0L));
            this.categoryIdArgumentText = Long.valueOf(getArguments().getLong("category_id", 0L));
            String string = getArguments().getString("type", "");
            this.filterText = string;
            this.eventIdArgumentText = Long.valueOf(getArguments().getLong("event_id", 0L));
        }
    }

    public static void hideSoftKeyboard(Activity activity) {
        ((InputMethodManager) activity.getSystemService("input_method")).hideSoftInputFromWindow(activity.getWindow().getDecorView().getRootView().getWindowToken(), 0);
    }

    private void applyFilterToolbar() {
        ToolbarController.configureToolbar(getActivity(), "apply_filter");
    }

    private void setEditText(View viewInflate) {
        this.editText = (EditText) viewInflate.findViewById(R.id.et_amount_from);
        this.amountToEditText = (EditText) viewInflate.findViewById(R.id.et_amount_to);
        this.spinner = (Spinner) viewInflate.findViewById(R.id.sp_account);
        this.categorySpinner = (Spinner) viewInflate.findViewById(R.id.sp_category);
        this.typeSpinner = (Spinner) viewInflate.findViewById(R.id.sp_type);
        this.imageView = (ImageView) getActivity().findViewById(R.id.icon_right);
        this.applyTextView = (TextView) viewInflate.findViewById(R.id.btn_apply);
        this.eventSpinner = (Spinner) viewInflate.findViewById(R.id.sp_event);
    }

    private void populateAccountFilter() {
        Hkb_account hkb_account = new Hkb_account();
        hkb_account.setId(0L);
        hkb_account.setTitle("All");
        List<Hkb_account> listFind = SugarRecord.find(Hkb_account.class, "active!=2", new String[0]);
        ArrayList<Hkb_account> arrayList = new ArrayList<>();
        for (Hkb_account hkbAccount : listFind) {
            if (hkbAccount.getActive() != 0) {
                arrayList.add(hkbAccount);
            }
        }
        arrayList.add(0, hkb_account);
        ArrayList<String> list = new ArrayList<>();
        for (Hkb_account account : listFind) {
            list.add(account.getTitle());
        }
        AccountFilterAdapter accountFilterAdapter = new AccountFilterAdapter(getActivity(), arrayList);
        this.spinner.setAdapter((SpinnerAdapter) accountFilterAdapter);
        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, list);
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.categorySpinner.setAdapter((SpinnerAdapter) arrayAdapter);
        this.spinner.setOnItemSelectedListener(new AccountSelectionListener(accountFilterAdapter));
        if (this.accountIdArgumentText.longValue() != 0) {
            this.spinner.setSelection(accountFilterAdapter.findAccountPosition(this.accountIdArgumentText.longValue()));
        }
    }

    @SuppressWarnings("unchecked")
    private void populateCategoryFilter() {
        Hkb_category hkb_category = new Hkb_category();
        hkb_category.setId(0L);
        hkb_category.setTitile("All");
        List<Hkb_category> listFind = SugarRecord.find(Hkb_category.class, "active = 1 ", new String[0]);
        listFind.add(0, hkb_category);
        CategoryFilterAdapter categoryFilterAdapter = new CategoryFilterAdapter(getActivity(), (ArrayList<Hkb_category>) listFind);
        this.categorySpinner.setAdapter((SpinnerAdapter) categoryFilterAdapter);
        this.categorySpinner.setOnItemSelectedListener(new CategorySelectionListener(categoryFilterAdapter));
        if (this.categoryIdArgumentText.longValue() != 0) {
            this.categorySpinner.setSelection(categoryFilterAdapter.findCategoryIndex(this.categoryIdArgumentText.longValue()));
        }
    }

    @SuppressWarnings("unchecked")
    private void populateEventFilter() {
        Hkb_event hkb_event = new Hkb_event();
        hkb_event.setId(0L);
        hkb_event.setName("All");
        List<Hkb_event> listFind = SugarRecord.find(Hkb_event.class, "active = 1", new String[0]);
        listFind.add(0, hkb_event);
        EventFilterAdapter eventFilterAdapter = new EventFilterAdapter(getActivity(), (ArrayList<Hkb_event>) listFind);
        this.eventSpinner.setAdapter((SpinnerAdapter) eventFilterAdapter);
        this.eventSpinner.setOnItemSelectedListener(new ItemSelectedListener(eventFilterAdapter));
        if (this.eventIdArgumentText.longValue() != 0) {
            this.eventSpinner.setSelection(eventFilterAdapter.findEventIndex(this.eventIdArgumentText.longValue()));
        }
    }

    private void setupClickListeners() {
        this.imageView.setOnClickListener(this);
        this.applyTextView.setOnClickListener(this);
    }

    private void populateTransactionTypeFilter() {
        ArrayList<String> arrayList = new ArrayList<>();
        arrayList.add("All");
        arrayList.add("Income");
        arrayList.add("Expense");
        arrayList.add("Transfer");
        TextFilterAdapter textFilterAdapter = new TextFilterAdapter(getActivity(), arrayList);
        this.typeSpinner.setAdapter((SpinnerAdapter) textFilterAdapter);
        if (this.filterText.equalsIgnoreCase("")) {
            return;
        }
        this.typeSpinner.setSelection(Integer.parseInt(this.filterText));
    }

    private String buildFilterAmount() {
        if (this.editText.getText().toString().length() <= 0 || this.amountToEditText.getText().toString().length() <= 0) {
            return "1";
        }
        Double filterAmount = FormatUtils.parseAmount(this.editText.getText().toString());
        Double filterValue = FormatUtils.parseAmount(this.amountToEditText.getText().toString());
        if (filterValue.doubleValue() <= filterAmount.doubleValue()) {
            SnackBarUtils.showWarningSnackbar(getActivity().findViewById(android.R.id.content), "Amount to must be greater than Amount from", 0);
            return null;
        }
        return filterAmount + "~" + filterValue;
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id != R.id.btn_apply) {
            if (id == R.id.icon_right && getActivity() != null) {
                this.filterListener.onClearFilter();
                hideSoftKeyboard(getActivity());
                getActivity().getSupportFragmentManager().popBackStack();
                return;
            }
            return;
        }
        String clickText = buildFilterAmount();
        if (clickText != null) {
            this.filterListener.onFilterChanged(String.valueOf(this.accountIdArgumentText), String.valueOf(this.typeSpinner.getSelectedItemPosition()), (String) this.typeSpinner.getSelectedItem(), String.valueOf(this.accountIdArgumentText), String.valueOf(this.categoryIdArgumentText), String.valueOf(this.eventIdArgumentText), clickText);
            getActivity().getSupportFragmentManager().popBackStack();
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_filter, viewGroup, false);
        getAmount();
        setEditText(viewInflate);
        applyFilterToolbar();
        populateAccountFilter();
        populateCategoryFilter();
        populateTransactionTypeFilter();
        populateEventFilter();
        setupClickListeners();
        String filterValue = this.amountFilter;
        if (filterValue != null && !filterValue.equalsIgnoreCase("") && this.amountFilter.contains("~")) {
            String[] filterTextArray = this.amountFilter.split("~");
            this.amountToEditText.setText(filterTextArray[1]);
            this.editText.setText(filterTextArray[0]);
        }
        return viewInflate;
    }

    public FragmentFilter() {
    }
}
