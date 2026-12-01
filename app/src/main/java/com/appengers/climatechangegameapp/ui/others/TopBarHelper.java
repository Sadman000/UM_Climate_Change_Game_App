package com.appengers.climatechangegameapp.ui.others;

import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.appengers.climatechangegameapp.R;
import com.google.android.material.button.MaterialButton;

public class TopBarHelper {

    public static void setup(
            @NonNull View rootView,
            @NonNull Fragment fragment,
            @Nullable String sectionTitle,
            boolean isHome
    ) {
        View topAppBar = rootView.findViewById(R.id.top_app_bar);
        if (topAppBar == null) return;

        View btnBrandHome = topAppBar.findViewById(R.id.btn_brand_home);
        TextView tvSectionTitle = topAppBar.findViewById(R.id.tv_section_title);
        MaterialButton btnEmergency999 = topAppBar.findViewById(R.id.btn_emergency_999);

        NavController navController = NavHostFragment.findNavController(fragment);
        btnEmergency999.setVisibility(View.VISIBLE);

        // todo: based on user's location, either um campus help or govt
        btnEmergency999.setText("Emergency");

        if (isHome) {
            tvSectionTitle.setVisibility(View.GONE);

        } else {
            if (sectionTitle != null && !sectionTitle.isEmpty()) {
                tvSectionTitle.setText(sectionTitle);
                tvSectionTitle.setVisibility(View.VISIBLE);
            } else {
                tvSectionTitle.setVisibility(View.GONE);
            }
        }


        btnEmergency999.setOnClickListener(v -> {
            Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:999"));
            fragment.startActivity(dialIntent);
        });
    }
}
