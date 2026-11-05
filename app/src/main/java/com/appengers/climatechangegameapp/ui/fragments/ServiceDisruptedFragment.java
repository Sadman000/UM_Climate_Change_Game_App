package com.appengers.climatechangegameapp.ui.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.appengers.climatechangegameapp.R;

import java.util.ArrayList;

public class ServiceDisruptedFragment extends Fragment {

    private static final String KEY_TITLE = "banner_title";
    private static final String KEY_DETAILS = "banner_details";

    public interface BannerListener {
        void onRetry();
        void onDismiss();
    }

    private BannerListener listener;

    public static ServiceDisruptedFragment newInstance(
            @NonNull String title,
            @NonNull ArrayList<String> degradedServices
    ) {
        ServiceDisruptedFragment fragment = new ServiceDisruptedFragment();
        Bundle args = new Bundle();
        args.putString(KEY_TITLE, title);

        String details = (degradedServices.isEmpty())
                ? "Connection issue detected"
                : TextUtils.join(", ", degradedServices);
        args.putString(KEY_DETAILS, details);

        fragment.setArguments(args);
        return fragment;
    }

    public static ServiceDisruptedFragment newInstanceForError(@NonNull String title, @NonNull String errorMessage) {
        ServiceDisruptedFragment fragment = new ServiceDisruptedFragment();
        Bundle args = new Bundle();
        args.putString(KEY_TITLE, title);
        args.putString(KEY_DETAILS, errorMessage);
        fragment.setArguments(args);
        return fragment;
    }

    public void setListener(BannerListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_service_disrupted, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvTitle = view.findViewById(R.id.tvBannerTitle);
        TextView tvDetails = view.findViewById(R.id.tvBannerDetails);
        Button btnRetry = view.findViewById(R.id.btnBannerRetry);
        ImageButton btnClose = view.findViewById(R.id.btnBannerClose);

        Bundle args = getArguments();
        if (args != null) {
            tvTitle.setText(args.getString(KEY_TITLE, "Service Notice"));
            tvDetails.setText(args.getString(KEY_DETAILS, "Telemetry is temporarily unavailable"));
        }

        btnRetry.setOnClickListener(v -> {
            if (listener != null) listener.onRetry();
        });

        btnClose.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDismiss();
            } else {
                getParentFragmentManager().beginTransaction().remove(this).commit();
            }
        });
    }
}