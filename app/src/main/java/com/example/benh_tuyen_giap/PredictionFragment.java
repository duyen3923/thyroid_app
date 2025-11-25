package com.example.benh_tuyen_giap;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.benh_tuyen_giap.api.ApiService;
import com.example.benh_tuyen_giap.api.RetrofitFlask;

import org.json.JSONObject;

import java.util.HashMap;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PredictionFragment extends Fragment {

    private static final String BASE_URL = "http://10.0.2.2:5000/";

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_prediction, container, false);

        // hide bottom navigation
        View bottomNav = requireActivity().findViewById(R.id.bottom_navigation);
        if (bottomNav != null) bottomNav.setVisibility(View.GONE);

        ImageButton btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            if (getActivity() == null) return;
            getActivity().getSupportFragmentManager().popBackStack();
            View overlay = getActivity().findViewById(R.id.fragment_overlay);
            if (overlay != null) overlay.setVisibility(View.GONE);
            View bottomNav1 = getActivity().findViewById(R.id.bottom_navigation);
            if (bottomNav1 != null) bottomNav1.setVisibility(View.VISIBLE);
        });

        // Spinner giới tính
        Spinner spinnerGender = view.findViewById(R.id.spinnerGender);
        ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.gender_options,
                android.R.layout.simple_spinner_item
        );
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(genderAdapter);

        // checkbox
        CheckBox chkOnThyroxine = view.findViewById(R.id.cbThyroxine);
        CheckBox chkPregnant = view.findViewById(R.id.cbPregnant);
        CheckBox chkSurgery = view.findViewById(R.id.cbSurgery);
        CheckBox chkI131 = view.findViewById(R.id.cbI131);
        CheckBox chkTumor = view.findViewById(R.id.cbTumor);
        CheckBox chkPsych = view.findViewById(R.id.cbPsych);
        CheckBox chkHypo = view.findViewById(R.id.cbHypothyroid);
        CheckBox chkHyper = view.findViewById(R.id.cbHyperthyroid);

        // input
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

            if (tsh.isEmpty() || t3.isEmpty() || tt4.isEmpty() || fti.isEmpty()) {
                Toast.makeText(getContext(), "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            // Lấy userId
            SharedPreferences prefs = getActivity().getSharedPreferences(
                    getActivity().getPackageName() + "_preferences",
                    Context.MODE_PRIVATE
            );
            String userId = prefs.getString("userId", "");


            if (userId.isEmpty()) {
                Toast.makeText(getContext(), "Không tìm thấy user ID, vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
                return;
            }

            // Chuẩn bị dữ liệu gửi lên Flask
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
            body.put("TSH", Double.parseDouble(tsh));
            body.put("T3", Double.parseDouble(t3));
            body.put("TT4", Double.parseDouble(tt4));
            body.put("FTI", Double.parseDouble(fti));
            body.put("userId", userId);

            // Retrofit gửi request
            ApiService apiService = RetrofitFlask.getRetrofit(BASE_URL).create(ApiService.class);
            apiService.predict(body).enqueue(new Callback<okhttp3.ResponseBody>() {
                @Override
                public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                    try {
                        if (!response.isSuccessful()) {
                            String errorBody = response.errorBody() != null ? response.errorBody().string() : "null";
                            Log.e("API_ERROR", "Response code: " + response.code() + ", body: " + errorBody);
                            Toast.makeText(getContext(), "Dự đoán thất bại!\n" + errorBody, Toast.LENGTH_LONG).show();
                            return;
                        }

                        String resp = response.body().string();
                        Log.d("API_SUCCESS", resp);
                        JSONObject json = new JSONObject(resp);
                        String result = json.optString("result", "Không xác định");
                        Toast.makeText(getContext(), "Dự đoán: " + result, Toast.LENGTH_LONG).show();

                        // Hiển thị kết quả
                        Bundle args = new Bundle();
                        args.putString(PredictionResultFragment.ARG_RESULT, result);

                        PredictionResultFragment resultFragment = new PredictionResultFragment();
                        resultFragment.setArguments(args);

                        requireActivity().getSupportFragmentManager().beginTransaction()
                                .replace(R.id.fragment_overlay, resultFragment)
                                .addToBackStack(null)
                                .commit();

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), "Lỗi xử lý kết quả", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                    Log.e("API_FAILURE", t.getMessage(), t); // xem log chi tiết
                    Toast.makeText(getContext(), "API dự đoán lỗi!\n" + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });

        });

        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        View bottomNav = requireActivity().findViewById(R.id.bottom_navigation);
        if (bottomNav != null) bottomNav.setVisibility(View.VISIBLE);
    }
}
