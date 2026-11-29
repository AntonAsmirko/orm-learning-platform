package ru.skillfactory.ormplatform.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;

public interface PlatformUserRepository extends JpaRepository<PlatformUser, Long> {
    @EntityGraph(attributePaths = "profile")
    List<PlatformUser> findAllByOrderById();

    boolean existsByEmailAndIdNot(String email, long id);
}
