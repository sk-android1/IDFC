package com.service.idfcmodule.lead;

import static com.service.idfcmodule.IdfcMainActivity.appVersion;
import static com.service.idfcmodule.IdfcMainActivity.comType;
import static com.service.idfcmodule.IdfcMainActivity.retailerId;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.ImageViewCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.service.idfcmodule.IdfcMainActivity;
import com.service.idfcmodule.R;
import com.service.idfcmodule.adaptors.BankListAdapter;
import com.service.idfcmodule.databinding.FragmentBankListBinding;
import com.service.idfcmodule.models.BadRequestHandle;
import com.service.idfcmodule.models.BankModel;
import com.service.idfcmodule.myinterface.BankItemClicked;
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

public class BankListFragment extends Fragment {

    FragmentBankListBinding binding;
    String networkStatus = "";

    Context context;
    Activity activity;

    String selectedSource = "";
    String selectedBankId = "";
    String selectedScheduler = "";
    String selectedCounterfeit = "";
    ArrayList<BankModel> bankList;

    public static String agentMobileNo = "";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requireActivity().setTheme(comType.equalsIgnoreCase("Vidcom") ? R.style.vidcom : R.style.relipay);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentBankListBinding.inflate(inflater);

        if (comType.equalsIgnoreCase("Vidcom")) {
            ImageViewCompat.setImageTintList(binding.leadTopLy.imgBack, ColorStateList.valueOf(getResources().getColor(R.color.vidcom_color)));
        }

        context = requireContext();
        activity = requireActivity();

        networkStatus = NetworkUtils.getConnectivityStatusString(context);

        if (networkStatus.equalsIgnoreCase("Connected")) {
            getBankList();
            saveAppVersion();

//            Bundle bundle = new Bundle();
//            bundle.putString(MyConstantKey.AMOUNT, "2000.00");
//            bundle.putString(MyConstantKey.JOB_ID, "REF1001427852");
//            bundle.putString(MyConstantKey.SR_NO, "1001427852");
//            bundle.putString(MyConstantKey.LEAD_ID, "16169");
//            bundle.putString(MyConstantKey.JOB_SUBTYPE, "cash");
//            bundle.putString(MyConstantKey.REATTEMPT, "0");
//            bundle.putString(MyConstantKey.CUSTOMER_NAME, "Nitin Piyush Patil");
//            LeadListFragment.counterfeitPermission = "1";
//            LeadListFragment.bankId = "12";
//            ReplaceFragmentUtils.replaceFragment(new CashCalculateFragment(), bundle, (AppCompatActivity) activity);

//            Bundle bundle = new Bundle();
//            bundle.putString(MyConstantKey.COUNT, "2");
//            bundle.putString(MyConstantKey.AMOUNT, "2000.00");
//            bundle.putString(MyConstantKey.JOB_ID, "REF1001427852");
//            bundle.putString(MyConstantKey.SR_NO, "1001427852");
//            bundle.putString(MyConstantKey.LEAD_ID, "16169");
//            bundle.putString(MyConstantKey.JOB_SUBTYPE, "cheque");
//            bundle.putString(MyConstantKey.CUSTOMER_NAME, "Nitin Piyush Patil");
//            bundle.putString(MyConstantKey.REATTEMPT, "0");
//            LeadListFragment.counterfeitPermission = "1";
//            LeadListFragment.source = "IDFC";
//            ReplaceFragmentUtils.replaceFragment(new DeliveredChequeUploadFragmentNew3(), bundle, (AppCompatActivity) activity);

        } else {
            MyErrorDialog.activityFinishErrorDialog(context, activity, networkStatus);
        }

        clickEvents();

        return binding.getRoot();

    }

    private void clickEvents() {

        binding.leadTopLy.imgBack.setOnClickListener(v -> {
            activity.finish();
        });

        binding.tvNext.setOnClickListener(v -> {

            if (networkStatus.equalsIgnoreCase("Connected")) {
                if (!selectedBankId.equalsIgnoreCase("")) {
                    Bundle bundle = new Bundle();
                    bundle.putString(MyConstantKey.SOURCE, selectedSource);
                    bundle.putString(MyConstantKey.BANK_ID, selectedBankId);
                    ReplaceFragmentUtils.replaceFragment(new LeadListFragment(), bundle, (AppCompatActivity) activity);
                    selectedBankId = "";
                } else {
                    Toast.makeText(context, "Please select Bank", Toast.LENGTH_SHORT).show();
                }
            } else {
                MyErrorDialog.activityFinishErrorDialog(context, activity, networkStatus);
            }

        });

    }

    private void saveAppVersion() {

//        AlertDialog pd = MyProgressDialog.createAlertDialogDsb(context);
//        pd.show();

        RetrofitClient.getInstance().getApi().saveAppVersion(appVersion, retailerId).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                if (response.isSuccessful()) {
                    try {

                        JSONObject responseObject = new JSONObject(String.valueOf(response.body()));
                        int statusCode = responseObject.getInt("statuscode");

                        String message = responseObject.getString("message");

                        if (statusCode == 200) {

                            //    pd.dismiss();
                            //    Snackbar.make(binding.mainLayout, "version saved", Snackbar.LENGTH_LONG).show();
                            JSONObject dataObject = responseObject.getJSONObject("data");
                            agentMobileNo = dataObject.getString("agent_mobile");

                        } else {
                            //  pd.dismiss();
                            Snackbar.make(binding.mainLayout, message, Snackbar.LENGTH_LONG).show();
                        }

                    } catch (JSONException e) {
                        //  pd.dismiss();
                        Snackbar.make(binding.mainLayout, "version not saved", Snackbar.LENGTH_LONG).show();
                    }
                } else {
                    //  pd.dismiss();

                    Snackbar.make(binding.mainLayout, "version not saved", Snackbar.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                //   pd.dismiss();
                Snackbar.make(binding.mainLayout, "version not saved", Snackbar.LENGTH_LONG).show();

            }
        });

    }

    private void getBankList() {

        AlertDialog pd = MyProgressDialog.createAlertDialogDsb(context);
        pd.show();

        RetrofitClient.getInstance().getApi().getBankList(retailerId).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                if (response.isSuccessful()) {
                    try {

                        JSONObject responseObject = new JSONObject(String.valueOf(response.body()));
                        int statusCode = responseObject.getInt("statuscode");

                        String message = responseObject.getString("message");

                        if (statusCode == 200) {

                            JSONArray dataArray = responseObject.getJSONArray("data");

                            bankList = new ArrayList<>();

                            for (int i = 0; i < dataArray.length(); i++) {

                                JSONObject dataObject = dataArray.getJSONObject(i);

                                String bankName = dataObject.optString("name");
                                String source = dataObject.optString("dsb_source");
                                String bankId = dataObject.optString("id");

                                String bankLogoUrl = dataObject.optString("image");

                                JSONObject permissionObj = dataObject.getJSONObject("permission");
                                String scheduler = permissionObj.optString("scheduler");
                                String counterfeit = permissionObj.optString("counterfeit");

                                BankModel bankModel = new BankModel();
                                bankModel.setBankName(bankName);
                                bankModel.setBankId(bankId);
                                bankModel.setLogoUrl(bankLogoUrl);
                                bankModel.setScheduler(scheduler);
                                bankModel.setCounterfeit(counterfeit);
                                bankModel.setBankSource(source);

                                bankList.add(bankModel);

                            }

                            if (!bankList.isEmpty()) {
                                setAdapter();
                            }

                            pd.dismiss();

                        } else {
                            MyErrorDialog.nonFinishErrorDialog(context, message);
                            pd.dismiss();
                        }

                    } catch (JSONException e) {
                        pd.dismiss();
                        MyErrorDialog.somethingWentWrongDialog(activity);
                    }
                } else {

                    if (response.code() == 400) {
                        try {
                            String errorBody = response.errorBody().string();
                            BadRequestHandle errorResponse = new Gson().fromJson(errorBody, BadRequestHandle.class);
                            MyErrorDialog.nonFinishErrorDialog(context, errorResponse.getMessage());

                        } catch (IOException e) {
                            MyErrorDialog.somethingWentWrongDialog(activity);
                        }

                    } else {
                        MyErrorDialog.somethingWentWrongDialog(activity);
                    }

                    pd.dismiss();

                }
            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                pd.dismiss();
                MyErrorDialog.somethingWentWrongDialog(activity);
            }
        });

    }

    private void setAdapter() {

        BankListAdapter adapter = new BankListAdapter(bankList, context, activity);
        binding.recyclerView.setAdapter(adapter);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(context, RecyclerView.VERTICAL, false));

        adapter.MyInterface(new BankItemClicked() {
            @Override
            public void onItemClicked(String bankId, String scheduler, String counterfeit, String source) {
                selectedSource = source;
                selectedBankId = bankId;
                selectedScheduler = scheduler;
                selectedCounterfeit = counterfeit;

                Bundle bundle = new Bundle();
                bundle.putString(MyConstantKey.SOURCE, selectedSource);
                bundle.putString(MyConstantKey.BANK_ID, selectedBankId);
                bundle.putString(MyConstantKey.SCHEDULER, selectedScheduler);
                bundle.putString(MyConstantKey.COUNTERFEIT, selectedCounterfeit);
                ReplaceFragmentUtils.replaceFragment(new LeadListFragment(), bundle, (AppCompatActivity) activity);
            }
        });

    }

}