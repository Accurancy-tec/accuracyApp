package com.example.accurancymobileapp.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.accurancymobileapp.R;
import com.example.accurancymobileapp.network.client.RetrofitClient;
import com.example.accurancymobileapp.network.service.ApiService;
import com.example.accurancymobileapp.response.RouletteResponse;
import com.example.accurancymobileapp.ui.RouletteWheelView;
import com.example.accurancymobileapp.utils.AppSounds;
import com.example.accurancymobileapp.utils.Aviso;
import com.example.accurancymobileapp.utils.CallbackDaTela;
import com.example.accurancymobileapp.utils.MascaraMonetaria;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Hidden easter egg (three taps on the user's name in the dashboard): a European roulette played
 * with the fictitious general balance. The server draws the number; the wheel only shows it.
 */
public class RouletteActivity extends AppCompatActivity {

    private static final String[] BET_LABELS = {"Vermelho", "Preto", "Par", "Ímpar", "1-18", "19-36", "Número"};
    private static final String[] BET_VALUES = {"vermelho", "preto", "par", "impar", "baixo", "alto", "numero"};

    private final NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private ApiService api;
    private RouletteWheelView wheel;
    private TextView tvBalance, tvStats, tvResult;
    private ChipGroup betGroup;
    private View numberRow;
    private NumberPicker numberPicker;
    private EditText edtAmount;
    private MaterialButton btnSpin;
    private String selectedBet = BET_VALUES[0];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_roulette);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rouletteRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        api = RetrofitClient.getApiService(this);
        wheel = findViewById(R.id.rouletteWheel);
        tvBalance = findViewById(R.id.tvRouletteBalance);
        tvStats = findViewById(R.id.tvRouletteStats);
        tvResult = findViewById(R.id.tvRouletteResult);
        betGroup = findViewById(R.id.rouletteBetGroup);
        numberRow = findViewById(R.id.rouletteNumberRow);
        numberPicker = findViewById(R.id.rouletteNumberPicker);
        edtAmount = findViewById(R.id.edtRouletteAmount);
        btnSpin = findViewById(R.id.btnRouletteSpin);

        AppSounds.preload(this);
        wheel.setOnPocketPassed(() -> AppSounds.play(this, AppSounds.Sound.ROULETTE_TICK));
        numberPicker.setMinValue(0);
        numberPicker.setMaxValue(36);
        edtAmount.addTextChangedListener(new MascaraMonetaria(edtAmount));
        setUpBets();

        findViewById(R.id.btnRouletteBack).setOnClickListener(v -> finish());
        btnSpin.setOnClickListener(v -> spin());
        loadStats();
    }

    private void setUpBets() {
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < BET_LABELS.length; i++) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_chip_filtro, betGroup, false);
            chip.setId(View.generateViewId());
            chip.setText(BET_LABELS[i]);
            chip.setCheckable(true);
            chip.setChecked(i == 0);
            final String value = BET_VALUES[i];
            chip.setOnClickListener(v -> {
                selectedBet = value;
                numberRow.setVisibility("numero".equals(value) ? View.VISIBLE : View.GONE);
            });
            betGroup.addView(chip);
        }
    }

    private void loadStats() {
        api.rouletteStats().enqueue(new CallbackDaTela<RouletteResponse>(this) {
            @Override
            public void aoSucesso(@NonNull RouletteResponse response) {
                showBalance(response.balance);
                showStats(response.spins, response.totalResult);
            }

            @Override
            public void aoErro(@NonNull String message) {
                Aviso.makeText(RouletteActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void spin() {
        if (wheel.isSpinning()) return;
        BigDecimal amount = MascaraMonetaria.obterValor(edtAmount);
        if (amount.compareTo(BigDecimal.ONE) < 0) {
            Aviso.makeText(this, "A aposta mínima é R$ 1,00.", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> body = new HashMap<>();
        body.put("valor", amount);
        body.put("aposta", selectedBet);
        if ("numero".equals(selectedBet)) body.put("numero", numberPicker.getValue());

        setControlsEnabled(false);
        tvResult.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        tvResult.setText("Girando...");
        api.spinRoulette(body).enqueue(new CallbackDaTela<RouletteResponse>(this) {
            @Override
            public void aoSucesso(@NonNull RouletteResponse response) {
                wheel.spinTo(response.number, () -> showResult(response));
            }

            @Override
            public void aoErro(@NonNull String message) {
                setControlsEnabled(true);
                tvResult.setText("Escolha a aposta, o valor e gire.");
                Aviso.makeText(RouletteActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showResult(RouletteResponse r) {
        if (isFinishing() || isDestroyed()) return;
        String color = r.color == null ? RouletteWheelView.colorOf(r.number) : r.color;
        String outcome = r.won
                ? "Você ganhou " + currency.format(r.result) + "!"
                : "Você perdeu " + currency.format(-r.result) + ".";
        tvResult.setText("Deu " + r.number + " " + color + ". " + outcome);
        AppSounds.play(this, r.won ? AppSounds.Sound.ROULETTE_WIN : AppSounds.Sound.ROULETTE_LOSE);
        tvResult.setTextColor(ContextCompat.getColor(this, r.won ? R.color.green_positive : R.color.red_negative));
        showBalance(r.balance);
        setControlsEnabled(true);
        loadStats();
    }

    private void showBalance(double balance) {
        tvBalance.setText(currency.format(balance));
    }

    private void showStats(int spins, double total) {
        if (spins == 0) {
            tvStats.setText("Nenhum giro ainda");
            return;
        }
        String sign = total > 0 ? "+" : total < 0 ? "−" : "";
        tvStats.setText(spins + (spins == 1 ? " giro" : " giros") + " · resultado " + sign + currency.format(Math.abs(total)));
    }

    private void setControlsEnabled(boolean enabled) {
        btnSpin.setEnabled(enabled);
        edtAmount.setEnabled(enabled);
        numberPicker.setEnabled(enabled);
        for (int i = 0; i < betGroup.getChildCount(); i++) betGroup.getChildAt(i).setEnabled(enabled);
    }
}
