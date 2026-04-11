package com.mulin.oa.modules.system.service;

import com.mulin.oa.modules.system.dto.FileUploadResponse;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileDemoService {

    private final Path uploadRoot;

    public FileDemoService(@Value("${mulin.file.upload-dir:./data/uploads}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public FileUploadResponse upload(MultipartFile file, String fileType) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        long fileId = System.currentTimeMillis();
        String dateFolder = LocalDate.now().toString();
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        String safeName = buildSafeFileName(fileId, extension);
        String normalizedType = normalizeFolderName(fileType);
        Path targetDirectory = uploadRoot.resolve(normalizedType).resolve(dateFolder);
        Path targetFile = targetDirectory.resolve(safeName);

        try {
            Files.createDirectories(targetDirectory);
            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            throw new UncheckedIOException("保存上传文件失败", exception);
        }

        FileUploadResponse response = new FileUploadResponse();
        response.setFileId(fileId);
        response.setFileName(file.getOriginalFilename());
        response.setFileType(fileType);
        response.setStoragePath("/uploads/" + normalizedType + "/" + dateFolder + "/" + safeName);
        response.setSize(file.getSize());
        return response;
    }

    private String buildSafeFileName(long fileId, String extension) {
        String suffix = StringUtils.hasText(extension) ? "." + extension.toLowerCase() : "";
        return fileId + "-" + UUID.randomUUID().toString().replace("-", "") + suffix;
    }

    private String normalizeFolderName(String fileType) {
        String normalized = Normalizer.normalize(fileType == null ? "other_file" : fileType, Normalizer.Form.NFKC)
                .replaceAll("[^a-zA-Z0-9_-]", "_")
                .toLowerCase();
        return StringUtils.hasText(normalized) ? normalized : "other_file";
    }
}
