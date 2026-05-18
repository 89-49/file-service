package org.pgsg.file.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.pgsg.file.application.dto.FileServiceDto;
import org.pgsg.file.domain.FileInfo;
import org.pgsg.file.domain.FileRepository;
import org.pgsg.file.domain.FileTag;
import org.pgsg.file.domain.Storage;
import org.pgsg.file.domain.exception.FileStorageError;
import org.pgsg.file.domain.exception.FileStorageException;
import org.pgsg.file.domain.query.FileQueryRepository;
import org.pgsg.file.domain.service.FileDownloader;
import org.pgsg.file.domain.service.FileUploader;
import org.pgsg.file.domain.service.RoleChecker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileService {

    private final FileRepository fileRepository;
    private final FileUploader  fileUploader;
    private final FileQueryRepository fileQueryRepository;
    private final FileDownloader fileDownloader;
    private final RoleChecker roleChecker;

    @Value("${file.storage.type:local}")
    private String storage;

    @Transactional
    public UUID upload(FileServiceDto.FileUpload dto){
        FileInfo fileInfo = FileInfo.upload(
                Storage.from(storage),
                dto.groupId(),
                FileTag.from(dto.tag()),
                dto.toSource(),
                fileUploader,
                roleChecker
        );
        fileRepository.save(fileInfo);

        return fileInfo.getId();
    }

    @Transactional(readOnly = true)
    public FileServiceDto.FileDownload download(UUID fileId){
        FileInfo fileInfo = getFileInfo(fileId);

        return FileServiceDto.FileDownload.from(fileDownloader.download(fileInfo));

    }

    @Transactional
    public void delete(UUID fileId){
        FileInfo fileInfo = getFileInfo(fileId);
        fileInfo.delete(roleChecker);
    }

    private FileInfo getFileInfo(UUID fileId){
        return fileQueryRepository.findbyId(fileId).orElseThrow(()-> new FileStorageException(FileStorageError.FILE_NOTFOUND_FILE));

    }
}

