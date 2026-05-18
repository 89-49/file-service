package org.pgsg.file.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.pgsg.file.domain.exception.FileStorageError;
import org.pgsg.file.domain.exception.FileStorageException;

@Getter
@Log4j2
@RequiredArgsConstructor
public enum FileTag {
    PROFILE("profile", "profile image"),
    PRODUCT_LIST("product", "product list image"),
    PRODUCT_MAIN("product", "product main image"),
    PRODUCT_DESCRIPTION("product", "product description image"),
    LECTURE_LIST("lecture", "lecture list image"),
    LECTURE_MAIN("lecture", "lecture main image"),
    LECTURE_DESCRIPTION("lecture", "lecture description image"),
    LECTURE_VIDEO("lecture", "lecture video");

    private final String directory;
    private final String description;

    public static FileTag from(String tagName) {
        try {
            return FileTag.valueOf(tagName);
        } catch (IllegalArgumentException | NullPointerException e) {
            log.warn("Unsupported file tag - tag: {}, reason: {}", tagName, e.getMessage());
            throw new FileStorageException(FileStorageError.FILE_UNSUPPORTED_FILETYPE);
        }
    }
}