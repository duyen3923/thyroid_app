package com.example.benh_tuyen_giap;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.benh_tuyen_giap.api.ApiService;
import com.example.benh_tuyen_giap.api.RetrofitClient;

import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import java.util.HashMap;

public class PredictionFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_prediction, container, false);
        // Hide bottom navigation when entering this fragment
        View bottomNav = requireActivity().findViewById(R.id.bottom_navigation);
        if (bottomNav != null) bottomNav.setVisibility(View.GONE);
        ImageButton btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            try {
                if (getActivity() == null) return;
                getActivity().getSupportFragmentManager().popBackStack();
                View overlay = getActivity().findViewById(R.id.fragment_overlay);
                if (overlay != null) overlay.setVisibility(View.GONE);
                View bottomNav1 = getActivity().findViewById(R.id.bottom_navigation);
                if (bottomNav1 != null) bottomNav1.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                android.widget.Toast.makeText(getContext(), "Error: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
                e.printStackTrace();
            }
        });
        // Setup gender spinner
        Spinner spinnerGender = view.findViewById(R.id.spinnerGender);
        ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.gender_options,
            android.R.layout.simple_spinner_item
        );
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(genderAdapter);

        CheckBox chkOnThyroxine = view.findViewById(R.id.cbThyroxine);
        CheckBox chkPregnant = view.findViewById(R.id.cbPregnant);
        CheckBox chkSurgery = view.findViewById(R.id.cbSurgery);
        CheckBox chkI131 = view.findViewById(R.id.cbI131);
        CheckBox chkTumor = view.findViewById(R.id.cbTumor);
        CheckBox chkPsych = view.findViewById(R.id.cbPsych);
        CheckBox chkHypo = view.findViewById(R.id.cbHypothyroid);
        CheckBox chkHyper = view.findViewById(R.id.cbHyperthyroid);

        EditText etTSH = view.findViewById(R.id.etTSH);
        EditText etT3 = view.findViewById(R.id.etT3);
        EditText etTT4 = view.findViewById(R.id.etTT4);
        EditText etFTI = view.findViewById(R.id.etFTI);

        Button btnPredict = view.findViewById(R.id.btnPredict);
        btnPredict.setOnClickListener(v -> {
            String tsh = etTSH.getText().toString();
            String t3 = etT3.getText().toString();
            String tt4 = etTT4.getText().toString();
            String fti = etFTI.getText().toString();
            String gender = spinnerGender.getSelectedItem().toString();

            if (tsh.isEmpty() || t3.isEmpty() || tt4.isEmpty() || fti.isEmpty()) {
                android.widget.Toast.makeText(getContext(), "Vui lòng nhập đầy đủ thông tin", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            // 🔹 Lấy userId đã lưu khi đăng nhập
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(requireContext());
            int userId = prefs.getInt("userId", -1);

            if (userId == -1) {
                android.widget.Toast.makeText(getContext(), "Lỗi: Không tìm thấy user ID, vui lòng đăng nhập lại.", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }

            // Tạo dữ liệu gửi đi
            HashMap<String, Object> body = new HashMap<>();
            body.put("sex", spinnerGender.getSelectedItem().toString().equals("Nam") ? "M" : "F");
            body.put("on_thyroxine", chkOnThyroxine.isChecked());
            body.put("pregnant", chkPregnant.isChecked());
            body.put("thyroid_surgery", chkSurgery.isChecked());
            body.put("I131_treatment", chkI131.isChecked());
            body.put("query_hypothyroid", chkHypo.isChecked());
            body.put("query_hyperthyroid", chkHyper.isChecked());
            body.put("tumor", chkTumor.isChecked());
            body.put("psych", chkPsych.isChecked());
            body.put("TSH", Double.parseDouble(etTSH.getText().toString()));
            body.put("T3", Double.parseDouble(etT3.getText().toString()));
            body.put("TT4", Double.parseDouble(etTT4.getText().toString()));
            body.put("FTI", Double.parseDouble(etFTI.getText().toString()));
            body.put("userId", userId);



            ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
            apiService.predict(body).enqueue(new retrofit2.Callback<okhttp3.ResponseBody>() {
                @Override
                public void onResponse(retrofit2.Call<okhttp3.ResponseBody> call, retrofit2.Response<okhttp3.ResponseBody> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        try {
                            String resp = response.body().string();
                            org.json.JSONObject json = new org.json.JSONObject(resp);
                            String result = json.optString("result", "Không xác định");

                            // Gửi kết quả sang màn PredictionResultFragment
                            Bundle args = new Bundle();
//                            args.putString(PredictionResultFragment.ARG_TSH, tsh);
//                            args.putString(PredictionResultFragment.ARG_FT3, t3);
//                            args.putString(PredictionResultFragment.ARG_TT4, tt4);
//                            args.putString(PredictionResultFragment.ARG_FTI, fti);
                            args.putString(PredictionResultFragment.ARG_RESULT, result);

                            PredictionResultFragment resultFragment = new PredictionResultFragment();
                            resultFragment.setArguments(args);
                            requireActivity().getSupportFragmentManager().beginTransaction()
                                    .replace(R.id.fragment_overlay, resultFragment)
                                    .addToBackStack(null)
                                    .commit();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        android.widget.Toast.makeText(getContext(), "Lỗi phản hồi từ server", android.widget.Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(retrofit2.Call<okhttp3.ResponseBody> call, Throwable t) {
                    android.widget.Toast.makeText(getContext(), "Không thể kết nối đến server", android.widget.Toast.LENGTH_SHORT).show();
                }
            });
        });

        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Restore bottom navigation when leaving this fragment
        View bottomNav = requireActivity().findViewById(R.id.bottom_navigation);
        if (bottomNav != null) bottomNav.setVisibility(View.VISIBLE);
    }
}
