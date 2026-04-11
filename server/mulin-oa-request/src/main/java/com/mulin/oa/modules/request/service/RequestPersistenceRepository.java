package com.mulin.oa.modules.request.service;

import com.mulin.oa.modules.request.dto.InternalPurchaseRequestCreateRequest;
import com.mulin.oa.modules.request.dto.PurchaseItemCreateRequest;
import com.mulin.oa.modules.request.dto.PurchaseItemDetailDto;
import com.mulin.oa.modules.request.dto.RequestDetailDto;
import com.mulin.oa.modules.request.dto.RequestSummaryDto;
import com.mulin.oa.modules.request.dto.RequestTimelineDto;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class RequestPersistenceRepository {

    private final JdbcTemplate jdbcTemplate;

    public RequestPersistenceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long insertExternalSimple(String requestNo,
                                     String requestType,
                                     LocalDate requestDate,
                                     String demandDesc,
                                     Long applicantUserId,
                                     Long businessLineId,
                                     String currentNodeName,
                                     String title) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO request_form (
                        request_no, request_type, applicant_type, template_id, business_line_id,
                        project_id, customer_id, customer_contact_id, dept_id, applicant_user_id,
                        title, content, request_date, status, current_node_code, current_node_name,
                        current_approver_user_id, budget_control_result, total_amount, remark, created_by, updated_by
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            int index = 1;
            ps.setString(index++, requestNo);
            ps.setString(index++, requestType);
            ps.setString(index++, "external");
            ps.setObject(index++, null);
            ps.setObject(index++, businessLineId);
            ps.setObject(index++, null);
            ps.setObject(index++, null);
            ps.setObject(index++, null);
            ps.setObject(index++, null);
            ps.setLong(index++, applicantUserId);
            ps.setString(index++, title);
            ps.setString(index++, demandDesc);
            ps.setObject(index++, requestDate);
            ps.setString(index++, "processing");
            ps.setString(index++, "handler_accept");
            ps.setString(index++, currentNodeName);
            ps.setObject(index++, null);
            ps.setString(index++, "normal");
            ps.setBigDecimal(index++, BigDecimal.ZERO);
            ps.setString(index++, "external simple request");
            ps.setLong(index++, applicantUserId);
            ps.setLong(index++, applicantUserId);
            return ps;
        }, keyHolder);

        return keyHolder.getKey() == null ? 0L : keyHolder.getKey().longValue();
    }

    public long insertInternalPurchase(String requestNo,
                                       InternalPurchaseRequestCreateRequest request,
                                       Long applicantUserId,
                                       Long businessLineId,
                                       Long deptId,
                                       String title,
                                       BigDecimal purchaseAmount,
                                       BigDecimal finalTotalAmount) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO request_form (
                        request_no, request_type, applicant_type, template_id, business_line_id,
                        project_id, customer_id, customer_contact_id, dept_id, applicant_user_id,
                        title, content, request_date, status, current_node_code, current_node_name,
                        current_approver_user_id, budget_control_result, total_amount, remark, created_by, updated_by
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            int index = 1;
            ps.setString(index++, requestNo);
            ps.setString(index++, "purchase");
            ps.setString(index++, "internal");
            ps.setLong(index++, request.getTemplateId());
            ps.setLong(index++, businessLineId);
            ps.setLong(index++, request.getProjectId());
            ps.setObject(index++, null);
            ps.setObject(index++, null);
            ps.setLong(index++, deptId);
            ps.setLong(index++, applicantUserId);
            ps.setString(index++, title);
            ps.setString(index++, request.getPurchasePurpose());
            ps.setObject(index++, request.getRequestDate());
            ps.setString(index++, "processing");
            ps.setString(index++, "project_manager_approve");
            ps.setString(index++, "项目负责人审批");
            ps.setObject(index++, null);
            ps.setString(index++, "normal");
            ps.setBigDecimal(index++, finalTotalAmount);
            ps.setString(index++, "internal purchase request");
            ps.setLong(index++, applicantUserId);
            ps.setLong(index++, applicantUserId);
            return ps;
        }, keyHolder);

        long requestId = keyHolder.getKey() == null ? 0L : keyHolder.getKey().longValue();
        insertPurchaseExtension(requestId, request, purchaseAmount, finalTotalAmount, applicantUserId);
        insertPurchaseItems(requestId, request.getItems());
        return requestId;
    }

    public List<RequestSummaryDto> findRequests(Long projectId,
                                                String requestType,
                                                String processStatus,
                                                String dateStart,
                                                String dateEnd,
                                                String applicantType,
                                                String keyword) {
        StringBuilder sql = new StringBuilder("""
                SELECT
                    rf.id,
                    rf.request_no,
                    rf.project_id,
                    COALESCE(pi.project_name, CONCAT('项目#', rf.project_id)) AS project_name,
                    rf.request_type,
                    CASE
                        WHEN rf.applicant_type = 'internal' THEN '内部员工'
                        ELSE '外部客户'
                    END AS applicant_name,
                    rf.applicant_type,
                    DATE_FORMAT(rf.request_date, '%Y-%m-%d') AS request_date,
                    CASE
                        WHEN rf.status IN ('completed', 'archived', 'approved') THEN 'completed'
                        ELSE 'processing'
                    END AS process_status,
                    rf.total_amount
                FROM request_form rf
                LEFT JOIN project_info pi ON pi.id = rf.project_id
                WHERE 1 = 1
                """);
        List<Object> args = new ArrayList<>();

        appendCommonFilters(sql, args, projectId, requestType, processStatus, dateStart, dateEnd, applicantType, keyword);
        sql.append(" ORDER BY rf.id DESC");

        return jdbcTemplate.query(sql.toString(), args.toArray(), (rs, rowNum) -> {
            RequestSummaryDto dto = new RequestSummaryDto();
            dto.setId(rs.getLong("id"));
            dto.setRequestNo(rs.getString("request_no"));
            dto.setProjectId(getLongOrNull(rs.getObject("project_id")));
            dto.setProjectName(rs.getString("project_name"));
            dto.setRequestType(rs.getString("request_type"));
            dto.setApplicantName(rs.getString("applicant_name"));
            dto.setApplicantType(rs.getString("applicant_type"));
            dto.setRequestDate(rs.getString("request_date"));
            dto.setProcessStatus(rs.getString("process_status"));
            dto.setTotalAmount(rs.getBigDecimal("total_amount"));
            return dto;
        });
    }

    public RequestDetailDto findRequestDetail(Long id) {
        List<RequestDetailDto> list = jdbcTemplate.query("""
                SELECT
                    rf.id,
                    rf.request_no,
                    rf.request_type,
                    rf.applicant_type,
                    CASE
                        WHEN rf.applicant_type = 'internal' THEN '内部员工'
                        ELSE '外部客户'
                    END AS applicant_name,
                    COALESCE(pi.project_name, CONCAT('项目#', rf.project_id)) AS project_name,
                    DATE_FORMAT(rf.request_date, '%Y-%m-%d') AS request_date,
                    DATE_FORMAT(rf.created_at, '%Y-%m-%d %H:%i:%s') AS created_at,
                    CASE
                        WHEN rf.status IN ('completed', 'archived', 'approved') THEN 'completed'
                        ELSE 'processing'
                    END AS process_status,
                    rf.status,
                    rf.title,
                    rf.content,
                    rf.total_amount,
                    COALESCE(rp.labor_handling_fee, 0) AS labor_handling_fee,
                    COALESCE(rp.other_extra_fee, 0) AS other_extra_fee,
                    rf.current_node_name
                FROM request_form rf
                LEFT JOIN request_purchase rp ON rp.request_id = rf.id
                LEFT JOIN project_info pi ON pi.id = rf.project_id
                WHERE rf.id = ?
                """, (rs, rowNum) -> {
            RequestDetailDto dto = new RequestDetailDto();
            dto.setId(rs.getLong("id"));
            dto.setRequestNo(rs.getString("request_no"));
            dto.setRequestType(rs.getString("request_type"));
            dto.setApplicantType(rs.getString("applicant_type"));
            dto.setApplicantName(rs.getString("applicant_name"));
            dto.setProjectName(rs.getString("project_name"));
            dto.setRequestDate(rs.getString("request_date"));
            dto.setProcessStatus(rs.getString("process_status"));
            dto.setTitle(rs.getString("title"));
            dto.setContent(rs.getString("content"));
            dto.setTotalAmount(rs.getBigDecimal("total_amount"));
            dto.setLaborHandlingFee(rs.getBigDecimal("labor_handling_fee"));
            dto.setOtherExtraFee(rs.getBigDecimal("other_extra_fee"));
            dto.setCurrentNodeName(rs.getString("current_node_name"));
            dto.setItems(findPurchaseItems(id));
            dto.setTimeline(buildTimeline(
                    id,
                    rs.getString("created_at"),
                    rs.getString("request_date"),
                    rs.getString("applicant_name"),
                    rs.getString("current_node_name"),
                    rs.getString("status")));
            return dto;
        }, id);

        return list.isEmpty() ? null : list.get(0);
    }

    private void insertPurchaseExtension(long requestId,
                                         InternalPurchaseRequestCreateRequest request,
                                         BigDecimal purchaseAmount,
                                         BigDecimal finalTotalAmount,
                                         Long applicantUserId) {
        jdbcTemplate.update("""
                INSERT INTO request_purchase (
                    request_id, purchase_scene, receive_address, contact_name, contact_mobile,
                    purchase_purpose, cost_belong_type, purchase_amount, labor_handling_fee,
                    other_extra_fee, final_total_amount, is_compare_required, compare_vendor_count,
                    recommended_vendor_name, budget_amount, budget_balance_amount, is_over_budget,
                    created_by, updated_by
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                requestId,
                "internal_purchase",
                null,
                request.getContactName(),
                request.getContactMobile(),
                request.getPurchasePurpose(),
                "project",
                purchaseAmount,
                request.getLaborHandlingFee(),
                request.getOtherExtraFee(),
                finalTotalAmount,
                0,
                0,
                null,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                0,
                applicantUserId,
                applicantUserId
        );
    }

    private void insertPurchaseItems(long requestId, List<PurchaseItemCreateRequest> items) {
        int sortNo = 1;
        for (PurchaseItemCreateRequest item : items) {
            BigDecimal amount = item.getItemQty().multiply(item.getItemPrice());
            jdbcTemplate.update("""
                    INSERT INTO request_purchase_item (
                        request_id, item_name, item_spec, item_unit, item_qty,
                        item_price, item_amount, remark, sort_no
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    requestId,
                    item.getItemName(),
                    item.getItemSpec(),
                    item.getItemUnit(),
                    item.getItemQty(),
                    item.getItemPrice(),
                    amount,
                    item.getRemark(),
                    sortNo++
            );
        }
    }

    private List<PurchaseItemDetailDto> findPurchaseItems(Long requestId) {
        return jdbcTemplate.query("""
                SELECT item_name, item_spec, item_unit, item_qty, item_price, item_amount, remark
                FROM request_purchase_item
                WHERE request_id = ?
                ORDER BY sort_no ASC, id ASC
                """, (rs, rowNum) -> {
            PurchaseItemDetailDto dto = new PurchaseItemDetailDto();
            dto.setItemName(rs.getString("item_name"));
            dto.setItemSpec(rs.getString("item_spec"));
            dto.setItemUnit(rs.getString("item_unit"));
            dto.setItemQty(rs.getBigDecimal("item_qty"));
            dto.setItemPrice(rs.getBigDecimal("item_price"));
            dto.setItemAmount(rs.getBigDecimal("item_amount"));
            dto.setRemark(rs.getString("remark"));
            return dto;
        }, requestId);
    }

    private List<RequestTimelineDto> buildTimeline(Long requestId,
                                                   String createdAt,
                                                   String requestDate,
                                                   String applicantName,
                                                   String currentNodeName,
                                                   String rawStatus) {
        List<RequestTimelineDto> timeline = new ArrayList<>();
        timeline.add(createTimeline(
                "申请提交",
                "已提交",
                applicantName == null ? "申请人" : applicantName,
                createdAt == null ? requestDate + " 09:00:00" : createdAt,
                "done"
        ));

        timeline.addAll(loadApprovalTimeline(requestId));
        timeline.addAll(loadAddsignTimeline(requestId));
        timeline.addAll(loadCcTimeline(requestId));

        if (timeline.size() == 1 && currentNodeName != null && !currentNodeName.isBlank()) {
            timeline.add(createTimeline(
                    currentNodeName,
                    mapStatusAction(rawStatus),
                    "系统",
                    requestDate + " 10:00:00",
                    mapTimelineStatus(rawStatus)
            ));
        }

        timeline.sort(Comparator.comparing(RequestTimelineDto::getOperateTime));
        return timeline;
    }

    private List<RequestTimelineDto> loadApprovalTimeline(Long requestId) {
        return jdbcTemplate.query("""
                SELECT
                    COALESCE(wtr.node_name, '审批处理') AS node_name,
                    ar.approval_type,
                    ar.approver_user_id,
                    DATE_FORMAT(ar.approved_at, '%Y-%m-%d %H:%i:%s') AS approved_at
                FROM approval_record ar
                LEFT JOIN workflow_task_record wtr ON wtr.id = ar.task_record_id
                WHERE ar.request_id = ?
                ORDER BY ar.approved_at ASC, ar.id ASC
                """, (rs, rowNum) -> createTimeline(
                rs.getString("node_name"),
                mapApprovalAction(rs.getString("approval_type")),
                "用户#" + rs.getLong("approver_user_id"),
                rs.getString("approved_at"),
                mapApprovalStatus(rs.getString("approval_type"))
        ), requestId);
    }

    private List<RequestTimelineDto> loadAddsignTimeline(Long requestId) {
        return jdbcTemplate.query("""
                SELECT
                    addsign_user_id,
                    status,
                    DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS created_at
                FROM approval_addsign_record
                WHERE request_id = ?
                ORDER BY created_at ASC, id ASC
                """, (rs, rowNum) -> createTimeline(
                "加签处理",
                "发起加签",
                "用户#" + rs.getLong("addsign_user_id"),
                rs.getString("created_at"),
                "processing".equals(rs.getString("status")) ? "processing" : "done"
        ), requestId);
    }

    private List<RequestTimelineDto> loadCcTimeline(Long requestId) {
        return jdbcTemplate.query("""
                SELECT
                    cc_user_id,
                    cc_from_user_id,
                    DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS created_at
                FROM approval_cc_record
                WHERE request_id = ?
                ORDER BY created_at ASC, id ASC
                """, (rs, rowNum) -> createTimeline(
                "抄送通知",
                "已抄送",
                "用户#" + rs.getLong("cc_from_user_id") + " -> 用户#" + rs.getLong("cc_user_id"),
                rs.getString("created_at"),
                "done"
        ), requestId);
    }

    private RequestTimelineDto createTimeline(String nodeName,
                                              String actionText,
                                              String operatorName,
                                              String operateTime,
                                              String status) {
        RequestTimelineDto timeline = new RequestTimelineDto();
        timeline.setNodeName(nodeName);
        timeline.setActionText(actionText);
        timeline.setOperatorName(operatorName);
        timeline.setOperateTime(operateTime);
        timeline.setStatus(status);
        return timeline;
    }

    private String mapApprovalAction(String approvalType) {
        return switch (approvalType) {
            case "agree" -> "已同意";
            case "reject" -> "已驳回";
            case "return" -> "已退回";
            default -> "已处理";
        };
    }

    private String mapApprovalStatus(String approvalType) {
        return switch (approvalType) {
            case "reject", "return" -> "warning";
            default -> "done";
        };
    }

    private String mapStatusAction(String rawStatus) {
        return switch (rawStatus) {
            case "completed", "approved" -> "已完成";
            case "rejected" -> "已驳回";
            case "returned" -> "已退回";
            default -> "处理中";
        };
    }

    private String mapTimelineStatus(String rawStatus) {
        return switch (rawStatus) {
            case "completed", "approved" -> "done";
            case "rejected", "returned" -> "warning";
            default -> "processing";
        };
    }

    private void appendCommonFilters(StringBuilder sql,
                                     List<Object> args,
                                     Long projectId,
                                     String requestType,
                                     String processStatus,
                                     String dateStart,
                                     String dateEnd,
                                     String applicantType,
                                     String keyword) {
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
        }
        if (dateStart != null && !dateStart.isBlank()) {
            sql.append(" AND rf.request_date >= ?");
            args.add(LocalDate.parse(dateStart));
        }
        if (dateEnd != null && !dateEnd.isBlank()) {
            sql.append(" AND rf.request_date <= ?");
            args.add(LocalDate.parse(dateEnd));
        }
        if (applicantType != null && !applicantType.isBlank()) {
            sql.append(" AND rf.applicant_type = ?");
            args.add(applicantType);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (LOWER(rf.request_no) LIKE ? OR LOWER(rf.title) LIKE ? OR LOWER(COALESCE(pi.project_name, '')) LIKE ?)");
            String value = "%" + keyword.toLowerCase(Locale.ROOT) + "%";
            args.add(value);
            args.add(value);
            args.add(value);
        }
    }

    private Long getLongOrNull(Object value) {
        return value == null ? null : ((Number) value).longValue();
    }
}
