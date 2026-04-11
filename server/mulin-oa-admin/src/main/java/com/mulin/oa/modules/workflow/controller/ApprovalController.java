package com.mulin.oa.modules.workflow.controller;

import com.mulin.oa.common.api.ApiResponse;
import com.mulin.oa.common.api.PageResult;
import com.mulin.oa.modules.workflow.dto.ApprovalActionRequest;
import com.mulin.oa.modules.workflow.dto.ApprovalActionResponse;
import com.mulin.oa.modules.workflow.dto.ApprovalAddsignRequest;
import com.mulin.oa.modules.workflow.dto.ApprovalCcRequest;
import com.mulin.oa.modules.workflow.dto.ApprovalSummaryDto;
import com.mulin.oa.modules.workflow.service.ApprovalActionDemoService;
import com.mulin.oa.modules.workflow.service.ApprovalDemoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    private final ApprovalDemoService approvalDemoService;
    private final ApprovalActionDemoService approvalActionDemoService;

    public ApprovalController(ApprovalDemoService approvalDemoService,
                              ApprovalActionDemoService approvalActionDemoService) {
        this.approvalDemoService = approvalDemoService;
        this.approvalActionDemoService = approvalActionDemoService;
    }

    @GetMapping("/todo")
    public ApiResponse<PageResult<ApprovalSummaryDto>> todo(@RequestParam(name = "projectId", required = false) Long projectId,
                                                            @RequestParam(name = "requestType", required = false) String requestType,
                                                            @RequestParam(name = "processStatus", required = false) String processStatus,
                                                            @RequestParam(name = "dateStart", required = false) String dateStart,
                                                            @RequestParam(name = "dateEnd", required = false) String dateEnd,
                                                            @RequestParam(name = "pageNo", defaultValue = "1") long pageNo,
                                                            @RequestParam(name = "pageSize", defaultValue = "20") long pageSize) {
        return ApiResponse.success(approvalDemoService.todo(
                projectId, requestType, processStatus, dateStart, dateEnd, pageNo, pageSize));
    }

    @PostMapping("/{requestId}/agree")
    public ApiResponse<ApprovalActionResponse> agree(@PathVariable("requestId") Long requestId,
                                                     @Valid @RequestBody ApprovalActionRequest request) {
        return ApiResponse.success(approvalActionDemoService.agree(requestId, request));
    }

    @PostMapping("/{requestId}/reject")
    public ApiResponse<ApprovalActionResponse> reject(@PathVariable("requestId") Long requestId,
                                                      @Valid @RequestBody ApprovalActionRequest request) {
        return ApiResponse.success(approvalActionDemoService.reject(requestId, request));
    }

    @PostMapping("/{requestId}/return")
    public ApiResponse<ApprovalActionResponse> returnBack(@PathVariable("requestId") Long requestId,
                                                          @Valid @RequestBody ApprovalActionRequest request) {
        return ApiResponse.success(approvalActionDemoService.returnBack(requestId, request));
    }

    @PostMapping("/{requestId}/addsign")
    public ApiResponse<ApprovalActionResponse> addsign(@PathVariable("requestId") Long requestId,
                                                       @Valid @RequestBody ApprovalAddsignRequest request) {
        return ApiResponse.success(approvalActionDemoService.addsign(requestId, request));
    }

    @PostMapping("/{requestId}/cc")
    public ApiResponse<ApprovalActionResponse> cc(@PathVariable("requestId") Long requestId,
                                                  @Valid @RequestBody ApprovalCcRequest request) {
        return ApiResponse.success(approvalActionDemoService.cc(requestId, request));
    }
}
