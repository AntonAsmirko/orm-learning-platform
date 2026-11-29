package ru.skillfactory.ormplatform;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Table;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class SchemaIntegrationTest {
    @Autowired DataSource database;
    @Autowired EntityManagerFactory jpa;

    @Test
    void everyEntityAndTheManyToManyJoinHavePhysicalPrimaryKeys() throws Exception {
        Set<String> tables = new HashSet<>();
        jpa.getMetamodel().getEntities().forEach(entity ->
                tables.add(entity.getJavaType().getAnnotation(Table.class).name()));
        assertThat(tables).hasSize(15);
        tables.add("course_tags");
        try (Connection connection = database.getConnection()) {
            for (String table : tables) {
                try (ResultSet keys = connection.getMetaData().getPrimaryKeys(null, connection.getSchema(),
                        table.toUpperCase(Locale.ROOT))) {
                    assertThat(keys.next()).as("Primary key of %s", table).isTrue();
                }
            }
            Set<String> referenced = new HashSet<>();
            try (ResultSet keys = connection.getMetaData().getImportedKeys(null, connection.getSchema(), "ENROLLMENTS")) {
                while (keys.next()) referenced.add(keys.getString("PKTABLE_NAME"));
            }
            assertThat(referenced).containsExactlyInAnyOrder("COURSES", "PLATFORM_USERS");
        }
    }
}
