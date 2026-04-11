package com.mulin.oa.modules.request.controller;

import com.mulin.oa.common.api.ApiResponse;
import com.mulin.oa.common.api.PageResult;
import com.mulin.oa.modules.request.dto.ExternalSimpleRequestCreateRequest;
import com.mulin.oa.modules.request.dto.InternalPurchaseRequestCreateRequest;
import com.mulin.oa.modules.request.dto.RequestCreateResponse;
import com.mulin.oa.modules.request.dto.RequestDetailDto;
import com.mulin.oa.modules.request.dto.RequestSummaryDto;
import com.mulin.oa.modules.request.service.RequestDemoService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/requests")
public class RequestController {

    private final RequestDemoService requestDemoService;

    public RequestController(RequestDemoService requestDemoService) {
        this.requestDemoService = requestDemoService;
    }

    @GetMapping
    public ApiResponse<PageResult<RequestSummaryDto>> list(@RequestParam(name = "projectId", required = false) Long projectId,
                                                           @RequestParam(name = "requestType", required = false) String requestType,
                                                           @RequestParam(name = "processStatus", required = false) String processStatus,
                                                           @RequestParam(name = "dateStart", required = false) String dateStart,
                                                           @RequestParam(name = "dateEnd", required = false) String dateEnd,
                                                           @RequestParam(name = "applicantType", required = false) String applicantType,
                                                           @RequestParam(name = "keyword", required = false) String keyword,
                                                           @RequestParam(name = "pageNo", defaultValue = "1") long pageNo,
                                                           @RequestParam(name = "pageSize", defaultValue = "20") long pageSize) {
        return ApiResponse.success(requestDemoService.list(
                projectId, requestType, processStatus, dateStart, dateEnd, applicantType, keyword, pageNo, pageSize));
    }

    @GetMapping("/{id}")
    public ApiResponse<RequestDetailDto> detail(@PathVariable("id") Long id) {
        return ApiResponse.success(requestDemoService.detail(id));
    }

    @PostMapping("/external/simple")
    public ApiResponse<RequestCreateResponse> createExternalSimple(@Valid @RequestBody ExternalSimpleRequestCreateRequest request) {
        return ApiResponse.success("submitted", requestDemoService.createExternalSimple(request));
    }

    @PostMapping("/internal/purchase")
    public ApiResponse<RequestCreateResponse> createInternalPurchase(@Valid @RequestBody InternalPurchaseRequestCreateRequest request) {
        return ApiResponse.success("submitted", requestDemoService.createInternalPurchase(request));
    }

    @GetMapping("/dashboard-overview")
    public ApiResponse<Map<String, Object>> dashboardOverview() {
        List<RequestSummaryDto> all = requestDemoService.latest();
        long processingCount = all.stream().filter(item -> "processing".equals(item.getProcessStatus())).count();
        long completedCount = all.stream().filter(item -> "completed".equals(item.getProcessStatus())).count();
        return ApiResponse.success(Map.of(
                "requestCount", all.size(),
                "processingCount", processingCount,
                "completedCount", completedCount
        ));
    }
}
