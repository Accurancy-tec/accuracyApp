package com.example.accurancymobileapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public final class TemaApp {

    private static final String PREFERENCIAS = "aparencia_prefs";
    private static final String CHAVE_TEMA = "tema";
    private static final String CLARO = "claro";
    private static final String ESCURO = "escuro";

    private TemaApp() {}

    private static SharedPreferences prefs(Context contexto) {
        return contexto.getApplicationContext().getSharedPreferences(PREFERENCIAS, Context.MODE_PRIVATE);
    }

    public static boolean claroAtivo(Context contexto) {
        return CLARO.equals(prefs(contexto).getString(CHAVE_TEMA, ESCURO));
    }

    public static void aplicarSalvo(Context contexto) {
        AppCompatDelegate.setDefaultNightMode(claroAtivo(contexto)
                ? AppCompatDelegate.MODE_NIGHT_NO
                : AppCompatDelegate.MODE_NIGHT_YES);
    }

    public static void alternar(Context contexto) {
        prefs(contexto).edit().putString(CHAVE_TEMA, claroAtivo(contexto) ? ESCURO : CLARO).apply();
        aplicarSalvo(contexto);
    }

    public static String nomeAtual(Context contexto) {
        return claroAtivo(contexto) ? "Tema claro" : "Tema escuro";
    }
}
