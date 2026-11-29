package ru.skillfactory.ormplatform.demo;

final class DemoText {
    static final String TEACHER_NAME = "Ирина Лебедева";
    static final String TEACHER_EMAIL = "irina@example.org";
    static final String TEACHER_BIO = "Преподаёт проектирование баз данных и разработку на Java.";
    static final String NEW_STUDENT_NAME = "Алина Соколова";
    static final String NEW_STUDENT_EMAIL = "alina@example.org";
    static final String ENROLLED_STUDENT_NAME = "Михаил Орлов";
    static final String ENROLLED_STUDENT_EMAIL = "mikhail@example.org";
    static final String ENROLLED_STUDENT_BIO = "Изучаю серверную разработку.";

    static final String DEVELOPMENT_CATEGORY = "Разработка";
    static final String JAVA_TAG = "Java";
    static final String ORM_COURSE_TITLE = "ORM и Hibernate";
    static final String ORM_COURSE_DESCRIPTION =
            "Постройте модель учебного курса на Java, свяжите её с таблицами PostgreSQL и научитесь управлять загрузкой объектов.";

    static final String MAPPING_MODULE_TITLE = "От таблицы к сущности";
    static final String IDENTITY_LESSON_TITLE = "Сущность и первичный ключ";
    static final String IDENTITY_LESSON_CONTENT =
            "Аннотация @Entity связывает класс с моделью JPA. Поле с @Id определяет идентичность объекта, а @GeneratedValue позволяет базе назначить ключ. Создайте две записи и сравните ключи до и после сохранения.";
    static final String RELATIONSHIPS_LESSON_TITLE = "Внешние ключи и связи";
    static final String RELATIONSHIPS_LESSON_CONTENT =
            "В таблице модуля хранится course_id. В Java этой колонке соответствует поле Course с @ManyToOne. Коллекция модулей курса указывает на это поле через mappedBy.";

    static final String LOADING_MODULE_TITLE = "Контекст и загрузка данных";
    static final String SESSION_LESSON_TITLE = "Границы сессии Hibernate";
    static final String SESSION_LESSON_CONTENT =
            "Ленивая коллекция получает содержимое при первом обращении внутри открытой сессии. Для страницы курса загрузите структуру в транзакционном сервисе и передайте контроллеру DTO.";
    static final String FETCH_PLAN_LESSON_TITLE = "План выборки для страницы курса";
    static final String FETCH_PLAN_LESSON_CONTENT =
            "Сравните число SQL-запросов при обходе коллекций и при использовании EntityGraph. Отдельно проверьте число строк результата при загрузке нескольких коллекций.";

    static final String MAPPING_ASSIGNMENT_TITLE = "Опишите связь курса и модулей";
    static final String MAPPING_ASSIGNMENT_DESCRIPTION =
            "Укажите владельца связи, расположение внешнего ключа и назначение mappedBy. Приведите два фрагмента Java-кода.";
    static final String LOADING_ASSIGNMENT_TITLE = "Исправьте ленивую загрузку";
    static final String LOADING_ASSIGNMENT_DESCRIPTION =
            "Объясните, почему обращение к коллекции после закрытия сессии завершится исключением. Покажите запрос или метод сервиса, который возвращает полную структуру курса.";

    static final String JPA_QUIZ_TITLE = "Связи и контекст JPA";
    static final String FOREIGN_KEY_QUESTION = "Где хранится внешний ключ в связи «курс — модули»?";
    static final String MODULE_TABLE_OPTION = "В таблице модулей";
    static final String COURSE_TABLE_OPTION = "В таблице курсов";
    static final String CLOSED_SESSION_QUESTION =
            "Что происходит при первом обращении к незагруженной коллекции вне сессии?";
    static final String AUTOMATIC_TRANSACTION_OPTION = "Hibernate открывает транзакцию автоматически";
    static final String LAZY_EXCEPTION_OPTION = "Возникает LazyInitializationException";
    static final String FETCH_PLAN_QUESTION = "Как указать план загрузки связей для конкретного запроса?";
    static final String ENTITY_GRAPH_OPTION = "Использовать EntityGraph";
    static final String GENERATED_VALUE_OPTION = "Добавить @GeneratedValue";

    static final String MAPPING_SOLUTION =
            "Внешний ключ course_id хранится в таблице модулей. Владелец связи — поле module.course с @ManyToOne. В Course коллекция помечена @OneToMany(mappedBy=\"course\").";
    static final String MAPPING_FEEDBACK = "Связь описана верно. Добавьте обе декларации полей целиком.";
    static final String ORM_COURSE_REVIEW =
            "Пример с модулями помог разобраться, какая сторона владеет связью.";

    static final String SQL_TAG = "SQL";
    static final String POSTGRES_COURSE_TITLE = "Практикум по PostgreSQL";
    static final String POSTGRES_COURSE_DESCRIPTION =
            "Разберите ключи и ограничения на примере учебного каталога.";
    static final String INTEGRITY_MODULE_TITLE = "Целостность данных";
    static final String CONSTRAINTS_LESSON_TITLE = "Уникальность и внешние ключи";
    static final String CONSTRAINTS_LESSON_CONTENT =
            "Ограничение UNIQUE защищает от повторной записи студента, в том числе при параллельных запросах. Внешний ключ связывает запись с существующим курсом.";

    static final String DEMO_CREATED_MESSAGE = "Созданы демонстрационные курсы и примеры результатов";

    private DemoText() {}
}
