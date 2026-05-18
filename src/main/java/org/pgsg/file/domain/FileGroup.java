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
import org.springframework.util.StringUtils;

@Getter
@Embeddable
@ToString
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FileGroup {
    @Column(length = 45, nullable = false)
    private String groupId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tag_name",length = 35, nullable = false)
    private FileTag tag;

    protected FileGroup(String groupId, FileTag tag) {

        if (!StringUtils.hasText(groupId)) {
            throw new FileStorageException(FileStorageError.FILE_VALIDATION_GROUPID);
        }

        if (tag == null){
            throw new FileStorageException(FileStorageError.FILE_VALIDATION_TAGNAME);
        }

        this.groupId = groupId;
        this.tag = tag;
    }
}

