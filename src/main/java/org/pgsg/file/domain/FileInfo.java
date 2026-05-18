package org.pgsg.file.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;
import org.pgsg.common.domain.BaseEntity;
import org.pgsg.file.domain.exception.FileStorageError;
import org.pgsg.file.domain.exception.FileStorageException;
import org.pgsg.file.domain.service.FileUploader;
import org.pgsg.file.domain.service.RoleChecker;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.util.UUID;

@Getter
@Entity
@ToString
@Table(name = "p_file_info")
@SQLRestriction("deleted_at Is NULL")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FileInfo extends BaseEntity {

    @Id
    @Column(name = "file_id",length = 45)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Embedded
    private FileGroup group;

    @Embedded
    private FileMeta metadata;

    private String filePath;

    @Builder
    protected FileInfo(Storage storage, String groupId, FileTag tag, String fileName, String contentType, long contentLength, String filePath) {
        this.group = new FileGroup(groupId, tag);
        this.metadata = new FileMeta(storage, fileName, contentType, contentLength);
        this.filePath = filePath;
    }

    public static FileInfo upload(Storage storage, String groupId, FileTag tag, FileSource source, FileUploader uploader, RoleChecker checker) {
        if (!checker.isLoggedIn()){
            throw new FileStorageException(FileStorageError.FILE_UNAUTHORIZED_LOGIN);
        }

        String filePath = uploader.upload(tag, source);

        if (!StringUtils.hasText(filePath)) {
            throw new FileStorageException(FileStorageError.FILE_NOT_UPLOADED);
        }
        return FileInfo.builder()
                .storage(storage)
                .groupId(groupId)
                .tag(tag)
                .fileName(source.originalFileName)
                .contentType(source.contentType)
                .contentLength(source.contentLength)
                .filePath(filePath)
                .build();
    }

    @Builder
    public record FileSource(
            InputStream inputStream,
            String originalFileName,
            String contentType,
            long contentLength
    ){ }

    public void delete(RoleChecker checker){
        if (!checker.isMaster() && !checker.isMine(this)){
            throw new FileStorageException(FileStorageError.FILE_APPROVED_ROLE);
        }
        this.delete(checker.getLoggedUserId());
    }

}

