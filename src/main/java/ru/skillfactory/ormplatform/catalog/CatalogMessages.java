package ru.skillfactory.ormplatform.catalog;

final class CatalogMessages {
    static final String USER_NOT_FOUND = "Пользователь не найден";
    static final String EMAIL_IN_USE = "Пользователь с таким email уже существует";
    static final String USER_ROLE_IMMUTABLE = "Роль существующего пользователя нельзя изменить";
    static final String CATEGORY_NOT_FOUND = "Категория не найдена";
    static final String TAG_NOT_FOUND = "Метка не найдена";
    static final String COURSE_TAG_NOT_FOUND = "Одна из меток не найдена";
    static final String COURSE_NOT_FOUND = "Курс не найден";
    static final String MODULE_NOT_FOUND = "Модуль не найден";
    static final String LESSON_NOT_FOUND = "Урок не найден";
    static final String TEACHER_ROLE_REQUIRED = "Курс должен вести пользователь с ролью TEACHER";
    static final String COURSE_TEACHER_REQUIRED = "Действие доступно преподавателю этого курса";
    static final String ENROLLED_STUDENT_REQUIRED = "Для этого действия нужна действующая запись студента на курс";
    static final String STUDENT_ROLE_REQUIRED = "На курс можно записать только студента";
    static final String ALREADY_ENROLLED = "Студент уже записан на курс";
    static final String ENROLLMENT_NOT_FOUND = "Запись на курс не найдена";

    private CatalogMessages() {}
}
