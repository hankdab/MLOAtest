package com.mulin.oa.modules.system.controller;

import com.mulin.oa.common.api.ApiResponse;
import com.mulin.oa.modules.system.dto.AuthLoginRequest;
import com.mulin.oa.modules.system.dto.AuthLoginResponse;
import com.mulin.oa.modules.system.dto.FileUploadResponse;
import com.mulin.oa.modules.system.dto.UserProfileDto;
import com.mulin.oa.modules.system.service.AuthDemoService;
import com.mulin.oa.modules.system.service.FileDemoService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthDemoService authDemoService;
    private final FileDemoService fileDemoService;

    public AuthController(AuthDemoService authDemoService,
                          FileDemoService fileDemoService) {
        this.authDemoService = authDemoService;
        this.fileDemoService = fileDemoService;
    }

    @PostMapping("/login")
    public ApiResponse<AuthLoginResponse> login(@Valid @RequestBody AuthLoginRequest request) {
        return ApiResponse.success(authDemoService.login(request));
    }

    @PostMapping("/logout")
    public ApiResponse<Map<String, Boolean>> logout() {
        return ApiResponse.success(Map.of("success", true));
    }

    @GetMapping("/me")
    public ApiResponse<UserProfileDto> me() {
        return ApiResponse.success(authDemoService.currentUser());
    }

    @PostMapping("/me/avatar")
    public ApiResponse<UserProfileDto> uploadAvatar(@RequestParam("file") MultipartFile file) {
        FileUploadResponse upload = fileDemoService.upload(file, "avatar");
        return ApiResponse.success(authDemoService.updateAvatar(upload.getStoragePath()));
    }
}
