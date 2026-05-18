package org.pgsg.file.infrastructure.storage.local;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.pgsg.file.domain.FileInfo;
import org.pgsg.file.domain.exception.FileStorageError;
import org.pgsg.file.domain.exception.FileStorageException;
import org.pgsg.file.domain.service.FileDownloadContent;
import org.pgsg.file.domain.service.FileDownloader;
import org.pgsg.file.infrastructure.storage.config.dto.LocalStorageProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Slf4j
@Component
@ConditionalOnProperty(
        name = "file.storage.type",
        havingValue = "local",
        matchIfMissing = true
)
@RequiredArgsConstructor
@EnableConfigurationProperties(LocalStorageProperties.class)
public class LocalFileDownloader implements FileDownloader {

    private final LocalStorageProperties properties;

    @Override
    public FileDownloadContent download(FileInfo fileInfo) {
        Path parentPath = Path.of(properties.path()).toAbsolutePath().normalize();
        Path filePath = parentPath.resolve(fileInfo.getFilePath()).normalize();

        if (!filePath.startsWith(parentPath)) {
            throw new FileStorageException(FileStorageError.FILE_INVALID_FILE_ACCESS);
        }

        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            throw new FileStorageException(FileStorageError.FILE_NOTFOUND_FILE);
        }
        try{
            return FileDownloadContent.builder()
                    .inputStream(Files.newInputStream(filePath))
                    .contentType(Files.probeContentType(filePath))
                    .fileName(fileInfo.getMetadata().getFileName())
                    .contentLength(Files.size(filePath))
                    .build();
        } catch (IOException e){
            log.error("파일 읽기 오류 발생 - 이유 : {}",e.getMessage(), e);
            throw new FileStorageException(FileStorageError.FILE_AN_ERROR_OCCURRED_WHILE_READING_FILE);
        }
    }
}

