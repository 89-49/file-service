package org.pgsg.file.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.pgsg.file.domain.exception.FileStorageError;
import org.pgsg.file.domain.exception.FileStorageException;

@Slf4j
@Getter
@RequiredArgsConstructor
public enum Storage {
    LOCAL("로컬 저장소"),
    S3("AWS S3"),
    GCS("Google Cloud Storage");

    private final String description;

    public static Storage from(String storageType){
        try{
            return Storage.valueOf(storageType.toUpperCase());

        } catch (IllegalArgumentException | NullPointerException e){
            log.warn("지원하지 않는 저장소 타입 - 타입: {}, 이유 : {}", storageType,e.getMessage(),e);
            throw new FileStorageException(FileStorageError.FILE_UNSUPPORTED_STORAGE);
        }
    }

}

