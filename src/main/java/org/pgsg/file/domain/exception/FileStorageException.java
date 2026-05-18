package org.pgsg.file.domain.exception;

import org.pgsg.common.exception.CustomException;
import org.pgsg.common.exception.ErrorCode;

public class FileStorageException extends CustomException {
    public FileStorageException(ErrorCode errorCode) {
        super(errorCode,null);
    }

    public FileStorageException(ErrorCode errorCode, String field) {
        super(errorCode, field);
    }
}

