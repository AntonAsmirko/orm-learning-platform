package ru.skillfactory.ormplatform.catalog;

import jakarta.persistence.*;

@Entity
@Table(name = "user_profiles")
public class Profile extends CatalogEntity {
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    PlatformUser user;

    @Column(length = 2000)
    String bio;

    protected Profile() {}

    Profile(PlatformUser user) {
        this.user = user;
    }
    public String getBio() {
        return bio;
    }

    void setBio(String bio) {
        this.bio = bio;
    }
}
