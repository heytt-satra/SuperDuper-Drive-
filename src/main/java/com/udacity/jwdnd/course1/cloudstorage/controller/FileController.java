package com.udacity.jwdnd.course1.cloudstorage.controller;

import com.udacity.jwdnd.course1.cloudstorage.model.FileRecord;
import com.udacity.jwdnd.course1.cloudstorage.services.FileService;
import com.udacity.jwdnd.course1.cloudstorage.services.UserService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Controller
public class FileController {

    private final FileService fileService;
    private final UserService userService;

    public FileController(FileService fileService, UserService userService) {
        this.fileService = fileService;
        this.userService = userService;
    }

    @PostMapping("/file/upload")
    public String uploadFile(@RequestParam("fileUpload") MultipartFile fileUpload,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        Integer userId = userService.getUserId(authentication.getName());

        if (fileUpload.isEmpty()) {
            return redirectToResult(false, "Please choose a file to upload.", "files", redirectAttributes);
        }

        String fileName = fileUpload.getOriginalFilename();
        if (fileName == null || fileName.isBlank()) {
            return redirectToResult(false, "Invalid file name.", "files", redirectAttributes);
        }

        if (fileUpload.getSize() > 1024 * 1024) {
            return redirectToResult(false, "File upload failed. Maximum supported size is 1MB.", "files", redirectAttributes);
        }

        if (!fileService.isFilenameAvailable(fileName, userId)) {
            return redirectToResult(false, "A file with the same name already exists.", "files", redirectAttributes);
        }

        try {
            boolean stored = fileService.storeFile(fileUpload, userId);
            if (!stored) {
                return redirectToResult(false, "Unable to upload file.", "files", redirectAttributes);
            }
            return redirectToResult(true, "File uploaded successfully.", "files", redirectAttributes);
        } catch (IOException e) {
            return redirectToResult(false, "Unable to read file data.", "files", redirectAttributes);
        }
    }

    @GetMapping("/file/delete/{fileId}")
    public String deleteFile(@PathVariable Integer fileId,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        Integer userId = userService.getUserId(authentication.getName());
        boolean deleted = fileService.deleteFile(fileId, userId);

        if (!deleted) {
            return redirectToResult(false, "Unable to delete file.", "files", redirectAttributes);
        }

        return redirectToResult(true, "File deleted successfully.", "files", redirectAttributes);
    }

    @GetMapping("/file/view/{fileId}")
    public ResponseEntity<byte[]> viewFile(@PathVariable Integer fileId, Authentication authentication) {
        Integer userId = userService.getUserId(authentication.getName());
        FileRecord fileRecord = fileService.getFileById(fileId);

        if (fileRecord == null || !fileRecord.getUserId().equals(userId)) {
            return ResponseEntity.notFound().build();
        }

        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        if (fileRecord.getContenttype() != null && !fileRecord.getContenttype().isBlank()) {
            mediaType = MediaType.parseMediaType(fileRecord.getContenttype());
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + new String(fileRecord.getFilename().getBytes(), StandardCharsets.UTF_8) + "\"")
                .body(fileRecord.getFiledata());
    }

    private String redirectToResult(boolean success, String message, String tab, RedirectAttributes redirectAttributes) {
        redirectAttributes.addAttribute("success", success);
        redirectAttributes.addAttribute("message", message);
        redirectAttributes.addAttribute("tab", tab);
        return "redirect:/result";
    }
}
