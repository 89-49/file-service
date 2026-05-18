package org.pgsg.file.infrastructure.security;

import org.pgsg.file.domain.FileInfo;
import org.pgsg.file.domain.service.RoleChecker;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SecurityRoleCheck implements RoleChecker {
    @Override
    public boolean isMaster() {
        return true;
    }

    @Override
    public boolean isMine(FileInfo fileInfo) {
        return true;
    }

    @Override
    public boolean isLoggedIn() {
        return true;
    }

    @Override
    public UUID getLoggedUserId() {
        return UUID.randomUUID();
    }
}

