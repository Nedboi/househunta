package com.househunt.repository.tiktok;

import com.househunt.model.entity.tiktok.TiktokMediaFile;
import com.househunt.model.enums.tiktok.MediaType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TiktokMediaFileRepository extends JpaRepository<TiktokMediaFile, Long> {

    List<TiktokMediaFile> findByDownloadJobIdOrderByIdAsc(Long downloadJobId);

    List<TiktokMediaFile> findByPostId(String postId);

    Page<TiktokMediaFile> findByMediaType(MediaType mediaType, Pageable pageable);

    Page<TiktokMediaFile> findByUploadDateBetween(LocalDate from, LocalDate to, Pageable pageable);

    @Query("SELECT m FROM TiktokMediaFile m WHERE m.isDuplicate = FALSE")
    Page<TiktokMediaFile> findNonDuplicates(Pageable pageable);

    Optional<TiktokMediaFile> findByStoragePath(String storagePath);

    long countByIsDuplicateFalse();

    long countByMediaType(MediaType mediaType);
}
