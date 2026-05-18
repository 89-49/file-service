package org.pgsg.file.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.pgsg.file.domain.exception.FileStorageError;
import org.pgsg.file.domain.exception.FileStorageException;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;

@Getter
@Embeddable
@ToString
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FileMeta {

    @Enumerated(EnumType.STRING)
    @Column(length = 15, nullable = false)
    private Storage storage;

    @Column(length = 120, nullable = false)
    private String fileName;

    @Column(length = 35)
    private String extension;

    @Column(length = 65, nullable = false)
    private String contentType;

    private long contentLength;


    protected FileMeta(Storage storage, String fileName, String contentType, long contentLength) {
        if (storage == null) {
            throw new FileStorageException(FileStorageError.FILE_VALIDATION_STORAGE);
        }
        if (!StringUtils.hasText(fileName)) {
            throw new FileStorageException(FileStorageError.FILE_VALIDATION_FILENAME);
        }
        this.storage = storage;
        this.contentType = StringUtils.hasText(contentType) ? contentType : MediaType.APPLICATION_OCTET_STREAM_VALUE;
        this.fileName = fileName;
        this.contentLength = contentLength;
        this.extension = extractExtension(fileName);

    }

    private String extractExtension(String fileName){
        int dotIndex = fileName.lastIndexOf(".");

        if(dotIndex == -1){
            return "";
        }

        return fileName.substring(dotIndex+1).toLowerCase();
    }

    public boolean isImage() {
       return StringUtils.hasText(contentType) && contentType.startsWith("image/");
    }

    public boolean isVideo() {
        return StringUtils.hasText(contentType) && contentType.startsWith("video/");
    }
}

