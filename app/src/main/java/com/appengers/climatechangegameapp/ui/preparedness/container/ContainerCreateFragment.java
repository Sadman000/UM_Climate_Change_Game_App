package com.appengers.climatechangegameapp.ui.preparedness.container;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.interfaces.CreateContainerCallback;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ContainerCreateFragment extends BottomSheetDialogFragment {

    private TextInputLayout tilContainerName;
    private TextInputEditText etContainerName;
    private TextInputLayout tilLocationNote;
    private TextInputEditText etLocationNote;
    private MaterialButton btnCreateContainer;

    @Nullable
    private CreateContainerCallback callback;

    public ContainerCreateFragment() {

    }

    public static ContainerCreateFragment newInstance() {
        return new ContainerCreateFragment();
    }

    public void setCallback(@Nullable CreateContainerCallback callback) {
        this.callback = callback;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_container_create, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        bindViews(view);
        setupListeners();
    }

    private void bindViews(@NonNull View view) {
        tilContainerName = view.findViewById(R.id.til_create_container_name);
        etContainerName = view.findViewById(R.id.et_create_container_name);
        tilLocationNote = view.findViewById(R.id.til_create_location_note);
        etLocationNote = view.findViewById(R.id.et_create_location_note);
        btnCreateContainer = view.findViewById(R.id.btn_create_container);
    }

    private void setupListeners() {
        btnCreateContainer.setOnClickListener(v -> onCreateContainerClicked());
    }

    protected void onCreateContainerClicked() {
        String name = etContainerName.getText() != null
                ? etContainerName.getText().toString().trim() : "";
        String locationNote = etLocationNote.getText() != null
                ? etLocationNote.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name)) {
            tilContainerName.setError("Container name is required");
            return;
        }
        tilContainerName.setError(null);

        if (callback != null) {
            callback.onCreateContainer(name, locationNote);
        }

        dismiss();
    }
}
