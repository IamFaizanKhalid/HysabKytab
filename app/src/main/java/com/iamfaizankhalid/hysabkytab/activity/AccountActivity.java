package com.iamfaizankhalid.hysabkytab.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.fragments.ledger.FragmentAddAccount;

public class AccountActivity extends BaseActivity implements View.OnClickListener {
    ImageView imageView;
    private ImageView rightImageView;
    private int accTypePerson;
    private int isCategory;
    private int isAccount;

    private void getAccTypePerson() {
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            this.accTypePerson = extras.getInt("accTypePerson", 0);
            this.isCategory = extras.getInt("is_category", 0);
            this.isAccount = extras.getInt("is_account", 0);
        }
    }

    private void bindAccountHeaderIcons() {
        this.imageView = (ImageView) findViewById(R.id.icon_left);
        this.rightImageView = (ImageView) findViewById(R.id.icon_right);
    }

    private void setupHeaderListeners() {
        this.imageView.setOnClickListener(this);
        this.rightImageView.setOnClickListener(this);
    }

    @Override
    public void onBackPressed() {
        finish();
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.icon_left) {
            onBackPressed();
        } else {
            if (id != R.id.icon_right) {
                return;
            }
            finish();
        }
    }

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_transaction);
        bindAccountHeaderIcons();
        getAccTypePerson();
        setupHeaderListeners();
        FragmentAddAccount fragmentAddAccount = new FragmentAddAccount();
        if (this.accTypePerson != 3) {
            BaseActivity.replaceFragment(fragmentAddAccount);
            return;
        }
        Bundle accountBundle = new Bundle();
        accountBundle.putInt("accountType", this.accTypePerson);
        accountBundle.putInt("is_Category", this.isCategory);
        accountBundle.putInt("is_Account", this.isAccount);
        fragmentAddAccount.setArguments(accountBundle);
        BaseActivity.replaceFragment(fragmentAddAccount);
    }
}
