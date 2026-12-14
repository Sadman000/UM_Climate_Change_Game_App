package com.appengers.climatechangegameapp.ui.onboarding;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.appengers.climatechangegameapp.MainActivity;
import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.services.location.LocationService;
import com.google.android.material.button.MaterialButton;

import java.util.Arrays;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private static final String PREFS = "AppPrefs";
    private static final String KEY_DONE = "onboarding_done";

    private final List<OnboardingAdapter.Page> pages = Arrays.asList(
            new OnboardingAdapter.Page(R.drawable.ic_shield, R.string.onboarding_title_1, R.string.onboarding_desc_1),
            new OnboardingAdapter.Page(R.drawable.ic_rainy, R.string.onboarding_title_2, R.string.onboarding_desc_2),
            new OnboardingAdapter.Page(R.drawable.ic_radar, R.string.onboarding_title_3, R.string.onboarding_desc_3),
            new OnboardingAdapter.Page(R.drawable.ic_gamepad, R.string.onboarding_title_4, R.string.onboarding_desc_4),
            new OnboardingAdapter.Page(R.drawable.ic_personal_bag, R.string.onboarding_title_5, R.string.onboarding_desc_5)
    );

    private LinearLayout dotsContainer;
    private MaterialButton btnNext;
    private MaterialButton btnSkip;

    private final ActivityResultLauncher<String[]> locationPermissionRequest =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> finishOnboarding());

    public static boolean isDone(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_DONE, false);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        View root = findViewById(R.id.onboarding_root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        ViewPager2 pager = findViewById(R.id.onboarding_pager);
        dotsContainer = findViewById(R.id.onboarding_dots);
        btnNext = findViewById(R.id.btn_onboarding_next);
        btnSkip = findViewById(R.id.btn_onboarding_skip);

        pager.setAdapter(new OnboardingAdapter(pages));
        createDots();

        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updatePage(position);
            }
        });
        updatePage(0);

        btnSkip.setOnClickListener(v -> pager.setCurrentItem(pages.size() - 1));

        btnNext.setOnClickListener(v -> {
            int current = pager.getCurrentItem();
            if (current < pages.size() - 1) {
                pager.setCurrentItem(current + 1);
            } else {
                askForLocation();
            }
        });
    }

    private void createDots() {
        float density = getResources().getDisplayMetrics().density;
        int size = (int) (8 * density);
        int margin = (int) (4 * density);

        for (int i = 0; i < pages.size(); i++) {
            View dot = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMargins(margin, 0, margin, 0);
            dot.setLayoutParams(params);
            dot.setBackgroundResource(R.drawable.bg_onboarding_dot);
            dotsContainer.addView(dot);
        }
    }

    private void updatePage(int position) {
        for (int i = 0; i < dotsContainer.getChildCount(); i++) {
            dotsContainer.getChildAt(i).setSelected(i == position);
        }

        boolean lastPage = position == pages.size() - 1;
        btnNext.setText(lastPage ? R.string.onboarding_get_started : R.string.onboarding_next);
        btnSkip.setVisibility(lastPage ? View.INVISIBLE : View.VISIBLE);
    }

    private void askForLocation() {
        if (new LocationService(this).hasLocationPermission()) {
            finishOnboarding();
            return;
        }

        locationPermissionRequest.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        });
    }

    private void finishOnboarding() {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_DONE, true).apply();
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
