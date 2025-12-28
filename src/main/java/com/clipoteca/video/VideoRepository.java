package com.clipoteca.video;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VideoRepository extends JpaRepository<Video, UUID> {
    List<Video> findAllByUserIdOrderByCreatedAtDesc(UUID userId);

    Optional<Video> findByIdAndUserId(UUID id, UUID userId);

    @Query("select v from Video v where v.user.id = :userId and (:categoryId is null or v.category.id = :categoryId) and (:q is null or lower(v.title) like lower(concat('%', :q, '%')))")
    List<Video> search(@Param("userId") UUID userId, @Param("categoryId") UUID categoryId, @Param("q") String q);
}
