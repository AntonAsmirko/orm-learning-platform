package ru.skillfactory.ormplatform.assessment;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ru.skillfactory.ormplatform.assessment.AssessmentDtos.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AssessmentApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    long teacher;
    long student;
    long course;
    long lesson;
    String teacherQuery;

    @BeforeEach
    void prepareCourse() throws Exception {
        teacher = user("TEACHER");
        student = user("STUDENT");
        teacherQuery = "?teacherId=" + teacher;
        long category = create("/api/categories", Map.of("name", "Java-" + UUID.randomUUID()));
        course = create("/api/courses", Map.of("title", "JPA", "description", "Persistence",
                "teacherId", teacher, "categoryId", category));
        long module = create("/api/courses/" + course + "/modules", Map.of("title", "Relations", "position", 1));
        lesson = create("/api/modules/" + module + "/lessons", Map.of("title", "Lazy", "content", "ORM", "position", 1));
        create("/api/courses/" + course + "/enrollments", Map.of("studentId", student));
    }

    @Test
    void assignmentCanBeReadUpdatedAndRemoved() throws Exception {
        long id = assignment(Instant.now().plus(10, ChronoUnit.DAYS));
        String path = "/api/assignments/" + id;
        var updated = new AssignmentInput("Обновление", "Выберите fetch-план", Instant.now(), 80);
        send(put(path + teacherQuery), updated, 200);
        assertThat(send(get(path), null, 200).get("maxScore").asInt()).isEqualTo(80);
        assertThat(send(get("/api/lessons/" + lesson + "/assignments"), null, 200).size()).isEqualTo(1);
        send(delete(path + teacherQuery), null, 204);
        send(get(path), null, 404);
    }

    @Test
    void homeworkReceivesGradeVisibleInBothReports() throws Exception {
        long assignment = assignment(Instant.now().plus(1, ChronoUnit.DAYS));
        String path = "/api/assignments/" + assignment + "/submissions";
        long solution = create(path, new WorkInput(student, "Моё решение"));
        assertThat(send(get(path), null, 200).get(0).get("score").isNull()).isTrue();
        send(put("/api/submissions/" + solution + "/grade"), new GradeInput(teacher, 17, "Верно"), 200);
        var grade = send(get("/api/students/" + student + "/submissions"), null, 200).get(0);
        assertThat(grade.get("score").asInt()).isEqualTo(17);
        assertThat(send(get(path), null, 200).get(0)).isEqualTo(grade);
        send(delete("/api/assignments/" + assignment + teacherQuery), null, 409);
    }

    @Test
    void duplicateSubmissionDoesNotReplaceOriginal() throws Exception {
        long assignment = assignment(Instant.now().plus(1, ChronoUnit.DAYS));
        String path = "/api/assignments/" + assignment + "/submissions";
        create(path, new WorkInput(student, "Первая сдача"));
        send(post(path), new WorkInput(student, "Вторая сдача"), 409);
        assertThat(send(get(path), null, 200).get(0).get("content").asText()).isEqualTo("Первая сдача");
    }

    @Test
    void rejectsLateSubmission() throws Exception {
        long assignment = assignment(Instant.now().minusSeconds(10));
        send(post("/api/assignments/" + assignment + "/submissions"), new WorkInput(student, "Late"), 409);
    }

    @Test
    void rejectsSubmissionByUnenrolledStudent() throws Exception {
        long assignment = assignment(Instant.now().plusSeconds(300));
        send(post("/api/assignments/" + assignment + "/submissions"), new WorkInput(user("STUDENT"), "Extra"), 403);
    }

    @Test
    void gradingChecksCourseTeacherAndScale() throws Exception {
        long assignment = assignment(Instant.now().plusSeconds(300));
        long id = create("/api/assignments/" + assignment + "/submissions", new WorkInput(student, "Работа"));
        String gradePath = "/api/submissions/" + id + "/grade";
        send(put(gradePath), new GradeInput(user("TEACHER"), 10, null), 403);
        send(put(gradePath), new GradeInput(teacher, 21, null), 400);
        var work = send(get("/api/students/" + student + "/submissions"), null, 200).get(0);
        assertThat(work.get("score").isNull()).isTrue();
    }

    @Test
    void quizDoesNotExposeKeyAndPersistsScoreAcrossReports() throws Exception {
        JsonNode quiz = quiz();
        long id = quiz.get("id").asLong();
        var question = quiz.get("questions").get(0);
        assertThat(question.get("options").get(0).has("correct")).isFalse();
        var input = choice(question, question.get("options").get(1));
        var result = send(post("/api/quizzes/" + id + "/attempts"), input, 201);
        assertThat(result.get("score").asInt()).isEqualTo(1);
        assertThat(result.get("total").asInt()).isEqualTo(1);
        for (String path : List.of("/api/quizzes/" + id + "/attempts", "/api/students/" + student + "/quiz-attempts",
                                   "/api/courses/" + course + "/quiz-attempts")) {
            assertThat(send(get(path), null, 200).get(0).get("id")).isEqualTo(result.get("id"));
        }
        send(put("/api/quizzes/" + id + teacherQuery), quizInput("Изменение"), 409);
        send(delete("/api/quizzes/" + id + teacherQuery), null, 409);
    }

    @Test
    void foreignOptionRollsBackAttempt() throws Exception {
        JsonNode first = quiz();
        var otherOption = quiz().get("questions").get(0).get("options").get(0);
        String path = "/api/quizzes/" + first.get("id") + "/attempts";
        send(post(path), choice(first.get("questions").get(0), otherOption), 400);
        assertThat(send(get(path), null, 200).isEmpty()).isTrue();
    }

    @Test
    void quizEditReplacesQuestionsAndDeleteRemovesAggregate() throws Exception {
        JsonNode original = quiz();
        String path = "/api/quizzes/" + original.get("id");
        var updated = send(put(path + teacherQuery), quizInput("Другой вопрос?"), 200);
        assertThat(updated.at("/questions/0/id")).isNotEqualTo(original.at("/questions/0/id"));
        assertThat(send(get(path), null, 200).at("/questions/0/text").asText()).isEqualTo("Другой вопрос?");
        assertThat(send(get(path + "/key" + teacherQuery), null, 200).at("/questions/0/options/1/correct").asBoolean()).isTrue();
        send(get(path + "/key?teacherId=" + student), null, 403);
        send(delete(path + teacherQuery), null, 204);
        send(get(path), null, 404);
    }

    private AttemptInput choice(JsonNode question, JsonNode option) {
        return new AttemptInput(student, List.of(new Choice(question.get("id").asLong(), option.get("id").asLong())));
    }
    private QuizInput quizInput(String question) {
        return new QuizInput("Тест", List.of(new QuestionInput(question,
                List.of(new OptionInput("Сразу", false), new OptionInput("По обращению", true)))));
    }
    private JsonNode quiz() throws Exception {
        return send(post("/api/courses/" + course + "/quizzes" + teacherQuery), quizInput("Когда загружается коллекция?"), 201);
    }
    private long assignment(Instant due) throws Exception {
        return create("/api/lessons/" + lesson + "/assignments" + teacherQuery,
                new AssignmentInput("Связи", "Настройте загрузку", due, 20));
    }
    private long user(String role) throws Exception {
        return create("/api/users", Map.of("name", role, "email", UUID.randomUUID() + "@example.com", "role", role));
    }
    private long create(String path, Object body) throws Exception {
        return send(post(path), body, 201).get("id").asLong();
    }
    private JsonNode send(MockHttpServletRequestBuilder request, Object body, int expected) throws Exception {
        if (body != null) request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsBytes(body));
        byte[] response = mvc.perform(request).andExpect(status().is(expected))
                .andReturn().getResponse().getContentAsByteArray();
        return json.readTree(response);
    }
}
