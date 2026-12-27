package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.graphics.Point;
import android.graphics.PorterDuff;
import android.os.Build;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.activity.TransactionActivity;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentChooseCategory;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.listeners.CategoriesAdapterNotifyOnClick;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.ArrayList;
import java.util.List;

public class CategoriesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private boolean categoriesFlag;

    private List<Hkb_category> categoryList;

    private Context categoriesContext;

    private long categoriesValue;

    private long highlightedParentCategoryId;
    private CategoriesAdapterNotifyOnClick categoriesAdapterNotifyOnClick;
    private String titile;
    private ImageCompat.Options options;

    private int changedCategoryPosition = -1;
    private List<CategoryItemViewHolder> categoriesCategoryItemViewHolderList = new ArrayList<>();

    private void selectCategory(int categoryValue, Hkb_category category) {
        this.categoriesValue = this.categoryList.get(categoryValue).getId().longValue();
        this.titile = category.getTitile();
        this.highlightedParentCategoryId = category.getParentid();
        this.categoriesAdapterNotifyOnClick.setMonth(category.getId().longValue(), category.getBox_icon(), category.getBox_color());
        notifyItemChanged(categoryValue);
        notifyItemChanged(this.changedCategoryPosition);
        this.changedCategoryPosition = categoryValue;
        TransactionActivity.accountCategorySelectedListener.onAccountCategoryValueSelected(category.getTitile(), category.getId().longValue(), this.changedCategoryPosition);
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private TextView textView;

        private ImageView imageView;

        private RelativeLayout relativeLayout;

        private RelativeLayout backgroundSolidRelativeLayout;

        private View viewHolderView;

        public ViewHolder(CategoriesAdapter categoriesAdapter, View viewHolderValue) {
            super(viewHolderValue);
            this.viewHolderView = viewHolderValue;
            this.imageView = (ImageView) viewHolderValue.findViewById(R.id.iv_category);
            this.textView = (TextView) viewHolderValue.findViewById(R.id.tv_category);
            this.relativeLayout = (RelativeLayout) viewHolderValue.findViewById(R.id.rl_background_stroke);
            this.backgroundSolidRelativeLayout = (RelativeLayout) viewHolderValue.findViewById(R.id.rl_background_solid);
        }
    }

    public static class CategoryItemViewHolder extends RecyclerView.ViewHolder {

        private final RelativeLayout mainRelativeLayout;

        private TextView categoryTextView;

        private ImageView categoryImageView;

        private RelativeLayout backgroundStrokeRelativeLayout;

        private RelativeLayout categoryRelativeLayout;

        private View categoryView;

        public CategoryItemViewHolder(View categoryItemView) {
            super(categoryItemView);
            this.categoryView = categoryItemView;
            this.categoryImageView = (ImageView) categoryItemView.findViewById(R.id.iv_category);
            this.categoryTextView = (TextView) categoryItemView.findViewById(R.id.tv_category);
            this.backgroundStrokeRelativeLayout = (RelativeLayout) categoryItemView.findViewById(R.id.rl_background_stroke);
            this.categoryRelativeLayout = (RelativeLayout) categoryItemView.findViewById(R.id.rl_background_solid);
            this.mainRelativeLayout = (RelativeLayout) categoryItemView.findViewById(R.id.rl_main);
        }
    }

    public CategoriesAdapter(Context context, List<Hkb_category> list, CategoriesAdapterNotifyOnClick categoriesAdapterNotifyOnClick, boolean categoriesFlag) {
        this.categoriesContext = context;
        this.categoryList = list;
        this.categoriesAdapterNotifyOnClick = categoriesAdapterNotifyOnClick;
        this.categoriesFlag = categoriesFlag;
    }

    private void bindCategoryViewHolder(Hkb_category hkb_category, CategoryItemViewHolder categoryItemViewHolder, int categoryValue) {
        int bindValue = ContextCompat.getColor(this.categoriesContext, R.color.colorPrimaryDark);
        ViewUtils.tintRelativeLayoutBackground(categoryItemViewHolder.backgroundStrokeRelativeLayout, bindValue);
        this.categoriesCategoryItemViewHolderList.add(categoryItemViewHolder);
        categoryItemViewHolder.categoryTextView.setText(hkb_category.getTitile());
        if (this.categoriesValue == this.categoryList.get(categoryValue).getId().longValue()) {
            ViewUtils.tintRelativeLayoutBackground(categoryItemViewHolder.categoryRelativeLayout, 0);
            ViewUtils.tintRelativeLayoutBackground(categoryItemViewHolder.backgroundStrokeRelativeLayout, bindValue);
            this.titile = hkb_category.getTitile();
            long parentid = hkb_category.getParentid();
            this.highlightedParentCategoryId = parentid;
            if (Build.VERSION.SDK_INT >= 21) {
                categoryItemViewHolder.mainRelativeLayout.setElevation(50.0f);
            }
            ImageCompat.createRequestFromContext(this.categoriesContext).createRequestFromValue(Integer.valueOf(Utils.hasDrawable(hkb_category.getBox_icon(), this.categoriesContext))).createRequestFromOptions(this.options.createOptionsFromValue(R.drawable.category)).loadInto(categoryItemViewHolder.categoryImageView);
            categoryItemViewHolder.categoryTextView.setTextColor(-16777216);
            if (this.changedCategoryPosition == -1) {
                this.changedCategoryPosition = categoryValue;
            }
        } else {
            ViewUtils.tintRelativeLayoutBackground(categoryItemViewHolder.categoryRelativeLayout, -1);
            ViewUtils.tintRelativeLayoutBackground(categoryItemViewHolder.backgroundStrokeRelativeLayout, ContextCompat.getColor(this.categoriesContext, R.color.white));
            ImageCompat.createRequestFromContext(this.categoriesContext).createRequestFromValue(Integer.valueOf(Utils.hasDrawable(hkb_category.getBox_icon(), this.categoriesContext))).createRequestFromOptions(this.options.createOptionsFromValue(R.drawable.category)).loadInto(categoryItemViewHolder.categoryImageView);
            categoryItemViewHolder.categoryTextView.setTextColor(ContextCompat.getColor(this.categoriesContext, R.color.hk_black));
        }
        categoryItemViewHolder.categoryView.setOnClickListener(clickedView -> selectCategory(categoryValue, hkb_category));
    }

    @Override
    public int getItemCount() {
        return this.categoryList.size();
    }

    @Override
    public int getItemViewType(int position) {
        return position == this.categoryList.size() ? 1 : 2;
    }

    public long getParentCategoryId() {
        return this.highlightedParentCategoryId;
    }

    public int findSelectedCategoryPosition() {
        for (int index = 0; index < this.categoryList.size(); index++) {
            if (this.categoryList.get(index).getId().longValue() == this.categoriesValue) {
                return index;
            }
        }
        return 0;
    }

    public int getX() {
        Display defaultDisplay = ((WindowManager) this.categoriesContext.getSystemService("window")).getDefaultDisplay();
        Point point = new Point();
        defaultDisplay.getSize(point);
        return point.x;
    }

    public String getText() {
        return this.titile;
    }

    public void setValue(long categoryId) {
        this.categoriesValue = categoryId;
        notifyDataSetChanged();
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder bindViewHolder, int bindValue) {
        if (!(bindViewHolder instanceof CategoryItemViewHolder)) {
            if (bindViewHolder instanceof ViewHolder) {
                ViewHolder viewHolder = (ViewHolder) bindViewHolder;
                viewHolder.textView.setText("View All");
                viewHolder.imageView.setImageResource(R.drawable.ic_keyboard_arrow_right_black_24dp);
                ViewUtils.tintRelativeLayoutBackground(viewHolder.relativeLayout, ContextCompat.getColor(this.categoriesContext, R.color.colorPrimaryDark));
                ViewUtils.tintRelativeLayoutBackground(viewHolder.backgroundSolidRelativeLayout, 0);
                viewHolder.imageView.setColorFilter(ContextCompat.getColor(this.categoriesContext, R.color.colorPrimaryDark), PorterDuff.Mode.SRC_ATOP);
                viewHolder.viewHolderView.setOnClickListener(clickedView -> BaseActivity.pushFragment(new FragmentChooseCategory()));
                return;
            }
            return;
        }
        CategoryItemViewHolder categoryItemViewHolder = (CategoryItemViewHolder) bindViewHolder;
        Hkb_category hkb_category = this.categoryList.get(bindValue);
        if (!hkb_category.getBox_icon().contains("@drawable")) {
            hkb_category.setBox_icon("@drawable/" + hkb_category.getBox_icon());
        }
        bindCategoryViewHolder(hkb_category, categoryItemViewHolder, bindValue);
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        this.options = new ImageCompat.Options().getThis();
        if (viewType != 2) {
            return new ViewHolder(this, LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_categories, viewGroup, false));
        }
        View viewInflate = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_categories, viewGroup, false);
        viewInflate.getLayoutParams().width = getX() / 4;
        return new CategoryItemViewHolder(viewInflate);
    }
}
