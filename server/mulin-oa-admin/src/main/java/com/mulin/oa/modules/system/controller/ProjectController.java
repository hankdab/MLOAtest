package com.mulin.oa.modules.system.controller;

import com.mulin.oa.common.api.ApiResponse;
import com.mulin.oa.common.api.PageResult;
import com.mulin.oa.modules.system.dto.ProjectDto;
import com.mulin.oa.modules.system.service.ProjectDemoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectDemoService projectDemoService;

    public ProjectController(ProjectDemoService projectDemoService) {
        this.projectDemoService = projectDemoService;
    }

    @GetMapping
    public ApiResponse<PageResult<ProjectDto>> list(@RequestParam(required = false) String keyword,
                                                    @RequestParam(required = false) String status,
                                                    @RequestParam(required = false) Long businessLineId,
                                                    @RequestParam(defaultValue = "1") long pageNo,
                                                    @RequestParam(defaultValue = "20") long pageSize) {
        return ApiResponse.success(projectDemoService.list(keyword, status, businessLineId, pageNo, pageSize));
    }
}
