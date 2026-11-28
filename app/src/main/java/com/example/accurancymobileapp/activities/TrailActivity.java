package com.example.accurancymobileapp.activities;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.accurancymobileapp.R;
import com.example.accurancymobileapp.network.client.RetrofitClient;
import com.example.accurancymobileapp.network.service.ApiService;
import com.example.accurancymobileapp.response.CoursesResponse;
import com.example.accurancymobileapp.response.RespostaSimples;
import com.example.accurancymobileapp.utils.Aviso;
import com.example.accurancymobileapp.utils.CallbackDaTela;
import com.example.accurancymobileapp.utils.PuxarParaAtualizar;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * One trail of the site: its video lessons (opened in YouTube, marked as watched here) and the
 * quiz at the end. Progress and answers are the same ones the site shows.
 */
public class TrailActivity extends AppCompatActivity {

    private static final String EXTRA_ID = "trail_id";
    private static final String EXTRA_TITLE = "trail_title";
    private static final String[] LETTERS = {"A", "B", "C", "D", "E", "F"};

    public static Intent intent(Context context, int trailId, String title) {
        return new Intent(context, TrailActivity.class)
                .putExtra(EXTRA_ID, trailId)
                .putExtra(EXTRA_TITLE, title);
    }

    private ApiService api;
    private int trailId;
    private PuxarParaAtualizar pullToRefresh;
    private LayoutInflater inflater;
    private LinearLayout content, lessonsList, quizList;
    private TextView tvSubtitle, tvQuizScore;
    private View state, progress, retry;
    private TextView tvState;

    private final List<CoursesResponse.Lesson> lessons = new ArrayList<>();
    private final Map<Integer, CoursesResponse.LessonProgress> progressByLesson = new HashMap<>();
    private final List<CoursesResponse.QuizQuestion> questions = new ArrayList<>();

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
        inflater = LayoutInflater.from(this);
        trailId = getIntent().getIntExtra(EXTRA_ID, 0);
        String title = getIntent().getStringExtra(EXTRA_TITLE);
        ((TextView) findViewById(R.id.tvCoursesTitle)).setText(title == null ? "Trilha" : title);
        tvSubtitle = findViewById(R.id.tvCoursesSubtitle);
        content = findViewById(R.id.coursesContent);
        state = findViewById(R.id.coursesState);
        progress = findViewById(R.id.coursesProgress);
        tvState = findViewById(R.id.tvCoursesState);
        retry = findViewById(R.id.btnCoursesRetry);
        findViewById(R.id.btnCoursesBack).setOnClickListener(v -> finish());
        retry.setOnClickListener(v -> load());
        pullToRefresh = new PuxarParaAtualizar(findViewById(R.id.coursesSwipe), this::load);

        buildSections();
        load();
    }

    private void buildSections() {
        content.removeAllViews();
        content.addView(sectionTitle("Aulas"));
        lessonsList = new LinearLayout(this);
        lessonsList.setOrientation(LinearLayout.VERTICAL);
        content.addView(lessonsList);

        content.addView(sectionTitle("Quiz da trilha"));
        tvQuizScore = new TextView(this);
        tvQuizScore.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        tvQuizScore.setTextSize(13);
        tvQuizScore.setPadding(0, 0, 0, dp(10));
        content.addView(tvQuizScore);
        quizList = new LinearLayout(this);
        quizList.setOrientation(LinearLayout.VERTICAL);
        content.addView(quizList);
    }

    private TextView sectionTitle(String text) {
        TextView title = new TextView(this);
        title.setText(text);
        title.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        title.setTextSize(16);
        title.setTypeface(title.getTypeface(), android.graphics.Typeface.BOLD);
        title.setPadding(0, dp(14), 0, dp(8));
        return title;
    }

    private void load() {
        if (lessons.isEmpty()) {
            state.setVisibility(View.VISIBLE);
            content.setVisibility(View.GONE);
            progress.setVisibility(View.VISIBLE);
            retry.setVisibility(View.GONE);
            tvState.setText("Carregando as aulas...");
        }
        pullToRefresh.iniciar();
        api.trailLessons(trailId).enqueue(new CallbackDaTela<CoursesResponse>(this) {
            @Override
            public void aoSucesso(@NonNull CoursesResponse response) {
                pullToRefresh.concluir();
                lessons.clear();
                if (response.lessons != null) lessons.addAll(response.lessons);
                state.setVisibility(View.GONE);
                content.setVisibility(View.VISIBLE);
                showLessons();
                loadProgress();
                loadQuiz();
            }

            @Override
            public void aoErro(@NonNull String message) {
                pullToRefresh.concluir();
                if (lessons.isEmpty()) {
                    progress.setVisibility(View.GONE);
                    tvState.setText(message);
                    retry.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void loadProgress() {
        api.trailProgress(trailId).enqueue(new CallbackDaTela<CoursesResponse>(this) {
            @Override
            public void aoSucesso(@NonNull CoursesResponse response) {
                progressByLesson.clear();
                if (response.progress != null) {
                    for (CoursesResponse.LessonProgress p : response.progress) progressByLesson.put(p.lessonId, p);
                }
                showLessons();
            }

            @Override
            public void aoErro(@NonNull String message) {
                // Lessons still play; only the watched marks are missing.
            }
        });
    }

    private void loadQuiz() {
        api.trailQuiz(trailId).enqueue(new CallbackDaTela<CoursesResponse>(this) {
            @Override
            public void aoSucesso(@NonNull CoursesResponse response) {
                questions.clear();
                if (response.questions != null) questions.addAll(response.questions);
                showQuiz();
            }

            @Override
            public void aoErro(@NonNull String message) {
                tvQuizScore.setText("Não foi possível carregar o quiz agora.");
            }
        });
    }

    // ---------------------------------------------------------------- lessons

    private void showLessons() {
        lessonsList.removeAllViews();
        int done = 0;
        for (CoursesResponse.Lesson lesson : lessons) {
            CoursesResponse.LessonProgress p = progressByLesson.get(lesson.id);
            if (p != null && p.done) done++;
            lessonsList.addView(lessonRow(lesson, p));
        }
        tvSubtitle.setText(lessons.isEmpty()
                ? "Esta trilha ainda não tem aulas."
                : done + " de " + lessons.size() + " aulas concluídas. Toque numa aula para assistir no "
                        + "YouTube e marque ✓ quando terminar.");
    }

    private View lessonRow(CoursesResponse.Lesson lesson, CoursesResponse.LessonProgress p) {
        View row = inflater.inflate(R.layout.item_course_lesson, lessonsList, false);
        ImageView thumb = row.findViewById(R.id.imgLessonThumb);
        Glide.with(thumb).load(lesson.thumbUrl).centerCrop().into(thumb);
        ((TextView) row.findViewById(R.id.tvLessonNumber)).setText("AULA " + lesson.order);
        ((TextView) row.findViewById(R.id.tvLessonTitle)).setText(lesson.title);

        boolean done = p != null && p.done;
        String status = done ? "Concluída" : p != null && p.percent > 0 ? "Assistida " + p.percent + "%" : "Não iniciada";
        String minutes = lesson.minutes != null && lesson.minutes > 0 ? lesson.minutes + " min · " : "";
        TextView tvStatus = row.findViewById(R.id.tvLessonStatus);
        tvStatus.setText(minutes + status);
        tvStatus.setTextColor(ContextCompat.getColor(this, done ? R.color.green_positive : R.color.text_secondary));

        ImageButton check = row.findViewById(R.id.btnLessonDone);
        check.setImageResource(done ? R.drawable.ic_check_circle : R.drawable.ic_check_circle_outline);
        check.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                done ? R.color.green_positive : R.color.text_secondary)));
        check.setContentDescription(done ? "Aula concluída" : "Marcar aula como assistida");
        check.setOnClickListener(v -> {
            if (done) {
                Aviso.makeText(this, "Essa aula já está concluída.", Toast.LENGTH_SHORT).show();
            } else {
                markWatched(lesson);
            }
        });
        row.setOnClickListener(v -> openVideo(lesson));
        return row;
    }

    private void openVideo(CoursesResponse.Lesson lesson) {
        if (lesson.videoUrl == null || lesson.videoUrl.isEmpty()) return;
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(lesson.videoUrl)));
        } catch (ActivityNotFoundException e) {
            Aviso.makeText(this, "Nenhum app consegue abrir o vídeo.", Toast.LENGTH_SHORT).show();
        }
    }

    private void markWatched(CoursesResponse.Lesson lesson) {
        Map<String, Object> body = new HashMap<>();
        body.put("id_atividade", lesson.id);
        body.put("percentual_progresso", 100);
        body.put("ultima_posicao_segundos", 0);
        api.saveLessonProgress(body).enqueue(new CallbackDaTela<RespostaSimples>(this) {
            @Override
            public void aoSucesso(@NonNull RespostaSimples response) {
                CoursesResponse.LessonProgress p = new CoursesResponse.LessonProgress();
                p.lessonId = lesson.id;
                p.percent = 100;
                p.done = true;
                progressByLesson.put(lesson.id, p);
                showLessons();
                Aviso.makeText(TrailActivity.this, "Aula marcada como assistida.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void aoErro(@NonNull String message) {
                Aviso.makeText(TrailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    // ------------------------------------------------------------------- quiz

    private void showQuiz() {
        quizList.removeAllViews();
        if (questions.isEmpty()) {
            tvQuizScore.setText("Esta trilha ainda não tem perguntas.");
            return;
        }
        int answered = 0, right = 0;
        for (int i = 0; i < questions.size(); i++) {
            CoursesResponse.QuizQuestion q = questions.get(i);
            if (q.answered) {
                answered++;
                if (Boolean.TRUE.equals(q.correct)) right++;
            }
            quizList.addView(questionCard(i, q));
        }
        tvQuizScore.setText(answered == questions.size()
                ? "Você acertou " + right + " de " + questions.size() + ". Pode responder de novo quando quiser."
                : "Responda para ver a explicação de cada pergunta. " + answered + " de " + questions.size() + " respondidas.");
    }

    private View questionCard(int index, CoursesResponse.QuizQuestion q) {
        View card = inflater.inflate(R.layout.item_quiz_question, quizList, false);
        ((TextView) card.findViewById(R.id.tvQuizQuestion)).setText((index + 1) + ". " + q.question);
        LinearLayout options = card.findViewById(R.id.quizOptions);
        List<String> texts = q.options == null ? new ArrayList<>() : q.options;
        for (int i = 0; i < texts.size(); i++) {
            options.addView(optionButton(q, i, texts.get(i)));
        }
        TextView feedback = card.findViewById(R.id.tvQuizFeedback);
        if (q.answered) {
            boolean right = Boolean.TRUE.equals(q.correct);
            String explanation = q.explanation == null ? "" : " " + q.explanation;
            feedback.setText((right ? "Resposta certa!" : "Não foi dessa vez.") + explanation);
            feedback.setTextColor(ContextCompat.getColor(this, right ? R.color.green_positive : R.color.text_secondary));
            feedback.setVisibility(View.VISIBLE);
        }
        return card;
    }

    private View optionButton(CoursesResponse.QuizQuestion q, int index, String text) {
        MaterialButton button = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        button.setText(LETTERS[Math.min(index, LETTERS.length - 1)] + ")  " + text);
        button.setAllCaps(false);
        button.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        button.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        button.setCornerRadius(dp(12));
        int color = R.color.text_primary;
        int stroke = R.color.borda;
        if (q.answered && q.correctOption != null) {
            if (index == q.correctOption) {
                color = R.color.green_positive;
                stroke = R.color.green_positive;
            } else if (q.chosenOption != null && index == q.chosenOption) {
                color = R.color.red_negative;
                stroke = R.color.red_negative;
            }
        }
        button.setTextColor(ContextCompat.getColor(this, color));
        button.setStrokeColor(ColorStateList.valueOf(ContextCompat.getColor(this, stroke)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(4);
        button.setLayoutParams(params);
        button.setOnClickListener(v -> answer(q, index));
        return button;
    }

    private void answer(CoursesResponse.QuizQuestion q, int option) {
        Map<String, Object> body = new HashMap<>();
        body.put("question_id", q.id);
        body.put("option", option);
        api.answerQuiz(body).enqueue(new CallbackDaTela<CoursesResponse.QuizAnswer>(this) {
            @Override
            public void aoSucesso(@NonNull CoursesResponse.QuizAnswer response) {
                q.answered = true;
                q.chosenOption = option;
                q.correct = response.correct;
                q.correctOption = response.correctOption;
                q.explanation = response.explanation;
                showQuiz();
            }

            @Override
            public void aoErro(@NonNull String message) {
                Aviso.makeText(TrailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
