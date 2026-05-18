package org.pgsg.file.infrastructure.storage.s3;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.pgsg.file.domain.FileInfo;
import org.pgsg.file.domain.exception.FileStorageError;
import org.pgsg.file.domain.exception.FileStorageException;
import org.pgsg.file.domain.service.FileDownloadContent;
import org.pgsg.file.domain.service.FileDownloader;
import org.pgsg.file.infrastructure.storage.config.dto.S3StorageProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

@Slf4j
@Component
@ConditionalOnProperty(
        name = "file.storage.type",
        havingValue = "s3"
)
@RequiredArgsConstructor
@EnableConfigurationProperties(S3StorageProperties.class)
public class S3FileDownloader implements FileDownloader {

    private final S3Client s3Client;
    private final S3StorageProperties properties;

    @Override
    public FileDownloadContent download(FileInfo fileInfo) {
        try{
            GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(properties.bucket())
                    .key(fileInfo.getFilePath())
                    .build();

            ResponseInputStream<GetObjectResponse> inputStream = s3Client.getObject(request);
            GetObjectResponse response = inputStream.response();

            return FileDownloadContent.builder()
                    .inputStream(inputStream)
                    .fileName(fileInfo.getMetadata().getFileName())
                    .contentType(response.contentType())
                    .contentLength(response.contentLength())
                    .build();
        } catch (NoSuchKeyException e){
            log.error("AWS S3에서 해당 파일을 찾을 수 없습니다. bucket: {}, key: {}, 사유: {}",properties.bucket(),fileInfo.getFilePath(),e.getMessage(),e);
            throw new FileStorageException(FileStorageError.FILE_NOTFOUND_STORAGE_FILE);
        } catch (Exception e){
            log.error("AWS S3 다운로드 중 오류 발생 - 사유:{}", e.getMessage(),e);
            throw new FileStorageException(FileStorageError.FILE_FAILURE_DOWNLOAD);
        }
    }
}

