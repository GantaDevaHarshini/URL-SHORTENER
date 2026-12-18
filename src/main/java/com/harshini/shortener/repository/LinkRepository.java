package com.harshini.shortener.repository;

import com.harshini.shortener.model.Link;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface LinkRepository extends JpaRepository<Link, Long> {

    /** Indexed lookup on the unique short_code column. */
    Optional<Link> findByShortCode(String shortCode);

    List<Link> findTop50ByOrderByCreatedAtDesc();

    /**
     * Atomic increment done inside the database, so concurrent clicks never lose updates
     * (no read-modify-write race in Java code).
     */
    @Modifying
    @Transactional
    @Query("UPDATE Link l SET l.clickCount = l.clickCount + 1, l.lastAccessedAt = :now WHERE l.id = :id")
    int recordClick(@Param("id") Long id, @Param("now") LocalDateTime now);
}
