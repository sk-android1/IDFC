package com.service.idfcmodule.myinterface;

import java.util.ArrayList;

public interface LeadItemClicked {
    void onItemClicked(String type, String leadId, String stage, String amount, String count, String qrVerify, ArrayList<String> list, String reschedule,String isCalling, String requestType);

}

