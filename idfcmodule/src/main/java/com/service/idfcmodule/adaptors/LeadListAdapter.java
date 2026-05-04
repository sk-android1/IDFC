package com.service.idfcmodule.adaptors;

import static com.service.idfcmodule.IdfcMainActivity.comType;
import static com.service.idfcmodule.IdfcMainActivity.retailerId;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.service.idfcmodule.R;
import com.service.idfcmodule.databinding.LeadListItemBinding;
import com.service.idfcmodule.lead.BankListFragment;
import com.service.idfcmodule.lead.CaseEnquiryFragment;
import com.service.idfcmodule.lead.CashCalculateFragment;
import com.service.idfcmodule.lead.CloseSrAcceptanceFragment;
import com.service.idfcmodule.lead.DeliveredChequeUploadFragmentNew2;
import com.service.idfcmodule.lead.DeliveredChequeUploadFragmentNew3;
import com.service.idfcmodule.lead.DeliveredDocumentUploadFragment;
import com.service.idfcmodule.lead.DeliveryBranchListFragment;
import com.service.idfcmodule.lead.DeliveryTrackingFragment;
import com.service.idfcmodule.lead.LeadListFragment;
import com.service.idfcmodule.lead.PickupTrackingFragment;
import com.service.idfcmodule.models.LeadModel;
import com.service.idfcmodule.myinterface.LeadItemClicked;
import com.service.idfcmodule.utils.ConverterUtils;
import com.service.idfcmodule.utils.MyConstantKey;
import com.service.idfcmodule.utils.MyErrorDialog;
import com.service.idfcmodule.utils.MyProgressDialog;
import com.service.idfcmodule.utils.NetworkUtils;
import com.service.idfcmodule.utils.ReplaceFragmentUtils;
import com.service.idfcmodule.web_services.RetrofitClient;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicReference;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LeadListAdapter extends RecyclerView.Adapter<LeadListAdapter.MyViewHolder> {

    ArrayList<LeadModel> arrayList;
    Context context;
    Activity activity;
    String reschedulePermission;
    LeadItemClicked recyclerViewItemClicked;

    Integer selectedItemPosition = null;

    public void MyInterface(LeadItemClicked recyclerViewItemClicked) {
        this.recyclerViewItemClicked = recyclerViewItemClicked;
    }

    public LeadListAdapter(ArrayList<LeadModel> arrayList, Context context, Activity activity, String reschedulePermission) {
        this.arrayList = arrayList;
        this.context = context;
        this.activity = activity;
        this.reschedulePermission = reschedulePermission;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MyViewHolder(LeadListItemBinding.inflate(LayoutInflater.from(context), parent, false));
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, @SuppressLint("RecyclerView") int position) {

        String leadId = arrayList.get(position).getLeadId();
        String jobId = arrayList.get(position).getJobId();
        String srNo = arrayList.get(position).getSrNo();
        String jobType = arrayList.get(position).getJobType();
        String jobSubType = arrayList.get(position).getJobSubType();
        String address = arrayList.get(position).getPickUpAddress();
        String date = arrayList.get(position).getDate();
        String timeFrom = arrayList.get(position).getTimeFrom();
        String timeTo = arrayList.get(position).getTimeTo();
        String count = arrayList.get(position).getCount();
        String status = arrayList.get(position).getStatus();
        String amount = arrayList.get(position).getAmount();
        String documentType = arrayList.get(position).getDocumentType();
        String stage = arrayList.get(position).getStage();
        String mobile = arrayList.get(position).getMobile();
        String branchMobile = arrayList.get(position).getBranchMobile();
        String branchName = arrayList.get(position).getBranchName();
        String branchCode = arrayList.get(position).getBranchCode();
        String distance = arrayList.get(position).getDistance();
        String ifscCode = arrayList.get(position).getIfscCode();
        String delivery = arrayList.get(position).getDelivery();
        String dropAddress = arrayList.get(position).getDropAddress();

        String leadStatus = arrayList.get(position).getLeadStatus();               //TODO  use this for bypass click event on completed lead

        String lat = arrayList.get(position).getLat();
        String longi = arrayList.get(position).getLongi();

        String currentDate = arrayList.get(position).getCurrentDate();
        String timer = arrayList.get(position).getTimer();

        String createdAt = arrayList.get(position).getCreatedAt();


        String qrVerify = arrayList.get(position).getQrVerify();
        String customerName = arrayList.get(position).getCustomerName();
        String requestType = arrayList.get(position).getRequestType();

        ArrayList<String> preferredTimeList = arrayList.get(position).getPreferredTimeList();

        String preferredTime = arrayList.get(position).getPreferredTime();
        String reschedule = arrayList.get(position).getReschedule();
        String counterfeitAmount = arrayList.get(position).getCounterfeitAmount();
        AtomicReference<String> isCallingToCustomer = new AtomicReference<>(arrayList.get(position).getIsCalling());

        boolean isSubmitToBranch;


        if (jobSubType.equalsIgnoreCase("cash")) {
            isSubmitToBranch = !(counterfeitAmount.equalsIgnoreCase("null") || counterfeitAmount.equalsIgnoreCase(""));
        } else {
            isSubmitToBranch = true;
        }

        ////  show or hide reschedule icon

        if (reschedulePermission.equalsIgnoreCase("1") && !requestType.equalsIgnoreCase("beat")) {
            holder.binding.mapLy.setVisibility(View.VISIBLE);
            holder.binding.imgReshedule.setVisibility(View.VISIBLE);
            holder.binding.imgMap2.setVisibility(View.GONE);
        } else {
            holder.binding.mapLy.setVisibility(View.GONE);
            holder.binding.imgReshedule.setVisibility(View.GONE);
            holder.binding.imgMap2.setVisibility(View.VISIBLE);
        }


        ////////////

//        if (currentDate.equalsIgnoreCase(date)) {                        // for restrict allocate lead
//            holder.binding.imgDropdown.setVisibility(View.VISIBLE);
//        }
//        else {
//            holder.binding.imgDropdown.setVisibility(View.GONE);
//        }

        if (comType.equalsIgnoreCase("Vidcom")) {
            holder.binding.imgDropdown.setImageResource(R.drawable.dropdown2);
            holder.binding.imgDropup.setImageResource(R.drawable.dropup2);
        }

        if (status.equalsIgnoreCase("0")) {
            holder.binding.acceptDeclineLy.setVisibility(View.VISIBLE);
            holder.binding.tvStatus.setText("Pending");
        } else if (status.equalsIgnoreCase("1")) {
            holder.binding.tvProceed.setVisibility(View.VISIBLE);
            //   holder.binding.tvCancelReq.setVisibility(View.VISIBLE);
            holder.binding.tvStatus.setText("Allocated");
            if (!stage.equalsIgnoreCase("0")) {
                holder.binding.imgDropdown.setVisibility(View.GONE);
            }
        } else {
            holder.binding.acceptDeclineLy.setVisibility(View.GONE);
            holder.binding.tvProceed.setVisibility(View.GONE);
            holder.binding.tvStatus.setText("Completed");
            holder.binding.tvStatus.setBackgroundResource(R.drawable.rounded_green_back);
            holder.binding.imgDropdown.setVisibility(View.GONE);
            holder.binding.layout1.setClickable(false);
            holder.binding.layout1.setEnabled(false);
        }

        if (jobSubType.equalsIgnoreCase("cash")) {
            holder.binding.textDocumentType.setText("Amount");
            holder.binding.tvCount.setText("₹ " + amount);
        } else if (jobSubType.equalsIgnoreCase("cheque")) {
            holder.binding.textDocumentType.setText("No. of count");
            holder.binding.tvCount.setText(count);
        } else {
            holder.binding.textDocumentType.setText("Document Type");
            holder.binding.tvCount.setText(documentType);
        }

        String[] convertedDateArray = date.split(" ");
        //  String convertedDate = convertedDateArray[1] + " " + convertedDateArray[0];
        String convertedDate = convertedDateArray[0] + " " + convertedDateArray[1] + " " + convertedDateArray[2];

        holder.binding.tvJobId.setText("SR - " + srNo);
        holder.binding.tvJobId2.setText("SR - " + srNo);

        if (requestType.equalsIgnoreCase("null") || requestType.equalsIgnoreCase("")) {
            holder.binding.tvJobType.setText(ConverterUtils.capitaliseString(jobSubType) + " " + ConverterUtils.capitaliseString(jobType));
            holder.binding.tvJobType2.setText(ConverterUtils.capitaliseString(jobSubType) + " " + ConverterUtils.capitaliseString(jobType));
        } else {
            holder.binding.tvJobType.setText(ConverterUtils.capitaliseString(jobSubType) + " " + ConverterUtils.capitaliseString(jobType) + "\n(" + requestType + ")");
            holder.binding.tvJobType2.setText(ConverterUtils.capitaliseString(jobSubType) + " " + ConverterUtils.capitaliseString(jobType) + "\n(" + requestType + ")");
        }

        holder.binding.tvAddress.setText(address);
        holder.binding.tvAddress2.setText(address);
        holder.binding.tvDateTime3.setText(createdAt);
        if (preferredTime.equalsIgnoreCase("null")) {
            holder.binding.tvDateTime.setText(convertedDate + "\n" + timeFrom + " - " + timeTo);
            holder.binding.tvDateTime2.setText(convertedDate + "\n" + timeFrom + " - " + timeTo);
            holder.binding.tvPickupTimeSlot.setText(timeFrom + " - " + timeTo);
        } else {
            holder.binding.tvDateTime.setText(convertedDate + "\n" + preferredTime);
            holder.binding.tvDateTime2.setText(convertedDate + "\n" + preferredTime);
            holder.binding.tvPickupTimeSlot.setText(preferredTime);
        }

        holder.binding.tvBranch.setText(branchName + "\n" + distance);

        if (selectedItemPosition != null && selectedItemPosition == position) {
            holder.binding.layout2.setVisibility(View.VISIBLE);
            holder.binding.layout1.setVisibility(View.GONE);
        } else {
            holder.binding.layout2.setVisibility(View.GONE);
            holder.binding.layout1.setVisibility(View.VISIBLE);
        }

        holder.binding.layout1.setOnClickListener(v -> {

            if (stage.equalsIgnoreCase("0")) {
                Integer previousItemPosition = selectedItemPosition;
                selectedItemPosition = position;
                if (previousItemPosition != null) {
                    notifyItemChanged(previousItemPosition);                          //  working as usual
                }
                notifyItemChanged(position);

                holder.binding.layout2.setVisibility(View.VISIBLE);
                holder.binding.layout1.setVisibility(View.GONE);
            } else if (stage.equalsIgnoreCase("1")) {                              // direct  go to pickup tracking fragment
                recyclerViewItemClicked.onItemClicked("proceedToJourney", leadId, stage, amount, count, qrVerify, preferredTimeList, reschedule, String.valueOf(isCallingToCustomer), requestType);
            } else if (stage.equalsIgnoreCase("2")) {

                if (qrVerify.equalsIgnoreCase("1")) {

                    if (jobSubType.equalsIgnoreCase("cheque")) {

                        Bundle bundle = new Bundle();
                        bundle.putString(MyConstantKey.COUNT, count);
                        bundle.putString(MyConstantKey.AMOUNT, amount);
                        bundle.putString(MyConstantKey.JOB_ID, jobId);
                        bundle.putString(MyConstantKey.SR_NO, srNo);
                        bundle.putString(MyConstantKey.LEAD_ID, leadId);
                        bundle.putString(MyConstantKey.JOB_SUBTYPE, jobSubType);
                        bundle.putString(MyConstantKey.CUSTOMER_NAME, customerName);
                        bundle.putString(MyConstantKey.REATTEMPT, "0");

                        //    ReplaceFragmentUtils.replaceFragment(new DeliveredChequeUploadFragmentNew(), bundle, (AppCompatActivity) activity);
                        //   ReplaceFragmentUtils.replaceFragment(new DeliveredChequeUploadFragment(), bundle, (AppCompatActivity) activity);
                        //  ReplaceFragmentUtils.replaceFragment(new DeliveredChequeUploadFragmentNew2(), bundle, (AppCompatActivity) activity);
                        ReplaceFragmentUtils.replaceFragment(new DeliveredChequeUploadFragmentNew3(), bundle, (AppCompatActivity) activity);

                    } else if (jobSubType.equalsIgnoreCase("cash")) {

                        Bundle bundle = new Bundle();
                        bundle.putString(MyConstantKey.AMOUNT, amount);
                        bundle.putString(MyConstantKey.JOB_ID, jobId);
                        bundle.putString(MyConstantKey.SR_NO, srNo);
                        bundle.putString(MyConstantKey.LEAD_ID, leadId);
                        bundle.putString(MyConstantKey.JOB_SUBTYPE, jobSubType);
                        bundle.putString(MyConstantKey.REATTEMPT, "0");
                        bundle.putString(MyConstantKey.CUSTOMER_NAME, customerName);
                        ReplaceFragmentUtils.replaceFragment(new CashCalculateFragment(), bundle, (AppCompatActivity) activity);

                    } else {
                        Bundle bundle = new Bundle();
                        bundle.putString(MyConstantKey.COUNT, count);
                        bundle.putString(MyConstantKey.JOB_ID, jobId);
                        bundle.putString(MyConstantKey.SR_NO, srNo);
                        bundle.putString(MyConstantKey.LEAD_ID, leadId);
                        bundle.putString(MyConstantKey.JOB_SUBTYPE, jobSubType);
                        bundle.putString(MyConstantKey.CUSTOMER_NAME, customerName);
                        bundle.putString(MyConstantKey.REATTEMPT, "0");
                        ReplaceFragmentUtils.replaceFragment(new DeliveredDocumentUploadFragment(), bundle, (AppCompatActivity) activity);
                        //   ReplaceFragmentUtils.replaceFragment(new DeliveredDocumentUploadFragmentNew(), bundle, (AppCompatActivity) activity);

                        //   Toast.makeText(context, "it is not job subtype cheque or cash", Toast.LENGTH_SHORT).show();
                    }

                } else {

                    Bundle bundle = new Bundle();
                    bundle.putString(MyConstantKey.JOB_ID, jobId);
                    bundle.putString(MyConstantKey.SR_NO, srNo);
                    bundle.putString(MyConstantKey.MOBILE_NO, mobile);
                    bundle.putString(MyConstantKey.CUSTOMER_NAME, customerName);
                    bundle.putString(MyConstantKey.JOB_TYPE, jobType);
                    bundle.putString(MyConstantKey.JOB_SUBTYPE, jobSubType);
                    bundle.putString(MyConstantKey.REQUEST_TYPE, requestType);
                    bundle.putString(MyConstantKey.DELIVERY, delivery);
                    bundle.putString(MyConstantKey.PICKUP_ADDRESS, address);
                    bundle.putString(MyConstantKey.PICKUP_TIME, timeFrom);
                    bundle.putString(MyConstantKey.PICKUP_TIME, createdAt);

                    bundle.putString(MyConstantKey.AMOUNT, amount);
                    bundle.putString(MyConstantKey.COUNT, count);
                    bundle.putString(MyConstantKey.STAGE, stage);
                    bundle.putString(MyConstantKey.LEAD_ID, leadId);

                    bundle.putString(MyConstantKey.QRVERIFY, qrVerify);
                    bundle.putString(MyConstantKey.RESCHEDULE, reschedule);
                    bundle.putString(MyConstantKey.IS_CALLING, String.valueOf(isCallingToCustomer));

                    ReplaceFragmentUtils.replaceFragment(new PickupTrackingFragment(), bundle, (AppCompatActivity) activity);
                }

            } else if (stage.equalsIgnoreCase("3")) {

                Bundle bundle = new Bundle();
                bundle.putString(MyConstantKey.COUNT, count);
                bundle.putString(MyConstantKey.AMOUNT, amount);
                bundle.putString(MyConstantKey.JOB_ID, jobId);
                bundle.putString(MyConstantKey.SR_NO, srNo);
                bundle.putString(MyConstantKey.LEAD_ID, leadId);
                bundle.putString(MyConstantKey.JOB_SUBTYPE, jobSubType);
                bundle.putString(MyConstantKey.TIMER, timer);
                bundle.putString(MyConstantKey.CUSTOMER_NAME, customerName);
                bundle.putBoolean(MyConstantKey.ISSubmitToBranch, isSubmitToBranch);
                ReplaceFragmentUtils.replaceFragment(new CaseEnquiryFragment(), bundle, (AppCompatActivity) activity);

            } else if (stage.equalsIgnoreCase("4")) {

                Bundle bundle = new Bundle();
                bundle.putString(MyConstantKey.LEAD_ID, leadId);
                bundle.putString(MyConstantKey.SR_NO, srNo);
                bundle.putString(MyConstantKey.CUSTOMER_NAME, customerName);
                ReplaceFragmentUtils.replaceFragment(new DeliveryBranchListFragment(), bundle, (AppCompatActivity) activity);

            } else if (stage.equalsIgnoreCase("5")) {

                Bundle bundle = new Bundle();
                bundle.putString(MyConstantKey.MOBILE_NO, branchMobile);
                bundle.putString(MyConstantKey.BRANCH_NAME, branchName);
                bundle.putString(MyConstantKey.BRANCH_CODE, branchCode);
                bundle.putString(MyConstantKey.IFSC_CODE, ifscCode);
                bundle.putString(MyConstantKey.JOB_TYPE, jobType);
                bundle.putString(MyConstantKey.JOB_SUBTYPE, jobSubType);
                bundle.putString(MyConstantKey.DELIVERY, delivery);
                bundle.putString(MyConstantKey.DROP_ADDRESS, dropAddress);

                bundle.putString(MyConstantKey.LEAD_ID, leadId);
                bundle.putString(MyConstantKey.SR_NO, srNo);
                bundle.putString(MyConstantKey.CUSTOMER_NAME, customerName);
                ReplaceFragmentUtils.replaceFragment(new DeliveryTrackingFragment(), bundle, (AppCompatActivity) activity);

            } else if (stage.equalsIgnoreCase("6")) {

                Bundle bundle = new Bundle();
                bundle.putString(MyConstantKey.JOB_SUBTYPE, jobSubType);
                bundle.putString(MyConstantKey.LEAD_ID, leadId);
                bundle.putString(MyConstantKey.SR_NO, srNo);
                bundle.putString(MyConstantKey.TIMER, timer);
                bundle.putString(MyConstantKey.CUSTOMER_NAME, customerName);

                ReplaceFragmentUtils.replaceFragment(new CloseSrAcceptanceFragment(), bundle, (AppCompatActivity) activity);

            }

        });

        holder.binding.dropUpLayout.setOnClickListener(v -> {
            holder.binding.layout2.setVisibility(View.GONE);
            holder.binding.layout1.setVisibility(View.VISIBLE);
        });

        holder.binding.tvAccept.setOnClickListener(v -> {
            //   showConfirmDialog(leadId, "", "", "", "accept");

            // if (reschedulePermission.equalsIgnoreCase("1")) {
            if (isCallingToCustomer.get().equalsIgnoreCase("1")) {
                recyclerViewItemClicked.onItemClicked("accept", leadId, stage, amount, count, "", preferredTimeList, reschedule, "", "");// not need of stage , amount and count
            } else {
                MyErrorDialog.nonFinishErrorDialog(context, context.getResources().getString(R.string.accept_after_call));
            }
//            } else {
//                showConfirmDialog(leadId, "", "", "", "accept", reschedule);
//            }

        });

        holder.binding.tvDecline.setOnClickListener(v -> {
            holder.binding.layout2.setVisibility(View.GONE);
            holder.binding.layout1.setVisibility(View.VISIBLE);
        });

        holder.binding.tvProceed.setOnClickListener(v -> {
            //   recyclerViewItemClicked.onItemClicked("proceedToJourney", leadId, stage, amount, count);
            //    showConfirmDialog(leadId, stage, amount, count,"proceedToJourney");

            try {
                String leadDate = date + " " + timeFrom;
                String dateFormat = "dd MMM yyyy hh:mm a";

                long allocateTime = ConverterUtils.dateToMilliSeconds(leadDate, dateFormat);
                long currentTime = System.currentTimeMillis();

                //   if (currentTime >= allocateTime){
                showConfirmDialog(leadId, stage, amount, count, "proceedToJourney", reschedule, String.valueOf(isCallingToCustomer), requestType);
//                }
//                else {
//                    String waitingTime = ConverterUtils.waitingTime(leadDate, dateFormat);
//                    showWaitingDialog(waitingTime );
//                }

            } catch (Exception ignored) {
            }

        });

        holder.binding.tvCancelReq.setOnClickListener(v -> {
            recyclerViewItemClicked.onItemClicked("cancelRequest", leadId, "", "", "", "", new ArrayList<>(), reschedule, String.valueOf(isCallingToCustomer), "");
        });

//        holder.binding.imgCall.setOnClickListener(v -> {
//            isCallingToCustomer.set("1");
//
//            if (LeadListFragment.source.equalsIgnoreCase("IDFC")) {
//                callCustomer(leadId);
//            } else {
//                Intent intent = new Intent(Intent.ACTION_DIAL);
//                intent.setData(Uri.parse("tel:" + mobile));
//                context.startActivity(intent);
//            }
//
//        });

        holder.binding.imgCall.setOnClickListener(v -> {
            isCallingToCustomer.set("1");

//            Intent intent = new Intent(Intent.ACTION_DIAL);
//            intent.setData(Uri.parse("tel:" + mobile));
//            context.startActivity(intent);
//            callLogApi(leadId);

            callCustomer(leadId);

        });

        holder.binding.locationLy.setOnClickListener(view -> {
            NetworkUtils.addressToMap(address, context);
        });

        holder.binding.imgMap2.setOnClickListener(view -> {
            NetworkUtils.addressToMap(address, context);
        });

        holder.binding.imgReshedule.setOnClickListener(view -> {

            if (reschedule.equalsIgnoreCase("0")) {
                if (isCallingToCustomer.get().equalsIgnoreCase("1")) {
                    recyclerViewItemClicked.onItemClicked("Reschedule", leadId, "", "", "", "", new ArrayList<>(), reschedule, String.valueOf(isCallingToCustomer), "");
                } else {
                    MyErrorDialog.nonFinishErrorDialog(context, context.getResources().getString(R.string.reschedule_after_call));
                }

            } else {
                MyErrorDialog.nonFinishErrorDialog(context, context.getResources().getString(R.string.reschedule_message));
            }

        });

    }

    private void callCustomer(String leadId) {

        android.app.AlertDialog pd = MyProgressDialog.createAlertDialogDsb(context);
        pd.show();

        RetrofitClient.getInstance().getApi().callCustomer(leadId, retailerId, BankListFragment.agentMobileNo).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {

                if (response.isSuccessful()) {

                    try {
                        JSONObject responseObject = new JSONObject(String.valueOf(response.body()));

                        int statusCode = responseObject.getInt("statuscode");
                        String message = responseObject.getString("message");

                        if (statusCode == 200) {

                            Snackbar.make(((AppCompatActivity) context).findViewById(android.R.id.content), message, Snackbar.LENGTH_SHORT).show();

                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    pd.dismiss();
                                }
                            }, 5000);

                        } else {
                            pd.dismiss();
                            MyErrorDialog.nonFinishErrorDialog(context, message);
                        }

                    } catch (JSONException e) {
                        pd.dismiss();
                        MyErrorDialog.nonFinishErrorDialog(context, "Something went wrong");
                    }

                } else {
                    pd.dismiss();
                    MyErrorDialog.nonFinishErrorDialog(context, "Something went wrong");
                }

            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
                pd.dismiss();
                MyErrorDialog.nonFinishErrorDialog(context, "Something went wrong");
            }
        });

    }

    private void callLogApi(String leadId) {

//        AlertDialog pd = MyProgressDialog.createAlertDialogDsb(context);
//        pd.show();

        RetrofitClient.getInstance().getApi().callLog(leadId, retailerId).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {

                if (response.isSuccessful()) {

                    try {
                        JSONObject responseObject = new JSONObject(String.valueOf(response.body()));

                        int statusCode = responseObject.getInt("statuscode");
                        String message = responseObject.getString("message");

//                        if (statusCode == 200) {
//
//                            Intent intent = new Intent(Intent.ACTION_DIAL);
//                            intent.setData(Uri.parse("tel:" + mobile));
//                            startActivity(intent);
//
//                            pd.dismiss();
//
//                        } else {
//                            pd.dismiss();
//                            MyErrorDialog.nonFinishErrorDialog(context, message);
//                        }

                    } catch (JSONException e) {
//                        pd.dismiss();
//                        MyErrorDialog.nonFinishErrorDialog(context, "Something went wrong");
                    }

                } else {
//                    pd.dismiss();
//                    MyErrorDialog.nonFinishErrorDialog(context, "Something went wrong");
                }

            }

            @Override
            public void onFailure(@NonNull Call<JsonObject> call, @NonNull Throwable t) {
//                pd.dismiss();
//                MyErrorDialog.nonFinishErrorDialog(context, "Something went wrong");
            }
        });

    }


    private void showWaitingDialog(String waitingTime) {
        AlertDialog alertDialog = new AlertDialog.Builder(context).create();
        LayoutInflater inflater = LayoutInflater.from(context);
        View convertView = inflater.inflate(R.layout.estimate_time_dialog, null);
        alertDialog.getWindow().setBackgroundDrawableResource(R.drawable.rounded_back);

        TextView tvWaiting = convertView.findViewById(R.id.tvWaitingTime);

        tvWaiting.setText(waitingTime);

        alertDialog.setView(convertView);

        alertDialog.show();
    }

    @SuppressLint("SetTextI18n")
    private void showConfirmDialog(String leadId, String stage, String amount, String count, String whichButtonClicked, String reschedule, String isCalling, String requestType) {

        AlertDialog alertDialog = new AlertDialog.Builder(context).create();
        LayoutInflater inflater = LayoutInflater.from(context);
        View convertView = inflater.inflate(R.layout.lead_confirm_dialog, null);
        alertDialog.getWindow().setBackgroundDrawableResource(R.drawable.rounded_back);

        TextView textHeading = convertView.findViewById(R.id.textHeading);
        TextView textMessage = convertView.findViewById(R.id.textMessage);
        TextView tvCancel = convertView.findViewById(R.id.tvCancel);

        TextView tvYes = convertView.findViewById(R.id.tvYes);

        if (whichButtonClicked.equalsIgnoreCase("accept")) {
            textHeading.setText("Are you sure to accept the lead");
            textMessage.setText("Are you sure that you want to accept this lead ");
        }
        tvCancel.setOnClickListener(v -> alertDialog.dismiss());
        tvYes.setOnClickListener(v -> {
            alertDialog.dismiss();

            if (whichButtonClicked.equalsIgnoreCase("accept")) {
                recyclerViewItemClicked.onItemClicked("accept", leadId, stage, amount, count, "", new ArrayList<>(), reschedule, isCalling, requestType);   // not need of stage , amount and count
            } else {
                recyclerViewItemClicked.onItemClicked("proceedToJourney", leadId, stage, amount, count, "", new ArrayList<>(), reschedule, isCalling, requestType);
            }

        });

        alertDialog.setCancelable(false);
        alertDialog.setView(convertView);

        alertDialog.show();
    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        LeadListItemBinding binding;

        public MyViewHolder(LeadListItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

}