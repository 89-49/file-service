package org.pgsg.file.domain.query;

import org.pgsg.file.domain.FileInfo;
import org.pgsg.file.domain.FileTag;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FileQueryRepository {
    Optional<FileInfo> findbyId(UUID fileId);
    List<FileInfo> findAll(String groupId, FileTag tag);
    default List<FileInfo> findAll(String groupId){
        return findAll(groupId, null);
    };
}

