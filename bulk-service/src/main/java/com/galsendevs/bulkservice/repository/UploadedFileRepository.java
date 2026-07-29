package com.galsendevs.bulkservice.repository;

import com.galsendevs.bulkservice.entities.params.UploadedFileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UploadedFileRepository extends JpaRepository<UploadedFileEntity, Long> {
}
