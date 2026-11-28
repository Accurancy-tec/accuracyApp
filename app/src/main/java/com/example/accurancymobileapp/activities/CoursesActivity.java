package com.example.accurancymobileapp.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.accurancymobileapp.R;
import com.example.accurancymobileapp.network.client.RetrofitClient;
import com.example.accurancymobileapp.network.service.ApiService;
import com.example.accurancymobileapp.response.CoursesResponse;
import com.example.accurancymobileapp.utils.CallbackDaTela;
import com.example.accurancymobileapp.utils.PuxarParaAtualizar;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The video trails of the site (Iniciante, Renda Fixa, FIIs...), with the user's progress. */
public class CoursesActivity extends AppCompatActivity {

    private ApiService api;
    private PuxarParaAtualizar pullToRefresh;
    private LinearLayout content;
    private View state, progress, retry;
    private TextView tvState;
    private final Map<Integer, View> rows = new HashMap<>();
    private boolean firstResume = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_courses);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.coursesRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        api = RetrofitClient.getApiService(this);
        content = findViewById(R.id.coursesContent);
        state = findViewById(R.id.coursesState);
        progress = findViewById(R.id.coursesProgress);
        tvState = findViewById(R.id.tvCoursesState);
        retry = findViewById(R.id.btnCoursesRetry);
        ((TextView) findViewById(R.id.tvCoursesTitle)).setText("Cursos");
        ((TextView) findViewById(R.id.tvCoursesSubtitle)).setText(
                "As mesmas trilhas do site: aulas em vídeo e um quiz no fim de cada trilha. "
                        + "O progresso fica salvo na sua conta.");
        findViewById(R.id.btnCoursesBack).setOnClickListener(v -> finish());
        retry.setOnClickListener(v -> load());
        pullToRefresh = new PuxarParaAtualizar(findViewById(R.id.coursesSwipe), this::load);
        load();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Lessons marked inside a trail show up here when coming back.
        if (firstResume) {
            firstResume = false;
            return;
        }
        for (Integer trailId : rows.keySet()) loadProgress(trailId);
    }

    private void load() {
        if (rows.isEmpty()) showState(true, "Carregando as trilhas...");
        pullToRefresh.iniciar();
        api.courseTrails().enqueue(new CallbackDaTela<CoursesResponse>(this) {
            @Override
            public void aoSucesso(@NonNull CoursesResponse response) {
                pullToRefresh.concluir();
                show(response.trails);
            }

            @Override
            public void aoErro(@NonNull String message) {
                pullToRefresh.concluir();
                if (rows.isEmpty()) {
                    showState(false, message);
                    retry.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void showState(boolean loading, String text) {
        state.setVisibility(View.VISIBLE);
        content.setVisibility(View.GONE);
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        retry.setVisibility(View.GONE);
        tvState.setText(text);
    }

    private void show(List<CoursesResponse.Trail> trails) {
        if (trails == null || trails.isEmpty()) {
            showState(false, "Nenhuma trilha publicada ainda.");
            return;
        }
        state.setVisibility(View.GONE);
        content.setVisibility(View.VISIBLE);
        content.removeAllViews();
        rows.clear();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (CoursesResponse.Trail trail : trails) {
            View row = inflater.inflate(R.layout.item_course_trail, content, false);
            ((TextView) row.findViewById(R.id.tvTrailInitials)).setText(initials(trail.title));
            ((TextView) row.findViewById(R.id.tvTrailTitle)).setText(trail.title);
            ((TextView) row.findViewById(R.id.tvTrailDescription)).setText(trail.description == null ? "" : trail.description);
            setProgress(row, 0, trail.totalVideos);
            row.setTag(trail.totalVideos);
            row.setOnClickListener(v -> startActivity(TrailActivity.intent(this, trail.id, trail.title)));
            content.addView(row);
            rows.put(trail.id, row);
            loadProgress(trail.id);
        }
    }

    private void loadProgress(int trailId) {
        api.trailProgress(trailId).enqueue(new CallbackDaTela<CoursesResponse>(this) {
            @Override
            public void aoSucesso(@NonNull CoursesResponse response) {
                View row = rows.get(trailId);
                if (row == null || response.progress == null) return;
                int done = 0;
                for (CoursesResponse.LessonProgress p : response.progress) if (p.done) done++;
                setProgress(row, done, (Integer) row.getTag());
            }

            @Override
            public void aoErro(@NonNull String message) {
                // The trail still opens; only the counter stays at zero.
            }
        });
    }

    private static void setProgress(View row, int done, int total) {
        ProgressBar bar = row.findViewById(R.id.progressTrail);
        bar.setProgress(total > 0 ? Math.round(done * 100f / total) : 0);
        TextView text = row.findViewById(R.id.tvTrailProgress);
        text.setText(done == total && total > 0
                ? "Trilha concluída · " + total + " aulas"
                : done + " de " + total + (total == 1 ? " aula" : " aulas"));
    }

    static String initials(String title) {
        if (title == null || title.trim().isEmpty()) return "?";
        String[] words = title.trim().split("\\s+");
        String first = words[0];
        if (words.length > 1) return (first.substring(0, 1) + words[1].substring(0, 1)).toUpperCase(Locale.ROOT);
        return first.substring(0, Math.min(2, first.length())).toUpperCase(Locale.ROOT);
    }
}
