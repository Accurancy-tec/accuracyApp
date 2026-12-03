package com.example.accurancymobileapp.model;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.math.BigDecimal;

public class NovaCarteiraRequest {

    public static final String TIPO_REAL = "Real";
    public static final String TIPO_SIMULADA = "Simulada";

    @SerializedName("nome_carteira")
    private final String nome;

    @SerializedName("tipo_carteira")
    private final String tipo;

    @SerializedName("estilo_carteira")
    private final String estilo;

    @SerializedName("meta_carteira")
    private final BigDecimal meta;

    @SerializedName("saldo_inicial")
    private final BigDecimal saldoInicial;

    public NovaCarteiraRequest(String nome, String tipo, String estilo,
                               @Nullable BigDecimal meta, @Nullable BigDecimal saldoInicial) {
        this.nome = nome;
        this.tipo = tipo;
        this.estilo = estilo;
        this.meta = meta == null ? BigDecimal.ZERO : meta;
        this.saldoInicial = TIPO_SIMULADA.equals(tipo) ? saldoInicial : null;
    }
}
