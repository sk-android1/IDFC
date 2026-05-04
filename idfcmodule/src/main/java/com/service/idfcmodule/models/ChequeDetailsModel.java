package com.service.idfcmodule.models;

import android.widget.AutoCompleteTextView;
import android.widget.EditText;

public class ChequeDetailsModel {
    AutoCompleteTextView autoBank;
    EditText etChqNo;
    EditText etChqAmt;
    EditText etChqDate;
    String imgUrl;
    String fileName;

    // Original API-filled values to detect user edits
    String originalBankName;
    String originalChqNo;
    String originalChqAmt;
    String originalChqDate;

    public ChequeDetailsModel(AutoCompleteTextView autoBank, EditText etChqNo, EditText etChqAmt, EditText etChqDate,
                              String imgUrl, String fileName,
                              String originalBankName, String originalChqNo, String originalChqAmt, String originalChqDate) {
        this.autoBank = autoBank;
        this.etChqNo = etChqNo;
        this.etChqAmt = etChqAmt;
        this.etChqDate = etChqDate;
        this.imgUrl = imgUrl;
        this.fileName = fileName;
        this.originalBankName = originalBankName;
        this.originalChqNo = originalChqNo;
        this.originalChqAmt = originalChqAmt;
        this.originalChqDate = originalChqDate;
    }

    // Keep old constructor for backward compatibility
    public ChequeDetailsModel(AutoCompleteTextView autoBank, EditText etChqNo, EditText etChqAmt, EditText etChqDate, String imgUrl, String fileName) {
        this(autoBank, etChqNo, etChqAmt, etChqDate, imgUrl, fileName, "", "", "", "");
    }

    public AutoCompleteTextView getAutoBank() { return autoBank; }
    public void setAutoBank(AutoCompleteTextView autoBank) { this.autoBank = autoBank; }

    public EditText getEtChqNo() { return etChqNo; }
    public void setEtChqNo(EditText etChqNo) { this.etChqNo = etChqNo; }

    public EditText getEtChqAmt() { return etChqAmt; }
    public void setEtChqAmt(EditText etChqAmt) { this.etChqAmt = etChqAmt; }

    public EditText getEtChqDate() { return etChqDate; }
    public void setEtChqDate(EditText etChqDate) { this.etChqDate = etChqDate; }

    public String getImgUrl() { return imgUrl; }
    public void setImgUrl(String imgUrl) { this.imgUrl = imgUrl; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getOriginalBankName() { return originalBankName; }
    public String getOriginalChqNo() { return originalChqNo; }
    public String getOriginalChqAmt() { return originalChqAmt; }
    public String getOriginalChqDate() { return originalChqDate; }
}
