package com.udacity.jwdnd.course1.cloudstorage.services;

import com.udacity.jwdnd.course1.cloudstorage.mapper.FileMapper;
import com.udacity.jwdnd.course1.cloudstorage.model.FileRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class FileService {

    private final FileMapper fileMapper;

    public FileService(FileMapper fileMapper) {
        this.fileMapper = fileMapper;
    }

    public List<FileRecord> getFilesByUserId(Integer userId) {
        return fileMapper.getFilesByUserId(userId);
    }

    public FileRecord getFileById(Integer fileId) {
        return fileMapper.getFileById(fileId);
    }

    public boolean isFilenameAvailable(String filename, Integer userId) {
        return fileMapper.getFileByNameAndUserId(filename, userId) == null;
    }

    public boolean storeFile(MultipartFile file, Integer userId) throws IOException {
        FileRecord fileRecord = new FileRecord();
        fileRecord.setFilename(file.getOriginalFilename());
        fileRecord.setContenttype(file.getContentType());
        fileRecord.setFilesize(String.valueOf(file.getSize()));
        fileRecord.setUserId(userId);
        fileRecord.setFiledata(file.getBytes());

        return fileMapper.insertFile(fileRecord) > 0;
    }

    public boolean deleteFile(Integer fileId, Integer userId) {
        return fileMapper.deleteFile(fileId, userId) > 0;
    }
}
