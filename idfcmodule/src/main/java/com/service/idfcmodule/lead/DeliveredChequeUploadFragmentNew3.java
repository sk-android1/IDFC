package com.service.idfcmodule.lead;

import static android.app.Activity.RESULT_OK;
import static android.os.Looper.getMainLooper;
import static com.service.idfcmodule.IdfcMainActivity.retailerId;
import static com.service.idfcmodule.utils.CancelRequest.getRemarkList;
import static com.service.idfcmodule.utils.ConverterUtils.removeFromJsonArray;
import static com.service.idfcmodule.utils.MyErrorDialog.leadCancelErrorDialog;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.widget.DatePicker;
import java.util.Calendar;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import android.os.Environment;
import android.os.Handler;
import android.os.ResultReceiver;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationAvailability;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.service.idfcmodule.IdfcMainActivity;
import com.service.idfcmodule.R;
import com.service.idfcmodule.databinding.DynamicLayoutBinding;
import com.service.idfcmodule.databinding.FragmentDeliveredChequeUploadNew3Binding;
import com.service.idfcmodule.models.BadRequestHandle;
import com.service.idfcmodule.models.ChequeDetailsModel;
import com.service.idfcmodule.utils.AddressFetcherService;
import com.service.idfcmodule.utils.BitmapUtils;
import com.service.idfcmodule.utils.ConverterUtils;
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

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DeliveredChequeUploadFragmentNew3 extends Fragment {

    FragmentDeliveredChequeUploadNew3Binding binding;
    DynamicLayoutBinding binding2;

    private List<DynamicLayoutBinding> dynamicViewsList = new ArrayList<>();

    Activity activity;
    Context context;

    String currentPhotoPath, networkStatus = "", count = "", amount = "", leadId = "", jobId = "", srNo = "", jobSubType = "", customerName = "", bankName, chequeNo, chequeAmt;
    File filReceiptImage;

    MultipartBody.Part[] uploadImagesArr, uploadBankNameArr, uploadChqNoArr, uploadChqAmtArr;
    //  List<RequestBody>  uploadChqNoArr = new ArrayList<>(), uploadChqAmtArr = new ArrayList<>();

    JSONArray imgJsonArray, bankJsonArray, chqNoJsonArray, chqAmountJsonArray;

    int intCount;

    String reAttempt = "0";

    // Edit flags
    boolean isBankNameEdited = false;
    boolean isChqNoEdited = false;
    boolean isChqAmtEdited = false;
    boolean isChqDateEdited = false;

    ArrayList<String> bankList;
    int plusClicked = 0;

    // for location
    private Location currentLocation;
    private final int LOCATION_PERMISSION = 101;
    String latitude = "", longitude = "", address = "", pinCode = "";

    /// ////////////

    String whichButtonClicked = "";

    ArrayList<ChequeDetailsModel> chequeDetailsList;

    @SuppressLint("SetTextI18n")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentDeliveredChequeUploadNew3Binding.inflate(inflater);

        binding.leadTopLy.custReqLy.setVisibility(View.GONE);

        activity = requireActivity();
        context = requireContext();

        networkStatus = NetworkUtils.getConnectivityStatusString(context);

        if (getArguments() != null) {

            jobId = getArguments().getString(MyConstantKey.JOB_ID, "");
            srNo = getArguments().getString(MyConstantKey.SR_NO, "");
            count = getArguments().getString(MyConstantKey.COUNT, "");
            amount = getArguments().getString(MyConstantKey.AMOUNT, "");
            leadId = getArguments().getString(MyConstantKey.LEAD_ID, "");
            jobSubType = getArguments().getString(MyConstantKey.JOB_SUBTYPE, "");
            reAttempt = getArguments().getString(MyConstantKey.REATTEMPT, "0");
            customerName = getArguments().getString(MyConstantKey.CUSTOMER_NAME, "");

        }

        chequeDetailsList = new ArrayList<>();

        if (count != null && !count.equalsIgnoreCase("")) {
            intCount = Integer.parseInt(count);
        }

        binding.tvChqAmt.setText(amount);
        binding.tvCount.setText(count);
        binding.tvJobId.setText("SR - " + srNo);

        imgJsonArray = new JSONArray();

        clickEvents();


        if (LeadListFragment.source.equalsIgnoreCase("IDFC")) {
            getBankList();
        } else {
            for (int i = 0; i < intCount; i++) {
                createDynamicLayout(i);
            }
        }


//        if (intCount < 6 && LeadListFragment.source.equalsIgnoreCase("IDFC")) {
//            getBankList();
//        } else if (intCount > 5 && LeadListFragment.source.equalsIgnoreCase("IDFC")) {
//            binding.imgPlus.setVisibility(View.VISIBLE);
//            createDynamicLayout(plusClicked);
//        } else {
//            for (int i = 0; i < intCount; i++) {
//                createDynamicLayout(i);
//            }
//        }

        return binding.getRoot();

    }

    private void clickEvents() {

        binding.leadTopLy.imgBack.setOnClickListener(v -> {
            activity.onBackPressed();
        });

        binding.tvUpdateCount.setOnClickListener(v -> {
            showUpdateCountDialog();
        });

        binding.captureImgLy.setOnClickListener(view -> {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                if (plusClicked < intCount) {
                    openCamera();
                } else {
                    MyErrorDialog.nonFinishErrorDialog(context, "Please update the count to add more images.");
                }
            } else {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        binding.tvSubmit.setOnClickListener(v -> {

            whichButtonClicked = "submit";

            if (networkStatus.equalsIgnoreCase("Connected")) {

                checkPermissionAndGetLocation();

            } else {
                MyErrorDialog.nonFinishErrorDialog(context, networkStatus);
            }

        });

        binding.imgPlus.setOnClickListener(view -> {
            plusClicked++;
            if (plusClicked < intCount) {
                createDynamicLayout(plusClicked);
            } else {
                MyErrorDialog.nonFinishErrorDialog(context, "Please update the count to add more images.");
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
    public void createDynamicLayout(int number) {

        DynamicLayoutBinding binding1 = DynamicLayoutBinding.inflate(getLayoutInflater());
        binding.viewFinal.addView(binding1.getRoot());
        dynamicViewsList.add(binding1);

        binding1.tvNumbering.setText((number + 1) + "");
        binding1.tvUploadImage.setText("Upload Cheque " + (number + 1));

//        if (intCount > 5 || (LeadListFragment.source.equalsIgnoreCase("AU"))) {
//            binding1.tvBrowse.setBackgroundResource(R.drawable.rounded_green_back);
//            binding1.tvBrowse.setClickable(true);
//            binding1.tvBrowse.setEnabled(true);
//            binding1.imgDropdown.setVisibility(View.GONE);
//        }
//
//        if (intCount < 6 && LeadListFragment.source.equalsIgnoreCase("IDFC")) {
//            binding2 = binding1;
//            binding1.topLy.setVisibility(View.VISIBLE);
//            binding1.imgTopDropdown.setVisibility(View.VISIBLE);
//


//        }

        if (LeadListFragment.source.equalsIgnoreCase("AU")) {
            binding1.tvBrowse.setBackgroundResource(R.drawable.rounded_green_back);
            binding1.tvBrowse.setClickable(true);
            binding1.tvBrowse.setEnabled(true);
            binding1.imgDropdown.setVisibility(View.GONE);
        }

        if (LeadListFragment.source.equalsIgnoreCase("IDFC")) {
            binding2 = binding1;
            binding1.topLy.setVisibility(View.VISIBLE);
            binding1.imgTopDropdown.setVisibility(View.VISIBLE);
        }

        binding1.imgTopDropdown.setOnClickListener(view -> {
            binding1.imgTopDropdown.setVisibility(View.GONE);
            binding1.layout1.setVisibility(View.VISIBLE);
            binding1.layout2.setVisibility(View.VISIBLE);
            binding1.imgTopDropUp.setVisibility(View.VISIBLE);
            binding1.topDivider.setVisibility(View.VISIBLE);
        });

        binding1.topLy.setOnClickListener(view -> {
            if (binding1.layout1.getVisibility() == View.VISIBLE) {
                // collapse
                binding1.layout1.setVisibility(View.GONE);
                binding1.layout2.setVisibility(View.GONE);
                binding1.imgTopDropUp.setVisibility(View.GONE);
                binding1.topDivider.setVisibility(View.GONE);
                binding1.imgTopDropdown.setVisibility(View.VISIBLE);
            } else {
                // expand
                binding1.imgTopDropdown.setVisibility(View.GONE);
                binding1.layout1.setVisibility(View.VISIBLE);
                binding1.layout2.setVisibility(View.VISIBLE);
                binding1.imgTopDropUp.setVisibility(View.VISIBLE);
                binding1.topDivider.setVisibility(View.VISIBLE);
            }
        });
        binding1.imgTopDropUp.setOnClickListener(view -> {
            binding1.imgTopDropdown.setVisibility(View.GONE);
            binding1.layout1.setVisibility(View.GONE);
            binding1.layout2.setVisibility(View.GONE);
            binding1.imgTopDropUp.setVisibility(View.GONE);
            binding1.topDivider.setVisibility(View.GONE);
            binding1.imgTopDropdown.setVisibility(View.VISIBLE);

        });

        binding1.imgDropdown.setOnClickListener(view -> {
            if (LeadListFragment.source.equalsIgnoreCase("IDFC")) {
                binding1.layout1.setVisibility(View.VISIBLE);
                binding1.imgDropdown.setVisibility(View.GONE);
                binding1.imgDropUp.setVisibility(View.VISIBLE);
            }
        });
        binding1.imgDropUp.setOnClickListener(view -> {
//            if (intCount < 6 && (LeadListFragment.source.equalsIgnoreCase("IDFC"))) {
//                binding1.layout1.setVisibility(View.GONE);
//                binding1.imgDropdown.setVisibility(View.VISIBLE);
//                binding1.imgDropUp.setVisibility(View.GONE);
//            }
            if (LeadListFragment.source.equalsIgnoreCase("IDFC")) {
                binding1.layout1.setVisibility(View.GONE);
                binding1.imgDropdown.setVisibility(View.VISIBLE);
                binding1.imgDropUp.setVisibility(View.GONE);
            }
        });


//        binding1.layout1.setOnClickListener(view -> {
//
//            if (LeadListFragment.source.equalsIgnoreCase("IDFC")) {
//                binding1.layout1.setVisibility(View.GONE);
//                binding1.imgDropdown.setVisibility(View.INVISIBLE);
//                binding1.layout2.setVisibility(View.VISIBLE);
//                binding1.imgDropdown.setVisibility(View.VISIBLE);
//            }
//
//        });
//
//        binding1.layout2.setOnClickListener(view -> {
//
//            if (intCount < 6 && (LeadListFragment.source.equalsIgnoreCase("IDFC"))) {
//                binding1.layout1.setVisibility(View.VISIBLE);
//                binding1.imgDropdown.setVisibility(View.INVISIBLE);
//                binding1.imgDropUp.setVisibility(View.VISIBLE);
//
//            }
//
//        });

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(context, R.layout.dsb_dropdown_item, R.id.tvBankName, bankList) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);

//                if (position % 2 == 0) {
//                    view.setBackgroundColor(ContextCompat.getColor(context, R.color.white));
//                } else {
//                    view.setBackgroundColor(ContextCompat.getColor(context, R.color.light_grey_idfc));
//                }

//                TextView tvNo = view.findViewById(R.id.tvBankNameNo);
//                tvNo.setText(position+1+".");

                return view;
            }

        };
        binding1.etBankName.setAdapter(adapter);
        binding1.etBankName.setDropDownWidth(getResources().getDisplayMetrics().widthPixels);
        binding1.etBankName.setDropDownBackgroundResource(R.drawable.rounded_border);
        binding1.etBankName.setThreshold(1);

        binding1.etBankName.setOnClickListener(view -> {
            binding1.etBankName.showDropDown();
        });

        binding1.etBankName.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                int position = bankList.indexOf(binding1.etBankName.getText().toString());

                bankName = bankList.get(position);
                binding1.tvBankName.setText(bankName);
            }
        });

        binding1.etChequeNo.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) { }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                binding1.tvchqNo.setText(charSequence.toString());
            }

            @Override
            public void afterTextChanged(Editable editable) { }
        });

        binding1.etChequeAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) { }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                binding1.tvChqAmt.setText("₹" + charSequence.toString());
            }

            @Override
            public void afterTextChanged(Editable editable) { }
        });

        binding1.etChequeDate.setOnClickListener(view -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(context,
                    (datePicker, selectedYear, selectedMonth, selectedDay) -> {
                        String date = String.format("%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear);
                        binding1.etChequeDate.setText(date);
                        binding1.tvChqDate.setText(date);
                    }, year, month, day);
            datePickerDialog.show();
        });

        binding1.tvBrowse.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
//                if (LeadListFragment.source.equalsIgnoreCase("IDFC")) {
//                    if (checkInput(binding1)) {
//                        openCamera();
//                        binding1.tvUploadImage.setId(number);
//
//                        binding2 = binding1;
//                    }
//
//                } else {
                openCamera();
                binding1.tvUploadImage.setId(number);

                binding2 = binding1;
                //  }
            } else {

                requestPermissionLauncher.launch(Manifest.permission.CAMERA);

            }
        });

        binding1.tvCancel.setOnClickListener(v -> {

            binding1.tvUploadImage.setText("Upload Cheque " + (number + 1));
            binding1.tvUploadImage.setTextColor(getResources().getColor(R.color.dark_grey_idfc));
            binding1.tvCancel.setVisibility(View.GONE);
            binding1.tvBrowse.setVisibility(View.VISIBLE);

//            binding1.etBankName.setEnabled(true);
//            binding1.etChequeNo.setEnabled(true);
//            binding1.etChequeAmount.setEnabled(true);
//
//            if (intCount < 6 && LeadListFragment.source.equalsIgnoreCase("IDFC")) {
//                binding1.layout1.setVisibility(View.VISIBLE);
//                binding1.imgDropdown.setVisibility(View.INVISIBLE);
//                binding1.imgDropUp.setVisibility(View.VISIBLE);
//            }

            int id = binding1.tvUploadImage.getId();

//            try {
            //    imgJsonArray.remove(id);

            imgJsonArray = removeFromJsonArray(imgJsonArray, id);

            String s = imgJsonArray.toString();
            //   Toast.makeText(activity, s, Toast.LENGTH_SHORT).show();
//                imgJsonArray.put(id, null);
//                bankJsonArray.put(id, null);
//                chqNoJsonArray.put(id, null);
//                chqAmountJsonArray.put(id, null);
//            } catch (JSONException e) {
//                throw new RuntimeException(e);
//            }

        });

    }

    private void collapseAllDynamicLayouts() {
        for (DynamicLayoutBinding b : dynamicViewsList) {
            b.layout1.setVisibility(View.GONE);
            b.layout2.setVisibility(View.GONE);
            b.imgTopDropUp.setVisibility(View.GONE);
            b.topDivider.setVisibility(View.GONE);
            b.imgTopDropdown.setVisibility(View.VISIBLE);
        }
    }

    private boolean checkInput(DynamicLayoutBinding binding) {

        if (intCount < 6) {
            if (!TextUtils.isEmpty(binding.etBankName.getText().toString())) {
                if (!TextUtils.isEmpty(binding.etChequeNo.getText().toString())) {
                    if (!TextUtils.isEmpty(binding.etChequeAmount.getText().toString())) {
                        if (!binding.etChequeAmount.getText().toString().equalsIgnoreCase("0")) {
                            binding.tvBrowse.setBackgroundResource(R.drawable.rounded_green_back);
                            binding.tvBrowse.setEnabled(true);
                            binding.tvBrowse.setClickable(true);
                            return true;
                        } else {
                            binding.etChequeAmount.setError("Invalid Amount");
                            return false;
                        }

                    } else {
                        binding.etChequeAmount.setError("Required");
                        return false;
                    }
                } else {
                    binding.etChequeNo.setError("Required");
                    return false;
                }
            } else {
                binding.etBankName.setError("Required");
                return false;
            }
        } else {
            return true;
        }

    }

    private void openCamera() {

        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        File photoFile = null;

        try {
            photoFile = createImageFile();
        } catch (IOException ex) {
            ex.printStackTrace();
        }

        if (photoFile != null) {
            Uri photoURI;

            if (IdfcMainActivity.loginType.equalsIgnoreCase("RelipaySDK"))
                photoURI = FileProvider.getUriForFile(context, MyConstantKey.PROVIDER_RELIPAY, photoFile);
            else if (IdfcMainActivity.loginType.equalsIgnoreCase("RelipayPartnerSDK"))
                photoURI = FileProvider.getUriForFile(context, MyConstantKey.PROVIDER_RELIPAY_PARTNER, photoFile);
            else if (IdfcMainActivity.loginType.equalsIgnoreCase("VidcomSDK"))
                photoURI = FileProvider.getUriForFile(context, MyConstantKey.PROVIDER_VIDCOM, photoFile);
            else
                photoURI = FileProvider.getUriForFile(context, MyConstantKey.PROVIDER_APP, photoFile);

            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
            takePictureIntent.putExtra("android.intent.extras.CAMERA_FACING", 0);
            uploadImageByCamera.launch(takePictureIntent);
        }

    }

    private File createImageFile() throws IOException {
        @SuppressLint("SimpleDateFormat") String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);

        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    @SuppressLint("SetTextI18n")
    ActivityResultLauncher<Intent> uploadImageByCamera = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {

        if (result.getResultCode() == RESULT_OK) {
            try {
                Uri uri = Uri.fromFile(new File(currentPhotoPath));
                filReceiptImage = new File(requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES), "cheque" + System.currentTimeMillis() + ".jpeg");
                InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                bitmap = BitmapUtils.rotateImageIfRequired(context, bitmap, uri);
                // bitmap = BitmapUtils.waterMark(bitmap, "23.08888", "22.9766777");
                Bitmap resizedBitmap = BitmapUtils.getResizedBitmap(bitmap, 1500);

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
                byte[] bytes = baos.toByteArray();

                String base64String = Base64.encodeToString(bytes, Base64.DEFAULT);

                FileOutputStream fileOutputStream = new FileOutputStream(filReceiptImage);
                fileOutputStream.write(bytes);
                fileOutputStream.flush();
                fileOutputStream.close();
                baos.close();

                uploadImage();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    });

    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
        if (isGranted) {
            openCamera();
        } else {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, 5);
        }

    });

    private void getBankList() {

        AlertDialog pDialog = MyProgressDialog.createAlertDialogDsb(context);

        String geoCode = latitude + "," + longitude;

        RetrofitClient.getInstance().getApi().bankList(retailerId, geoCode)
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

                                    JSONArray dataArray = responseObject.getJSONArray("data");

                                    bankList = new ArrayList<>();

                                    for (int i = 0; i < dataArray.length(); i++) {
                                        JSONObject dataObject = dataArray.getJSONObject(i);
                                        String bankName = dataObject.getString("name");
                                        String bankId = dataObject.getString("id");

                                        bankList.add(bankName);
                                    }

//                                    if (LeadListFragment.source.equalsIgnoreCase("IDFC") && intCount < 6) {
//                                        binding.captureImgLy.setVisibility(View.VISIBLE);
//                                        binding.noDataFoundLy.setVisibility(View.VISIBLE);
//                                        binding.tvSubmit.setEnabled(false);
//                                        binding.tvSubmit.setBackgroundResource(R.drawable.rounded_grey_back);
//                                        binding.tvCaptureImgCount.setText("You can upload upto " + intCount + " photos");
//                                    }

                                    if (LeadListFragment.source.equalsIgnoreCase("IDFC")) {
                                        binding.captureImgLy.setVisibility(View.VISIBLE);
                                        binding.noDataFoundLy.setVisibility(View.VISIBLE);
                                        binding.tvSubmit.setEnabled(false);
                                        binding.tvSubmit.setBackgroundResource(R.drawable.rounded_grey_back);
                                        binding.tvCaptureImgCount.setText("You can upload upto " + intCount + " photos");
                                    }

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

                            } else {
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

    private void uploadImage() {

        AlertDialog pDialog = MyProgressDialog.createAlertDialogDsb(context);

        RequestBody rbAgentId = RequestBody.create(MediaType.parse("text/plain"), retailerId);
        RequestBody rbDir = RequestBody.create(MediaType.parse("text/plain"), "lead_data");
        @SuppressLint("SimpleDateFormat") String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        RequestBody reqFileForReceipt = RequestBody.create(MediaType.parse("image/*"), filReceiptImage);
        MultipartBody.Part chequeImg = MultipartBody.Part.createFormData("data", timeStamp + filReceiptImage.getName(), reqFileForReceipt);

        String geoCode = latitude + "," + longitude;
        RequestBody rbGeoCode = RequestBody.create(MediaType.parse("text/plain"), geoCode);

        RetrofitClient.getInstance().getApi().uploadImage(rbAgentId, rbDir, rbGeoCode, chequeImg)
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

                                    String fileName = filReceiptImage.getName();

                                    JSONObject dataObject = responseObject.getJSONObject("data");

                                    String chequeImg = dataObject.getString("link");
                                    String chequeBankName = dataObject.getString("bank_name");
                                    String chequeNo = dataObject.getString("chq_no");
                                    String chequeAmount = dataObject.getString("chq_amt");
                                    String chequeDate = dataObject.getString("date");

                                    plusClicked++;

                                    if (plusClicked == intCount) {
                                        binding.tvSubmit.setEnabled(true);
                                        binding.tvSubmit.setBackgroundResource(R.drawable.rounded_green_back);
                                    }

                                    try {

                                        JSONObject chq_obj = new JSONObject();
//                                        if (intCount < 6 && LeadListFragment.source.equalsIgnoreCase("IDFC")) {
                                        if (LeadListFragment.source.equalsIgnoreCase("IDFC")) {

                                            //   chq_obj.put("bank_name", bankName);
//                                            chq_obj.put("chq_no", chequeNo);
//                                            chq_obj.put("chq_amt", chequeAmt);
//                                            chq_obj.put("image_name", fileName);
//                                            chq_obj.put("image", chequeImg);
//                                            plusClicked++;
//
//                                            if (plusClicked == intCount) {
//                                                binding.tvSubmit.setEnabled(true);
//                                                binding.tvSubmit.setBackgroundResource(R.drawable.rounded_green_back);
//                                            }

                                            collapseAllDynamicLayouts();

                                            createDynamicLayout(1);
                                            binding.noDataFoundLy.setVisibility(View.GONE);

                                            binding2.tvUploadImage.setText(filReceiptImage.getName());
                                            binding2.tvBrowse.setVisibility(View.GONE);
                                            binding2.tvCancel.setVisibility(View.GONE);

                                            binding2.imgTopDropUp.setVisibility(View.VISIBLE);
                                            binding2.imgTopDropdown.setVisibility(View.GONE);
                                            binding2.topDivider.setVisibility(View.VISIBLE);

                                            binding2.layout1.setVisibility(View.VISIBLE);
                                            binding2.layout2.setVisibility(View.VISIBLE);
                                            binding2.imgDropdown.setVisibility(View.GONE);
                                            binding2.imgDropUp.setVisibility(View.GONE);

                                            binding2.etBankName.setText(chequeBankName);
                                            binding2.etChequeNo.setText(chequeNo);
                                            binding2.etChequeAmount.setText(chequeAmount);
                                            binding2.etChequeDate.setText(chequeDate);

                                            binding2.tvBankName.setText(binding2.etBankName.getText().toString());
                                            binding2.tvchqNo.setText(binding2.etChequeNo.getText().toString());
                                            binding2.tvChqAmt.setText("₹" + binding2.etChequeAmount.getText().toString());
                                            binding2.tvChqDate.setText(binding2.etChequeDate.getText().toString());

                                            chequeDetailsList.add(new ChequeDetailsModel(binding2.etBankName, binding2.etChequeNo, binding2.etChequeAmount, binding2.etChequeDate, chequeImg, fileName,
                                                    chequeBankName, chequeNo, chequeAmount, chequeDate));

                                        } else {
                                            binding2.tvUploadImage.setText(filReceiptImage.getName());
                                            binding2.imgTick.setVisibility(View.VISIBLE);
                                            binding2.tvBrowse.setVisibility(View.GONE);
                                            binding2.tvCancel.setVisibility(View.GONE);

                                            chq_obj.put("image", chequeImg);
                                            chq_obj.put("image_name", fileName);
                                            imgJsonArray.put(chq_obj);
                                        }

                                    } catch (JSONException e) {
                                        MyErrorDialog.somethingWentWrongDialog(getActivity());
                                    }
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

                            } else {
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

    private void uploadDeliveredDocument(String leadId, String amount) {

        AlertDialog pDialog = MyProgressDialog.createAlertDialogDsb(context);

        RequestBody rbAgentId = RequestBody.create(MediaType.parse("text/plain"), retailerId);
        RequestBody rbLeadId = RequestBody.create(MediaType.parse("text/plain"), leadId);
        RequestBody rbReattempt = RequestBody.create(MediaType.parse("text/plain"), reAttempt);
        RequestBody rbCount = RequestBody.create(MediaType.parse("text/plain"), count);
        RequestBody rbAmount = RequestBody.create(MediaType.parse("text/plain"), amount);

        String geoCode = latitude + "," + longitude;
        RequestBody rbGeoCode = RequestBody.create(MediaType.parse("text/plain"), geoCode);

        RetrofitClient.getInstance().getApi().uploadDeliveredCheque(rbLeadId, rbAgentId, rbReattempt, rbCount, rbAmount, rbGeoCode, uploadImagesArr)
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

                                    if (LeadListFragment.source.equalsIgnoreCase("AU")) {
                                        Bundle bundle = new Bundle();
                                        bundle.putString(MyConstantKey.LEAD_ID, leadId);
                                        bundle.putString(MyConstantKey.SR_NO, srNo);
                                        bundle.putString(MyConstantKey.CUSTOMER_NAME, customerName);
                                        ReplaceFragmentUtils.replaceFragment(new DeliveryBranchListFragment(), bundle, (AppCompatActivity) activity);  // consent not required on cheque submit when bank is AU Small Finance Bank
                                    } else {
                                        Bundle bundle = new Bundle();
                                        bundle.putString(MyConstantKey.LEAD_ID, leadId);
                                        bundle.putString(MyConstantKey.JOB_ID, jobId);
                                        bundle.putString(MyConstantKey.SR_NO, srNo);
                                        bundle.putString(MyConstantKey.COUNT, count);
                                        bundle.putString(MyConstantKey.AMOUNT, amount);
                                        bundle.putString(MyConstantKey.JOB_SUBTYPE, jobSubType);
                                        bundle.putString(MyConstantKey.CUSTOMER_NAME, customerName);
                                        bundle.putBoolean(MyConstantKey.ISSubmitToBranch, true);
                                        ReplaceFragmentUtils.replaceFragment(new CaseEnquiryFragment(), bundle, (AppCompatActivity) activity);
                                    }

                                    pDialog.dismiss();

                                    Snackbar.make(binding.mainLayout, message, Snackbar.LENGTH_LONG).show();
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
                            } else {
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

    private void showUpdateCountDialog() {

        androidx.appcompat.app.AlertDialog updateCountDialog = new androidx.appcompat.app.AlertDialog.Builder(context).create();
        LayoutInflater inflater = LayoutInflater.from(context);
        View convertView = inflater.inflate(R.layout.update_count_dialog, null);
        updateCountDialog.getWindow().setBackgroundDrawableResource(R.drawable.border_edit2);

        EditText etCount = convertView.findViewById(R.id.tvCount);
        EditText etAmount = convertView.findViewById(R.id.etAmount);
        TextView tvSubmit = convertView.findViewById(R.id.tvSubmit);
        TextView tvCancel = convertView.findViewById(R.id.tvCancel);

        tvSubmit.setOnClickListener(v -> {

            if (!TextUtils.isEmpty(etCount.getText().toString()) && !etCount.getText().toString().equalsIgnoreCase("0")) {
                //  if (!TextUtils.isEmpty(etAmount.getText().toString())){
                updateCount(etCount);
                updateCountDialog.dismiss();
//                }else {
//                    etAmount.setError("Required");
//                }
            } else {
                etCount.setError("Required");
            }

        });

        tvCancel.setOnClickListener(v -> {
            updateCountDialog.dismiss();
        });

        updateCountDialog.setCancelable(false);
        updateCountDialog.setView(convertView);

        updateCountDialog.show();
    }

    private void updateCount(EditText etCount) {

        count = etCount.getText().toString().trim();

        AlertDialog pDialog = MyProgressDialog.createAlertDialogDsb(context);

        String geoCode = latitude + "," + longitude;

        RetrofitClient.getInstance().getApi().updateCount(leadId, retailerId, count, jobSubType, geoCode)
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

//                                    if (LeadListFragment.source.equalsIgnoreCase("IDFC") && Integer.parseInt(count) < 6) {

                                    if (LeadListFragment.source.equalsIgnoreCase("IDFC")) {
                                        chequeDetailsList.clear();
                                        binding.viewFinal.removeAllViews();
                                        dynamicViewsList.clear();
                                        //    binding.imgPlus.setVisibility(View.GONE);
                                        plusClicked = 0;

                                        binding.captureImgLy.setVisibility(View.VISIBLE);
                                        binding.noDataFoundLy.setVisibility(View.VISIBLE);
                                        binding.tvSubmit.setEnabled(false);
                                        binding.tvSubmit.setBackgroundResource(R.drawable.rounded_grey_back);
                                        binding.tvCaptureImgCount.setText("You can upload upto " + count + " photos");

                                        binding.tvCount.setText(count);
                                        intCount = Integer.parseInt(count);

                                    } else {
                                        chequeDetailsList.clear();
                                        binding.viewFinal.removeAllViews();
                                        dynamicViewsList.clear();

                                        binding.captureImgLy.setVisibility(View.GONE);
                                        binding.noDataFoundLy.setVisibility(View.GONE);
                                        binding.tvSubmit.setEnabled(true);
                                        binding.tvSubmit.setBackgroundResource(R.drawable.rounded_green_back);

                                        updateDynamicLayout(count);
                                    }

                                    pDialog.dismiss();

                                    Snackbar.make(binding.mainLayout, message, Snackbar.LENGTH_LONG).show();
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
                            } else {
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

    private void submitDocument() {

        count = binding.tvCount.getText().toString();
        intCount = Integer.parseInt(count);
        uploadImagesArr = new MultipartBody.Part[intCount];

        imgJsonArray = new JSONArray();
        for (int i = 0; i < chequeDetailsList.size(); i++) {
            ChequeDetailsModel model = chequeDetailsList.get(i);

            String bankName = model.getAutoBank().getText().toString();
            String chqNo = model.getEtChqNo().getText().toString();
            String chqAmt = model.getEtChqAmt().getText().toString();
            String chqDate = model.getEtChqDate() != null ? model.getEtChqDate().getText().toString() : "";
            String fileName = model.getFileName();
            String image = model.getImgUrl();

            if (!(bankName.isEmpty() || chqNo.isEmpty() || chqAmt.isEmpty() || chqDate.isEmpty() || fileName.isEmpty() || image.isEmpty())) {
                try {
                    boolean isBankNameEdited = !bankName.equalsIgnoreCase(model.getOriginalBankName());
                    boolean isChqNoEdited = !chqNo.equals(model.getOriginalChqNo());
                    boolean isChqAmtEdited = !chqAmt.equals(model.getOriginalChqAmt());
                    boolean isChqDateEdited = !chqDate.equals(model.getOriginalChqDate());

                    JSONObject chq_obj = new JSONObject();
                    chq_obj.put("bank_name", bankName);
                    chq_obj.put("chq_no", chqNo);
                    chq_obj.put("chq_amt", chqAmt);
                    chq_obj.put("chq_date", chqDate);
                    chq_obj.put("image_name", fileName);
                    chq_obj.put("image", image);
                    chq_obj.put("isBankNameEdited", isBankNameEdited);
                    chq_obj.put("isChqNoEdited", isChqNoEdited);
                    chq_obj.put("isChqAmtEdited", isChqAmtEdited);
                    chq_obj.put("isChqDateEdited", isChqDateEdited);
                    imgJsonArray.put(chq_obj);
                } catch (Exception e) {
                }
            } else {
                Toast.makeText(activity, "Please update all details", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        double iAmount2 = 0.0;
        String strTtlChqAmt = "";

        boolean isAllFileSelected = true;

        if (networkStatus.equalsIgnoreCase("Connected")) {

            for (int i = 0; i < imgJsonArray.length(); i++) {
                try {

                    JSONObject jsonObject = imgJsonArray.getJSONObject(i);

                    chequeAmt = jsonObject.getString("chq_amt");

                    double iAmount = Double.parseDouble(chequeAmt);
                    iAmount2 = iAmount + iAmount2;

                    DecimalFormat df = new DecimalFormat("#");        // for remove long value scientific format
                    strTtlChqAmt = (df.format(iAmount2));

                    RequestBody devicePhotoBody = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), String.valueOf(jsonObject));

                    MultipartBody.Part imagePart = MultipartBody.Part.createFormData("data[]", null, devicePhotoBody);

                    uploadImagesArr[i] = imagePart;

                } catch (Exception e) {
                    //   Toast.makeText(activity, e.toString(), Toast.LENGTH_SHORT).show();
                    isAllFileSelected = false;
                }

            }

            int arrayLength = imgJsonArray.length();

            if (isAllFileSelected && arrayLength == intCount) {

                uploadDeliveredDocument(leadId, strTtlChqAmt);

            } else {
                Toast.makeText(activity, "Please upload all cheque", Toast.LENGTH_SHORT).show();
            }

        } else {
            MyErrorDialog.nonFinishErrorDialog(context, networkStatus);
        }

    }

    private void submitDocumentWithoutChqDetails() {
        count = binding.tvCount.getText().toString();
        intCount = Integer.parseInt(count);
        uploadImagesArr = new MultipartBody.Part[intCount];

        boolean isAllFileSelected = true;

        if (networkStatus.equalsIgnoreCase("Connected")) {

            for (int i = 0; i < imgJsonArray.length(); i++) {
                try {

                    JSONObject jsonObject = imgJsonArray.getJSONObject(i);

                    RequestBody devicePhotoBody = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), String.valueOf(jsonObject));

                    MultipartBody.Part imagePart = MultipartBody.Part.createFormData("data[]", null, devicePhotoBody);

                    uploadImagesArr[i] = imagePart;

                } catch (Exception e) {
                    //   Toast.makeText(activity, e.toString(), Toast.LENGTH_SHORT).show();
                    isAllFileSelected = false;
                }

            }

            int arrayLength = imgJsonArray.length();

            if (arrayLength > 0) {
                if (LeadListFragment.source.equalsIgnoreCase("AU")) {
                    if (isAllFileSelected && arrayLength == intCount) {                     // upload all cheque in AU Small Bank

                        uploadDeliveredDocument(leadId, "");

                    } else {
                        Toast.makeText(activity, "Please upload all Cheque", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    if (isAllFileSelected) {     // not compulsory to  all cheque is uploaded

                        uploadDeliveredDocument(leadId, "");

                    } else {
                        Toast.makeText(activity, "Please upload all Cheque", Toast.LENGTH_SHORT).show();
                    }
                }
            } else {
                Toast.makeText(activity, "Please upload Cheque", Toast.LENGTH_SHORT).show();
            }

//            if (isAllFileSelected && arrayLength == intCount) {
//
//              //  uploadDeliveredDocument(leadId, "");
//
//            } else {
//                Toast.makeText(activity, "Please upload all Cheque", Toast.LENGTH_SHORT).show();
//            }

        } else {
            MyErrorDialog.nonFinishErrorDialog(context, networkStatus);
        }

    }

    private void updateDynamicLayout(String strCount) {
        plusClicked = 0;

        for (DynamicLayoutBinding binding3 : dynamicViewsList) {
            binding.viewFinal.removeView(binding3.getRoot());
        }

        dynamicViewsList.clear();

        intCount = Integer.parseInt(strCount);

//        if (intCount < 6 || (LeadListFragment.source.equalsIgnoreCase("AU"))) {
        if (LeadListFragment.source.equalsIgnoreCase("AU")) {
            for (int i = 0; i < intCount; i++) {
                createDynamicLayout(i);
            }
        } else {
            createDynamicLayout(plusClicked);
        }

        binding.tvCount.setText(strCount);
        ConverterUtils.clearJSONArray(imgJsonArray);

//        if (intCount > 5 && LeadListFragment.source.equalsIgnoreCase("IDFC")) {
//            binding.imgPlus.setVisibility(View.VISIBLE);
//        } else {
//            binding.imgPlus.setVisibility(View.GONE);
//        }

    }

    @Override
    public void onResume() {
        super.onResume();

//        if (networkStatus.equalsIgnoreCase("Connected")) {
//            checkPermissionAndGetLocation();
//        } else {
//            MyErrorDialog.activityFinishErrorDialog(context, activity, networkStatus);
//        }

    }


    /// ////////  for location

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
//                        if (intCount < 6 && (LeadListFragment.source.equalsIgnoreCase("IDFC"))) {
                        if (LeadListFragment.source.equalsIgnoreCase("IDFC")) {
                            submitDocument();
                        } else {
                            submitDocumentWithoutChqDetails();
                        }
                    } else if (whichButtonClicked.equalsIgnoreCase("cancelRequest")) {
                        getRemarkList(context, activity, binding.mainLayout, leadId, retailerId, latitude, latitude);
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
        DeliveredChequeUploadFragmentNew3.AddressResultReceiver addressResultReceiver = new DeliveredChequeUploadFragmentNew3.AddressResultReceiver(new Handler());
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