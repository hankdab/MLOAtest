package com.mulin.oa.modules.system.controller;

import com.mulin.oa.common.api.ApiResponse;
import com.mulin.oa.common.api.PageResult;
import com.mulin.oa.modules.system.dto.CustomerDto;
import com.mulin.oa.modules.system.service.CustomerDemoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerDemoService customerDemoService;

    public CustomerController(CustomerDemoService customerDemoService) {
        this.customerDemoService = customerDemoService;
    }

    @GetMapping
    public ApiResponse<PageResult<CustomerDto>> list(@RequestParam(required = false) String keyword,
                                                     @RequestParam(required = false) String status,
                                                     @RequestParam(defaultValue = "1") long pageNo,
                                                     @RequestParam(defaultValue = "20") long pageSize) {
        return ApiResponse.success(customerDemoService.list(keyword, status, pageNo, pageSize));
    }
}
