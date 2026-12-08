package com.appengers.climatechangegameapp.ui.preparedness.container.items;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.interfaces.ConfirmActionCallback;
import com.appengers.climatechangegameapp.data.interfaces.ItemEditListener;
import com.appengers.climatechangegameapp.data.model.PreparednessCategory;
import com.appengers.climatechangegameapp.data.model.PreparednessContainerModel;
import com.appengers.climatechangegameapp.data.model.PreparednessItem;
import com.appengers.climatechangegameapp.data.model.PreparednessItemStatus;
import com.appengers.climatechangegameapp.ui.others.ConfirmBottomFragment;
import com.appengers.climatechangegameapp.ui.preparedness.PreparednessViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ContainerItemViewFragment extends BottomSheetDialogFragment {

    public static final String ARG_CONTAINER_ID = "arg_container_id";
    public static final String ARG_ITEM_ID = "arg_item_id";

    @Nullable
    private String containerId;
    @Nullable
    private String itemId;

    private PreparednessViewModel preparednessViewModel;
    @Nullable
    private PreparednessItem currentItem;
    @Nullable
    private ItemEditListener editListener;

    private LinearLayout layoutItemDetail;
    private LinearLayout layoutMoveBag;

    // summary metadata
    private TextView tvName;
    private TextView tvCategory;
    private TextView tvStatus;

    // the quantity stepper thing
    private TextView tvUnit;
    private TextView tvQuantity;
    private MaterialButton btnQtyMinus;
    private MaterialButton btnQtyPlus;

    // item view detail
    private TextView tvExpiresAt;
    private TextView tvCheckCycle;
    private TextView tvLastChecked;
    private TextView tvNextCheck;
    private TextView tvNotes;

    // actions
    private MaterialButton btnMarkChecked;
    private MaterialButton btnEditItem;
    private MaterialButton btnMoveItem;
    private MaterialButton btnDeleteItem;

    // the move bags view stuff
    private MaterialButton btnBackFromMove;
    private AutoCompleteTextView dropdownTargetBag;
    private MaterialButton btnConfirmMove;

    private final List<ContainerOption> otherBags = new ArrayList<>();
    @Nullable
    private String selectedTargetContainerId;
    @Nullable
    private String selectedTargetContainerName;

    private final SimpleDateFormat dateFormatter = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    public ContainerItemViewFragment() {

    }

    public static ContainerItemViewFragment newInstance(@NonNull String containerId, @NonNull String itemId) {
        ContainerItemViewFragment fragment = new ContainerItemViewFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CONTAINER_ID, containerId);
        args.putString(ARG_ITEM_ID, itemId);
        fragment.setArguments(args);
        return fragment;
    }

    public void setEditListener(@Nullable ItemEditListener editListener) {
        this.editListener = editListener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            containerId = getArguments().getString(ARG_CONTAINER_ID);
            itemId = getArguments().getString(ARG_ITEM_ID);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_container_item_view, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        preparednessViewModel = new ViewModelProvider(requireActivity()).get(PreparednessViewModel.class);

        if (!TextUtils.isEmpty(containerId) && !TextUtils.isEmpty(itemId)) {
            preparednessViewModel.selectItem(containerId, itemId);
        }

        bindViews(view);
        setupListeners();
        showDetailState();

        preparednessViewModel.getContainerModel().observe(getViewLifecycleOwner(), this::onContainersUpdated);
    }

    private void bindViews(@NonNull View view) {
        layoutItemDetail = view.findViewById(R.id.layout_item_detail);
        layoutMoveBag = view.findViewById(R.id.layout_move_bag);

        tvName = view.findViewById(R.id.tv_view_item_name);
        tvCategory = view.findViewById(R.id.tv_view_item_category);
        tvStatus = view.findViewById(R.id.tv_view_item_status);

        tvUnit = view.findViewById(R.id.tv_view_item_unit);
        tvQuantity = view.findViewById(R.id.tv_view_item_quantity);
        btnQtyMinus = view.findViewById(R.id.btn_qty_minus);
        btnQtyPlus = view.findViewById(R.id.btn_qty_plus);

        tvExpiresAt = view.findViewById(R.id.tv_view_expires_at);
        tvCheckCycle = view.findViewById(R.id.tv_view_check_cycle);
        tvLastChecked = view.findViewById(R.id.tv_view_last_checked);
        tvNextCheck = view.findViewById(R.id.tv_view_next_check);
        tvNotes = view.findViewById(R.id.tv_view_item_notes);

        btnMarkChecked = view.findViewById(R.id.btn_mark_checked);
        btnEditItem = view.findViewById(R.id.btn_edit_item);
        btnMoveItem = view.findViewById(R.id.btn_move_item);
        btnDeleteItem = view.findViewById(R.id.btn_delete_item);

        btnBackFromMove = view.findViewById(R.id.btn_back_from_move);
        dropdownTargetBag = view.findViewById(R.id.dropdown_target_bag);
        btnConfirmMove = view.findViewById(R.id.btn_confirm_move);
    }

    private void setupListeners() {
        btnQtyMinus.setOnClickListener(v -> adjustQuantity(-1));
        btnQtyPlus.setOnClickListener(v -> adjustQuantity(1));

        btnMarkChecked.setOnClickListener(v -> {
            if (TextUtils.isEmpty(containerId) || TextUtils.isEmpty(itemId)) return;
            preparednessViewModel.markItemChecked(containerId, itemId);
            dismiss();
        });

        btnEditItem.setOnClickListener(v -> {
            if (TextUtils.isEmpty(containerId) || TextUtils.isEmpty(itemId)) return;
            String cId = containerId;
            String iId = itemId;
            dismiss();
            if (editListener != null) {
                editListener.onEditItem(cId, iId);
            }
        });

        btnMoveItem.setOnClickListener(v -> {
            if (otherBags.isEmpty()) {
                Toast.makeText(requireContext(), "Make one new container before moving!", Toast.LENGTH_SHORT).show();
                return;
            }
            showMoveBagState();
        });

        btnBackFromMove.setOnClickListener(v -> showDetailState());

        dropdownTargetBag.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < otherBags.size()) {
                ContainerOption option = otherBags.get(position);
                selectedTargetContainerId = option.id;
                selectedTargetContainerName = option.name;
                btnConfirmMove.setEnabled(true);
            }
        });

        btnConfirmMove.setOnClickListener(v -> {
            if (TextUtils.isEmpty(containerId) || TextUtils.isEmpty(itemId) || TextUtils.isEmpty(selectedTargetContainerId)) {
                return;
            }
            String itemName = currentItem != null && !TextUtils.isEmpty(currentItem.getName())
                    ? currentItem.getName() : "Item";
            String targetName = !TextUtils.isEmpty(selectedTargetContainerName)
                    ? selectedTargetContainerName : "selected bag";

            preparednessViewModel.moveItem(containerId, selectedTargetContainerId, itemId);

            ConfirmBottomFragment successSheet = ConfirmBottomFragment.newInstance(
                    R.drawable.ic_check,
                    "Success!",
                    "\"" + itemName + "\" has been moved to " + targetName + ".",
                    "Dismiss",
                    "",
                    false
            );
            FragmentManager parentFm = getParentFragmentManager();
            dismiss();
            successSheet.show(parentFm, "MoveItemSuccessBottomSheet");
        });

        btnDeleteItem.setOnClickListener(v -> onDeleteItemClicked());
    }

    private void onContainersUpdated(@Nullable List<PreparednessContainerModel> containers) {
        if (containers == null) return;

        otherBags.clear();
        PreparednessItem found = null;

        for (PreparednessContainerModel container : containers) {
            if (container == null) continue;
            if (containerId != null && containerId.equals(container.getId())) {
                if (container.getItems() != null && itemId != null) {
                    for (PreparednessItem item : container.getItems()) {
                        if (itemId.equals(item.getId())) {
                            found = item;
                            break;
                        }
                    }
                }
            } else {
                String label = !TextUtils.isEmpty(container.getName())
                        ? container.getName() : "Unnamed Kit";
                otherBags.add(new ContainerOption(container.getId(), label));
            }
        }

        if (found != null) {
            currentItem = found;
            bindItem(found);
        }
        refreshMoveBagDropdown();
    }

    private void bindItem(@NonNull PreparednessItem item) {
        tvName.setText(!TextUtils.isEmpty(item.getName()) ? item.getName() : "Unnamed Item");

        PreparednessCategory cat = item.getCategory() != null
                ? item.getCategory() : PreparednessCategory.OTHERS;
        tvCategory.setText(cat.getCategory());

        bindStatusBadge(item.getStatus());

        int qty = Math.max(item.getQuantity(), 0);
        updateQuantityUi(qty, item.getUnit());

        tvExpiresAt.setText(item.getExpiresAt() != null
                ? dateFormatter.format(item.getExpiresAt())
                : "No expiry");

        int cycle = item.getCheckIntervalDays();
        tvCheckCycle.setText(cycle > 0 ? "Every " + cycle + " days" : "Not set");

        tvLastChecked.setText(item.getLastCheckedAt() != null
                ? dateFormatter.format(item.getLastCheckedAt())
                : "Never");

        tvNextCheck.setText(item.getNextCheckAt() != null
                ? dateFormatter.format(item.getNextCheckAt())
                : "Not scheduled");

        if (!TextUtils.isEmpty(item.getNotes())) {
            tvNotes.setText(item.getNotes());
            tvNotes.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface));
        } else {
            tvNotes.setText("No notes added!");
            tvNotes.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface_variant));
        }
    }

    private void adjustQuantity(int delta) {
        if (currentItem == null || TextUtils.isEmpty(containerId)) return;

        int currentQty = Math.max(currentItem.getQuantity(), 0);
        int updatedQty = Math.max(0, currentQty + delta);
        if (updatedQty == currentQty) return;

        updateQuantityUi(updatedQty, currentItem.getUnit());

        PreparednessItem updated = new PreparednessItem(
                currentItem.getId(),
                containerId,
                currentItem.getName(),
                currentItem.getCategory(),
                updatedQty,
                currentItem.getUnit(),
                currentItem.getCheckIntervalDays(),
                currentItem.getNotes(),
                new Date(),
                currentItem.getExpiresAt(),
                currentItem.getLastCheckedAt(),
                currentItem.getNextCheckAt()
        );
        currentItem = updated;
        preparednessViewModel.selectContainer(containerId);
        preparednessViewModel.upsertItem(updated);
    }

    private void updateQuantityUi(int quantity, @Nullable String unit) {
        tvQuantity.setText(String.valueOf(quantity));
        tvUnit.setText(!TextUtils.isEmpty(unit)
                ? "Stock (" + unit.trim() + ")"
                : "Stock count");

        boolean canDecrement = quantity > 0;
        btnQtyMinus.setEnabled(canDecrement);
        btnQtyMinus.setAlpha(canDecrement ? 1.0f : 0.4f);
    }

    private void bindStatusBadge(@NonNull PreparednessItemStatus status) {
        String label;
        int bgColor;
        int textColor;

        switch (status) {
            case STATUS_EXPIRED:
                label = "Expired";
                bgColor = Color.parseColor("#FEE2E2");
                textColor = Color.parseColor("#991B1B");
                break;
            case STATUS_EXPIRED_SOON:
                label = "Expiring Soon";
                bgColor = Color.parseColor("#FFEDD5");
                textColor = Color.parseColor("#9A3412");
                break;
            case STATUS_CHECKED_DUE:
                label = "Check Due";
                bgColor = ContextCompat.getColor(requireContext(), R.color.tertiary_container);
                textColor = ContextCompat.getColor(requireContext(), R.color.on_tertiary_container);
                break;
            case STATUS_CHECK_SOON:
                label = "Check Soon";
                bgColor = ContextCompat.getColor(requireContext(), R.color.tertiary_container);
                textColor = ContextCompat.getColor(requireContext(), R.color.on_tertiary_container);
                break;
            case STATUS_READY:
            default:
                label = "Ready";
                bgColor = ContextCompat.getColor(requireContext(), R.color.secondary_container);
                textColor = ContextCompat.getColor(requireContext(), R.color.on_secondary_container);
                break;
        }

        tvStatus.setText(label);
        tvStatus.setBackgroundTintList(ColorStateList.valueOf(bgColor));
        tvStatus.setTextColor(textColor);
    }

    private void refreshMoveBagDropdown() {
        if (getContext() == null) return;
        ArrayAdapter<ContainerOption> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                otherBags
        );
        dropdownTargetBag.setAdapter(adapter);
    }

    private void showDetailState() {
        layoutItemDetail.setVisibility(View.VISIBLE);
        layoutMoveBag.setVisibility(View.GONE);
    }

    private void showMoveBagState() {
        selectedTargetContainerId = null;
        selectedTargetContainerName = null;
        dropdownTargetBag.setText("", false);
        btnConfirmMove.setEnabled(false);
        layoutItemDetail.setVisibility(View.GONE);
        layoutMoveBag.setVisibility(View.VISIBLE);
    }

    private void onDeleteItemClicked() {
        String name = currentItem != null && !TextUtils.isEmpty(currentItem.getName())
                ? currentItem.getName() : "this item";

        ConfirmBottomFragment confirmSheet = ConfirmBottomFragment.newInstance(
                R.drawable.ic_personal_bag,
                "Delete Item?",
                "This will permanently remove \"" + name + "\" from this bag. This action cannot be undone.",
                "Yes, Delete Item",
                "Cancel",
                true
        );
        confirmSheet.setCallback(new ConfirmActionCallback() {
            @Override
            public void onConfirmed() {
                if (!TextUtils.isEmpty(containerId) && !TextUtils.isEmpty(itemId)) {
                    preparednessViewModel.deleteItem(containerId, itemId);
                }
                dismiss();
            }
        });
        confirmSheet.show(getChildFragmentManager(), "ConfirmDeleteItemBottomSheet");
    }

    private static class ContainerOption {
        final String id;
        final String name;

        ContainerOption(String id, String name) {
            this.id = id;
            this.name = name;
        }

        @NonNull
        @Override
        public String toString() {
            return name;
        }
    }
}
