package com.appengers.climatechangegameapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.appengers.climatechangegameapp.data.interfaces.AuthCallback;
import com.appengers.climatechangegameapp.data.interfaces.BannerListener;
import com.appengers.climatechangegameapp.data.interfaces.GoogleSignInListener;
import com.appengers.climatechangegameapp.data.interfaces.HealthListener;
import com.appengers.climatechangegameapp.data.model.HealthStatus;
import com.appengers.climatechangegameapp.data.repository.AuthRepository;
import com.appengers.climatechangegameapp.services.auth.GoogleSignInHandler;
import com.appengers.climatechangegameapp.services.network.NetworkMonitor;
import com.appengers.climatechangegameapp.services.notifications.PreparednessReminderScheduler;
import com.appengers.climatechangegameapp.ui.fragments.ServiceDisruptedFragment;
import com.appengers.climatechangegameapp.ui.onboarding.OnboardingActivity;
import com.appengers.climatechangegameapp.utils.ErrorTranslator;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity implements HealthListener {

    private GoogleSignInHandler googleSignInHandler;
    private final AuthRepository authRepository = AuthRepository.getInstance();
    private NetworkMonitor networkMonitor;

    private NavController navController;
    private BottomNavigationView bottomNavigation;

    private final Set<Integer> topLevelDestinations = Set.of(
            R.id.homeFragment,
            R.id.radarFragment,
            R.id.preparednessFragment,
            R.id.gameFragment
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!OnboardingActivity.isDone(this)) {
            startActivity(new Intent(this, OnboardingActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        // this is for the navigations!!
        bottomNavigation = findViewById(R.id.bottom_navigation);
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment == null) return;
        navController = navHostFragment.getNavController();
        NavigationUI.setupWithNavController(
                bottomNavigation,
                navController
        );

        // extra: so that it would only show on the level 1 of the nav
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            boolean isTopLevel = topLevelDestinations.contains(destination.getId());
            bottomNavigation.setVisibility(isTopLevel ? View.VISIBLE : View.GONE);
        });

        // set up the network monitor stuff
        networkMonitor = new NetworkMonitor(this, this);

        // the google sign-in management
        setupGoogleSignInLauncher();
        AuthRepository.getInstance().ensureAuthentication(new AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                System.out.println("login meong");
                System.out.println(user.getUid());
                if (user.isAnonymous()) {
                    // todo: show the login banner for them (optional though)
                }
            }

            @Override
            public void onError(String message) {
                // todo: user offline edge case if im not mistaken (that means the user firebase has not been setup yet)
                System.out.println("not login");
            }
        });

        // to schedule the daily preparedness check in background
        PreparednessReminderScheduler.ensureDailyReminderScheduled(this);
    }

    @Override
    protected void onStart() {
        super.onStart();
        networkMonitor.start();
    }

    @Override
    protected void onStop() {
        super.onStop();
        networkMonitor.stop();
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (navController != null) {
            navController.handleDeepLink(intent);
        }
    }

    private void setupGoogleSignInLauncher() {
        googleSignInHandler = new GoogleSignInHandler(this, new GoogleSignInListener() {
            @Override
            public void onSuccess(FirebaseUser user) {
                System.out.println("google sign in success");
                String email = user.getEmail() != null ? user.getEmail() : "-";
                Toast.makeText(MainActivity.this, "email link " + email, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String rawErrorMessage) {
                System.out.println("google sign in error");
                String friendlyMessage = ErrorTranslator.translateErrorCode(rawErrorMessage);
                Toast.makeText(MainActivity.this, friendlyMessage, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onCancelled() {

            }
        });
    }



    public void moveToGameActivity(View view) {
        Intent intent = new Intent(this, MainMenuActivity.class);
        startActivity(intent);
    }

    public void signInWithGoogleButton(View view) {
        googleSignInHandler.launch(this);
    }

    public void logoutButton(View view) {
        authRepository.signOut(this);
        Toast.makeText(this, "logged out", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onServerHealthy(HealthStatus status) {
        dismissBanner();
    }

    @Override
    public void onServiceDegraded(HealthStatus status, List<String> degradedServices) {
        ServiceDisruptedFragment fragment = ServiceDisruptedFragment.newInstance(
                "Degraded Services",
                new ArrayList<>(degradedServices)
        );
        showBannerFragment(fragment);
    }

    @Override
    public void onServerUnreachable(String errorMessage) {
        ServiceDisruptedFragment fragment = ServiceDisruptedFragment.newInstanceForError(
                "Telemetry Server Offline",
                "Cannot contact server"
        );
        showBannerFragment(fragment);
    }

    private void showBannerFragment(ServiceDisruptedFragment fragment) {
        if (isFinishing() || isDestroyed()) return;

        fragment.setListener(new BannerListener() {
            @Override
            public void onRetry() {
                dismissBanner();
                NetworkMonitor.resetTriggerFlag();
                networkMonitor.executeHealthCheck();
            }

            @Override
            public void onDismiss() {
                dismissBanner();
            }
        });
        View bannerContainer = findViewById(R.id.outage_banner_container);
        if (bannerContainer != null) {
            bannerContainer.setVisibility(View.VISIBLE);
        }
        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.outage_banner_container, fragment, "TOP_DISRUPTION_BANNER")
                .commitAllowingStateLoss();

    }

    private void dismissBanner() {
        if (isFinishing() || isDestroyed()) return;

        View bannerContainer = findViewById(R.id.outage_banner_container);
        if (bannerContainer != null) {
            bannerContainer.setVisibility(View.GONE);
        }

        Fragment existing = getSupportFragmentManager().findFragmentByTag("TOP_DISRUPTION_BANNER");
        if (existing == null) {
            existing = getSupportFragmentManager().findFragmentById(R.id.outage_banner_container);
        }
        if (existing != null) {
            getSupportFragmentManager().beginTransaction()
                    .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                    .remove(existing)
                    .commitAllowingStateLoss();
        }
    }
}