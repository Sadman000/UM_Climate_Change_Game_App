package com.appengers.climatechangegameapp.ui.others;

import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.interfaces.ConfirmActionCallback;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;

/**
 * this is reusable confirmation BottomSheet~
 * if you want to use it, make sure to give these: iconRes, header, description, confirm text, cancel text, is destructive
 * and yep, dont u forget to implement {@link ConfirmActionCallback}!!!
 */
public class ConfirmBottomFragment extends BottomSheetDialogFragment {


    // the argument to be given
    private static final String ARG_ICON_RES = "arg_icon_res";
    private static final String ARG_HEADER = "arg_header";
    private static final String ARG_DESCRIPTION = "arg_description";
    private static final String ARG_CONFIRM_TEXT = "arg_confirm_text";
    private static final String ARG_CANCEL_TEXT = "arg_cancel_text";
    private static final String ARG_IS_DESTRUCTIVE = "arg_is_destructive";

    @DrawableRes
    private int iconRes = R.drawable.ic_shield;
    private String header = "Confirm Action";
    private String description = "Are you sure you want to proceed?";
    private String confirmText = "Confirm";
    private String cancelText = "Cancel";
    private boolean isDestructive = false;

    @Nullable
    private ConfirmActionCallback callback;
    private boolean actionHandled = false;

    public ConfirmBottomFragment() {
    }

    public static ConfirmBottomFragment newInstance(@DrawableRes int iconRes,
                                                    @NonNull String header,
                                                    @NonNull String description) {
        return newInstance(iconRes, header, description, "Confirm", "Cancel", false);
    }

    public static ConfirmBottomFragment newInstance(@DrawableRes int iconRes,
                                                    @NonNull String header,
                                                    @NonNull String description,
                                                    @NonNull String confirmText,
                                                    @Nullable String cancelText,
                                                    boolean isDestructive) {
        ConfirmBottomFragment fragment = new ConfirmBottomFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_ICON_RES, iconRes);
        args.putString(ARG_HEADER, header);
        args.putString(ARG_DESCRIPTION, description);
        args.putString(ARG_CONFIRM_TEXT, confirmText);
        args.putString(ARG_CANCEL_TEXT, cancelText);
        args.putBoolean(ARG_IS_DESTRUCTIVE, isDestructive);
        fragment.setArguments(args);
        return fragment;
    }

    public void setCallback(@Nullable ConfirmActionCallback callback) {
        this.callback = callback;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle args = getArguments();
        if (args != null) {
            iconRes = args.getInt(ARG_ICON_RES, R.drawable.ic_shield);
            header = args.getString(ARG_HEADER, header);
            description = args.getString(ARG_DESCRIPTION, description);
            confirmText = args.getString(ARG_CONFIRM_TEXT, confirmText);
            if (args.containsKey(ARG_CANCEL_TEXT)) {
                cancelText = args.getString(ARG_CANCEL_TEXT);
            }
            isDestructive = args.getBoolean(ARG_IS_DESTRUCTIVE, false);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_confirm_bottom, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        FrameLayout frameIconBg = view.findViewById(R.id.frame_confirm_icon_bg);
        ImageView ivIcon = view.findViewById(R.id.iv_confirm_icon);
        TextView tvHeader = view.findViewById(R.id.tv_confirm_header);
        TextView tvDescription = view.findViewById(R.id.tv_confirm_description);
        MaterialButton btnConfirm = view.findViewById(R.id.btn_confirm);
        MaterialButton btnCancel = view.findViewById(R.id.btn_cancel);

        ivIcon.setImageResource(iconRes);
        tvHeader.setText(header);
        tvDescription.setText(description);
        btnConfirm.setText(confirmText);
        if (TextUtils.isEmpty(cancelText)) {
            btnCancel.setVisibility(View.GONE);
        } else {
            btnCancel.setVisibility(View.VISIBLE);
            btnCancel.setText(cancelText);
        }

        if (isDestructive) {
            int destructiveColor = Color.parseColor("#DC2626");
            int destructiveContainer = Color.parseColor("#FEE2E2");
            frameIconBg.setBackgroundTintList(ColorStateList.valueOf(destructiveContainer));
            ivIcon.setImageTintList(ColorStateList.valueOf(destructiveColor));
            btnConfirm.setBackgroundTintList(ColorStateList.valueOf(destructiveColor));
            btnConfirm.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
        } else {
            int primaryColor = ContextCompat.getColor(requireContext(), R.color.primary);
            int primaryContainer = ContextCompat.getColor(requireContext(), R.color.primary_container);
            frameIconBg.setBackgroundTintList(ColorStateList.valueOf(primaryContainer));
            ivIcon.setImageTintList(ColorStateList.valueOf(primaryColor));
            btnConfirm.setBackgroundTintList(ColorStateList.valueOf(primaryColor));
            btnConfirm.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_primary));
        }

        btnConfirm.setOnClickListener(v -> {
            actionHandled = true;
            dismiss();
            if (callback != null) {
                callback.onConfirmed();
            }
        });

        btnCancel.setOnClickListener(v -> {
            actionHandled = true;
            dismiss();
            if (callback != null) {
                callback.onCancelled();
            }
        });
    }

    @Override
    public void onCancel(@NonNull DialogInterface dialog) {
        super.onCancel(dialog);
        if (!actionHandled) {
            actionHandled = true;
            if (callback != null) {
                callback.onCancelled();
            }
        }
    }
}
