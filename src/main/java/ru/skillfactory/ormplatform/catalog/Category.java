package ru.skillfactory.ormplatform.catalog;

import jakarta.persistence.*;

@Entity
@Table(name = "categories")
public class Category extends CatalogEntity {
    @Column(unique = true, nullable = false, length = 100)
    String name;

    protected Category() {}

    Category(String name) {
        this.name = name;
    }
    public String getName() {
        return name;
    }
}
