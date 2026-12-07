package com.appengers.climatechangegameapp.ui.others;

import android.content.DialogInterface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.interfaces.AccountConflictCallback;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;

public class AccountConflictBottomFragment extends BottomSheetDialogFragment {

    private static final String ARG_EMAIL = "email";

    @Nullable
    private String email;
    @Nullable
    private AccountConflictCallback callback;
    private boolean actionHandled = false;

    public AccountConflictBottomFragment() {
    }

    public static AccountConflictBottomFragment newInstance(@Nullable String email) {
        AccountConflictBottomFragment fragment = new AccountConflictBottomFragment();
        Bundle args = new Bundle();
        args.putString(ARG_EMAIL, email);
        fragment.setArguments(args);
        return fragment;
    }

    public void setCallback(@Nullable AccountConflictCallback callback) {
        this.callback = callback;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            email = getArguments().getString(ARG_EMAIL);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_account_conflict_bottom, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvDescription = view.findViewById(R.id.tv_conflict_description);
        MaterialButton btnMerge = view.findViewById(R.id.btn_conflict_merge);
        MaterialButton btnOverwrite = view.findViewById(R.id.btn_conflict_overwrite);
        MaterialButton btnCancel = view.findViewById(R.id.btn_conflict_cancel);

        if (!TextUtils.isEmpty(email)) {
            tvDescription.setText("The account " + email + " already has cloud data. Choose whether to sign in and merge your local data (kits), or overwrite local data with your cloud account.");
        }

        btnMerge.setOnClickListener(v -> {
            actionHandled = true;
            dismiss();
            if (callback != null) {
                callback.onMergeAndSignIn();
            }
        });

        btnOverwrite.setOnClickListener(v -> {
            actionHandled = true;
            dismiss();
            if (callback != null) {
                callback.onOverwriteLocalAndSignIn();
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
