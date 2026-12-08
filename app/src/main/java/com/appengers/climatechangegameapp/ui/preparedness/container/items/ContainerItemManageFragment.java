package com.appengers.climatechangegameapp.ui.preparedness.container.items;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.model.PreparednessCategory;
import com.appengers.climatechangegameapp.data.model.PreparednessContainerModel;
import com.appengers.climatechangegameapp.data.model.PreparednessItem;
import com.appengers.climatechangegameapp.ui.preparedness.PreparednessViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

/**
 * this is to manage the items: edit/new basically in the same one
 */
public class ContainerItemManageFragment extends Fragment {

    public static final String ARG_CONTAINER_ID = "arg_container_id";
    public static final String ARG_ITEM_ID = "arg_item_id";

    @Nullable
    private String containerId;
    @Nullable
    private String itemId;

    private PreparednessViewModel preparednessViewModel;
    @Nullable
    private PreparednessItem existingItem;
    private boolean hasBoundExistingItem = false;

    private MaterialButton btnClose;
    private TextView tvManageTitle;

    private NestedScrollView nsvManageItem;
    private TextInputLayout tilItemName;
    private TextInputEditText etItemName;
    private ChipGroup chipGroupCategory;
    private final Map<PreparednessCategory, Chip> categoryChipMap = new LinkedHashMap<>();

    private TextInputLayout tilItemQuantity;
    private TextInputEditText etItemQuantity;
    private TextInputLayout tilItemUnit;
    private TextInputEditText etItemUnit;

    private ChipGroup chipGroupMaintenance;
    private Chip chipCycle15d;
    private Chip chipCycle30d;
    private Chip chipCycle90d;
    private Chip chipCycle180d;

    private MaterialCardView cardExpirationDate;
    private TextView tvExpirationDate;
    private MaterialButton btnClearExpiration;

    private TextInputLayout tilItemNotes;
    private TextInputEditText etItemNotes;
    private MaterialButton btnSaveItem;

    @Nullable
    private Date selectedExpiresAt;
    private final SimpleDateFormat dateFormatter = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    public ContainerItemManageFragment() {

    }

    public static ContainerItemManageFragment newInstance(@NonNull String containerId, @Nullable String itemId) {
        ContainerItemManageFragment fragment = new ContainerItemManageFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CONTAINER_ID, containerId);
        if (itemId != null) {
            args.putString(ARG_ITEM_ID, itemId);
        }
        fragment.setArguments(args);
        return fragment;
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
        return inflater.inflate(R.layout.fragment_container_item_manage, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        hasBoundExistingItem = false;

        preparednessViewModel = new ViewModelProvider(requireActivity())
                .get(PreparednessViewModel.class);

        if (!TextUtils.isEmpty(containerId)) {
            preparednessViewModel.selectContainer(containerId);
        }

        bindViews(view);
        applyWindowInsets(view);
        setupCategoryChips();
        setupModeUi();
        setupListeners();

        if (!TextUtils.isEmpty(itemId)) {
            preparednessViewModel.getContainerModel().observe(getViewLifecycleOwner(), containers -> {
                if (hasBoundExistingItem || containers == null) return;
                PreparednessItem found = findItem(containers, containerId, itemId);
                if (found != null) {
                    hasBoundExistingItem = true;
                    existingItem = found;
                    bindExistingItem(found);
                }
            });
        }
    }

    private void bindViews(@NonNull View view) {
        nsvManageItem = view.findViewById(R.id.nsv_manage_item);
        btnClose = view.findViewById(R.id.btn_close);
        tvManageTitle = view.findViewById(R.id.tv_manage_title);

        tilItemName = view.findViewById(R.id.til_item_name);
        etItemName = view.findViewById(R.id.et_item_name);
        chipGroupCategory = view.findViewById(R.id.chip_group_item_category);

        tilItemQuantity = view.findViewById(R.id.til_item_quantity);
        etItemQuantity = view.findViewById(R.id.et_item_quantity);
        tilItemUnit = view.findViewById(R.id.til_item_unit);
        etItemUnit = view.findViewById(R.id.et_item_unit);

        chipGroupMaintenance = view.findViewById(R.id.chip_group_maintenance);
        chipCycle15d = view.findViewById(R.id.chip_cycle_15d);
        chipCycle30d = view.findViewById(R.id.chip_cycle_30d);
        chipCycle90d = view.findViewById(R.id.chip_cycle_90d);
        chipCycle180d = view.findViewById(R.id.chip_cycle_180d);

        cardExpirationDate = view.findViewById(R.id.card_expiration_date);
        tvExpirationDate = view.findViewById(R.id.tv_expiration_date);
        btnClearExpiration = view.findViewById(R.id.btn_clear_expiration);

        tilItemNotes = view.findViewById(R.id.til_item_notes);
        etItemNotes = view.findViewById(R.id.et_item_notes);
        btnSaveItem = view.findViewById(R.id.btn_save_item);
    }

    private void setupCategoryChips() {
        chipGroupCategory.removeAllViews();
        categoryChipMap.clear();

        float density = getResources().getDisplayMetrics().density;
        for (PreparednessCategory category : PreparednessCategory.values()) {
            Chip chip = new Chip(requireContext(), null, com.google.android.material.R.attr.chipStyle);
            chip.setId(View.generateViewId());
            chip.setText(category.getCategory());
            chip.setTag(category);
            chip.setCheckable(true);
            chip.setCheckedIconVisible(false);
            chip.setChipCornerRadius(density * 20f);
            chip.setChipStrokeWidth(density * 1f);
            chip.setChipBackgroundColor(ContextCompat.getColorStateList(requireContext(), R.color.selector_chip_bg));
            chip.setTextColor(ContextCompat.getColorStateList(requireContext(), R.color.selector_chip_text));
            chip.setChipStrokeColor(ContextCompat.getColorStateList(requireContext(), R.color.selector_chip_stroke));
            chip.setTextSize(12.5f);
            chip.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.jakarta_sans_semi_bold));
            chip.setEnsureMinTouchTargetSize(false);

            categoryChipMap.put(category, chip);
            chipGroupCategory.addView(chip);
        }

        Chip defaultChip = categoryChipMap.get(PreparednessCategory.MEDICAL);
        if (defaultChip != null) {
            defaultChip.setChecked(true);
        }
    }

    private void setupModeUi() {
        boolean isEditMode = !TextUtils.isEmpty(itemId);
        tvManageTitle.setText(isEditMode ? "Edit Item" : "Add Item");
        btnSaveItem.setText(isEditMode ? "Save Changes" : "Add Item");
        updateExpirationDateUi();
    }

    private void applyWindowInsets(@NonNull View rootView) {
        final int baseRootBottom = rootView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets navInsets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.navigationBars() | WindowInsetsCompat.Type.displayCutout());
            Insets imeInsets = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomInset = Math.max(navInsets.bottom, imeInsets.bottom);

            v.setPadding(
                    v.getPaddingLeft(),
                    v.getPaddingTop(),
                    v.getPaddingRight(),
                    baseRootBottom + bottomInset
            );

            if (imeInsets.bottom > 0 && nsvManageItem != null) {
                nsvManageItem.post(this::scrollFocusedFieldAboveKeyboard);
            }
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(rootView);
    }

    private void scrollFocusedFieldAboveKeyboard() {
        if (nsvManageItem == null || getView() == null || nsvManageItem.getChildCount() == 0) return;
        View targetLayout = null;
        if (etItemNotes != null && etItemNotes.hasFocus()) {
            targetLayout = tilItemNotes;
        } else if ((etItemQuantity != null && etItemQuantity.hasFocus())
                || (etItemUnit != null && etItemUnit.hasFocus())) {
            targetLayout = (View) tilItemQuantity.getParent();
        }
        if (targetLayout == null) return;

        View scrollRoot = nsvManageItem.getChildAt(0);
        int topInScrollContent = targetLayout.getTop();
        View current = targetLayout;
        while (current.getParent() instanceof View && current.getParent() != scrollRoot) {
            current = (View) current.getParent();
            topInScrollContent += current.getTop();
        }

        int paddingOffset = Math.round(12 * getResources().getDisplayMetrics().density);
        int scrollY = Math.max(0, topInScrollContent - paddingOffset);
        nsvManageItem.smoothScrollTo(0, scrollY);
    }

    private void setupListeners() {
        btnClose.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        if (etItemNotes != null) {
            etItemNotes.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus && nsvManageItem != null) {
                    nsvManageItem.postDelayed(this::scrollFocusedFieldAboveKeyboard, 120L);
                }
            });
        }

        cardExpirationDate.setOnClickListener(v -> showExpirationDatePicker());
        btnClearExpiration.setOnClickListener(v -> {
            selectedExpiresAt = null;
            updateExpirationDateUi();
        });

        btnSaveItem.setOnClickListener(v -> onSaveItemClicked());
    }

    private void bindExistingItem(@NonNull PreparednessItem item) {
        etItemName.setText(item.getName());
        etItemQuantity.setText(String.valueOf(Math.max(item.getQuantity(), 0)));
        etItemUnit.setText(item.getUnit());
        etItemNotes.setText(item.getNotes());

        PreparednessCategory cat = item.getCategory() != null
                ? item.getCategory() : PreparednessCategory.OTHERS;
        Chip categoryChip = categoryChipMap.get(cat);
        if (categoryChip != null) {
            categoryChip.setChecked(true);
        }

        selectMaintenanceCycleChip(item.getCheckIntervalDays());

        selectedExpiresAt = item.getExpiresAt();
        updateExpirationDateUi();
    }

    private void selectMaintenanceCycleChip(int days) {
        if (days == 15) {
            chipCycle15d.setChecked(true);
        } else if (days == 90) {
            chipCycle90d.setChecked(true);
        } else if (days == 180) {
            chipCycle180d.setChecked(true);
        } else {
            chipCycle30d.setChecked(true);
        }
    }

    private int getSelectedMaintenanceCycleDays() {
        int checkedId = chipGroupMaintenance.getCheckedChipId();
        if (checkedId == R.id.chip_cycle_15d) return 15;
        if (checkedId == R.id.chip_cycle_90d) return 90;
        if (checkedId == R.id.chip_cycle_180d) return 180;
        return 30;
    }

    @NonNull
    private PreparednessCategory getSelectedCategory() {
        int checkedId = chipGroupCategory.getCheckedChipId();
        if (checkedId != View.NO_ID) {
            View chip = chipGroupCategory.findViewById(checkedId);
            if (chip != null && chip.getTag() instanceof PreparednessCategory) {
                return (PreparednessCategory) chip.getTag();
            }
        }
        return PreparednessCategory.OTHERS;
    }

    private void showExpirationDatePicker() {
        long initialSelection = selectedExpiresAt != null
                ? selectedExpiresAt.getTime()
                : MaterialDatePicker.todayInUtcMilliseconds();

        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Expiration Date")
                .setSelection(initialSelection)
                .build();

        picker.addOnPositiveButtonClickListener(selection -> {
            if (selection == null) return;
            Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            utc.setTimeInMillis(selection);

            Calendar local = Calendar.getInstance();
            local.set(
                    utc.get(Calendar.YEAR),
                    utc.get(Calendar.MONTH),
                    utc.get(Calendar.DAY_OF_MONTH),
                    23, 59, 59
            );
            local.set(Calendar.MILLISECOND, 0);
            selectedExpiresAt = local.getTime();
            updateExpirationDateUi();
        });

        picker.show(getChildFragmentManager(), "ExpirationDatePicker");
    }

    private void updateExpirationDateUi() {
        if (selectedExpiresAt != null) {
            tvExpirationDate.setText(dateFormatter.format(selectedExpiresAt));
            btnClearExpiration.setVisibility(View.VISIBLE);
        } else {
            tvExpirationDate.setText("No expiration date");
            btnClearExpiration.setVisibility(View.GONE);
        }
    }

    private void onSaveItemClicked() {
        String name = etItemName.getText() != null
                ? etItemName.getText().toString().trim() : "";
        String qtyText = etItemQuantity.getText() != null
                ? etItemQuantity.getText().toString().trim() : "";
        String unit = etItemUnit.getText() != null
                ? etItemUnit.getText().toString().trim() : "";
        String notes = etItemNotes.getText() != null
                ? etItemNotes.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name)) {
            tilItemName.setError("Item name is required");
            return;
        }
        tilItemName.setError(null);

        int quantity;
        try {
            quantity = Integer.parseInt(qtyText);
        } catch (NumberFormatException e) {
            quantity = -1;
        }
        if (quantity < 0) {
            tilItemQuantity.setError("Enter a valid quantity (0 or more)");
            return;
        }
        tilItemQuantity.setError(null);

        int cycleDays = getSelectedMaintenanceCycleDays();
        PreparednessCategory category = getSelectedCategory();
        Date now = new Date();

        PreparednessItem itemToSave;
        if (existingItem != null) {
            Date lastCheckedAt = existingItem.getLastCheckedAt() != null
                    ? existingItem.getLastCheckedAt() : now;
            Date nextCheckAt = new Date(lastCheckedAt.getTime() + cycleDays * 24L * 60 * 60 * 1000);

            itemToSave = new PreparednessItem(
                    existingItem.getId(),
                    containerId,
                    name,
                    category,
                    quantity,
                    unit,
                    cycleDays,
                    notes,
                    now,
                    selectedExpiresAt,
                    lastCheckedAt,
                    nextCheckAt
            );
        } else {
            itemToSave = new PreparednessItem();
            itemToSave.setBagId(containerId);
            itemToSave.setName(name);
            itemToSave.setCategory(category);
            itemToSave.setQuantity(quantity);
            itemToSave.setUnit(unit);
            itemToSave.setCheckIntervalDays(cycleDays);
            itemToSave.setNotes(notes);
            itemToSave.setUpdatedAt(now);
            itemToSave.setExpiresAt(selectedExpiresAt);
            itemToSave.markChecked();
        }

        preparednessViewModel.upsertItem(itemToSave);
        if (getView() != null) {
            Navigation.findNavController(getView()).navigateUp();
        }
    }

    @Nullable
    private static PreparednessItem findItem(@NonNull List<PreparednessContainerModel> containers, @Nullable String targetContainerId, @NonNull String targetItemId) {
        for (PreparednessContainerModel container : containers) {
            if (targetContainerId != null && !targetContainerId.equals(container.getId())) {
                continue;
            }
            if (container.getItems() == null) continue;
            for (PreparednessItem item : container.getItems()) {
                if (targetItemId.equals(item.getId())) {
                    return item;
                }
            }
        }
        return null;
    }
}
