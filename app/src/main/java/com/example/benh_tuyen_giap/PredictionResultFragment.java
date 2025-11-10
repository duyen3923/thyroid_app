package com.example.benh_tuyen_giap;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class PredictionResultFragment extends Fragment {
    public static final String ARG_TSH = "tsh";
    public static final String ARG_FT3 = "ft3";
    public static final String ARG_TT4 = "tt4";
    public static final String ARG_FTI = "fti";
    public static final String ARG_RESULT = "result";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_prediction_result, container, false);

        TextView tvPredictionResult = view.findViewById(R.id.tvPredictionResult);
        Button btnBack = view.findViewById(R.id.btnBack);

        Bundle args = getArguments();
        if (args != null) {
            String result = args.getString(ARG_RESULT, "...");
            Context context = requireContext();
            String resultText = context.getString(R.string.prediction_result, result);
            tvPredictionResult.setText(resultText);
        }

        btnBack.setOnClickListener(v -> {
            // Restore bottom navigation when leaving this fragment
            View bottomNav2 = requireActivity().findViewById(R.id.bottom_navigation);
            if (bottomNav2 != null) bottomNav2.setVisibility(View.VISIBLE);
            requireActivity().getSupportFragmentManager().popBackStack(null, 1);
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Hide bottom navigation when this fragment is visible
        View bottomNav = requireActivity().findViewById(R.id.bottom_navigation);
        if (bottomNav != null) bottomNav.setVisibility(View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Restore bottom navigation when leaving this fragment
        View bottomNav = requireActivity().findViewById(R.id.bottom_navigation);
        if (bottomNav != null) bottomNav.setVisibility(View.VISIBLE);
    }
}
