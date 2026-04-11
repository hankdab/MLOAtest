package com.mulin.oa.modules.system.controller;

import com.mulin.oa.common.api.ApiResponse;
import com.mulin.oa.modules.system.dto.FileUploadResponse;
import com.mulin.oa.modules.system.service.FileDemoService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class FileController {

    private final FileDemoService fileDemoService;

    public FileController(FileDemoService fileDemoService) {
        this.fileDemoService = fileDemoService;
    }

    @PostMapping("/files/upload")
    public ApiResponse<FileUploadResponse> upload(@RequestParam("file") MultipartFile file,
                                                  @RequestParam(defaultValue = "other_file") String fileType) {
        return ApiResponse.success(fileDemoService.upload(file, fileType));
    }

    @PostMapping("/signatures/upload")
    public ApiResponse<FileUploadResponse> uploadSignature(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success(fileDemoService.upload(file, "signature_file"));
    }
}
