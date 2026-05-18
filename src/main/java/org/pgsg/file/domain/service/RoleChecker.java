package org.pgsg.file.domain.service;

import org.pgsg.file.domain.FileInfo;

import java.util.UUID;

public interface RoleChecker {
    boolean isMaster();
    boolean isMine(FileInfo fileInfo);
    boolean isLoggedIn();
    UUID getLoggedUserId();
}

