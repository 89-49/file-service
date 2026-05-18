package org.pgsg.file.infrastructure.storage.local;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.pgsg.file.domain.FileInfo;
import org.pgsg.file.domain.FileTag;
import org.pgsg.file.domain.exception.FileStorageError;
import org.pgsg.file.domain.exception.FileStorageException;
import org.pgsg.file.domain.service.FileUploader;
import org.pgsg.file.infrastructure.storage.StorageHelper;
import org.pgsg.file.infrastructure.storage.config.dto.LocalStorageProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
@ConditionalOnProperty(
        name = "file.storage.type",
        havingValue = "local",
        matchIfMissing = true
)
@Slf4j
@RequiredArgsConstructor
@EnableConfigurationProperties(LocalStorageProperties.class)
public class LocalFileUploader implements FileUploader {

    private final LocalStorageProperties properties;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Override
    public String upload(FileTag tag, FileInfo.FileSource source) {

        String today = formatter.format(LocalDate.now());
        String relativePath = "%s/%s".formatted(tag.getDirectory(), today);
        Path parentPath = Path.of(properties.path()).toAbsolutePath().normalize();
        Path targetDirectory = parentPath.resolve(relativePath);

        try {
            if (!Files.exists(targetDirectory)) {
                Files.createDirectories(targetDirectory);
            }
            String storageFileName = StorageHelper.getStorageFileName(source.originalFileName());

            Path targetFile =  targetDirectory.resolve(storageFileName);

            Files.copy(source.inputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
            log.info("로컬 파일 업로드 성공 - 업로드 경로: {}", targetFile);

            return relativePath + "/" + storageFileName;

        } catch (IOException e){
            log.error("로컬 파일 업로드 실패 - 업로드 경로: {}, 사유: {}", targetDirectory, e.getMessage(), e);
            throw new FileStorageException(FileStorageError.FILE_AN_ERROR_OCCURRED_WHILE_SAVING_FILE);
        }
    }
}

