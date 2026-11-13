package com.appengers.climatechangegameapp.ui.home;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.appengers.climatechangegameapp.R;

public class HomeFragment extends Fragment {

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        Button searchButton = view.findViewById(R.id.floodMapBtn);

        searchButton.setOnClickListener(v -> {
            Navigation.findNavController(v)
                    .navigate(R.id.action_home_to_floodMap);
        });
    }
}