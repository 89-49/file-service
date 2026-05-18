package org.pgsg.file.infrastructure.storage.config.dto;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "file.gcs")
public record GcsStorageProperties(
        String bucket,
        String projectId,
        String keyPath
) {

}