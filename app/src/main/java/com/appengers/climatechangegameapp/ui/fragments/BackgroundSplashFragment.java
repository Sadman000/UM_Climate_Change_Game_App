package com.appengers.climatechangegameapp.ui.fragments;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.appengers.climatechangegameapp.R;
import java.util.Calendar;

/**
 * To manage the background of the header based on the time
 * @author Hafidz
 */
public class BackgroundSplashFragment extends Fragment {

    private ImageView ivHeaderSplash;
    private HeaderSplashViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_background_splash, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ivHeaderSplash = view.findViewById(R.id.ivHeaderSplash);

        viewModel = new ViewModelProvider(this).get(HeaderSplashViewModel.class);

        viewModel.getSplashDrawableRes().observe(getViewLifecycleOwner(), drawableRes -> {
            if (drawableRes != null) {
                ivHeaderSplash.setImageResource(drawableRes);
            }
        });
    }

    public static class HeaderSplashViewModel extends ViewModel {

        private final MutableLiveData<Integer> splashDrawableRes = new MutableLiveData<>();
        private final Handler timeCheckHandler = new Handler(Looper.getMainLooper());
        private Runnable timeCheckRunnable;

        private static final long CHECK_INTERVAL_MS = 60 * 1000L;

        public HeaderSplashViewModel() {
            startAutoTimeChecker();
        }

        public LiveData<Integer> getSplashDrawableRes() {
            return splashDrawableRes;
        }

        private void evaluateTimeTheme() {
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);

            boolean isDaytime = (hour >= 6 && hour < 18);

            int targetDrawable = isDaytime
                    ? R.drawable.morning_bg
                    : R.drawable.night_bg;

            Integer current = splashDrawableRes.getValue();
            if (current == null || current != targetDrawable) {
                splashDrawableRes.setValue(targetDrawable);
            }
        }

        private void startAutoTimeChecker() {
            evaluateTimeTheme();

            timeCheckRunnable = new Runnable() {
                @Override
                public void run() {
                    evaluateTimeTheme();
                    timeCheckHandler.postDelayed(this, CHECK_INTERVAL_MS);
                }
            };
            timeCheckHandler.postDelayed(timeCheckRunnable, CHECK_INTERVAL_MS);
        }

        @Override
        protected void onCleared() {
            super.onCleared();
            if (timeCheckRunnable != null) {
                timeCheckHandler.removeCallbacks(timeCheckRunnable);
            }
        }
    }
}