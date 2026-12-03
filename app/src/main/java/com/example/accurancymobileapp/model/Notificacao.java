package com.example.accurancymobileapp.model;

import com.google.gson.annotations.SerializedName;

public class Notificacao {

    @SerializedName("id_notificacao")
    private int id;

    @SerializedName("titulo")
    private String titulo;

    @SerializedName("mensagem")
    private String mensagem;

    @SerializedName("tipo")
    private String tipo;

    @SerializedName("lida")
    private boolean lida;

    @SerializedName("criado_em")
    private String criadoEm;

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo == null ? "" : titulo;
    }

    public String getMensagem() {
        return mensagem == null ? "" : mensagem;
    }

    public String getTipo() {
        return tipo == null ? "" : tipo;
    }

    public boolean isLida() {
        return lida;
    }

    public void setLida(boolean lida) {
        this.lida = lida;
    }

    public String getCriadoEm() {
        return criadoEm;
    }
}
