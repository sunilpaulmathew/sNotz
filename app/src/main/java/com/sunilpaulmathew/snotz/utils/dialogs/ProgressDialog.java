package com.sunilpaulmathew.snotz.utils.dialogs;

import static android.view.View.VISIBLE;

import android.content.Context;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.core.widget.ContentLoadingProgressBar;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.sunilpaulmathew.snotz.R;

/*
 * Created by sunilpaulmathew <sunil.kde@gmail.com> on December 15, 2026
 */
public class ProgressDialog extends MaterialAlertDialogBuilder {

    private AlertDialog alertDialog = null;

    public ProgressDialog(Context context) {
        super(context);

        View progressLayout = View.inflate(context, R.layout.layout_progress, null);
        ContentLoadingProgressBar progressBar = progressLayout.findViewById(R.id.progress);
        progressBar.setVisibility(VISIBLE);

        setView(progressLayout);
        setCancelable(false);
    }

    public void startDialog() {
        if (alertDialog == null || !alertDialog.isShowing()) {
            alertDialog = create();
            alertDialog.show();
        }
    }

    public void dismissDialog() {
        if (alertDialog != null && alertDialog.isShowing()) {
            alertDialog.dismiss();
        }
    }

}