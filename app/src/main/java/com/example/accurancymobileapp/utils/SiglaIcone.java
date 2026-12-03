package com.example.accurancymobileapp.utils;
;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.Locale;
import java.util.regex.Pattern;
import com.example.accurancymobileapp.R;

public final class SiglaIcone {

    private static final Pattern PARECE_SIMBOLO = Pattern.compile("^[A-Z0-9.\\-=^]{2,12}$");

    private SiglaIcone() { }

    @Nullable
    public static String sigla(@Nullable String simbolo) {
        if (simbolo == null) return null;
        StringBuilder sigla = new StringBuilder(2);
        for (int i = 0; i < simbolo.length() && sigla.length() < 2; i++) {
            char c = simbolo.charAt(i);
            if (Character.isLetterOrDigit(c)) sigla.append(c);
        }
        return sigla.length() == 0 ? null : sigla.toString().toUpperCase(Locale.ROOT);
    }

    public static void aplicar(@NonNull ImageView imageView, @Nullable String simbolo, @DrawableRes int placeholder) {
        String sigla = sigla(simbolo);
        if (sigla == null) {
            imageView.setImageResource(placeholder);
        } else {
            imageView.setImageDrawable(new SiglaDrawable(sigla, ContextCompat.getColor(imageView.getContext(), R.color.link)));
        }
    }

    public static void aplicarSeSimbolo(@NonNull ImageView imageView, @Nullable String texto, @DrawableRes int placeholder) {
        String limpo = texto == null ? null : texto.trim();
        aplicar(imageView, limpo != null && PARECE_SIMBOLO.matcher(limpo).matches() ? limpo : null, placeholder);
    }

    private static final class SiglaDrawable extends Drawable {
        private static final int TAMANHO = 96;
        private final String texto;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        SiglaDrawable(String texto, int cor) {
            this.texto = texto;
            paint.setColor(cor);
            paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            paint.setTextAlign(Paint.Align.CENTER);
        }

        @Override public int getIntrinsicWidth() { return TAMANHO; }
        @Override public int getIntrinsicHeight() { return TAMANHO; }

        @Override
        public void draw(@NonNull Canvas canvas) {
            int largura = getBounds().width();
            int altura = getBounds().height();
            if (largura <= 0 || altura <= 0) return;
            paint.setTextSize(altura * 0.42f);
            float centroY = getBounds().top + altura / 2f - (paint.descent() + paint.ascent()) / 2f;
            canvas.drawText(texto, getBounds().left + largura / 2f, centroY, paint);
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(@Nullable ColorFilter filtro) { paint.setColorFilter(filtro); invalidateSelf(); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
