package com.example.accurancymobileapp.utils;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.example.accurancymobileapp.R;

public final class PuxarParaAtualizar {

    private final SwipeRefreshLayout layout;
    private int pendentes;

    public PuxarParaAtualizar(@NonNull SwipeRefreshLayout layout, @NonNull Runnable aoAtualizar) {
        this.layout = layout;
        layout.setColorSchemeColors(ContextCompat.getColor(layout.getContext(), R.color.link));
        layout.setProgressBackgroundColorSchemeColor(ContextCompat.getColor(layout.getContext(), R.color.card_background));
        layout.setOnRefreshListener(aoAtualizar::run);
    }

    public void disparar(@NonNull Runnable recarregar) {
        layout.setRefreshing(true);
        recarregar.run();
    }

    public boolean atualizando() {
        return layout.isRefreshing();
    }

    public void iniciar() {
        pendentes++;
    }

    public void concluir() {
        pendentes = Math.max(0, pendentes - 1);
        if (pendentes == 0) layout.setRefreshing(false);
    }

    public void parar() {
        pendentes = 0;
        layout.setRefreshing(false);
    }

    public <T> Callback<T> acompanhar(@NonNull Callback<T> original) {
        iniciar();
        return new Callback<T>() {
            @Override
            public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
                try {
                    original.onResponse(call, response);
                } finally {
                    concluir();
                }
            }

            @Override
            public void onFailure(@NonNull Call<T> call, @NonNull Throwable t) {
                try {
                    original.onFailure(call, t);
                } finally {
                    concluir();
                }
            }
        };
    }
}
