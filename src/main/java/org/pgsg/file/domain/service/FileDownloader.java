package org.pgsg.file.domain.service;

import org.pgsg.file.domain.FileInfo;

public interface FileDownloader {
    FileDownloadContent download(FileInfo fileInfo);
}

