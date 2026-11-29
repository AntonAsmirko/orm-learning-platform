package ru.skillfactory.ormplatform.catalog;

import jakarta.persistence.*;

@Entity
@Table(name = "tags")
public class Tag extends CatalogEntity {
    @Column(unique = true, nullable = false, length = 100)
    String name;

    protected Tag() {}

    Tag(String name) {
        this.name = name;
    }
    public String getName() {
        return name;
    }
}
