package com.service.idfcmodule.utils;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.SnapHelper;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.service.idfcmodule.R;
import com.service.idfcmodule.lead.BankListFragment;
import com.service.idfcmodule.lead.LeadListFragment;
import com.service.idfcmodule.models.BadRequestHandle;
import com.service.idfcmodule.web_services.RetrofitClient;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RescheduleLead {

//   static String selectedRemarks = "";
//   static String selectedDate = "";
//
//    @SuppressLint("SetTextI18n")
//    public static void getRescheduleRemark(Context context, Activity activity, String leadId, String retailerId, String lat, String longi,String whichStage) {
//        AlertDialog pDialog = MyProgressDialog.createAlertDialogDsb(context);
//
//        String geoCode = lat+","+longi;
//
//        RetrofitClient.getInstance().getApi().getRescheduleRemark(retailerId,geoCode).enqueue(new Callback<JsonObject>() {
//            @Override
//            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
//                if (response.isSuccessful()) {
//                    try {
//                        JSONObject responseObject = new JSONObject(String.valueOf(response.body()));
//                        boolean status = responseObject.getBoolean("status");
//                        String message = responseObject.getString("message");
//
//                        if (status) {
//
//                            JSONArray dataArray = responseObject.getJSONArray("data");
//
//                            ArrayList<String> remarkList = new ArrayList<>();
//
//                            for (int i = 0; i < dataArray.length(); i++) {
//                                String proofType = dataArray.getString(i);
//                                remarkList.add(proofType);
//                            }
//
//                            showConfirmDialog(context, activity,leadId,retailerId,remarkList,lat,longi,whichStage);
//                            pDialog.dismiss();
//
//                        } else {
//                            MyErrorDialog.nonFinishErrorDialog(context, message);
//                            pDialog.dismiss();
//                        }
//
//                    } catch (JSONException e) {
//                        MyErrorDialog.somethingWentWrongDialog(activity);
//                        pDialog.dismiss();
//                    }
//                } else {
//                    MyErrorDialog.somethingWentWrongDialog(activity);
//                    pDialog.dismiss();
//                }
//            }
//
//            @Override
//            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
//                MyErrorDialog.somethingWentWrongDialog(activity);
//                pDialog.dismiss();
//            }
//        });
//
//    }
//    private static void showConfirmDialog(Context context, Activity activity,String leadId, String retailerId, ArrayList<String> remarkList,String lat, String longi,String whichStage) {
//
//        LocalDate today = LocalDate.now();
//        LocalDate nextDate = today.plusDays(1);
//
//        androidx.appcompat.app.AlertDialog alertDialog = new androidx.appcompat.app.AlertDialog.Builder(context).create();
//        LayoutInflater inflater = LayoutInflater.from(context);
//        View convertView = inflater.inflate(R.layout.reschedule_dialog, null);
//        alertDialog.getWindow().setBackgroundDrawableResource(R.drawable.rounded_back);
//
//        alertDialog.setCancelable(false);
//        alertDialog.setView(convertView);
//
//        alertDialog.show();
//
//        ImageView imgClose = convertView.findViewById(R.id.imgClose);
//        AutoCompleteTextView autoTime = convertView.findViewById(R.id.auto_time);
//        AutoCompleteTextView autoRemarks = convertView.findViewById(R.id.auto_remark);
//        TextView tvSubmit = convertView.findViewById(R.id.tvSubmit);
//
//        RadioGroup rbGroup = convertView.findViewById(R.id.rbGroup);
//        RadioButton rbToday = convertView.findViewById(R.id.rbToday);
//        RadioButton rbTomorrow = convertView.findViewById(R.id.rbTomorrow);
//
//        if (whichStage.equalsIgnoreCase("pending")){
//            rbToday.setEnabled(false);
//            rbTomorrow.setChecked(true);
//        }
//
//        if (rbToday.isSelected()){
//            selectedDate = today.toString();
//        }
//        else {
//            selectedDate = nextDate.toString();
//        }
//
//
//        rbGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
//            @Override
//            public void onCheckedChanged(RadioGroup radioGroup, int i) {
//                RadioButton rb = convertView.findViewById(i);
//                String selectedText = rb.getText().toString();
//                Toast.makeText(context, selectedText, Toast.LENGTH_SHORT).show();
//
//                if (selectedText.equalsIgnoreCase("today")) {
//                   selectedDate = today.toString();
//                }
//                else {
//                   selectedDate = nextDate.toString();
//                }
//            }
//        });
//
//        imgClose.setOnClickListener(view -> {
//            alertDialog.dismiss();
//        });
//
//
//
//        ArrayAdapter<String> adapter = new ArrayAdapter<>(context,R.layout.remarks_item,R.id.tv_item, remarkList);
//        autoRemarks.setDropDownWidth(ViewGroup.LayoutParams.MATCH_PARENT);
//        autoRemarks.setAdapter(adapter);
//        autoRemarks.setOnClickListener(view -> {
//            autoRemarks.showDropDown();
//        });
//        autoRemarks.setOnItemClickListener(new AdapterView.OnItemClickListener() {
//            @Override
//            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
//                selectedRemarks = remarkList.get(i);
//            }
//        });
//
//        tvSubmit.setOnClickListener(view -> {
//            alertDialog.dismiss();
//
//            if(!selectedRemarks.isEmpty()){
//                rescheduleLead(context,activity,leadId,retailerId,selectedDate,selectedRemarks,lat,longi);
//            }
//            else {
//                autoRemarks.setError("Required");
//            }
//
//
//        });
//
//    }
//
//    private static void rescheduleLead(Context context, Activity activity, String leadId, String retailerId, String date,String remark,String lat, String longi) {
//
//        AlertDialog pDialog = MyProgressDialog.createAlertDialogDsb(context);
//
//        String geoCode = lat+","+longi;
//
//        RetrofitClient.getInstance().getApi().rescheduleLead(leadId, retailerId,date,remark,geoCode)
//                .enqueue(new Callback<JsonObject>() {
//                    @SuppressLint("SetTextI18n")
//                    @Override
//                    public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
//                        if (response.isSuccessful()) {
//                            try {
//                                JSONObject responseObject = new JSONObject(String.valueOf(response.body()));
//                                boolean status = responseObject.getBoolean("status");
//                                String message = responseObject.getString("message");
//                                int statusCode = responseObject.getInt("statuscode");
//
//                                if (statusCode == 200) {
//                                    MyErrorDialog.nonFinishErrorDialog(context, message);
//                                    pDialog.dismiss();
//
//                                } else {
//                                    MyErrorDialog.nonFinishErrorDialog(context, message);
//                                    pDialog.dismiss();
//                                }
//
//                            } catch (JSONException e) {
//                                MyErrorDialog.somethingWentWrongDialog(activity);
//                                pDialog.dismiss();
//                            }
//
//                        } else {
//                            if (response.code() == 400 || response.code() == 404) {
//                                try {
//                                    String errorBody = response.errorBody().string();
//                                    BadRequestHandle errorResponse = new Gson().fromJson(errorBody, BadRequestHandle.class);
//                                    MyErrorDialog.nonFinishErrorDialog(context, errorResponse.getMessage());
//
//                                } catch (IOException e) {
//                                    throw new RuntimeException(e);
//                                }
//
//                            } else {
//                                MyErrorDialog.somethingWentWrongDialog(activity);
//                            }
//                            pDialog.dismiss();
//
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
//                        MyErrorDialog.somethingWentWrongDialog(activity);
//                        pDialog.dismiss();
//                    }
//                });
//
//    }


}
