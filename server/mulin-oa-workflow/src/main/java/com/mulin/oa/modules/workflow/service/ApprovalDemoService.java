package com.mulin.oa.modules.workflow.service;

import com.mulin.oa.common.api.PageResult;
import com.mulin.oa.modules.workflow.dto.ApprovalSummaryDto;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class ApprovalDemoService {

    private final JdbcTemplate jdbcTemplate;
    private final List<ApprovalSummaryDto> approvals = List.of(
            createSummary(1L, 1L, "CG20260410001", "城市更新项目", "purchase", "项目负责人审批", "processing", "2026-04-10"),
            createSummary(3L, 3L, "XM20260408003", "新园区部署项目", "project", "分管领导审批", "processing", "2026-04-08")
    );

    public ApprovalDemoService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public PageResult<ApprovalSummaryDto> todo(Long projectId,
                                               String requestType,
                                               String processStatus,
                                               String dateStart,
                                               String dateEnd,
                                               long pageNo,
                                               long pageSize) {
        List<ApprovalSummaryDto> persisted = findFromDb(projectId, requestType, processStatus, dateStart, dateEnd);
        if (!persisted.isEmpty()) {
            return PageResult.<ApprovalSummaryDto>builder()
                    .list(persisted)
                    .total(persisted.size())
                    .pageNo(pageNo)
                    .pageSize(pageSize)
                    .build();
        }

        LocalDate start = parseDate(dateStart);
        LocalDate end = parseDate(dateEnd);
        List<ApprovalSummaryDto> filtered = approvals.stream()
                .filter(item -> projectId == null || projectId.equals(item.getProjectId()))
                .filter(item -> requestType == null || requestType.isBlank() || requestType.equalsIgnoreCase(item.getRequestType()))
                .filter(item -> processStatus == null || processStatus.isBlank() || processStatus.equalsIgnoreCase(item.getProcessStatus()))
                .filter(item -> inRange(LocalDate.parse(item.getRequestDate()), start, end))
                .collect(Collectors.toList());

        return PageResult.<ApprovalSummaryDto>builder()
                .list(filtered)
                .total(filtered.size())
                .pageNo(pageNo)
                .pageSize(pageSize)
                .build();
    }

    private List<ApprovalSummaryDto> findFromDb(Long projectId,
                                                String requestType,
                                                String processStatus,
                                                String dateStart,
                                                String dateEnd) {
        StringBuilder sql = new StringBuilder("""
                SELECT
                    rf.id AS request_id,
                    rf.project_id,
                    rf.request_no,
                    COALESCE(pi.project_name, CONCAT('项目#', rf.project_id)) AS project_name,
                    rf.request_type,
                    rf.current_node_name,
                    CASE
                        WHEN rf.status IN ('completed', 'archived', 'approved') THEN 'completed'
                        ELSE 'processing'
                    END AS process_status,
                    DATE_FORMAT(rf.request_date, '%Y-%m-%d') AS request_date
                FROM request_form rf
                LEFT JOIN project_info pi ON pi.id = rf.project_id
                WHERE rf.status NOT IN ('draft')
                """);
        List<Object> args = new ArrayList<>();

        if (projectId != null) {
            sql.append(" AND rf.project_id = ?");
            args.add(projectId);
        }
        if (requestType != null && !requestType.isBlank()) {
            sql.append(" AND rf.request_type = ?");
            args.add(requestType);
        }
        if (processStatus != null && !processStatus.isBlank()) {
            if ("completed".equalsIgnoreCase(processStatus)) {
                sql.append(" AND rf.status IN ('completed', 'archived', 'approved')");
            } else if ("processing".equalsIgnoreCase(processStatus)) {
                sql.append(" AND rf.status NOT IN ('completed', 'archived', 'approved', 'rejected', 'returned')");
            }
        } else {
            sql.append(" AND rf.status NOT IN ('completed', 'archived', 'approved', 'rejected', 'returned')");
        }
        if (dateStart != null && !dateStart.isBlank()) {
            sql.append(" AND rf.request_date >= ?");
            args.add(LocalDate.parse(dateStart));
        }
        if (dateEnd != null && !dateEnd.isBlank()) {
            sql.append(" AND rf.request_date <= ?");
            args.add(LocalDate.parse(dateEnd));
        }
        sql.append(" ORDER BY rf.id DESC");

        return jdbcTemplate.query(sql.toString(), args.toArray(), (rs, rowNum) -> {
            ApprovalSummaryDto dto = new ApprovalSummaryDto();
            dto.setRequestId(rs.getLong("request_id"));
            dto.setProjectId(rs.getObject("project_id") == null ? null : rs.getLong("project_id"));
            dto.setRequestNo(rs.getString("request_no"));
            dto.setProjectName(rs.getString("project_name"));
            dto.setRequestType(rs.getString("request_type"));
            dto.setCurrentNodeName(rs.getString("current_node_name"));
            dto.setProcessStatus(rs.getString("process_status"));
            dto.setRequestDate(rs.getString("request_date"));
            return dto;
        });
    }

    private static ApprovalSummaryDto createSummary(Long requestId,
                                                    Long projectId,
                                                    String requestNo,
                                                    String projectName,
                                                    String requestType,
                                                    String currentNodeName,
                                                    String processStatus,
                                                    String requestDate) {
        ApprovalSummaryDto dto = new ApprovalSummaryDto();
        dto.setRequestId(requestId);
        dto.setProjectId(projectId);
        dto.setRequestNo(requestNo);
        dto.setProjectName(projectName);
        dto.setRequestType(requestType);
        dto.setCurrentNodeName(currentNodeName);
        dto.setProcessStatus(processStatus);
        dto.setRequestDate(requestDate);
        return dto;
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDate.parse(value);
    }

    private boolean inRange(LocalDate target, LocalDate start, LocalDate end) {
        boolean afterStart = start == null || !target.isBefore(start);
        boolean beforeEnd = end == null || !target.isAfter(end);
        return afterStart && beforeEnd;
    }
}
