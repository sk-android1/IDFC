package com.service.idfcmodule.models;

import android.widget.AutoCompleteTextView;
import android.widget.EditText;

public class ChequeDetailsModel {
    AutoCompleteTextView autoBank;
    EditText etChqNo;
    EditText etChqAmt;
    String imgUrl;
    String fileName;

    public ChequeDetailsModel(AutoCompleteTextView autoBank, EditText etChqNo, EditText etChqAmt, String imgUrl, String fileName) {
        this.autoBank = autoBank;
        this.etChqNo = etChqNo;
        this.etChqAmt = etChqAmt;
        this.imgUrl = imgUrl;
        this.fileName = fileName;
    }

    public AutoCompleteTextView getAutoBank() {
        return autoBank;
    }

    public void setAutoBank(AutoCompleteTextView autoBank) {
        this.autoBank = autoBank;
    }

    public EditText getEtChqNo() {
        return etChqNo;
    }

    public void setEtChqNo(EditText etChqNo) {
        this.etChqNo = etChqNo;
    }

    public EditText getEtChqAmt() {
        return etChqAmt;
    }

    public void setEtChqAmt(EditText etChqAmt) {
        this.etChqAmt = etChqAmt;
    }

    public String getImgUrl() {
        return imgUrl;
    }

    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}
