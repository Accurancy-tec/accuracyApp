package com.example.accurancymobileapp.utils;

import com.example.accurancymobileapp.model.User;

public final class PerfilCache {

    private static volatile User usuario;

    private PerfilCache() {}

    public static User obter() {
        return usuario;
    }

    public static void guardar(User novo) {
        usuario = novo;
    }

    public static void limpar() {
        usuario = null;
        FotoPerfil.limparCache();
    }
}
