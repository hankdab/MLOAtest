package com.mulin.oa.modules.system.service;

import com.mulin.oa.common.api.PageResult;
import com.mulin.oa.modules.system.dto.CustomerDto;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class CustomerDemoService {

    private final List<CustomerDto> customers = List.of(
            CustomerDto.builder().id(1L).customerCode("CUS001").customerName("木林建设集团").customerType("企业客户").industryType("工程建设").status("enabled").build(),
            CustomerDto.builder().id(2L).customerCode("CUS002").customerName("新城运营中心").customerType("政府客户").industryType("园区运营").status("enabled").build(),
            CustomerDto.builder().id(3L).customerCode("CUS003").customerName("安信物业服务").customerType("合作单位").industryType("物业管理").status("enabled").build()
    );

    public PageResult<CustomerDto> list(String keyword, String status, long pageNo, long pageSize) {
        String normalizedKeyword = keyword == null ? "" : keyword.toLowerCase(Locale.ROOT);
        List<CustomerDto> filtered = customers.stream()
                .filter(item -> normalizedKeyword.isBlank()
                        || item.getCustomerName().toLowerCase(Locale.ROOT).contains(normalizedKeyword)
                        || item.getCustomerCode().toLowerCase(Locale.ROOT).contains(normalizedKeyword))
                .filter(item -> status == null || status.isBlank() || item.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());

        return PageResult.<CustomerDto>builder()
                .list(filtered)
                .total(filtered.size())
                .pageNo(pageNo)
                .pageSize(pageSize)
                .build();
    }
}
