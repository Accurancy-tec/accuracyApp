package com.example.accurancymobileapp.response;

import com.google.gson.annotations.SerializedName;

public class TermsStatusResponse extends RespostaSimples {

    @SerializedName("version") public String version;
    @SerializedName("accepted_at") public String acceptedAt;
    @SerializedName("pending") public boolean pending;
}
