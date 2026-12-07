package com.appengers.climatechangegameapp.ui.preparedness.container;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.interfaces.AccountConflictCallback;
import com.appengers.climatechangegameapp.data.interfaces.AuthCallback;
import com.appengers.climatechangegameapp.data.interfaces.ConfirmActionCallback;
import com.appengers.climatechangegameapp.data.model.PreparednessContainerModel;
import com.appengers.climatechangegameapp.data.repository.AuthRepository;
import com.appengers.climatechangegameapp.ui.others.AccountConflictBottomFragment;
import com.appengers.climatechangegameapp.ui.others.ConfirmBottomFragment;
import com.appengers.climatechangegameapp.ui.preparedness.PreparednessViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ContainerEditFragment extends BottomSheetDialogFragment {

    private static final String ARG_CONTAINER_ID = "arg_container_id";
    private PreparednessViewModel preparednessViewModel;
    private PreparednessContainerModel preparednessContainerModel;

    @Nullable
    private String containerId;
    private boolean hasBoundInitialInputs = false;

    // summary and stuff
    private TextView tvTitle;
    private TextView tvLastUpdated;
    private TextView tvItemCount;

    // input
    private TextInputLayout tilContainerName;
    private TextInputEditText etContainerName;
    private TextInputLayout tilLocationNote;
    private TextInputEditText etLocationNote;

    // sync status~
    private MaterialCardView cardSyncStatus;
    private View viewSyncDot;
    private TextView tvSyncStatus;
    private TextView tvSyncBadge;

    private MaterialButton btnSaveContainer;
    private MaterialButton btnDeleteContainer;

    private final ActivityResultLauncher<Intent> googleSignInLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    AuthRepository.getInstance().handleGoogleSignIn(result.getData(), new AuthCallback() {
                        @Override
                        public void onSuccess(FirebaseUser user) {
                            if (!isAdded()) return;
                            String email = user.getEmail() != null ? user.getEmail() : "Google account";
                            Toast.makeText(requireContext(), "Signed in as " + email, Toast.LENGTH_SHORT).show();
                            if (preparednessViewModel != null) {
                                preparednessViewModel.refreshAndSync();
                            }
                            boolean synced = preparednessContainerModel != null && preparednessContainerModel.isSynced();
                            updateSyncStatusUi(isUserLoggedIn(), synced);
                        }

                        @Override
                        public void onError(String message) {
                            if (!isAdded()) return;
                            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                        }

                        @Override
                        public void onAccountCollision(@Nullable String email) {
                            if (!isAdded()) return;
                            showAccountConflictSheet(email);
                        }
                    });
                }
            });

    public ContainerEditFragment() {

    }

    public static ContainerEditFragment newInstance(@Nullable String containerId) {
        ContainerEditFragment fragment = new ContainerEditFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CONTAINER_ID, containerId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            containerId = getArguments().getString(ARG_CONTAINER_ID);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_container_edit, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        hasBoundInitialInputs = false;

        bindViews(view);
        setupListeners();

        preparednessViewModel = new ViewModelProvider(requireActivity()).get(PreparednessViewModel.class);
        preparednessViewModel.getContainerModel().observe(getViewLifecycleOwner(), listOfContainers -> {
            if (listOfContainers == null) return;
            for (PreparednessContainerModel container : listOfContainers) {
                if (container.getId().equals(containerId)) {
                    preparednessContainerModel = container;
                    bindContainer(container);
                    break;
                }
            }
        });

        preparednessViewModel.getSyncError().observe(getViewLifecycleOwner(), syncError -> {
            if (syncError != null && !syncError.isEmpty()) {
                Toast.makeText(requireContext(), syncError, Toast.LENGTH_LONG).show();
            }
        });

        updateSyncStatusUi(isUserLoggedIn(), false);
    }

    private void bindViews(@NonNull View view) {
        tvTitle = view.findViewById(R.id.tv_title);

        tvLastUpdated = view.findViewById(R.id.tv_last_updated);
        tvItemCount = view.findViewById(R.id.tv_item_count);

        tilContainerName = view.findViewById(R.id.til_container_name);
        etContainerName = view.findViewById(R.id.et_container_name);
        tilLocationNote = view.findViewById(R.id.til_location_note);
        etLocationNote = view.findViewById(R.id.et_location_note);

        cardSyncStatus = view.findViewById(R.id.card_sync_status);
        viewSyncDot = view.findViewById(R.id.view_sync_dot);
        tvSyncStatus = view.findViewById(R.id.tv_sync_status);
        tvSyncBadge = view.findViewById(R.id.tv_sync_badge);

        btnSaveContainer = view.findViewById(R.id.btn_save_container);
        btnDeleteContainer = view.findViewById(R.id.btn_delete_container);
    }

    private void setupListeners() {
        btnSaveContainer.setOnClickListener(v -> onSaveContainerClicked());
        btnDeleteContainer.setOnClickListener(v -> onDeleteContainerClicked());
    }

    protected void bindContainer(@Nullable PreparednessContainerModel model) {
        if (model == null) return;

        if (!hasBoundInitialInputs) {
            hasBoundInitialInputs = true;
            etContainerName.setText(model.getName());
            etLocationNote.setText(model.getLocationNote());
        }

        int count = model.getItems() != null ? model.getItemsCount() : 0;
        tvItemCount.setText(count + (count == 1 ? " item" : " items"));
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

        tvLastUpdated.setText(model.getLastUpdated() != null
                ? formatter.format(model.getLastUpdated())
                : "-");

        updateSyncStatusUi(isUserLoggedIn(), model.isSynced());
    }

    /**
     * This to update da sync status card. >.<
     * soo! it will be grey when user is not logged in :D
     */
    protected void updateSyncStatusUi(boolean isLoggedIn, boolean isSynced) {
        if (getContext() == null) return;

        if (!isLoggedIn) {
            cardSyncStatus.setAlpha(1.0f);
            cardSyncStatus.setCardBackgroundColor(
                    ContextCompat.getColor(requireContext(), R.color.surface_variant));
            cardSyncStatus.setClickable(true);
            cardSyncStatus.setFocusable(true);
            cardSyncStatus.setOnClickListener(v -> launchGoogleSignIn());

            int outlineColor = ContextCompat.getColor(requireContext(), R.color.outline);
            int mutedTextColor = ContextCompat.getColor(requireContext(), R.color.on_surface_variant);
            int primaryColor = ContextCompat.getColor(requireContext(), R.color.primary);
            int onPrimaryColor = ContextCompat.getColor(requireContext(), R.color.on_primary);

            viewSyncDot.setBackgroundTintList(ColorStateList.valueOf(outlineColor));
            tvSyncStatus.setText("Sign in required to sync");
            tvSyncStatus.setTextColor(mutedTextColor);

            tvSyncBadge.setText("Login");
            tvSyncBadge.setTextColor(onPrimaryColor);
            tvSyncBadge.setBackgroundTintList(ColorStateList.valueOf(primaryColor));
            return;
        }

        cardSyncStatus.setAlpha(1.0f);
        cardSyncStatus.setClickable(false);
        cardSyncStatus.setFocusable(false);
        cardSyncStatus.setOnClickListener(null);
        cardSyncStatus.setCardBackgroundColor(
                ContextCompat.getColor(requireContext(), R.color.background));

        if (isSynced) {
            int secondary = ContextCompat.getColor(requireContext(), R.color.secondary);
            int secondaryContainer = ContextCompat.getColor(requireContext(), R.color.secondary_container);
            int onSecondaryContainer = ContextCompat.getColor(requireContext(), R.color.on_secondary_container);

            viewSyncDot.setBackgroundTintList(ColorStateList.valueOf(secondary));
            tvSyncStatus.setText("Synced to cloud");
            tvSyncStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface));

            tvSyncBadge.setText("Synced");
            tvSyncBadge.setTextColor(onSecondaryContainer);
            tvSyncBadge.setBackgroundTintList(ColorStateList.valueOf(secondaryContainer));
        } else {
            int tertiary = ContextCompat.getColor(requireContext(), R.color.tertiary);
            int tertiaryContainer = ContextCompat.getColor(requireContext(), R.color.tertiary_container);
            int onTertiaryContainer = ContextCompat.getColor(requireContext(), R.color.on_tertiary_container);

            viewSyncDot.setBackgroundTintList(ColorStateList.valueOf(tertiary));
            tvSyncStatus.setText("Pending cloud sync");
            tvSyncStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface));

            tvSyncBadge.setText("Pending");
            tvSyncBadge.setTextColor(onTertiaryContainer);
            tvSyncBadge.setBackgroundTintList(ColorStateList.valueOf(tertiaryContainer));

            cardSyncStatus.setClickable(true);
            cardSyncStatus.setFocusable(true);
            cardSyncStatus.setOnClickListener(v -> {
                if (preparednessViewModel != null) {
                    Toast.makeText(requireContext(), "Retrying cloud sync...", Toast.LENGTH_SHORT).show();
                    preparednessViewModel.refreshAndSync();
                }
            });
        }
    }

    protected boolean isUserLoggedIn() {
        AuthRepository authRepo = AuthRepository.getInstance();
        return authRepo.getCurrentUser() != null && !authRepo.isGuest();
    }

    private void launchGoogleSignIn() {
        if (getContext() == null) return;
        Intent signInIntent = AuthRepository.getInstance().getGoogleSignInIntent(requireContext());
        googleSignInLauncher.launch(signInIntent);
    }

    private void showAccountConflictSheet(@Nullable String email) {
        AccountConflictBottomFragment conflictSheet = AccountConflictBottomFragment.newInstance(email);
        conflictSheet.setCallback(new AccountConflictCallback() {
            @Override
            public void onMergeAndSignIn() {
                completePendingSignIn(false);
            }

            @Override
            public void onOverwriteLocalAndSignIn() {
                completePendingSignIn(true);
            }

            @Override
            public void onCancelled() {
                AuthRepository.getInstance().clearPendingCredential();
            }
        });
        conflictSheet.show(getChildFragmentManager(), "AccountConflictBottomSheet");
    }

    private void completePendingSignIn(boolean replaceLocalData) {
        AuthRepository.getInstance().signInWithPendingCredential(new AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                if (!isAdded()) return;
                String email = user.getEmail() != null ? user.getEmail() : "Google account";
                if (replaceLocalData) {
                    Toast.makeText(requireContext(), "Signed in as " + email, Toast.LENGTH_SHORT).show();
                    if (preparednessViewModel != null) {
                        preparednessViewModel.replaceLocalWithCloud();
                    }
                    dismiss();
                } else {
                    Toast.makeText(requireContext(), "Signed in & merged as " + email, Toast.LENGTH_SHORT).show();
                    if (preparednessViewModel != null) {
                        preparednessViewModel.refreshAndSync();
                    }
                    boolean synced = preparednessContainerModel != null && preparednessContainerModel.isSynced();
                    updateSyncStatusUi(isUserLoggedIn(), synced);
                }
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    // these r the actions

    protected void onSaveContainerClicked() {
        String name = etContainerName.getText() != null
                ? etContainerName.getText().toString().trim() : "";
        String locationNote = etLocationNote.getText() != null
                ? etLocationNote.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name)) {
            tilContainerName.setError("Container name is required");
            return;
        }
        tilContainerName.setError(null);

        if (preparednessContainerModel == null) {
            dismiss();
            return;
        }

        PreparednessContainerModel updated = new PreparednessContainerModel(
                preparednessContainerModel.getId(),
                name,
                locationNote,
                preparednessContainerModel.getItems(),
                new Date(),
                false
        );
        preparednessViewModel.upsertContainer(updated);
        dismiss();
    }

    protected void onDeleteContainerClicked() {
        String name = etContainerName.getText() != null
                ? etContainerName.getText().toString().trim() : "";
        String description = TextUtils.isEmpty(name)
                ? "This will permanently delete this container and all items inside. This action cannot be undone!!"
                : "This will permanently delete \"" + name + "\" and all items inside. This action cannot be undone!!";

        ConfirmBottomFragment confirmSheet = ConfirmBottomFragment.newInstance(
                R.drawable.ic_personal_bag,
                "Delete Container?",
                description,
                "Yes, Delete Container",
                "Cancel",
                true
        );
        confirmSheet.setCallback(new ConfirmActionCallback() {
            @Override
            public void onConfirmed() {
                onConfirmDelete();
            }

        });
        confirmSheet.show(getChildFragmentManager(), "ConfirmDeleteBottomSheet");
    }

    protected void onConfirmDelete() {
        preparednessViewModel.deleteContainer(containerId);
        dismiss();
    }
}
