package com.example.accurancymobileapp.response;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/** Answers of the cursos/* routes: trails, their lessons, the user's progress and the quiz. */
public class CoursesResponse extends RespostaSimples {

    @SerializedName("trilhas")
    public List<Trail> trails;

    @SerializedName("atividades")
    public List<Lesson> lessons;

    @SerializedName("progresso")
    public List<LessonProgress> progress;

    @SerializedName("questions")
    public List<QuizQuestion> questions;

    public static class Trail {
        @SerializedName("id_trilha") public int id;
        @SerializedName("titulo_trilha") public String title;
        @SerializedName("descricao_trilha") public String description;
        @SerializedName("total_videos_trilha") public int totalVideos;
    }

    public static class Lesson {
        @SerializedName("id_atividade") public int id;
        @SerializedName("ordem_atividade") public int order;
        @SerializedName("titulo_curso") public String title;
        @SerializedName("duracao_minutos_curso") public Integer minutes;
        @SerializedName("url_video_curso") public String videoUrl;
        @SerializedName("url_thumb_curso") public String thumbUrl;
    }

    public static class LessonProgress {
        @SerializedName("id_atividade") public int lessonId;
        @SerializedName("percentual_progresso") public int percent;
        @SerializedName("concluido_progresso") public boolean done;
    }

    public static class QuizQuestion {
        @SerializedName("question_id") public int id;
        @SerializedName("question") public String question;
        @SerializedName("options") public List<String> options;
        @SerializedName("answered") public boolean answered;
        @SerializedName("chosen_option") public Integer chosenOption;
        @SerializedName("is_correct") public Boolean correct;
        @SerializedName("correct_option") public Integer correctOption;
        @SerializedName("explanation") public String explanation;
    }

    /** Answer of POST cursos/responder-quiz. */
    public static class QuizAnswer extends RespostaSimples {
        @SerializedName("is_correct") public boolean correct;
        @SerializedName("correct_option") public int correctOption;
        @SerializedName("explanation") public String explanation;
    }
}
