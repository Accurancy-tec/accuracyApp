package com.example.accurancymobileapp.response;

import com.google.gson.annotations.SerializedName;

public class RespostaSimples {

    @SerializedName(value = "success", alternate = {"sucesso"})
    private Boolean success;

    @SerializedName(value = "message", alternate = {"mensagem"})
    private String message;

    public boolean ok() {
        return Boolean.TRUE.equals(success);
    }

    public String texto(String padrao) {
        return message == null || message.trim().isEmpty() ? padrao : message;
    }
}
