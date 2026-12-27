package com.iamfaizankhalid.hysabkytab.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.fragment.app.DialogFragment;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.components.GradientButton;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.ButtonClickListener;

public class BackupNoteDialog extends DialogFragment implements View.OnClickListener {


    PrefManager prefManager;
    GradientButton button;
    ImageView imageView;

    public BackupNoteDialog(PrefManager prefManager, ButtonClickListener buttonClickListener) {
        this.prefManager = prefManager;
    }

    private void setImageView(View viewInflate) {
        this.imageView = (ImageView) viewInflate.findViewById(R.id.iv_close);
        this.button = (GradientButton) viewInflate.findViewById(R.id.btn_continue);
    }

    private void setupDialogListeners() {
        this.imageView.setOnClickListener(this);
        this.button.setOnClickListener(this);
    }

    @Override
    public void onClick(View clickedView) {
        int id = clickedView.getId();
        if (id == R.id.btn_continue || id == R.id.iv_close) {
            this.prefManager.setHasBackupNoteDialogDisplayed(Boolean.TRUE);
            dismiss();
        }
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.dialog_backup_note_dialog, viewGroup, false);
        setImageView(viewInflate);
        setupDialogListeners();
        getDialog().getWindow().setBackgroundDrawableResource(R.drawable.round_shape_edittext);
        getDialog().getWindow().requestFeature(1);
        return viewInflate;
    }
}
