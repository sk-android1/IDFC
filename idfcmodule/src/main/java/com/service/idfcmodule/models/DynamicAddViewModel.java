package com.service.idfcmodule.models;

import android.view.View;
import android.widget.EditText;

import com.service.idfcmodule.databinding.DynamicCounterfeitAddBinding;

public class DynamicAddViewModel {
    DynamicCounterfeitAddBinding view;
String noteType;

    public DynamicAddViewModel(DynamicCounterfeitAddBinding view, String noteType) {
        this.view = view;
        this.noteType = noteType;
    }

    public DynamicCounterfeitAddBinding getView() {
        return view;
    }

    public void setView(DynamicCounterfeitAddBinding view) {
        this.view = view;
    }

    public String getNoteType() {
        return noteType;
    }

    public void setNoteType(String noteType) {
        this.noteType = noteType;
    }
}
