package com.example.benh_tuyen_giap;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

public class HomeFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        Button btnStartPrediction = view.findViewById(R.id.buttonStartPrediction);
        btnStartPrediction.setOnClickListener(v -> {
            try {
                if (getActivity() == null) return;
                View overlay = getActivity().findViewById(R.id.fragment_overlay);
                if (overlay != null) {
                    overlay.setVisibility(View.VISIBLE);
                }
                if (getActivity().getSupportFragmentManager() != null) {
                    getActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_overlay, new PredictionFragment())
                        .addToBackStack(null)
                        .commit();
                }
            } catch (Exception e) {
                android.widget.Toast.makeText(getContext(), "Error: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
                e.printStackTrace();
            }
        });
        return view;
    }
}
