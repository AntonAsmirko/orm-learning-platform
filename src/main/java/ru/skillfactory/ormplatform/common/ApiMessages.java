package ru.skillfactory.ormplatform.common;

final class ApiMessages {
    static final String INVALID_FIELDS = "Проверьте значения полей запроса.";
    static final String MALFORMED_JSON = "Не удалось прочитать JSON. Проверьте формат и типы значений.";
    static final String INVALID_PARAMETERS = "Проверьте параметры запроса.";
    static final String DATA_CONFLICT =
            "Операция конфликтует с существующими записями. Проверьте связи и уникальность данных.";

    private ApiMessages() {}
}
