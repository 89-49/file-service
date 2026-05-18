package org.pgsg.file.infrastructure.storage.config.dto;

import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "file.local.base")
public record LocalStorageProperties(
        @DefaultValue("./storage/files")
        String path,
        @DefaultValue("/upload/")
        String url
) {
    public String normalizeUrl() {
        return url.endsWith("/") ? url : url + "/";
    }
}

