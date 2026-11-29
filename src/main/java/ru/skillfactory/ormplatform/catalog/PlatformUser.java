package ru.skillfactory.ormplatform.catalog;

import jakarta.persistence.*;

@Entity
@Table(name = "platform_users")
public class PlatformUser extends CatalogEntity {
    @Column(nullable = false, length = 120)
    String name;

    @Column(nullable = false, unique = true, length = 254)
    String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    UserRole role;

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    Profile profile;

    protected PlatformUser() {}

    PlatformUser(UserRole role) {
        this.role = role;
        this.profile = new Profile(this);
    }

    public String getName() {
        return name;
    }
    public UserRole getRole() {
        return role;
    }

    public Profile getProfile() {
        return profile;
    }

    public String getEmail() {
        return email;
    }
}
