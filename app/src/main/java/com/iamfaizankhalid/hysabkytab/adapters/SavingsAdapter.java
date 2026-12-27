package com.iamfaizankhalid.hysabkytab.adapters;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentAddSaving;
import com.iamfaizankhalid.hysabkytab.helper.ImageCompat;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.SavingItemClickListener;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.FormatUtils;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import com.iamfaizankhalid.hysabkytab.utilities.ViewUtils;
import java.util.ArrayList;
import java.util.List;

public class SavingsAdapter extends RecyclerView.Adapter<SavingsAdapter.ViewHolder> {


    private List<Hkb_goal> goalList;


    private Context savingsContext;


    private SavingItemClickListener savingItemClickListener;


    private ImageCompat.Options options;




    public class ViewHolder extends RecyclerView.ViewHolder {


        private final TextView textView;


        private final TextView goalNameTextView;


        private final ImageView moreImageView;


        private ImageView savingImageImageView;


        private TextView targetDateTextView;


        private TextView amountSpentTextView;
        private TextView goalAmountTextView;
        private ProgressBar progressBar;

        public ViewHolder(SavingsAdapter viewHolderSavingsAdapter, View viewHolderView) {
            super(viewHolderView);
            this.savingImageImageView = (ImageView) viewHolderView.findViewById(R.id.iv_saving_image);
            this.targetDateTextView = (TextView) viewHolderView.findViewById(R.id.tv_target_date);
            this.amountSpentTextView = (TextView) viewHolderView.findViewById(R.id.tv_amount_spent);
            this.goalAmountTextView = (TextView) viewHolderView.findViewById(R.id.tv_goal_amount);
            this.goalNameTextView = (TextView) viewHolderView.findViewById(R.id.tv_goal_name);
            this.textView = (TextView) viewHolderView.findViewById(R.id.tv_goal_spent_percentage);
            this.progressBar = (ProgressBar) viewHolderView.findViewById(R.id.progressBar);
            this.moreImageView = (ImageView) viewHolderView.findViewById(R.id.iv_more);
        }
    }

    public SavingsAdapter(Context context, List<Hkb_goal> list, SavingItemClickListener savingItemClickListener) {
        this.goalList = new ArrayList<>();
        this.savingsContext = context;
        this.goalList = list;
        this.savingItemClickListener = savingItemClickListener;
    }


    public void showGoalOptionsMenu(ImageView imageView, Hkb_goal hkb_goal, PrefManager prefManager) {
        PopupMenu popupMenu = new PopupMenu(this.savingsContext, imageView);
        popupMenu.getMenuInflater().inflate(R.menu.menu_more, popupMenu.getMenu());
        popupMenu.getMenu().getItem(1).setTitle("Delete");
        popupMenu.setOnMenuItemClickListener(menuItem -> {
            if (menuItem.getItemId() != R.id.edit) {
                this.savingItemClickListener.onSavingGoalAction(hkb_goal);
                return true;
            }
            Bundle bundle = new Bundle();
            bundle.putString("goal", new Gson().toJson(hkb_goal));
            FragmentAddSaving fragmentAddSaving = new FragmentAddSaving();
            fragmentAddSaving.setArguments(bundle);
            BaseActivity.pushFragment(fragmentAddSaving);
            return true;
        });
        popupMenu.show();
    }

    @Override

    public void onBindViewHolder(ViewHolder viewHolder, int bindValue) {
        Hkb_goal hkb_goal = this.goalList.get(bindValue);
        viewHolder.goalNameTextView.setText(hkb_goal.getTitle());
        ImageCompat.createRequestFromContext(this.savingsContext).createRequestFromValue(Integer.valueOf(Utils.hasDrawable(hkb_goal.getIcon(), this.savingsContext))).createRequestFromOptions(this.options.createOptionsFromValue(R.drawable.saving_goal)).loadInto(viewHolder.savingImageImageView);
        viewHolder.goalAmountTextView.setText(FormatUtils.formatAmount(hkb_goal.getAmount(), new PrefManager(this.savingsContext).getFormatLimit().intValue(), false));
        viewHolder.amountSpentTextView.setText(String.format("%s/ ", FormatUtils.formatAmount(Double.parseDouble(hkb_goal.getFlex1()), new PrefManager(this.savingsContext).getFormatLimit().intValue(), true)));
        viewHolder.targetDateTextView.setText(DateUtils.formatDateToDayMonthYear(hkb_goal.getTarget_end_date()));
        double dLongValue = Long.valueOf(hkb_goal.getFlex1()).longValue();
        double bindAmount = hkb_goal.getAmount();
        ViewUtils.updateBalanceProgress(this.savingsContext, (int) ((dLongValue / bindAmount) * 100.0d), viewHolder.progressBar, viewHolder.textView);
        viewHolder.itemView.setOnClickListener(clickedView -> this.savingItemClickListener.setGoal(hkb_goal));
        viewHolder.moreImageView.setOnClickListener(clickedView -> showGoalOptionsMenu(viewHolder.moreImageView, hkb_goal, new PrefManager(this.savingsContext)));
    }

    @Override

    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int savingsValue) {
        View viewInflate = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.list_item_savings, viewGroup, false);
        this.options = new ImageCompat.Options().getThis();
        return new ViewHolder(this, viewInflate);
    }

    @Override
    public int getItemCount() {
        return this.goalList.size();
    }
}
