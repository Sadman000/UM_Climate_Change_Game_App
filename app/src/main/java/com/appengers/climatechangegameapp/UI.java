package com.appengers.climatechangegameapp;

import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import android.widget.TextView;
import android.widget.ImageView;
public class UI {

    private static volatile View root;


    // written by the game thread, read by the UI thread
    private static volatile boolean interactAvailable;

    public static void attach(View view) {
        root = view;
        applyInteractState(view);
    }

    public static void setInteractAvailable(boolean available) {
        if (interactAvailable == available) {
            return;
        }
        interactAvailable = available;

        View currentRoot = root;
        if (currentRoot != null) {
            currentRoot.post(() -> applyInteractState(currentRoot));
        }
    }

    private static void applyInteractState(View currentRoot) {
        if (root != currentRoot) {
            return;
        }
        ImageButton button = currentRoot.findViewById(R.id.interactButton);
        if (button == null) {
            return;
        }
        boolean available = interactAvailable;
        button.setEnabled(available);
        // image alpha, so setOpacity() and resetUIOpacity() don't undo the dimming
        button.setImageAlpha(available ? 255 : 100);

        if (!available) {
            // a disabled button gets no ACTION_UP in its touch listener, so undo the press effect
            button.animate().cancel();
            button.setScaleX(1f);
            button.setScaleY(1f);
        }

    }

    public static void detach(View view) {
        if (root == view) {
            root = null;

            View banner = view.findViewById(R.id.sceneEnterBanner);

            if (banner != null) {
                banner.animate().cancel();
            }
        }

    }

    public final static int JOYSTICK = R.id.joystick;
    public final static int PAUSE_BUTTON = R.id.pauseButton;
    public final static int INTERACT_BUTTON = R.id.interactButton;

    public static void setOpacity(int id, float opacity) {
        View currentRoot = root;

        if (currentRoot == null) {
            return;
        }

        currentRoot.post(() -> { // post method runs on the UI thread instead of the Game thread
            if (root != currentRoot) {
                return;
            }

            View view = currentRoot.findViewById(id);


            if (view != null) {
                view.setAlpha(opacity);
            }
        });
    }

    public static void setUIOpacity(float opacity) {
        setOpacity(R.id.gameUI, opacity);
    }

    public static void resetUIOpacity() {
        View currentRoot = root;

        if (currentRoot == null) {
            return;
        }

        currentRoot.post(() -> {
            if (root != currentRoot) {
                return;
            }

            resetOpacity(currentRoot);
        });
    }

    private static void resetOpacity(View view) {
        view.setAlpha(1f);

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {
                resetOpacity(group.getChildAt(i));
            }
        }
    }

    public static void showSceneBanner(String name, int displayDuration, int animationDuration)
    {
        View currentRoot = root;
        if (currentRoot == null){
            return;
        }

        currentRoot.post(() -> {
            if (root != currentRoot) {
                return;
            }

            View banner = currentRoot.findViewById(
                    R.id.sceneEnterBanner);

            TextView text = banner.findViewById(
                    R.id.sceneEnterBannerText);

            text.setText(name);

            animateSceneBanner(currentRoot, banner, displayDuration, animationDuration);
        });
    }

    private static void animateSceneBanner(View currentRoot, View banner, int displayDuration, int animationDuration) {

        // Wait for the banner to be measured if needed
        if (banner.getHeight() == 0) {
            androidx.core.view.OneShotPreDrawListener.add(
                    banner,
                    () -> {
                        if (root == currentRoot && banner.getHeight() > 0) {
                            animateSceneBanner(currentRoot, banner, displayDuration, animationDuration);
                        }
                    }
            );
            return;
        }

        // Cancel any previous banner animation
        banner.animate().cancel();

        // Position the banner above the screen
        float hiddenY = -(banner.getHeight() + banner.getTop());

        banner.setTranslationY(hiddenY);
        banner.setVisibility(View.VISIBLE);

        // Slide down
        banner.animate()
                .translationY(0f)
                .setStartDelay(0)
                .setDuration(animationDuration)
                .withEndAction(() -> {
                    if (root != currentRoot) return;

                    // Wait, then slide back up
                    banner.animate()
                            .translationY(hiddenY)
                            .setStartDelay(displayDuration)
                            .setDuration(animationDuration)
                            .withEndAction(() -> {
                                if (root == currentRoot) {
                                    banner.setVisibility(View.INVISIBLE);
                                }
                            }).start();
                }).start();
    }

}
