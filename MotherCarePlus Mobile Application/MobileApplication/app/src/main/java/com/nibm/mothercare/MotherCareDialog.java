package com.nibm.mothercare;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

/**
 * Shared MotherCare+ dialog helper so every confirmation, form, and urgent dialog
 * uses the same purple gradient header, white rounded card, and themed buttons.
 */
public final class MotherCareDialog {

    public interface OnFormConfirmListener {
        void onConfirm(Dialog dialog);
    }

    private MotherCareDialog() {}

    /**
     * Shows an exit confirmation dialog when pressing Back on a root dashboard activity.
     */
    public static void attachDashboardExitHandler(AppCompatActivity activity) {
        if (activity == null) return;
        activity.getOnBackPressedDispatcher().addCallback(activity, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showConfirm(
                        activity,
                        "💜",
                        "Exit MotherCare+",
                        "Home Dashboard",
                        "Are you sure you want to exit the app?",
                        "Exit App",
                        "Stay",
                        false,
                        activity::finishAffinity
                );
            }
        });
    }

    public static void showConfirm(
            Context context,
            String icon,
            String title,
            String subtitle,
            String message,
            String positiveText,
            String negativeText,
            boolean destructive,
            Runnable onConfirm) {

        Dialog dialog = createBaseDialog(context);
        View root = LayoutInflater.from(context).inflate(R.layout.dialog_mothercare_base, null);
        bindHeader(root, icon, title, subtitle, destructive);

        TextView txtMsg = root.findViewById(R.id.txtDialogMessage);
        if (message != null && !message.trim().isEmpty()) {
            txtMsg.setText(message);
            txtMsg.setVisibility(View.VISIBLE);
        }

        AppCompatButton btnNeg = root.findViewById(R.id.btnDialogNegative);
        AppCompatButton btnPos = root.findViewById(R.id.btnDialogPositive);
        btnNeg.setText(negativeText != null ? negativeText : "Cancel");
        btnPos.setText(positiveText != null ? positiveText : "Confirm");
        if (destructive) {
            btnPos.setBackgroundResource(R.drawable.emergency_background);
        }

        btnNeg.setOnClickListener(v -> dialog.dismiss());
        btnPos.setOnClickListener(v -> {
            dialog.dismiss();
            if (onConfirm != null) {
                onConfirm.run();
            }
        });

        present(context, dialog, root);
    }

    public static Dialog showForm(
            Context context,
            String icon,
            String title,
            String subtitle,
            View formContent,
            String positiveText,
            String negativeText,
            OnFormConfirmListener onConfirm) {

        Dialog dialog = createBaseDialog(context);
        View root = LayoutInflater.from(context).inflate(R.layout.dialog_mothercare_base, null);
        bindHeader(root, icon, title, subtitle, false);

        LinearLayout slot = root.findViewById(R.id.dialogContentSlot);
        slot.addView(formContent);
        slot.setVisibility(View.VISIBLE);

        AppCompatButton btnNeg = root.findViewById(R.id.btnDialogNegative);
        AppCompatButton btnPos = root.findViewById(R.id.btnDialogPositive);
        btnNeg.setText(negativeText != null ? negativeText : "Cancel");
        btnPos.setText(positiveText != null ? positiveText : "Save");

        btnNeg.setOnClickListener(v -> dialog.dismiss());
        btnPos.setOnClickListener(v -> {
            if (onConfirm != null) {
                onConfirm.onConfirm(dialog);
            } else {
                dialog.dismiss();
            }
        });

        present(context, dialog, root);
        return dialog;
    }

    public static void showUrgent(
            Context context,
            String icon,
            String title,
            String subtitle,
            String message,
            String primaryText,
            Runnable onPrimary,
            String secondaryText,
            Runnable onSecondary,
            String closeText) {

        Dialog dialog = createBaseDialog(context);
        View root = LayoutInflater.from(context).inflate(R.layout.dialog_mothercare_base, null);
        bindHeader(root, icon, title, subtitle, true);

        TextView txtMsg = root.findViewById(R.id.txtDialogMessage);
        if (message != null && !message.trim().isEmpty()) {
            txtMsg.setText(message);
            txtMsg.setVisibility(View.VISIBLE);
        }

        AppCompatButton btnExtra = root.findViewById(R.id.btnDialogExtra);
        if (secondaryText != null && !secondaryText.isEmpty()) {
            btnExtra.setText(secondaryText);
            btnExtra.setVisibility(View.VISIBLE);
            btnExtra.setOnClickListener(v -> {
                dialog.dismiss();
                if (onSecondary != null) onSecondary.run();
            });
        }

        AppCompatButton btnNeg = root.findViewById(R.id.btnDialogNegative);
        AppCompatButton btnPos = root.findViewById(R.id.btnDialogPositive);
        btnNeg.setText(closeText != null ? closeText : "Close");
        btnPos.setText(primaryText != null ? primaryText : "Call 1990");
        btnPos.setBackgroundResource(R.drawable.emergency_background);

        btnNeg.setOnClickListener(v -> dialog.dismiss());
        btnPos.setOnClickListener(v -> {
            dialog.dismiss();
            if (onPrimary != null) onPrimary.run();
        });

        present(context, dialog, root);
    }

    public static void showCustomView(
            Context context,
            String icon,
            String title,
            String subtitle,
            View contentView,
            String primaryText,
            Runnable onPrimary,
            String closeText) {

        Dialog dialog = createBaseDialog(context);
        View root = LayoutInflater.from(context).inflate(R.layout.dialog_mothercare_base, null);
        bindHeader(root, icon, title, subtitle, false);

        LinearLayout slot = root.findViewById(R.id.dialogContentSlot);
        slot.addView(contentView);
        slot.setVisibility(View.VISIBLE);

        AppCompatButton btnNeg = root.findViewById(R.id.btnDialogNegative);
        AppCompatButton btnPos = root.findViewById(R.id.btnDialogPositive);

        if (primaryText == null || primaryText.isEmpty()) {
            btnNeg.setVisibility(View.GONE);
            btnPos.setText(closeText != null ? closeText : "Close");
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) btnPos.getLayoutParams();
            lp.setMarginStart(0);
            btnPos.setLayoutParams(lp);
            btnPos.setOnClickListener(v -> dialog.dismiss());
        } else {
            btnNeg.setText(closeText != null ? closeText : "Close");
            btnPos.setText(primaryText);
            btnNeg.setOnClickListener(v -> dialog.dismiss());
            btnPos.setOnClickListener(v -> {
                dialog.dismiss();
                if (onPrimary != null) onPrimary.run();
            });
        }

        present(context, dialog, root);
    }

    public static EditText addLabeledInput(
            Context context,
            LinearLayout parent,
            String label,
            String hint,
            int inputType,
            boolean addTopMargin) {
        TextView lbl = new TextView(context);
        lbl.setText(label);
        lbl.setTextColor(0xFF756A7D);
        lbl.setTextSize(12);
        lbl.setTypeface(null, Typeface.BOLD);
        if (addTopMargin) {
            lbl.setPadding(0, dp(context, 12), 0, dp(context, 5));
        } else {
            lbl.setPadding(0, 0, 0, dp(context, 5));
        }
        parent.addView(lbl);

        EditText edt = new EditText(context);
        edt.setHint(hint);
        edt.setInputType(inputType);
        styleInput(context, edt, dp(context, 48));
        parent.addView(edt);
        return edt;
    }

    public static void styleInput(Context context, EditText edt, int heightPx) {
        edt.setBackgroundResource(R.drawable.edittext_background);
        edt.setTextColor(0xFF3D3045);
        edt.setHintTextColor(0xFFA098A6);
        edt.setTextSize(14);
        int padH = dp(context, 14);
        int padV = dp(context, 10);
        edt.setPadding(padH, padV, padH, padV);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, heightPx);
        edt.setLayoutParams(params);
    }

    public static void styleSpinner(Context context, Spinner spinner) {
        spinner.setBackgroundResource(R.drawable.spinner_background);
        int padH = dp(context, 12);
        spinner.setPadding(padH, 0, padH, 0);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 48));
        spinner.setLayoutParams(params);
    }

    public static int dp(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    private static Dialog createBaseDialog(Context context) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        return dialog;
    }

    private static void bindHeader(
            View root, String icon, String title, String subtitle, boolean urgent) {
        LinearLayout banner = root.findViewById(R.id.dialogBanner);
        banner.setBackgroundResource(urgent
                ? R.drawable.dialog_urgent_banner
                : R.drawable.dialog_connection_banner);

        TextView txtIcon = root.findViewById(R.id.txtDialogIcon);
        txtIcon.setText(icon != null && !icon.isEmpty() ? icon : (urgent ? "⚠️" : "💜"));

        TextView txtTitle = root.findViewById(R.id.txtDialogTitle);
        txtTitle.setText(title != null ? title : "MotherCare+");

        TextView txtSub = root.findViewById(R.id.txtDialogSubtitle);
        if (subtitle != null && !subtitle.trim().isEmpty()) {
            txtSub.setText(subtitle);
            txtSub.setVisibility(View.VISIBLE);
        }
    }

    private static void present(Context context, Dialog dialog, View root) {
        dialog.setContentView(root);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.90f);
            dialog.getWindow().setLayout(width, LinearLayout.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setDimAmount(0.55f);
        }
        dialog.show();
    }
}
