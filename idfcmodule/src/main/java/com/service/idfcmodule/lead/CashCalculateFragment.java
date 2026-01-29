package com.service.idfcmodule.lead;

import static android.os.Looper.getMainLooper;
import static com.service.idfcmodule.IdfcMainActivity.retailerId;
import static com.service.idfcmodule.utils.CancelRequest.getRemarkList;
import static com.service.idfcmodule.utils.MyErrorDialog.leadCancelErrorDialog;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.ResultReceiver;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationAvailability;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.service.idfcmodule.R;
import com.service.idfcmodule.databinding.CashBottomDialogBinding;
import com.service.idfcmodule.databinding.DynamicCounterfeitAddBinding;
import com.service.idfcmodule.databinding.FragmentCashCalculateBinding;
import com.service.idfcmodule.models.BadRequestHandle;
import com.service.idfcmodule.models.DynamicAddViewModel;
import com.service.idfcmodule.utils.AddressFetcherService;
import com.service.idfcmodule.utils.GPSTracker;
import com.service.idfcmodule.utils.MyConstantKey;
import com.service.idfcmodule.utils.MyErrorDialog;
import com.service.idfcmodule.utils.MyProgressDialog;
import com.service.idfcmodule.utils.NetworkUtils;
import com.service.idfcmodule.utils.ReplaceFragmentUtils;
import com.service.idfcmodule.web_services.RetrofitClient;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class CashCalculateFragment extends Fragment {

    String networkStatus = "";

    FragmentCashCalculateBinding binding;

    Activity activity;
    Context context;

    int fiveHundredAmount = 0, twoHundredAmount = 0, hundredAmount = 0, fiftyAmount = 0, twentyAmount = 0, tenAmount = 0, fiveAmount = 0;

    int twentyCoinAmount = 0, tenCoinAmount = 0, fiveCoinAmount = 0, twoCoinAmount = 0, oneCoinAmount = 0;

    double totalAmount = 0.0;
    double deliverAmount = 0.0;
    double totalRupees = 0.0;
    double totalCoin = 0.0;

    String fiveHunCount = "", twoHunCount = "", hunCount = "", fiftyCount = "", twentyCount = "", tenCount = "", fiveCount = "";

    String leadId = "";

    String jobId, srNo, jobSubType, amount, customerName = "";

    boolean isFiveHunClicked = true;
    boolean isTwoHunClicked = true;
    boolean isHunClicked = true;
    boolean isFiftyClicked = true;
    boolean isTwentyClicked = true;
    boolean isTenClicked = true;
    boolean isFiveClicked = true;

    int fiveHunSerialNo = 1;
    int twoHunSerialNo = 1;
    int hunSerialNo = 1;
    int fiftySerialNo = 1;
    int twentySerialNo = 1;
    int tenSerialNo = 1;
    int fiveSerialNo = 1;

    // for location
    private Location currentLocation;
    private final int LOCATION_PERMISSION = 101;
    String latitude = "", longitude = "", address = "", pinCode = "";
    boolean isButtonClicked = false;
    ///////////////

    String whichButtonClicked = "";
    String strJsonAmount = "";

    String reAttempt = "0";

    // counterfeit

    ArrayList<DynamicAddViewModel> dynamicViewList = new ArrayList<>();
    double totalCounterfeitNote = 0;
    boolean isCalculated = false;
    boolean isCalculatedReduced = false;
    int counterfeitFiveHunCount = 0, counterfeitTwoHunCount = 0, counterfeitHunCount = 0, counterfeitFiftyCount = 0, counterfeitTwentyCount = 0, counterfeitTenCount = 0, counterfeitFiveCount = 0;
    ArrayList<String> duplicateList = new ArrayList<>();
    //////

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @SuppressLint("SetTextI18n")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentCashCalculateBinding.inflate(inflater);

        activity = requireActivity();
        context = requireContext();

        binding.leadTopLy.custReqLy.setVisibility(View.GONE);

        if (getArguments() != null) {
            jobId = getArguments().getString(MyConstantKey.JOB_ID, "");
            srNo = getArguments().getString(MyConstantKey.SR_NO, "");
            leadId = getArguments().getString(MyConstantKey.LEAD_ID, "");
            amount = getArguments().getString(MyConstantKey.AMOUNT, "");
            jobSubType = getArguments().getString(MyConstantKey.JOB_SUBTYPE, "");
            customerName = getArguments().getString(MyConstantKey.CUSTOMER_NAME, "");

            reAttempt = getArguments().getString(MyConstantKey.REATTEMPT, "0");
        }

        binding.tvJobId.setText("SR - " + srNo);
        binding.tvAmount.setText(amount);

        networkStatus = NetworkUtils.getConnectivityStatusString(context);

        clickEvents();

        return binding.getRoot();

    }

    private void clickEvents() {

        binding.leadTopLy.imgBack.setOnClickListener(v -> {
            activity.onBackPressed();
        });

        binding.tvUpdateAmt.setOnClickListener(v -> {
            showUpdateAmountDialog();
        });

        binding.btnShowMore.setOnClickListener(view -> {
            binding.showMoreRupees.setVisibility(View.VISIBLE);
            binding.btnShowMore.setVisibility(View.GONE);
        });

        binding.imgRupeesUp.setOnClickListener(view -> {
            binding.totalRupeesLy.setVisibility(View.GONE);
            binding.imgRupeesUp.setVisibility(View.GONE);
            binding.imgRupeesDown.setVisibility(View.VISIBLE);
        });

        binding.imgRupeesDown.setOnClickListener(view -> {
            binding.totalRupeesLy.setVisibility(View.VISIBLE);
            binding.imgRupeesUp.setVisibility(View.VISIBLE);
            binding.imgRupeesDown.setVisibility(View.GONE);
            binding.totalCoinLy.setVisibility(View.GONE);
            binding.imgCoinDropDown.setVisibility(View.VISIBLE);
            binding.imgCoinDropUp.setVisibility(View.GONE);
        });

        binding.imgCoinDropUp.setOnClickListener(view -> {
            binding.totalCoinLy.setVisibility(View.GONE);
            binding.imgCoinDropUp.setVisibility(View.GONE);
            binding.imgCoinDropDown.setVisibility(View.VISIBLE);

        });

        binding.imgCoinDropDown.setOnClickListener(view -> {
            binding.totalCoinLy.setVisibility(View.VISIBLE);
            binding.imgCoinDropUp.setVisibility(View.VISIBLE);
            binding.imgCoinDropDown.setVisibility(View.GONE);
            binding.totalRupeesLy.setVisibility(View.GONE);
            binding.imgRupeesDown.setVisibility(View.VISIBLE);
            binding.imgRupeesUp.setVisibility(View.GONE);

            binding.showMoreRupees.setVisibility(View.GONE);
            binding.btnShowMore.setVisibility(View.VISIBLE);

        });

        binding.etFiveHundredCount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                if (!s.toString().equalsIgnoreCase("")) {

                    int currencyCount = Integer.parseInt(s.toString());
                    fiveHundredAmount = currencyCount * 500;

                } else {
                    fiveHundredAmount = 0;
                }

                binding.tvFiveHundredAmount.setText("₹ " + fiveHundredAmount);

                setAmountView();

            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.etTwoHundredCount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                if (!s.toString().equalsIgnoreCase("")) {
                    int currencyCount = Integer.parseInt(s.toString());

                    twoHundredAmount = currencyCount * 200;

                } else {
                    twoHundredAmount = 0;
                }

                binding.tvTwoHundredAmount.setText("₹ " + twoHundredAmount);

                setAmountView();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.etHundredCount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                if (!s.toString().equalsIgnoreCase("")) {
                    int currencyCount = Integer.parseInt(s.toString());
                    hundredAmount = currencyCount * 100;

                } else {
                    hundredAmount = 0;
                }

                binding.tvHundredAmount.setText("₹ " + hundredAmount);

                setAmountView();

            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.etFiftyCount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                if (!s.toString().equalsIgnoreCase("")) {
                    int currencyCount = Integer.parseInt(s.toString());
                    fiftyAmount = currencyCount * 50;
                } else {
                    fiftyAmount = 0;
                }

                binding.tvFiftyAmount.setText("₹ " + fiftyAmount);

                setAmountView();

            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.etTwentyCount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                if (!s.toString().equalsIgnoreCase("")) {
                    int currencyCount = Integer.parseInt(s.toString());
                    twentyAmount = currencyCount * 20;
                } else {
                    twentyAmount = 0;
                }

                binding.tvTwentyAmount.setText("₹ " + twentyAmount);

                setAmountView();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.etTenCount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                if (!s.toString().equalsIgnoreCase("")) {
                    int currencyCount = Integer.parseInt(s.toString());
                    tenAmount = currencyCount * 10;

                } else {
                    tenAmount = 0;
                }

                binding.tvTenAmount.setText("₹ " + tenAmount);

                setAmountView();

            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.etFiveCount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                if (!s.toString().equalsIgnoreCase("")) {
                    int currencyCount = Integer.parseInt(s.toString());
                    fiveAmount = currencyCount * 5;

                } else {
                    fiveAmount = 0;
                }

                binding.tvFiveAmount.setText("₹ " + fiveAmount);

                setAmountView();

            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.etTwentyCoinCount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                if (!s.toString().equalsIgnoreCase("")) {
                    int currencyCount = Integer.parseInt(s.toString());
                    twentyCoinAmount = currencyCount * 20;

                } else {
                    twentyCoinAmount = 0;
                }

                binding.tvTwentyCoinAmount.setText("₹ " + twentyCoinAmount);

                setAmountView();

            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.etTenCoinCount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                if (!s.toString().equalsIgnoreCase("")) {
                    int currencyCount = Integer.parseInt(s.toString());
                    tenCoinAmount = currencyCount * 10;

                } else {
                    tenCoinAmount = 0;
                }

                binding.tvTenCoinAmount.setText("₹ " + tenCoinAmount);

                setAmountView();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.etFiveCoinCount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                if (!s.toString().equalsIgnoreCase("")) {
                    int currencyCount = Integer.parseInt(s.toString());
                    fiveCoinAmount = currencyCount * 5;
                } else {
                    fiveCoinAmount = 0;
                }

                binding.tvFiveCoinAmount.setText("₹ " + fiveCoinAmount);

                setAmountView();

            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.etTwoCoinCount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                if (!s.toString().equalsIgnoreCase("")) {
                    int currencyCount = Integer.parseInt(s.toString());
                    twoCoinAmount = currencyCount * 2;

                } else {
                    twoCoinAmount = 0;
                }

                binding.tvTwoCoinAmount.setText("₹ " + twoCoinAmount);

                setAmountView();

            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.etOneCoinCount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                if (!s.toString().equalsIgnoreCase("")) {
                    oneCoinAmount = Integer.parseInt(s.toString());

                } else {
                    oneCoinAmount = 0;
                }

                binding.tvOneCoinAmount.setText("₹ " + oneCoinAmount);

                setAmountView();

            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.tvSubmit.setOnClickListener(v -> {

            deliverAmount = Double.parseDouble(binding.tvAmount.getText().toString());

            if (deliverAmount == totalAmount) {

                if (LeadListFragment.counterfeitPermission.equalsIgnoreCase("1")) {

                    showBottomSheetDialog("submitClicked");

                } else {

                    JSONObject jsonObject = new JSONObject();

                    try {
                        jsonObject.put("500", binding.etFiveHundredCount.getText().toString());
                        jsonObject.put("200", binding.etTwoHundredCount.getText().toString());
                        jsonObject.put("100", binding.etHundredCount.getText().toString());
                        jsonObject.put("50", binding.etFiftyCount.getText().toString());
                        jsonObject.put("20", binding.etTwentyCount.getText().toString());
                        jsonObject.put("10", binding.etTenCount.getText().toString());
                        jsonObject.put("5", binding.etFiveCount.getText().toString());
                        jsonObject.put("20coin", binding.etTwentyCoinCount.getText().toString());
                        jsonObject.put("10coin", binding.etTenCoinCount.getText().toString());
                        jsonObject.put("5coin", binding.etFiveCoinCount.getText().toString());
                        jsonObject.put("2coin", binding.etTwoCoinCount.getText().toString());
                        jsonObject.put("1coin", binding.etOneCoinCount.getText().toString());
                        jsonObject.put("GrandTotal", totalAmount + "");

                        strJsonAmount = jsonObject.toString();

                        whichButtonClicked = "submit";

                        if (networkStatus.equalsIgnoreCase("Connected")) {

                            checkPermissionAndGetLocation();

                        } else {
                            MyErrorDialog.nonFinishErrorDialog(context, networkStatus);
                        }

                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                }

            } else {
                MyErrorDialog.nonFinishErrorDialog(context, "Amount mismatched");
            }

        });

        binding.tvCancelReq.setOnClickListener(view -> {

            whichButtonClicked = "cancelRequest";

            if (networkStatus.equalsIgnoreCase("Connected")) {
                checkPermissionAndGetLocation();
            } else {
                MyErrorDialog.nonFinishErrorDialog(context, networkStatus);
            }

        });

    }

    @SuppressLint("SetTextI18n")
    private void setAmountView() {
        totalRupees = fiveHundredAmount + twoHundredAmount + hundredAmount + fiftyAmount + twentyAmount + tenAmount + fiveAmount;
        totalCoin = twentyCoinAmount + tenCoinAmount + fiveCoinAmount + twoCoinAmount + oneCoinAmount;
        totalAmount = totalRupees + totalCoin;
        binding.tvTotalNote.setText("₹ " + totalRupees);
        binding.tvTotalCoin.setText("₹ " + totalCoin);
        binding.tvGrandTotal.setText("₹ " + totalAmount);
       // binding.tvGrandTotal.setText("₹ " + String.format("%.0f", totalAmount));  // for remove scientific notation when value is more than 1 crore
        //   binding.tvCounterfeitGrandTotal.setText("₹ " + totalAmount);
    }

    @SuppressLint("SetTextI18n")
    private void showUpdateAmountDialog() {

        androidx.appcompat.app.AlertDialog alertDialog = new androidx.appcompat.app.AlertDialog.Builder(context).create();
        LayoutInflater inflater = LayoutInflater.from(context);
        View convertView = inflater.inflate(R.layout.update_count_dialog, null);
        alertDialog.getWindow().setBackgroundDrawableResource(R.drawable.rounded_back);

        TextView tvChqAmount = convertView.findViewById(R.id.tvChequeUpdate);
        TextView tvUpdateAmount = convertView.findViewById(R.id.tvUpdateCount);
        tvChqAmount.setText("Cash Amount");
        tvUpdateAmount.setText("Update Amount");
        EditText etAmount = convertView.findViewById(R.id.tvCount);
        TextView tvSubmit = convertView.findViewById(R.id.tvSubmit);
        TextView tvCancel = convertView.findViewById(R.id.tvCancel);

        etAmount.setFilters(new InputFilter[]{new InputFilter.LengthFilter(10)});

        tvSubmit.setOnClickListener(v -> {

            if (!TextUtils.isEmpty(etAmount.getText().toString())) {
                updateAmount(etAmount);
                alertDialog.dismiss();
            } else {
                etAmount.setError("Required");
            }

        });

        tvCancel.setOnClickListener(v -> {
            alertDialog.dismiss();
        });

        alertDialog.setCancelable(false);
        alertDialog.setView(convertView);

        alertDialog.show();

    }

    private void updateAmount(EditText etAmount) {

        AlertDialog pDialog = MyProgressDialog.createAlertDialogDsb(context);

        String strAmt = etAmount.getText().toString().trim();

        String geoCode = latitude + "," + longitude;

        RetrofitClient.getInstance().getApi().updateAmount(leadId, retailerId, strAmt, jobSubType, geoCode)
                .enqueue(new Callback<JsonObject>() {
                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                        if (response.isSuccessful()) {
                            try {
                                JSONObject responseObject = new JSONObject(String.valueOf(response.body()));
                                boolean status = responseObject.getBoolean("status");
                                String message = responseObject.getString("message");
                                int statusCode = responseObject.getInt("statuscode");

                                if (statusCode == 200) {

                                    binding.cashMainLy.setVisibility(View.VISIBLE);
                                    binding.counterfeitMainLy.setVisibility(View.GONE);

                                    binding.tvAmount.setText(etAmount.getText().toString());

                                    Snackbar.make(binding.mainLayout, message, Snackbar.LENGTH_LONG).show();

                                    pDialog.dismiss();

                                } else {
                                    MyErrorDialog.nonFinishErrorDialog(context, message);
                                    pDialog.dismiss();
                                }

                            } catch (JSONException e) {
                                MyErrorDialog.somethingWentWrongDialog(getActivity());
                                pDialog.dismiss();
                            }

                        } else {
                            if (response.code() == 400) {
                                try {
                                    String errorBody = response.errorBody().string();
                                    BadRequestHandle errorResponse = new Gson().fromJson(errorBody, BadRequestHandle.class);
                                    MyErrorDialog.nonFinishErrorDialog(context, errorResponse.getMessage());

                                } catch (IOException e) {
                                    MyErrorDialog.somethingWentWrongDialog(getActivity());
                                }

                            }
                            else if (response.code() == 401) {
                                try {

                                    String errorResponse = response.errorBody().string();
                                    JSONObject responseObject = new JSONObject(errorResponse);
                                    String message = responseObject.getString("message");
                                    leadCancelErrorDialog(message, activity, context);


                                } catch (Exception e) {
                                    MyErrorDialog.somethingWentWrongDialog(activity);
                                }
                            }

                            else {
                                MyErrorDialog.somethingWentWrongDialog(getActivity());
                            }
                            pDialog.dismiss();

                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                        MyErrorDialog.somethingWentWrongDialog(getActivity());
                        pDialog.dismiss();
                    }
                });

    }

    private void cashCalculateApi(String cashAmount) {

        AlertDialog pDialog = MyProgressDialog.createAlertDialogDsb(context);

        String geoCode = latitude + "," + longitude;

        RetrofitClient.getInstance().getApi().cashCalculate(leadId, retailerId, reAttempt, cashAmount, geoCode)
                .enqueue(new Callback<JsonObject>() {
                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                        if (response.isSuccessful()) {
                            try {
                                JSONObject responseObject = new JSONObject(String.valueOf(response.body()));
                                int statusCode = responseObject.getInt("statuscode");
                                boolean status = responseObject.getBoolean("status");
                                String message = responseObject.getString("message");

                                if (statusCode == 200) {

                                    Bundle bundle = new Bundle();
                                    bundle.putString(MyConstantKey.LEAD_ID, leadId);
                                    bundle.putString(MyConstantKey.JOB_ID, jobId);
                                    bundle.putString(MyConstantKey.SR_NO, srNo);
                                    bundle.putString(MyConstantKey.COUNT, "");
                                    bundle.putString(MyConstantKey.AMOUNT, amount);
                                    bundle.putString(MyConstantKey.JOB_SUBTYPE, jobSubType);
                                    bundle.putString(MyConstantKey.CUSTOMER_NAME, customerName);
                                    bundle.putBoolean(MyConstantKey.ISSubmitToBranch, false);

                                    ReplaceFragmentUtils.replaceFragment(new CaseEnquiryFragment(), bundle, (AppCompatActivity) activity);

                                    Snackbar.make(binding.mainLayout, message, Snackbar.LENGTH_LONG).show();


                                    pDialog.dismiss();

                                } else {
                                    MyErrorDialog.nonFinishErrorDialog(context, message);
                                    pDialog.dismiss();
                                }

                            } catch (JSONException e) {
                                MyErrorDialog.somethingWentWrongDialog(getActivity());
                                pDialog.dismiss();
                            }
                        } else {

                            if (response.code() == 400) {
                                try {
                                    String errorBody = response.errorBody().string();
                                    BadRequestHandle errorResponse = new Gson().fromJson(errorBody, BadRequestHandle.class);
                                    MyErrorDialog.nonFinishErrorDialog(context, errorResponse.getMessage());
                                } catch (IOException e) {
                                    MyErrorDialog.somethingWentWrongDialog(getActivity());
                                }

                            } else if (response.code() == 401) {
                                try {

                                    String errorResponse = response.errorBody().string();
                                    JSONObject responseObject = new JSONObject(errorResponse);
                                    String message = responseObject.getString("message");

                                    leadCancelErrorDialog(message, activity, context);

                                } catch (Exception e) {
                                    MyErrorDialog.somethingWentWrongDialog(activity);
                                }
                            }
                            else {
                                MyErrorDialog.somethingWentWrongDialog(getActivity());
                            }

                            pDialog.dismiss();

                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                        MyErrorDialog.somethingWentWrongDialog(getActivity());
                        pDialog.dismiss();
                    }
                });

    }

    private void counterfeitCashCalculateApi(String cashAmount) {

        AlertDialog pDialog = MyProgressDialog.createAlertDialogDsb(context);

        String geoCode = latitude + "," + longitude;

        RetrofitClient.getInstance().getApi().cashCalculateCounterfeit(leadId, retailerId, reAttempt, cashAmount, geoCode)
                .enqueue(new Callback<JsonObject>() {
                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                        if (response.isSuccessful()) {
                            try {
                                JSONObject responseObject = new JSONObject(String.valueOf(response.body()));
                                int statusCode = responseObject.getInt("statuscode");
                                boolean status = responseObject.getBoolean("status");
                                String message = responseObject.getString("message");

                                if (statusCode == 200) {

                                    Bundle bundle = new Bundle();
                                    bundle.putString(MyConstantKey.LEAD_ID, leadId);
                                    bundle.putString(MyConstantKey.JOB_ID, jobId);
                                    bundle.putString(MyConstantKey.SR_NO, srNo);
                                    bundle.putString(MyConstantKey.COUNT, "");
                                    bundle.putString(MyConstantKey.AMOUNT, amount);
                                    bundle.putString(MyConstantKey.JOB_SUBTYPE, jobSubType);
                                    bundle.putString(MyConstantKey.CUSTOMER_NAME, customerName);
                                    bundle.putBoolean(MyConstantKey.ISSubmitToBranch, true);

                                    ReplaceFragmentUtils.replaceFragment(new CaseEnquiryFragment(), bundle, (AppCompatActivity) activity);

                                    Snackbar.make(binding.mainLayout, message, Snackbar.LENGTH_LONG).show();

                                    pDialog.dismiss();

                                } else {
                                    MyErrorDialog.nonFinishErrorDialog(context, message);
                                    pDialog.dismiss();
                                }

                            } catch (JSONException e) {
                                MyErrorDialog.somethingWentWrongDialog(getActivity());
                                pDialog.dismiss();
                            }
                        } else {

                            if (response.code() == 400) {
                                try {
                                    String errorBody = response.errorBody().string();
                                    BadRequestHandle errorResponse = new Gson().fromJson(errorBody, BadRequestHandle.class);
                                    MyErrorDialog.nonFinishErrorDialog(context, errorResponse.getMessage());
                                } catch (IOException e) {
                                    MyErrorDialog.somethingWentWrongDialog(getActivity());
                                }

                            } else if (response.code() == 401) {
                                try {

                                    String errorResponse = response.errorBody().string();
                                    JSONObject responseObject = new JSONObject(errorResponse);
                                    String message = responseObject.getString("message");
                                    leadCancelErrorDialog(message, activity, context);

                                } catch (Exception e) {
                                    MyErrorDialog.somethingWentWrongDialog(activity);
                                }
                            }
                            else {
                                MyErrorDialog.somethingWentWrongDialog(getActivity());
                            }

                            pDialog.dismiss();

                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                        MyErrorDialog.somethingWentWrongDialog(getActivity());
                        pDialog.dismiss();
                    }
                });

    }

    private void closeSr(String leadId) {
        AlertDialog pDialog = MyProgressDialog.createAlertDialogDsb(context);

        String geoCode = latitude + "," + longitude;

        RetrofitClient.getInstance().getApi().closeSr(leadId, retailerId, geoCode)
                .enqueue(new Callback<JsonObject>() {
                    @SuppressLint("SetTextI18n")
                    @Override
                    public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                        if (response.isSuccessful()) {
                            try {
                                JSONObject responseObject = new JSONObject(String.valueOf(response.body()));
                                boolean status = responseObject.getBoolean("status");
                                int statusCode = responseObject.getInt("statuscode");
                                String message = responseObject.getString("message");

                                if (statusCode == 200) {

                                    ReplaceFragmentUtils.replaceFragment(new CloseSRFragment(), new Bundle(), (AppCompatActivity) activity);

                                    Snackbar.make(binding.mainLayout, message, Snackbar.LENGTH_LONG).show();

                                    pDialog.dismiss();
                                } else {
                                    MyErrorDialog.nonFinishErrorDialog(context, message);
                                    pDialog.dismiss();
                                }

                            } catch (JSONException e) {
                                MyErrorDialog.somethingWentWrongDialog(getActivity());
                                pDialog.dismiss();
                            }
                        } else {
                            MyErrorDialog.somethingWentWrongDialog(getActivity());
                            pDialog.dismiss();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                        MyErrorDialog.somethingWentWrongDialog(getActivity());
                        pDialog.dismiss();
                    }
                });

    }

    @SuppressLint("SetTextI18n")
    private void showBottomSheetDialog(String whichBtnClicked) {

        CashBottomDialogBinding bottomDialogBinding = CashBottomDialogBinding.inflate(getLayoutInflater());

        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(context);
        bottomSheetDialog.setContentView(bottomDialogBinding.getRoot());

        fiveHunCount = binding.etFiveHundredCount.getText().toString();
        twoHunCount = binding.etTwoHundredCount.getText().toString();
        hunCount = binding.etHundredCount.getText().toString();
        fiftyCount = binding.etFiftyCount.getText().toString();
        twentyCount = binding.etTwentyCount.getText().toString();
        tenCount = binding.etTenCount.getText().toString();
        fiveCount = binding.etFiveCount.getText().toString();

        if (fiveHunCount.isEmpty()) {
            fiveHunCount = "0";
        }
        if (twoHunCount.isEmpty()) {
            twoHunCount = "0";
        }
        if (hunCount.isEmpty()) {
            hunCount = "0";
        }
        if (fiftyCount.isEmpty()) {
            fiftyCount = "0";
        }
        if (twentyCount.isEmpty()) {
            twentyCount = "0";
        }
        if (tenCount.isEmpty()) {
            tenCount = "0";
        }
        if (fiveCount.isEmpty()) {
            fiveCount = "0";
        }

        if (whichBtnClicked.equalsIgnoreCase("submitClicked")) {
            bottomDialogBinding.counterfeitSuspectedLy.setVisibility(View.VISIBLE);
            bottomDialogBinding.counterfeitConfirmLy.setVisibility(View.GONE);
            bottomDialogBinding.yesNoLy.setVisibility(View.VISIBLE);
            bottomDialogBinding.btnSubmit.setVisibility(View.GONE);

            bottomDialogBinding.tvFiveHunCount.setText(fiveHunCount);
            bottomDialogBinding.tvTwoHunRupeesCount.setText(twoHunCount);
            bottomDialogBinding.tvHunCount.setText(hunCount);
            bottomDialogBinding.tvFiftyCount.setText(fiftyCount);
            bottomDialogBinding.tvTwentyCount.setText(twentyCount);
            bottomDialogBinding.tvTenCount.setText(tenCount);
            bottomDialogBinding.tvFiveCount.setText(fiveCount);

            bottomDialogBinding.tvFiveHunRupees.setText("₹" + fiveHundredAmount);
            bottomDialogBinding.tvTwoHunRupees.setText("₹" + twoHundredAmount);
            bottomDialogBinding.tvHundred.setText("₹" + hundredAmount);
            bottomDialogBinding.tvFifty.setText("₹" + fiftyAmount);
            bottomDialogBinding.tvTwenty.setText("₹" + twentyAmount);
            bottomDialogBinding.tvten.setText("₹" + tenAmount);
            bottomDialogBinding.tvFive.setText("₹" + fiveAmount);

        } else {
            bottomDialogBinding.bottomDialogTitle.setText("Confirm Counterfeit Currency Details");
            counterfeitFiveHunCount = 0;
            counterfeitTwoHunCount = 0;
            counterfeitHunCount = 0;
            counterfeitFiftyCount = 0;
            counterfeitTwentyCount = 0;
            counterfeitTenCount = 0;
            counterfeitFiveCount = 0;

            getCounterfeitData();

            bottomDialogBinding.counterfeitSuspectedLy.setVisibility(View.GONE);
            bottomDialogBinding.counterfeitConfirmLy.setVisibility(View.VISIBLE);
            bottomDialogBinding.yesNoLy.setVisibility(View.GONE);
            bottomDialogBinding.btnSubmit.setVisibility(View.VISIBLE);

            bottomDialogBinding.tvFiveHunCount.setText("" + counterfeitFiveHunCount);
            bottomDialogBinding.tvTwoHunRupeesCount.setText("" + counterfeitTwoHunCount);
            bottomDialogBinding.tvHunCount.setText("" + counterfeitHunCount);
            bottomDialogBinding.tvFiftyCount.setText("" + counterfeitFiftyCount);
            bottomDialogBinding.tvTwentyCount.setText("" + counterfeitTwentyCount);
            bottomDialogBinding.tvTenCount.setText("" + counterfeitTenCount);
            bottomDialogBinding.tvFiveCount.setText("" + counterfeitFiveCount);

            bottomDialogBinding.tvFiveHunRupees.setText("₹" + 500 * counterfeitFiveHunCount);
            bottomDialogBinding.tvTwoHunRupees.setText("₹" + 200 * counterfeitTwoHunCount);
            bottomDialogBinding.tvHundred.setText("₹" + 100 * counterfeitHunCount);
            bottomDialogBinding.tvFifty.setText("₹" + 50 * counterfeitFiftyCount);
            bottomDialogBinding.tvTwenty.setText("₹" + 20 * counterfeitTwentyCount);
            bottomDialogBinding.tvten.setText("₹" + 10 * counterfeitTenCount);
            bottomDialogBinding.tvFive.setText("₹" + 5 * counterfeitFiveCount);

        }

        bottomDialogBinding.btnNo.setOnClickListener(view -> {
            bottomSheetDialog.dismiss();

            deliverAmount = Double.parseDouble(binding.tvAmount.getText().toString());

            if (deliverAmount == totalAmount) {

                JSONObject jsonObject = new JSONObject();

                try {
                    jsonObject.put("500", binding.etFiveHundredCount.getText().toString());
                    jsonObject.put("200", binding.etTwoHundredCount.getText().toString());
                    jsonObject.put("100", binding.etHundredCount.getText().toString());
                    jsonObject.put("50", binding.etFiftyCount.getText().toString());
                    jsonObject.put("20", binding.etTwentyCount.getText().toString());
                    jsonObject.put("10", binding.etTenCount.getText().toString());
                    jsonObject.put("5", binding.etFiveCount.getText().toString());
                    jsonObject.put("20coin", binding.etTwentyCoinCount.getText().toString());
                    jsonObject.put("10coin", binding.etTenCoinCount.getText().toString());
                    jsonObject.put("5coin", binding.etFiveCoinCount.getText().toString());
                    jsonObject.put("2coin", binding.etTwoCoinCount.getText().toString());
                    jsonObject.put("1coin", binding.etOneCoinCount.getText().toString());
                    jsonObject.put("GrandTotal", totalAmount + "");

                    strJsonAmount = jsonObject.toString();

                    whichButtonClicked = "submit";

                    if (networkStatus.equalsIgnoreCase("Connected")) {

                        checkPermissionAndGetLocation();

                    } else {
                        MyErrorDialog.nonFinishErrorDialog(context, networkStatus);
                    }

                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }

            } else {
                MyErrorDialog.nonFinishErrorDialog(context, "Amount mismatched");
            }

        });

        bottomDialogBinding.btnYes.setOnClickListener(view -> {
            bottomSheetDialog.dismiss();

            binding.tvUpdateAmt.setVisibility(View.INVISIBLE);

            counterfeitLy(fiveHunCount, twoHunCount, hunCount, fiftyCount, twentyCount, tenCount, fiveCount);
        });

        bottomDialogBinding.btnSubmit.setOnClickListener(view -> {
            bottomSheetDialog.dismiss();

            deliverAmount = Double.parseDouble(binding.tvAmount.getText().toString());
            boolean isDuplicateValueFound = false;
            if (deliverAmount == totalAmount) {

//                JSONArray jsonArray = getCounterfeitData();
//                HashSet<String> valuesSet = new HashSet<>();
//
//
//                for (int i = 0; i < jsonArray.length(); i++) {
//                    try {
//                        JSONObject obj = jsonArray.getJSONObject(i);
//                        String value = obj.getString(obj.keys().next());
//                        if (!valuesSet.add(value)) {
//                            MyErrorDialog.nonFinishErrorDialog(context,"Duplicate Serial No: " + value +" not allowed");
//                            isDuplicateValueFound = true;
//                           break;
//                        }
//
//                    } catch (Exception e){}
//                }
//
//                if(!isDuplicateValueFound){
//
//                        String s = getCounterfeitData().toString();
//                        JSONObject jsonObject = new JSONObject();
//
//                        try {
//                            jsonObject.put("500", binding.etFiveHundredCount.getText().toString());
//                            jsonObject.put("200", binding.etTwoHundredCount.getText().toString());
//                            jsonObject.put("100", binding.etHundredCount.getText().toString());
//                            jsonObject.put("50", binding.etFiftyCount.getText().toString());
//                            jsonObject.put("20", binding.etTwentyCount.getText().toString());
//                            jsonObject.put("10", binding.etTenCount.getText().toString());
//                            jsonObject.put("5", binding.etFiveCount.getText().toString());
//                            jsonObject.put("20coin", binding.etTwentyCoinCount.getText().toString());
//                            jsonObject.put("10coin", binding.etTenCoinCount.getText().toString());
//                            jsonObject.put("5coin", binding.etFiveCoinCount.getText().toString());
//                            jsonObject.put("2coin", binding.etTwoCoinCount.getText().toString());
//                            jsonObject.put("1coin", binding.etOneCoinCount.getText().toString());
//                            jsonObject.put("counterfeit", s);
//                            jsonObject.put("counterfeitAmount", totalCounterfeitNote + "");
//                            jsonObject.put("GrandTotal", totalAmount + "");
//
//                            strJsonAmount = jsonObject.toString();
//
//                            whichButtonClicked = "submitCounterfeit";
//
//                            if (networkStatus.equalsIgnoreCase("Connected")) {
//                                checkPermissionAndGetLocation();
//                            } else {
//                                MyErrorDialog.nonFinishErrorDialog(context, networkStatus);
//                            }
//
//                        } catch (JSONException e) {
//                            throw new RuntimeException(e);
//                        }
//
//                }


                    String s = getCounterfeitData().toString();
                    JSONObject jsonObject = new JSONObject();

                    try {
                        jsonObject.put("500", binding.etFiveHundredCount.getText().toString());
                        jsonObject.put("200", binding.etTwoHundredCount.getText().toString());
                        jsonObject.put("100", binding.etHundredCount.getText().toString());
                        jsonObject.put("50", binding.etFiftyCount.getText().toString());
                        jsonObject.put("20", binding.etTwentyCount.getText().toString());
                        jsonObject.put("10", binding.etTenCount.getText().toString());
                        jsonObject.put("5", binding.etFiveCount.getText().toString());
                        jsonObject.put("20coin", binding.etTwentyCoinCount.getText().toString());
                        jsonObject.put("10coin", binding.etTenCoinCount.getText().toString());
                        jsonObject.put("5coin", binding.etFiveCoinCount.getText().toString());
                        jsonObject.put("2coin", binding.etTwoCoinCount.getText().toString());
                        jsonObject.put("1coin", binding.etOneCoinCount.getText().toString());
                        jsonObject.put("counterfeit", s);
                        jsonObject.put("counterfeitAmount", totalCounterfeitNote + "");
                        jsonObject.put("GrandTotal", totalAmount + "");

                        strJsonAmount = jsonObject.toString();

                        whichButtonClicked = "submitCounterfeit";

                        if (networkStatus.equalsIgnoreCase("Connected")) {
                            checkPermissionAndGetLocation();
                        } else {
                            MyErrorDialog.nonFinishErrorDialog(context, networkStatus);
                        }

                    } catch (JSONException e) {

                        Snackbar.make(binding.mainLayout, "counterfeit json catch", Snackbar.LENGTH_LONG).show();
                    }


            } else {
                MyErrorDialog.nonFinishErrorDialog(context, "Amount mismatched");
            }

        });

        bottomSheetDialog.show();
    }

    private void counterfeitLy(String fiveHunCount, String twoHunCount, String hunCount, String fiftyCount, String twentyCount, String tenCount, String fiveCount) {

        binding.cashMainLy.setVisibility(View.GONE);
        binding.counterfeitMainLy.setVisibility(View.VISIBLE);

        binding.tvFiveHunCounterfeitCount.setText(fiveHunCount);
        binding.tvTwoHunCounterfeitCount.setText(twoHunCount);
        binding.tvHunCounterfeitCount.setText(hunCount);
        binding.tvFiftyCounterfeitCount.setText(fiftyCount);
        binding.tvTwentyCounterfeitCount.setText(twentyCount);
        binding.tvTenCounterfeitCount.setText(tenCount);
        binding.tvFiveCounterfeitCount.setText(fiveCount);

        if (fiveHunCount.isEmpty() || fiveHunCount.equalsIgnoreCase("0")) {
            binding.fiveHunCounterfeitLy.setVisibility(View.GONE);
        }
        if (twoHunCount.isEmpty() || twoHunCount.equalsIgnoreCase("0")) {
            binding.twoHunCounterfeitLy.setVisibility(View.GONE);
        }
        if (hunCount.isEmpty() || hunCount.equalsIgnoreCase("0")) {
            binding.hunCounterfeitLy.setVisibility(View.GONE);
        }
        if (fiftyCount.isEmpty() || fiftyCount.equalsIgnoreCase("0")) {
            binding.fiftyCounterfeitLy.setVisibility(View.GONE);
        }
        if (twentyCount.isEmpty() || twentyCount.equalsIgnoreCase("0")) {
            binding.twentyCounterfeitLy.setVisibility(View.GONE);
        }
        if (tenCount.isEmpty() || tenCount.equalsIgnoreCase("0")) {
            binding.tenCounterfeitLy.setVisibility(View.GONE);
        }
        if (fiveCount.isEmpty() || fiveCount.equalsIgnoreCase("0")) {
            binding.fiveCounterfeitLy.setVisibility(View.GONE);
        }

        binding.fiveHunCounterfeitDropDown.setOnClickListener(view -> {
            binding.fiveHunCounterfeitDropDown.setVisibility(View.GONE);
            binding.fiveHunCounterfeitDropUp.setVisibility(View.VISIBLE);
            binding.fiveHunCounterfeitAddLy.setVisibility(View.VISIBLE);

            if (isFiveHunClicked) {
                createDynamicLy(binding.fiveHunCounterfeitDynamicAddLy, String.valueOf(fiveHunSerialNo), "500", false);
                isFiveHunClicked = false;
            }

        });
        binding.fiveHunCounterfeitDropUp.setOnClickListener(view -> {
            binding.fiveHunCounterfeitDropDown.setVisibility(View.VISIBLE);
            binding.fiveHunCounterfeitDropUp.setVisibility(View.GONE);
            binding.fiveHunCounterfeitAddLy.setVisibility(View.GONE);
        });

        binding.twoHunCounterfeitDropDown.setOnClickListener(view -> {
            binding.twoHunCounterfeitDropDown.setVisibility(View.GONE);
            binding.twoHunCounterfeitDropUp.setVisibility(View.VISIBLE);
            binding.twoHunCounterfeitAddLy.setVisibility(View.VISIBLE);

            if (isTwoHunClicked) {
                createDynamicLy(binding.twoHunCounterfeitDynamicAddLy, String.valueOf(twoHunSerialNo), "200", false);
                isTwoHunClicked = false;
            }

        });
        binding.twoHunCounterfeitDropUp.setOnClickListener(view -> {
            binding.twoHunCounterfeitDropDown.setVisibility(View.VISIBLE);
            binding.twoHunCounterfeitDropUp.setVisibility(View.GONE);
            binding.twoHunCounterfeitAddLy.setVisibility(View.GONE);
        });

        binding.hunCounterfeitDropDown.setOnClickListener(view -> {
            binding.hunCounterfeitDropDown.setVisibility(View.GONE);
            binding.hunCounterfeitDropUp.setVisibility(View.VISIBLE);
            binding.hunCounterfeitAddLy.setVisibility(View.VISIBLE);

            if (isHunClicked) {
                createDynamicLy(binding.hunCounterfeitDynamicAddLy, String.valueOf(hunSerialNo), "100", false);
                isHunClicked = false;
            }

        });
        binding.hunCounterfeitDropUp.setOnClickListener(view -> {
            binding.hunCounterfeitDropDown.setVisibility(View.VISIBLE);
            binding.hunCounterfeitDropUp.setVisibility(View.GONE);
            binding.hunCounterfeitAddLy.setVisibility(View.GONE);
        });

        binding.fiftyCounterfeitDropDown.setOnClickListener(view -> {
            binding.fiftyCounterfeitDropDown.setVisibility(View.GONE);
            binding.fiftyCounterfeitDropUp.setVisibility(View.VISIBLE);
            binding.fiftyCounterfeitAddLy.setVisibility(View.VISIBLE);

            if (isFiftyClicked) {
                createDynamicLy(binding.fiftyCounterfeitDynamicAddLy, String.valueOf(fiftySerialNo), "50", false);
                isFiftyClicked = false;
            }
        });
        binding.fiftyCounterfeitDropUp.setOnClickListener(view -> {
            binding.fiftyCounterfeitDropDown.setVisibility(View.VISIBLE);
            binding.fiftyCounterfeitDropUp.setVisibility(View.GONE);
            binding.fiftyCounterfeitAddLy.setVisibility(View.GONE);
        });

        binding.twentyCounterfeitDropDown.setOnClickListener(view -> {
            binding.twentyCounterfeitDropDown.setVisibility(View.GONE);
            binding.twentyCounterfeitDropUp.setVisibility(View.VISIBLE);
            binding.twentyCounterfeitAddLy.setVisibility(View.VISIBLE);

            if (isTwentyClicked) {
                createDynamicLy(binding.twentyCounterfeitDynamicAddLy, String.valueOf(twentySerialNo), "20", false);
                isTwentyClicked = false;
            }

        });
        binding.twentyCounterfeitDropUp.setOnClickListener(view -> {
            binding.twentyCounterfeitDropDown.setVisibility(View.VISIBLE);
            binding.twentyCounterfeitDropUp.setVisibility(View.GONE);
            binding.twentyCounterfeitAddLy.setVisibility(View.GONE);
        });

        binding.tenCounterfeitDropDown.setOnClickListener(view -> {
            binding.tenCounterfeitDropDown.setVisibility(View.GONE);
            binding.tenCounterfeitDropUp.setVisibility(View.VISIBLE);
            binding.tenCounterfeitAddLy.setVisibility(View.VISIBLE);

            if (isTenClicked) {
                createDynamicLy(binding.tenCounterfeitDynamicAddLy, String.valueOf(tenSerialNo), "10", false);
                isTenClicked = false;
            }
        });
        binding.tenCounterfeitDropUp.setOnClickListener(view -> {
            binding.tenCounterfeitDropDown.setVisibility(View.VISIBLE);
            binding.tenCounterfeitDropUp.setVisibility(View.GONE);
            binding.tenCounterfeitAddLy.setVisibility(View.GONE);
        });

        binding.fiveCounterfeitDropDown.setOnClickListener(view -> {
            binding.fiveCounterfeitDropDown.setVisibility(View.GONE);
            binding.fiveCounterfeitDropUp.setVisibility(View.VISIBLE);
            binding.fiveCounterfeitAddLy.setVisibility(View.VISIBLE);

            if (isFiveClicked) {
                createDynamicLy(binding.fiveCounterfeitDynamicAddLy, String.valueOf(fiveSerialNo), "5", false);
                isFiveClicked = false;
            }

        });
        binding.fiveCounterfeitDropUp.setOnClickListener(view -> {
            binding.fiveCounterfeitDropDown.setVisibility(View.VISIBLE);
            binding.fiveCounterfeitDropUp.setVisibility(View.GONE);
            binding.fiveCounterfeitAddLy.setVisibility(View.GONE);
        });

        binding.fiveHunCounterfeitAddClickLy.setOnClickListener(view -> {
            fiveHunSerialNo++;
            if (Integer.parseInt(fiveHunCount) >= fiveHunSerialNo) {
                createDynamicLy(binding.fiveHunCounterfeitDynamicAddLy, String.valueOf(fiveHunSerialNo), "500", true);
            }
        });
        binding.twoHunCounterfeitAddClickLy.setOnClickListener(view -> {
            twoHunSerialNo++;
            if (Integer.parseInt(twoHunCount) >= twoHunSerialNo) {
                createDynamicLy(binding.twoHunCounterfeitDynamicAddLy, String.valueOf(twoHunSerialNo), "200", true);
            }
        });
        binding.hunCounterfeitAddClickLy.setOnClickListener(view -> {
            hunSerialNo++;
            if (Integer.parseInt(hunCount) >= hunSerialNo) {
                createDynamicLy(binding.hunCounterfeitDynamicAddLy, String.valueOf(hunSerialNo), "100", true);
            }
        });
        binding.fiftyCounterfeitAddClickLy.setOnClickListener(view -> {
            fiftySerialNo++;
            if (Integer.parseInt(fiftyCount) >= fiftySerialNo) {
                createDynamicLy(binding.fiftyCounterfeitDynamicAddLy, String.valueOf(fiftySerialNo), "50", true);
            }
        });
        binding.twentyCounterfeitAddClickLy.setOnClickListener(view -> {
            twentySerialNo++;
            if (Integer.parseInt(twentyCount) >= twentySerialNo) {
                createDynamicLy(binding.twentyCounterfeitDynamicAddLy, String.valueOf(twentySerialNo), "20", true);
            }
        });
        binding.tenCounterfeitAddClickLy.setOnClickListener(view -> {
            tenSerialNo++;
            if (Integer.parseInt(tenCount) >= tenSerialNo) {
                createDynamicLy(binding.tenCounterfeitDynamicAddLy, String.valueOf(tenSerialNo), "10", true);
            }
        });
        binding.fiveCounterfeitAddClickLy.setOnClickListener(view -> {
            fiveSerialNo++;
            if (Integer.parseInt(fiveCount) >= fiveSerialNo) {
                createDynamicLy(binding.fiveCounterfeitDynamicAddLy, String.valueOf(fiveSerialNo), "5", true);
            }
        });

        binding.tvCounterfeitSubmit.setOnClickListener(view -> {

            if(getCounterfeitData().length()>0) {
                showBottomSheetDialog("counterfeitClicked");
            }
            else {
                MyErrorDialog.nonFinishErrorDialog(context, "Please enter counterfeit denomination details.");
            }

        });

        binding.tvCancelCounterfeit.setOnClickListener(view -> {
            resetView();
        });

    }

    @SuppressLint("SetTextI18n")
    private void resetView() {
        binding.counterfeitMainLy.setVisibility(View.GONE);
        binding.cashMainLy.setVisibility(View.VISIBLE);
        binding.tvUpdateAmt.setVisibility(View.VISIBLE);

        binding.fiveHunCounterfeitLy.setVisibility(View.VISIBLE);
        binding.twoHunCounterfeitLy.setVisibility(View.VISIBLE);
        binding.hunCounterfeitLy.setVisibility(View.VISIBLE);
        binding.fiftyCounterfeitLy.setVisibility(View.VISIBLE);
        binding.twentyCounterfeitLy.setVisibility(View.VISIBLE);
        binding.tenCounterfeitLy.setVisibility(View.VISIBLE);
        binding.fiveCounterfeitLy.setVisibility(View.VISIBLE);

        fiveHunSerialNo = 1;
        twoHunSerialNo = 1;
        hunSerialNo = 1;
        fiftySerialNo = 1;
        twentySerialNo = 1;
        tenSerialNo = 1;
        fiveSerialNo = 1;
        totalCounterfeitNote = 0;

        dynamicViewList.clear();
        duplicateList.clear();
        binding.fiveHunCounterfeitDynamicAddLy.removeAllViews();
        binding.twoHunCounterfeitDynamicAddLy.removeAllViews();
        binding.hunCounterfeitDynamicAddLy.removeAllViews();
        binding.fiftyCounterfeitDynamicAddLy.removeAllViews();
        binding.twentyCounterfeitDynamicAddLy.removeAllViews();
        binding.tenCounterfeitDynamicAddLy.removeAllViews();
        binding.fiveCounterfeitDynamicAddLy.removeAllViews();
        binding.tvCounterfeitGrandTotal.setText("₹ " + totalCounterfeitNote);

        isFiveHunClicked = true;
        isTwoHunClicked = true;
        isHunClicked = true;
        isFiftyClicked = true;
        isTwentyClicked = true;
        isTenClicked = true;
        isFiveClicked = true;

        binding.fiveHunCounterfeitDropDown.setVisibility(View.VISIBLE);
        binding.fiveHunCounterfeitDropUp.setVisibility(View.GONE);
        binding.fiveHunCounterfeitAddLy.setVisibility(View.GONE);

        binding.twoHunCounterfeitDropDown.setVisibility(View.VISIBLE);
        binding.twoHunCounterfeitDropUp.setVisibility(View.GONE);
        binding.twoHunCounterfeitAddLy.setVisibility(View.GONE);

        binding.hunCounterfeitDropDown.setVisibility(View.VISIBLE);
        binding.hunCounterfeitDropUp.setVisibility(View.GONE);
        binding.hunCounterfeitAddLy.setVisibility(View.GONE);

        binding.fiftyCounterfeitDropDown.setVisibility(View.VISIBLE);
        binding.fiftyCounterfeitDropUp.setVisibility(View.GONE);
        binding.fiftyCounterfeitAddLy.setVisibility(View.GONE);

        binding.twentyCounterfeitDropDown.setVisibility(View.VISIBLE);
        binding.twentyCounterfeitDropUp.setVisibility(View.GONE);
        binding.twentyCounterfeitAddLy.setVisibility(View.GONE);

        binding.tenCounterfeitDropDown.setVisibility(View.VISIBLE);
        binding.tenCounterfeitDropUp.setVisibility(View.GONE);
        binding.tenCounterfeitAddLy.setVisibility(View.GONE);

        binding.fiveCounterfeitDropDown.setVisibility(View.VISIBLE);
        binding.fiveCounterfeitDropUp.setVisibility(View.GONE);
        binding.fiveCounterfeitAddLy.setVisibility(View.GONE);

    }

    private void createDynamicLy(LinearLayout dynamicLy, String sNo, String noteType, boolean isCloseVisible) {
        DynamicCounterfeitAddBinding dynamicCounterfeitAddBinding = DynamicCounterfeitAddBinding.inflate(getLayoutInflater());
        dynamicLy.addView(dynamicCounterfeitAddBinding.getRoot());

        dynamicCounterfeitAddBinding.etSNo.setText(sNo);

        dynamicViewList.add(new DynamicAddViewModel(dynamicCounterfeitAddBinding, noteType));

     //   calculateCounterfeitNote();
        calculateCounterfeitNoteWithoutValidation();


//        if (isCloseVisible) {
//            dynamicCounterfeitAddBinding.imgRemove.setVisibility(View.VISIBLE);
//        }

//        dynamicCounterfeitAddBinding.imgRemove.setOnClickListener(view -> {
//            dynamicLy.removeView(dynamicCounterfeitAddBinding.getRoot());
//        });

//        dynamicCounterfeitAddBinding.etCurrencyNo.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
//
//            }
//
//            @Override
//            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
//                if (charSequence.length() > 0){
//                    dynamicCounterfeitAddBinding.imgRemove.setVisibility(View.GONE);
//                }
//                else {
//                    if (isCloseVisible) {
//                        dynamicCounterfeitAddBinding.imgRemove.setVisibility(View.VISIBLE);
//                    }
//                }
//            }
//
//            @Override
//            public void afterTextChanged(Editable editable) {
//
//            }
//        });

    }

    @SuppressLint("SetTextI18n")
    private void calculateCounterfeitNote() {

        for (int i = 0; i < dynamicViewList.size(); i++) {
            DynamicCounterfeitAddBinding view = dynamicViewList.get(i).getView();
            EditText et = view.etCurrencyNo;
            ImageView imgEdit = view.imgEdit;

            String noteType = dynamicViewList.get(i).getNoteType();

            isCalculated = false;

            et.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                }

                @SuppressLint("SetTextI18n")
                @Override
                public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                    if (charSequence.length() == 9 && !isCalculated) {
                     //   Toast.makeText(context, duplicateList.size()+"", Toast.LENGTH_SHORT).show();
                        String s = et.getText().toString();

                        if (s.contains(" ")) {
                            et.setText(s.replace(" ", ""));
                            et.setSelection(et.getText().length());
                        }

                       else {
                            duplicateList.add(s);
                            if (duplicateList.size() == 1) {
                                totalCounterfeitNote = totalCounterfeitNote + (Integer.parseInt(noteType));
                                binding.tvCounterfeitGrandTotal.setText("₹ " + totalCounterfeitNote);

                                et.setEnabled(false);
                                imgEdit.setVisibility(View.VISIBLE);

                                isCalculated = true;
                            }
                            if(duplicateList.size() > 1) {

                                for (int j = 0; j < duplicateList.size()-1; j++) {
                                    String str = duplicateList.get(j);
                                    if (s.equalsIgnoreCase(str)) {
                                        et.setError("Duplicate no not allowed");
                                        MyErrorDialog.nonFinishErrorDialog(context,s+" is already entered");
                                        et.setText("");

                                        duplicateList.remove(str);
                                        return;
                                    }
                                }
                                totalCounterfeitNote = totalCounterfeitNote + (Integer.parseInt(noteType));
                                binding.tvCounterfeitGrandTotal.setText("₹ " + totalCounterfeitNote);

                                et.setEnabled(false);
                                imgEdit.setVisibility(View.VISIBLE);

                                isCalculated = true;

                            }
                        }
                     //   Toast.makeText(context, duplicateList.size()+"", Toast.LENGTH_SHORT).show();

                    }
                    if (charSequence.length() != 9) {
                        isCalculated = false;
                        et.setError("Please enter 9 digit serial number");
                    }

                }

                @Override
                public void afterTextChanged(Editable editable) {

                }
            });

            imgEdit.setOnClickListener(view1 -> {
                imgEdit.setVisibility(View.GONE);
                et.setEnabled(true);
                et.setText("");
                et.requestFocus();
                totalCounterfeitNote = totalCounterfeitNote - (Integer.parseInt(noteType));
                binding.tvCounterfeitGrandTotal.setText("₹ " + totalCounterfeitNote);
            });

        }


    }

    @SuppressLint("SetTextI18n")
    private void calculateCounterfeitNoteWithoutValidation() {

        for (int i = 0; i < dynamicViewList.size(); i++) {
            DynamicCounterfeitAddBinding view = dynamicViewList.get(i).getView();
            EditText et = view.etCurrencyNo;
            ImageView imgEdit = view.imgEdit;
            TextView tvSubmit = view.tvSubmit;

            String noteType = dynamicViewList.get(i).getNoteType();

            isCalculated = false;
            isCalculatedReduced = false;

            et.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                }

                @SuppressLint("SetTextI18n")
                @Override
                public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                //    if (charSequence.length() > 0 &&  !isCalculated) {
                    if (charSequence.length() > 0 ) {

                        tvSubmit.setVisibility(View.VISIBLE);

//                            totalCounterfeitNote = totalCounterfeitNote + (Integer.parseInt(noteType));
//                            binding.tvCounterfeitGrandTotal.setText("₹ " + totalCounterfeitNote);
//
//                            isCalculated = true;

                    }
                    if (charSequence.length() == 0) {
                 //       if(!isCalculatedReduced) {
                            tvSubmit.setVisibility(View.GONE);
//                            totalCounterfeitNote = totalCounterfeitNote - (Integer.parseInt(noteType));
//                            binding.tvCounterfeitGrandTotal.setText("₹ " + totalCounterfeitNote);
//                            isCalculated = false;
//                            isCalculatedReduced = true;
                      //  }

                    }

                }

                @Override
                public void afterTextChanged(Editable editable) {

                }
            });

            tvSubmit.setOnClickListener(view1 -> {
                totalCounterfeitNote = totalCounterfeitNote + (Integer.parseInt(noteType));
                binding.tvCounterfeitGrandTotal.setText("₹ " + totalCounterfeitNote);
                tvSubmit.setVisibility(View.GONE);
                imgEdit.setVisibility(View.VISIBLE);
                et.setEnabled(false);
            });

            imgEdit.setOnClickListener(view1 -> {
                imgEdit.setVisibility(View.GONE);
                et.setEnabled(true);
                et.setText("");
                et.requestFocus();
                totalCounterfeitNote = totalCounterfeitNote - (Integer.parseInt(noteType));
                binding.tvCounterfeitGrandTotal.setText("₹ " + totalCounterfeitNote);
            });

        }

    }

    private JSONArray getCounterfeitData() {

        JSONArray jsonArray = new JSONArray();
        JSONArray newJsonArray = new JSONArray();

        for (int i = 0; i < dynamicViewList.size(); i++) {
            DynamicCounterfeitAddBinding view = dynamicViewList.get(i).getView();
            EditText et = view.etCurrencyNo;

            String s = et.getText().toString().trim();
            String noteType = dynamicViewList.get(i).getNoteType();

            try {

              //  if (s.length() == 9) {
                if (!s.isEmpty() && !et.isEnabled()) {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put(noteType, s);
                    jsonArray.put(i, jsonObject);

                    if (noteType.equalsIgnoreCase("500")) {
                        counterfeitFiveHunCount++;
                    } else if (noteType.equalsIgnoreCase("200")) {
                        counterfeitTwoHunCount++;
                    } else if (noteType.equalsIgnoreCase("100")) {
                        counterfeitHunCount++;
                    } else if (noteType.equalsIgnoreCase("50")) {
                        counterfeitFiftyCount++;
                    } else if (noteType.equalsIgnoreCase("20")) {
                        counterfeitTwentyCount++;
                    } else if (noteType.equalsIgnoreCase("10")) {
                        counterfeitTenCount++;
                    } else if (noteType.equalsIgnoreCase("5")) {
                        counterfeitFiveCount++;
                    }

                }

            } catch (JSONException e) {
                Snackbar.make(binding.mainLayout, "get counterfeitData catch called", Snackbar.LENGTH_LONG).show();
            }
        }

        //  remove null object from jsonArray

        for (int i = 0; i < jsonArray.length(); i++) {
            try {
                Object obj = jsonArray.get(i);
                if (obj != JSONObject.NULL && obj != null) {
                    newJsonArray.put(obj);
                }
            } catch (Exception e) {
            }
        }

        return newJsonArray;

    }

    @Override
    public void onResume() {
        super.onResume();
//        if (networkStatus.equalsIgnoreCase("Connected")) {
//            checkPermissionAndGetLocation();
//        }
//        else {
//            MyErrorDialog.activityFinishErrorDialog(context, activity, networkStatus);
//        }

    }

    ///////////  for location

    public void checkPermissionAndGetLocation() {

        if (checkLocationPermission()) {
            getLocationLatLang();
        } else {
            Snackbar.make(binding.mainLayout, "Please allow location permission", Snackbar.LENGTH_LONG).show();
        }
    }

    public void startGettingLocation() {
        FusedLocationProviderClient locationProviderClient = LocationServices.getFusedLocationProviderClient(context);
        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(5000);
        LocationCallback locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                super.onLocationResult(locationResult);
                Log.i("TAG", "Location result is available");
            }

            @Override
            public void onLocationAvailability(@NonNull LocationAvailability locationAvailability) {
                super.onLocationAvailability(locationAvailability);
                if (locationAvailability.isLocationAvailable()) {
                    Log.i("TAG", "Location is available");
                } else {
                    Log.i("TAG", "Location is unavailable");
                }
            }
        };

        if (checkLocationPermission()) {
            locationProviderClient.requestLocationUpdates(locationRequest, locationCallback, getMainLooper());
            locationProviderClient.getLastLocation().addOnSuccessListener(new OnSuccessListener<Location>() {
                @SuppressLint("SetTextI18n")
                @Override
                public void onSuccess(Location location) {
                    currentLocation = location;
                    // Obtain the SupportMapFragment and get notified when the map is ready to be used.
                    Log.d("TAG", "onSuccess: " + currentLocation);
                    getAddress();
                }
            });

            locationProviderClient.getLastLocation().addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    Log.i("tag", e.getMessage());
                }
            });

        }
    }

    public boolean checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_DENIED || ContextCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_DENIED) {
            ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION_PERMISSION);
            return false;
        } else {
            //    getLocationLatLang();
            return true;
        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION) {
            for (int grantRes : grantResults) {
                if (grantRes == PackageManager.PERMISSION_DENIED) {
                    checkLocationPermission();
                    return;
                }
            }

            getLocationLatLang();
        }
    }

    public void getLocationLatLang() {
        LocationManager locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        boolean isGPSEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        GPSTracker gps = new GPSTracker(context);
        if (isGPSEnabled) {
            if (gps.canGetLocation()) {
                latitude = String.valueOf(gps.getLatitude());
                longitude = String.valueOf(gps.getLongitude());

                if (latitude.equalsIgnoreCase("") || longitude.equalsIgnoreCase("") || latitude.equalsIgnoreCase("0.0") || longitude.equalsIgnoreCase("0.0")) {
                    checkPermissionAndGetLocation();
                } else {
                    if (whichButtonClicked.equalsIgnoreCase("submit")) {
                        cashCalculateApi(strJsonAmount);
                    } else if (whichButtonClicked.equalsIgnoreCase("submitCounterfeit")) {
                        counterfeitCashCalculateApi(strJsonAmount);
                    } else if (whichButtonClicked.equalsIgnoreCase("cancelRequest")) {
                        getRemarkList(context, activity,binding.mainLayout, leadId, retailerId, latitude, longitude);
                    } else {
                        Snackbar.make(binding.mainLayout, "Other button clicked", Snackbar.LENGTH_LONG).show();
                    }

                }

            }
        } else {
            OnGPS();
        }
    }

    @SuppressLint("SetTextI18n")
    private void OnGPS() {
        AlertDialog alertDialog = new AlertDialog.Builder(context).create();
        View convertView = getLayoutInflater().inflate(R.layout.dsb_device_not_connected, null);
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        alertDialog.setCancelable(false);
        alertDialog.setView(convertView);

        alertDialog.show();

        TextView tag_line = convertView.findViewById(R.id.tag_line);
        TextView device_name = convertView.findViewById(R.id.device_name);
        Button done_btn = convertView.findViewById(R.id.done_btn);
        ImageView image_set = convertView.findViewById(R.id.image_set);

        ImageView image_close = convertView.findViewById(R.id.close);

        image_close.setOnClickListener(view -> {
            alertDialog.dismiss();
        });

        image_set.setOnClickListener(view -> {
            alertDialog.dismiss();
        });

        tag_line.setText("Location Sharing is Off!");
        device_name.setText("You need to turn your location sharing on");
        done_btn.setText("Turn Location On");
        done_btn.setOnClickListener(v -> {
            alertDialog.dismiss();
            startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
        });

    }

    private void getAddress() {
        if (!Geocoder.isPresent()) {
            Toast.makeText(context, "GeoCoder Not Found", Toast.LENGTH_SHORT).show();
        } else {
            startAddressFetcherService();
        }
    }

    private void startAddressFetcherService() {
        Intent intent = new Intent(context, AddressFetcherService.class);
        CashCalculateFragment.AddressResultReceiver addressResultReceiver = new CashCalculateFragment.AddressResultReceiver(new Handler());
        intent.putExtra(MyConstantKey.RECEIVER, addressResultReceiver);
        intent.putExtra(MyConstantKey.LOCATION_DATA_EXTRA, currentLocation);
        context.startService(intent);
    }

    private class AddressResultReceiver extends ResultReceiver {

        public AddressResultReceiver(Handler handler) {
            super(handler);
        }

        @Override
        protected void onReceiveResult(int resultCode, Bundle resultData) {
            if (resultCode == 0) {
                address = resultData.getString(MyConstantKey.RESULT_DATA_KEY);
                pinCode = resultData.getString(MyConstantKey.PINCODE);
            }

        }

    }

    ////////////////////////////////

}
