package com.example.accurancymobileapp.response;

import com.google.gson.annotations.SerializedName;

/** Answers of carteiras/roleta: a spin (POST) or the totals of the user (GET). */
public class RouletteResponse extends RespostaSimples {

    @SerializedName("numero")
    public int number;

    @SerializedName("cor")
    public String color;

    @SerializedName("ganhou")
    public boolean won;

    @SerializedName("premio")
    public double prize;

    @SerializedName("resultado")
    public double result;

    @SerializedName("saldo_atual")
    public double balance;

    @SerializedName("giros")
    public int spins;

    @SerializedName("apostado")
    public double wagered;

    @SerializedName("resultado_total")
    public double totalResult;
}
