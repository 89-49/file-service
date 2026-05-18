package org.pgsg.file.infrastructure.persistence;

import org.pgsg.file.domain.FileInfo;
import org.pgsg.file.domain.FileRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaFileRepository extends FileRepository, JpaRepository<FileInfo, UUID> {

}

