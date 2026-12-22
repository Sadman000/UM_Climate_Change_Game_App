package com.appengers.climatechangegameapp.ui.game;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.appengers.climatechangegameapp.MainMenuActivity;
import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.ui.others.TopBarHelper;
import com.google.android.material.button.MaterialButton;

public class GameFragment extends Fragment {

    public GameFragment() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_game, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TopBarHelper.setup(view, this, "Game", false);
        MaterialButton btnLaunchGame = view.findViewById(R.id.btnLaunchGame);
        btnLaunchGame.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), MainMenuActivity.class);
            startActivity(intent);
        });
    }
}
