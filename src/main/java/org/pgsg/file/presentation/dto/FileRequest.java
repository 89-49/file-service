package org.pgsg.file.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.pgsg.file.application.dto.FileServiceDto;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class FileRequest {
    public record Upload(
            @NotBlank(message = "GroupId는 필수 입력 값입니다.") // 에러 처리
            String groupId,

            @NotBlank(message = "Tag는 필수 입력 값입니다.") // 에러 처리 필요
            String tag
    ){
        public FileServiceDto.FileUpload toServiceDto(MultipartFile file) throws IOException {
            return FileServiceDto.FileUpload.builder()
                    .groupId(this.groupId)
                    .tag(this.tag)
                    .inputStream(file.getInputStream())
                    .originalFileName(file.getOriginalFilename())
                    .contentType(file.getContentType())
                    .contentLength(file.getSize())
                    .build();
        }
    }

    public record FileSearch(
            @NotBlank(message = "groupId는 필수 입력 값 입니다.")
            String groupId,
            String tag
    ){ }
}

