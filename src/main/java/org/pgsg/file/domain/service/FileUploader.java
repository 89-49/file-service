package org.pgsg.file.domain.service;

import org.pgsg.file.domain.FileInfo;
import org.pgsg.file.domain.FileTag;

public interface FileUploader {
    String upload(FileTag fileTag, FileInfo.FileSource source);
}

