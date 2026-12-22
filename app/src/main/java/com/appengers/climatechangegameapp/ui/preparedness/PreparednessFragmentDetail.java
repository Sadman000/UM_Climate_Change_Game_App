package com.appengers.climatechangegameapp.ui.preparedness;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.enums.PreparednessCategory;
import com.appengers.climatechangegameapp.data.model.PreparednessContainerModel;
import com.appengers.climatechangegameapp.data.model.PreparednessItem;
import com.appengers.climatechangegameapp.data.enums.PreparednessItemStatus;
import com.appengers.climatechangegameapp.ui.preparedness.container.items.ContainerItemManageFragment;
import com.appengers.climatechangegameapp.ui.preparedness.container.items.ContainerItemViewFragment;
import com.appengers.climatechangegameapp.ui.preparedness.container.items.PreparednessItemAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class PreparednessFragmentDetail extends Fragment {

    public static final String ARG_CONTAINER_ID = "arg_container_id";

    @Nullable
    private String containerId;
    private PreparednessViewModel preparednessViewModel;

    private MaterialButton btnBack;
    private TextView tvContainerName;
    private TextView tvContainerLocation;

    // filter & searchss
    private TextInputEditText etSearchItems;
    private ChipGroup chipGroupCategories;
    private Chip chipAll;
    private final List<Chip> categoryChips = new ArrayList<>();

    // list and the empty items
    private TextView tvItemCountSummary;
    private RecyclerView rvContainerItems;
    private LinearLayout layoutEmptyItems;
    private TextView tvEmptyItemsTitle;
    private TextView tvEmptyItemsDesc;
    private MaterialButton btnAddItem;

    private PreparednessItemAdapter adapter;
    private final List<PreparednessItem> allItems = new ArrayList<>();
    private final Set<PreparednessCategory> selectedCategories = new HashSet<>();
    private String searchQuery = "";
    private boolean isUpdatingChips = false;

    public PreparednessFragmentDetail() {

    }

    public static PreparednessFragmentDetail newInstance(@NonNull String containerId) {
        PreparednessFragmentDetail fragment = new PreparednessFragmentDetail();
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
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_preparedness_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        preparednessViewModel = new ViewModelProvider(requireActivity()).get(PreparednessViewModel.class);

        if (!TextUtils.isEmpty(containerId)) {
            preparednessViewModel.selectContainer(containerId);
        }

        bindViews(view);
        applyWindowInsets(view);
        setupRecyclerView();
        setupCategoryChips();
        setupListeners();

        preparednessViewModel.getSelectedContainer().observe(getViewLifecycleOwner(), this::bindContainer);
    }

    private void applyWindowInsets(@NonNull View rootView) {
        final int baseListBottom = rvContainerItems.getPaddingBottom();
        final int baseEmptyBottom = layoutEmptyItems.getPaddingBottom();
        final int baseFabBottomMargin = btnAddItem.getLayoutParams() instanceof ViewGroup.MarginLayoutParams
                ? ((ViewGroup.MarginLayoutParams) btnAddItem.getLayoutParams()).bottomMargin
                : Math.round(20 * getResources().getDisplayMetrics().density);

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets navInsets = windowInsets.getInsets(WindowInsetsCompat.Type.navigationBars() | WindowInsetsCompat.Type.displayCutout());
            Insets imeInsets = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
            int listBottomClearance = Math.max(navInsets.bottom, imeInsets.bottom);

            rvContainerItems.setPadding(
                    rvContainerItems.getPaddingLeft(),
                    rvContainerItems.getPaddingTop(),
                    rvContainerItems.getPaddingRight(),
                    baseListBottom + listBottomClearance
            );
            layoutEmptyItems.setPadding(
                    layoutEmptyItems.getPaddingLeft(),
                    layoutEmptyItems.getPaddingTop(),
                    layoutEmptyItems.getPaddingRight(),
                    baseEmptyBottom + listBottomClearance
            );

            ViewGroup.LayoutParams lp = btnAddItem.getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                mlp.bottomMargin = baseFabBottomMargin + navInsets.bottom;
                btnAddItem.setLayoutParams(mlp);
            }
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(rootView);
    }

    private void bindViews(@NonNull View view) {
        btnBack = view.findViewById(R.id.btn_back);
        tvContainerName = view.findViewById(R.id.tv_detail_container_name);
        tvContainerLocation = view.findViewById(R.id.tv_detail_container_location);

        etSearchItems = view.findViewById(R.id.et_search_items);
        chipGroupCategories = view.findViewById(R.id.chip_group_categories);

        tvItemCountSummary = view.findViewById(R.id.tv_item_count_summary);
        rvContainerItems = view.findViewById(R.id.rv_container_items);
        layoutEmptyItems = view.findViewById(R.id.layout_empty_items);
        tvEmptyItemsTitle = view.findViewById(R.id.tv_empty_items_title);
        tvEmptyItemsDesc = view.findViewById(R.id.tv_empty_items_desc);
        btnAddItem = view.findViewById(R.id.btn_add_item);
    }

    private void setupRecyclerView() {
        adapter = new PreparednessItemAdapter();
        adapter.setListener(this::onOpenItemViewSheet);

        rvContainerItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvContainerItems.setAdapter(adapter);
    }

    private void setupCategoryChips() {
        chipGroupCategories.removeAllViews();
        categoryChips.clear();
        selectedCategories.clear();

        chipAll = createFilterChip("All");
        chipAll.setChecked(true);
        chipAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isUpdatingChips) return;
            isUpdatingChips = true;
            if (isChecked) {
                selectedCategories.clear();
                for (Chip chip : categoryChips) {
                    chip.setChecked(false);
                }
            } else if (selectedCategories.isEmpty()) {
                chipAll.setChecked(true);
            }
            isUpdatingChips = false;
            applyFilterAndSort();
        });
        chipGroupCategories.addView(chipAll);

        for (PreparednessCategory category : PreparednessCategory.values()) {
            Chip chip = createFilterChip(category.getCategory());
            chip.setTag(category);
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isUpdatingChips) return;
                isUpdatingChips = true;
                if (isChecked) {
                    selectedCategories.add(category);
                    chipAll.setChecked(false);
                } else {
                    selectedCategories.remove(category);
                    if (selectedCategories.isEmpty()) {
                        chipAll.setChecked(true);
                    }
                }
                isUpdatingChips = false;
                applyFilterAndSort();
            });
            categoryChips.add(chip);
            chipGroupCategories.addView(chip);
        }
    }

    private Chip createFilterChip(@NonNull String label) {
        Chip chip = new Chip(requireContext(), null, com.google.android.material.R.attr.chipStyle);
        chip.setText(label);
        chip.setCheckable(true);
        chip.setCheckedIconVisible(false);
        chip.setChipCornerRadius(getResources().getDisplayMetrics().density * 20f);
        chip.setChipStrokeWidth(getResources().getDisplayMetrics().density * 1f);
        chip.setChipBackgroundColor(ContextCompat.getColorStateList(requireContext(), R.color.selector_chip_bg));
        chip.setTextColor(ContextCompat.getColorStateList(requireContext(), R.color.selector_chip_text));
        chip.setChipStrokeColor(ContextCompat.getColorStateList(requireContext(), R.color.selector_chip_stroke));
        chip.setTextSize(12.5f);
        chip.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.jakarta_sans_semi_bold));
        chip.setEnsureMinTouchTargetSize(false);
        return chip;
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        etSearchItems.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().trim().toLowerCase(Locale.ROOT) : "";
                applyFilterAndSort();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnAddItem.setOnClickListener(v -> onOpenAddItemSheet());
    }

    private void bindContainer(@Nullable PreparednessContainerModel container) {
        if (container == null) {
            tvContainerName.setText("Kit Details");
            tvContainerLocation.setText("No location note");
            allItems.clear();
            applyFilterAndSort();
            return;
        }

        containerId = container.getId();
        tvContainerName.setText(!TextUtils.isEmpty(container.getName())
                ? container.getName()
                : "Unnamed Kit");
        tvContainerLocation.setText(!TextUtils.isEmpty(container.getLocationNote())
                ? container.getLocationNote()
                : "No location note");

        allItems.clear();
        if (container.getItems() != null) {
            allItems.addAll(container.getItems());
        }
        applyFilterAndSort();
    }

    private void applyFilterAndSort() {
        List<PreparednessItem> filtered = new ArrayList<>();

        for (PreparednessItem item : allItems) {
            if (item == null) continue;

            if (!selectedCategories.isEmpty()) {
                PreparednessCategory cat = item.getCategory() != null
                        ? item.getCategory()
                        : PreparednessCategory.OTHERS;
                if (!selectedCategories.contains(cat)) {
                    continue;
                }
            }

            if (!searchQuery.isEmpty()) {
                String name = item.getName() != null
                        ? item.getName().toLowerCase(Locale.ROOT) : "";
                if (!name.contains(searchQuery)) {
                    continue;
                }
            }

            filtered.add(item);
        }

        filtered.sort(URGENCY_COMPARATOR);

        int count = filtered.size();
        tvItemCountSummary.setText(count + (count == 1 ? " item" : " items"));
        adapter.setItems(filtered);

        if (filtered.isEmpty()) {
            rvContainerItems.setVisibility(View.GONE);
            layoutEmptyItems.setVisibility(View.VISIBLE);
            if (allItems.isEmpty()) {
                tvEmptyItemsTitle.setText("No Items Yet");
                tvEmptyItemsDesc.setText("Tap + to add essential supplies to this container!");
            } else {
                tvEmptyItemsTitle.setText("No Matching Items");
                tvEmptyItemsDesc.setText("Try adjusting your search or category filters! :c");
            }
        } else {
            layoutEmptyItems.setVisibility(View.GONE);
            rvContainerItems.setVisibility(View.VISIBLE);
        }
    }

    private static final Comparator<PreparednessItem> URGENCY_COMPARATOR = (a, b) -> {
        int rankCompare = Integer.compare(
                getUrgencyRank(a.getStatus()),
                getUrgencyRank(b.getStatus()));
        if (rankCompare != 0) return rankCompare;

        String nameA = a.getName() != null ? a.getName() : "";
        String nameB = b.getName() != null ? b.getName() : "";
        return nameA.compareToIgnoreCase(nameB);
    };

    private static int getUrgencyRank(@NonNull PreparednessItemStatus status) {
        switch (status) {
            case STATUS_EXPIRED:
                return 0;
            case STATUS_CHECKED_DUE:
                return 1;
            case STATUS_EXPIRED_SOON:
                return 2;
            case STATUS_CHECK_SOON:
                return 3;
            case STATUS_READY:
            default:
                return 4;
        }
    }

    protected void onOpenItemViewSheet(@NonNull PreparednessItem item) {
        if (TextUtils.isEmpty(containerId) || TextUtils.isEmpty(item.getId())) return;
        preparednessViewModel.selectItem(containerId, item.getId());
        ContainerItemViewFragment sheet = ContainerItemViewFragment.newInstance(containerId, item.getId());
        sheet.setEditListener((cId, iId) -> {
            if (getView() == null) return;
            Bundle args = new Bundle();
            args.putString(ContainerItemManageFragment.ARG_CONTAINER_ID, cId);
            args.putString(ContainerItemManageFragment.ARG_ITEM_ID, iId);
            Navigation.findNavController(getView()).navigate(R.id.action_detail_to_itemManage, args);
        });
        sheet.show(getChildFragmentManager(), "ContainerItemViewBottomSheet");
    }

    protected void onOpenAddItemSheet() {
        if (TextUtils.isEmpty(containerId) || getView() == null) return;
        Bundle args = new Bundle();
        args.putString(ContainerItemManageFragment.ARG_CONTAINER_ID, containerId);
        Navigation.findNavController(getView())
                .navigate(R.id.action_detail_to_itemManage, args);
    }
}
