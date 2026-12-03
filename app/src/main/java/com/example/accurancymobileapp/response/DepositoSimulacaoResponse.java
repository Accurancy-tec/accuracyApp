package com.example.accurancymobileapp.response;

import com.google.gson.annotations.SerializedName;

public class DepositoSimulacaoResponse extends RespostaSimples {

    @SerializedName("saldo_simulacao")
    private double saldoSimulacao;

    public double getSaldoSimulacao() {
        return saldoSimulacao;
    }
}
