package org.pgsg.file.presentation;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.pgsg.file.application.FileService;
import org.pgsg.file.application.dto.FileServiceDto;
import org.pgsg.file.application.query.FileQueryService;
import org.pgsg.file.presentation.dto.FileRequest;
import org.pgsg.file.presentation.dto.FileResponse;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@RestController
public class FileController {

    private final FileService fileService;
    private final FileQueryService fileQueryService;

    // 업로드
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(path = "/", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public List<FileResponse.Upload> upload(@Valid FileRequest.Upload request, @RequestPart("file") MultipartFile[] files) throws IOException {
        List<FileResponse.Upload> uploads = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                continue;
            }
            UUID fileId = fileService.upload(request.toServiceDto(file));
            uploads.add(new FileResponse.Upload(fileId));
        }
        return uploads;
    }

    // 다운로드
    @GetMapping("/{fileId}/download")
    public ResponseEntity<Resource> download(@PathVariable UUID fileId) {
        FileServiceDto.FileDownload download = fileService.download(fileId);

        String contentDisposition = ContentDisposition.attachment()
                .filename(download.fileName(), StandardCharsets.UTF_8)
                .build()
                .toString();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(download.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                .cacheControl(CacheControl.noCache())
                .contentLength(download.contentLength())
                .body(new InputStreamResource(download.inputStream()));
    }

    @DeleteMapping("/{fileId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFile(@PathVariable("fileId") UUID fileId) {
        fileService.delete(fileId);
    }

    @GetMapping(path ="{fileId}/details", produces = MediaType.APPLICATION_JSON_VALUE)
    public FileResponse.FileInfo getFileInfo(@PathVariable("fileId") UUID fileId) {
        return FileResponse.FileInfo.from(fileQueryService.findById(fileId));
    }

    @GetMapping(value = "/search", produces =  MediaType.APPLICATION_JSON_VALUE)
    public List<FileResponse.FileInfo> getFiles(@Valid FileRequest.FileSearch search) {
        String groupId = search.groupId();
        String tag = search.tag();

        return fileQueryService.findAll(groupId,tag)
                .stream()
                .map(FileResponse.FileInfo::from)
                .toList();
    }

}

