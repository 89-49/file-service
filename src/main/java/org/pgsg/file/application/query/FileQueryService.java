package org.pgsg.file.application.query;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.pgsg.file.domain.FileTag;
import org.pgsg.file.domain.exception.FileStorageError;
import org.pgsg.file.domain.exception.FileStorageException;
import org.pgsg.file.domain.query.FileQueryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class FileQueryService {

    @Value("${file.storage.endpoint}")
    private String storageEndpoint;

    private final FileQueryRepository fileQueryRepository;

    public FileQueryResult findById(UUID fileId){
        return fileQueryRepository.findbyId(fileId)
                .map(fileInfo ->  FileQueryResult.from(fileInfo,storageEndpoint))
                .orElseThrow(() -> new FileStorageException(FileStorageError.FILE_NOTFOUND_FILE));
    }


    public List<FileQueryResult> findAll(String groupId, String tag){
        return fileQueryRepository.findAll(groupId, StringUtils.hasText(tag)? FileTag.from(tag) : null)
                .stream()
                .map(fileInfo ->  FileQueryResult.from(fileInfo,storageEndpoint))
                .toList();
    }
}