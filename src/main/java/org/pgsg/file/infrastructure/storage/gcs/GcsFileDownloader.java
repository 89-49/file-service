package org.pgsg.file.infrastructure.storage.gcs;

import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.Storage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.pgsg.file.domain.FileInfo;
import org.pgsg.file.domain.exception.FileStorageError;
import org.pgsg.file.domain.exception.FileStorageException;
import org.pgsg.file.domain.service.FileDownloadContent;
import org.pgsg.file.domain.service.FileDownloader;
import org.pgsg.file.infrastructure.storage.config.dto.GcsStorageProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.channels.Channels;

@Component
@ConditionalOnProperty(
        name = "file.storage.type",
        havingValue = "gcs"
)
@Slf4j
@RequiredArgsConstructor
@EnableConfigurationProperties(GcsStorageProperties.class)
public class GcsFileDownloader implements FileDownloader {

    private final Storage storage;
    private final GcsStorageProperties properties;

    @Override
    public FileDownloadContent download(FileInfo fileInfo) {
        BlobId blobId = BlobId.of(properties.bucket(), fileInfo.getFilePath());
        Blob blob = storage.get(blobId);
        if (blob == null || !blob.exists()) {
            throw new FileStorageException(FileStorageError.FILE_NOTFOUND_STORAGE_FILE); // 파일이 존재하는가 에러처리
        }

        InputStream inputStream = Channels.newInputStream(blob.reader());

        return FileDownloadContent.builder()
                .inputStream(inputStream)
                .fileName(fileInfo.getMetadata().getFileName())
                .contentType(blob.getContentType())
                .contentLength(blob.getSize())
                .build();
    }
}

