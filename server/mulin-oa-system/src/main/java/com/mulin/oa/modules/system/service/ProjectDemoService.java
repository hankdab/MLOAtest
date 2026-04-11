package com.mulin.oa.modules.system.service;

import com.mulin.oa.common.api.PageResult;
import com.mulin.oa.modules.system.dto.ProjectDto;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ProjectDemoService {

    private final List<ProjectDto> projects = List.of(
            ProjectDto.builder().id(1L).projectCode("PRJ001").projectName("城市更新项目").businessLineId(1L).businessLineName("工程采购条线").managerName("陈建国").budgetAmount(new BigDecimal("500000.00")).usedBudgetAmount(new BigDecimal("186000.00")).status("processing").build(),
            ProjectDto.builder().id(2L).projectCode("PRJ002").projectName("机电维修项目").businessLineId(2L).businessLineName("维修服务条线").managerName("王立峰").budgetAmount(new BigDecimal("220000.00")).usedBudgetAmount(new BigDecimal("92000.00")).status("processing").build(),
            ProjectDto.builder().id(3L).projectCode("PRJ003").projectName("新园区部署项目").businessLineId(3L).businessLineName("项目实施条线").managerName("李海涛").budgetAmount(new BigDecimal("1000000.00")).usedBudgetAmount(new BigDecimal("635000.00")).status("completed").build()
    );

    public PageResult<ProjectDto> list(String keyword, String status, Long businessLineId, long pageNo, long pageSize) {
        String normalizedKeyword = keyword == null ? "" : keyword.toLowerCase(Locale.ROOT);
        List<ProjectDto> filtered = projects.stream()
                .filter(item -> normalizedKeyword.isBlank()
                        || item.getProjectName().toLowerCase(Locale.ROOT).contains(normalizedKeyword)
                        || item.getProjectCode().toLowerCase(Locale.ROOT).contains(normalizedKeyword))
                .filter(item -> status == null || status.isBlank() || item.getStatus().equalsIgnoreCase(status))
                .filter(item -> businessLineId == null || businessLineId.equals(item.getBusinessLineId()))
                .collect(Collectors.toList());

        return PageResult.<ProjectDto>builder()
                .list(filtered)
                .total(filtered.size())
                .pageNo(pageNo)
                .pageSize(pageSize)
                .build();
    }
}
