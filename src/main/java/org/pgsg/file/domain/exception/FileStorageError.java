package org.pgsg.file.domain.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.pgsg.common.exception.ErrorCode;

@Getter
@RequiredArgsConstructor
public enum FileStorageError implements ErrorCode {

    // --- 1. 파일 검증 관련 ---
    FILE_VALIDATION_GROUPID("file.validation.groupid"),
    FILE_VALIDATION_TAGNAME("file.validation.tagname"),
    FILE_VALIDATION_STORAGE("file.validation.storage"),
    FILE_VALIDATION_FILENAME("file.validation.filename"),

    // --- 2. 파일 업로드 및 타입 ---
    FILE_NOT_UPLOADED("file.not-uploaded"),
    FILE_UNSUPPORTED_FILETYPE("file.unsupported.filetype"),
    FILE_UNSUPPORTED_STORAGE("file.unsupported.storage"),
    FILE_UPLOADED_FAILURE("file.uploaded.failure"),

    // --- 3. 권한 및 인증 관련 ---
    FILE_APPROVED_ROLE("file.approved.role"),
    FILE_UNAUTHORIZED_LOGIN("file.unauthorized.login"),
    FILE_INVALID_FILE_ACCESS("file.invalid.fileaccess"),

    // --- 4. 파일 입출력 오류 ---
    FILE_NOTFOUND_FILE("file.notfound.file"),
    FILE_AN_ERROR_OCCURRED_WHILE_READING_FILE("file.occurred.reading.error"),
    FILE_AN_ERROR_OCCURRED_WHILE_SAVING_FILE("file.occurred.saving.error"),

    // --- 5. 저장소 오류 ---
    FILE_NOTFOUND_STORAGE_FILE("file.notfound.storage.file"),
    FILE_FAILURE_DOWNLOAD("file.download.failure"),

    ;

  private final String errorKey;
}

