package com.mulin.oa.modules.workflow.service;

import com.mulin.oa.modules.workflow.dto.ApprovalActionResponse;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class ApprovalPersistenceRepository {

    private static final Long DEFAULT_OPERATOR_ID = 1L;

    private final JdbcTemplate jdbcTemplate;

    public ApprovalPersistenceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public ApprovalActionResponse agree(Long requestId, String comment, Long signatureFileId) {
        RequestWorkflowState current = getRequestWorkflowState(requestId);
        long taskRecordId = ensureCurrentTaskRecord(current);
        insertApprovalRecord(requestId, taskRecordId, "agree", DEFAULT_OPERATOR_ID, comment, signatureFileId);
        completeTask(taskRecordId, "completed");

        WorkflowTransition next = nextTransition(current.currentNodeCode());
        updateRequestState(requestId, next.status(), next.nodeCode(), next.nodeName());
        if ("processing".equals(next.status())) {
            createTaskRecord(requestId, next.nodeCode(), next.nodeName(), "processing");
        }

        return buildResponse(requestId, "agree", next.status(), next.nodeName());
    }

    public ApprovalActionResponse reject(Long requestId, String comment, Long signatureFileId) {
        RequestWorkflowState current = getRequestWorkflowState(requestId);
        long taskRecordId = ensureCurrentTaskRecord(current);
        insertApprovalRecord(requestId, taskRecordId, "reject", DEFAULT_OPERATOR_ID, comment, signatureFileId);
        completeTask(taskRecordId, "rejected");
        updateRequestState(requestId, "rejected", "rejected", "已驳回");
        return buildResponse(requestId, "reject", "rejected", "已驳回");
    }

    public ApprovalActionResponse returnBack(Long requestId, String comment, Long signatureFileId) {
        RequestWorkflowState current = getRequestWorkflowState(requestId);
        long taskRecordId = ensureCurrentTaskRecord(current);
        insertApprovalRecord(requestId, taskRecordId, "return", DEFAULT_OPERATOR_ID, comment, signatureFileId);
        completeTask(taskRecordId, "returned");
        updateRequestState(requestId, "returned", "applicant_update", "申请人修改");
        return buildResponse(requestId, "return", "returned", "申请人修改");
    }

    public ApprovalActionResponse addsign(Long requestId, Long targetUserId, String comment) {
        RequestWorkflowState current = getRequestWorkflowState(requestId);
        long taskRecordId = ensureCurrentTaskRecord(current);
        jdbcTemplate.update("""
                INSERT INTO approval_addsign_record (
                    request_id, origin_task_record_id, addsign_user_id, addsign_type, status
                ) VALUES (?, ?, ?, ?, ?)
                """,
                requestId,
                taskRecordId,
                targetUserId,
                "before",
                "processing"
        );
        return buildResponse(requestId, "addsign", current.status(), current.currentNodeName());
    }

    public ApprovalActionResponse cc(Long requestId, List<Long> targetUserIds, String comment) {
        for (Long targetUserId : targetUserIds) {
            jdbcTemplate.update("""
                    INSERT INTO approval_cc_record (
                        request_id, cc_user_id, cc_from_user_id, cc_reason, read_status
                    ) VALUES (?, ?, ?, ?, ?)
                    """,
                    requestId,
                    targetUserId,
                    DEFAULT_OPERATOR_ID,
                    comment,
                    0
            );
        }
        RequestWorkflowState current = getRequestWorkflowState(requestId);
        return buildResponse(requestId, "cc", current.status(), current.currentNodeName());
    }

    private RequestWorkflowState getRequestWorkflowState(Long requestId) {
        List<RequestWorkflowState> states = jdbcTemplate.query("""
                SELECT id, status, current_node_code, current_node_name
                FROM request_form
                WHERE id = ?
                """, (rs, rowNum) -> new RequestWorkflowState(
                rs.getLong("id"),
                rs.getString("status"),
                rs.getString("current_node_code"),
                rs.getString("current_node_name")), requestId);
        if (states.isEmpty()) {
            throw new IllegalArgumentException("request not found: " + requestId);
        }
        return states.get(0);
    }

    private long ensureCurrentTaskRecord(RequestWorkflowState current) {
        List<Long> taskIds = jdbcTemplate.query("""
                SELECT id
                FROM workflow_task_record
                WHERE request_id = ?
                  AND task_status = 'processing'
                ORDER BY id DESC
                LIMIT 1
                """, (rs, rowNum) -> rs.getLong("id"), current.requestId());
        if (!taskIds.isEmpty()) {
            return taskIds.get(0);
        }
        return createTaskRecord(current.requestId(), current.currentNodeCode(), current.currentNodeName(), "processing");
    }

    private long createTaskRecord(Long requestId, String nodeCode, String nodeName, String taskStatus) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO workflow_task_record (
                        request_id, process_instance_id, task_id, node_code, node_name,
                        assignee_user_id, task_status, received_at
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, NOW())
                    """, Statement.RETURN_GENERATED_KEYS);
            String requestPart = String.valueOf(requestId);
            String taskSuffix = UUID.randomUUID().toString().replace("-", "");
            ps.setLong(1, requestId);
            ps.setString(2, "demo-process-" + requestPart);
            ps.setString(3, "task-" + requestPart + "-" + taskSuffix);
            ps.setString(4, nodeCode == null ? "pending" : nodeCode);
            ps.setString(5, nodeName == null ? "处理中" : nodeName);
            ps.setObject(6, DEFAULT_OPERATOR_ID);
            ps.setString(7, taskStatus);
            return ps;
        }, keyHolder);
        return keyHolder.getKey() == null ? 0L : keyHolder.getKey().longValue();
    }

    private void insertApprovalRecord(Long requestId,
                                      Long taskRecordId,
                                      String approvalType,
                                      Long approverUserId,
                                      String comment,
                                      Long signatureFileId) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO approval_record (
                        request_id, task_record_id, approval_type, approver_user_id, approval_comment, signature_file_id
                    ) VALUES (?, ?, ?, ?, ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, requestId);
            ps.setLong(2, taskRecordId);
            ps.setString(3, approvalType);
            ps.setLong(4, approverUserId);
            ps.setString(5, comment);
            ps.setObject(6, signatureFileId);
            return ps;
        }, keyHolder);

        if (signatureFileId != null && keyHolder.getKey() != null) {
            jdbcTemplate.update("""
                    UPDATE signature_file
                    SET approval_record_id = ?
                    WHERE id = ?
                    """,
                    keyHolder.getKey().longValue(),
                    signatureFileId
            );
        }
    }

    private void completeTask(Long taskRecordId, String taskStatus) {
        jdbcTemplate.update("""
                UPDATE workflow_task_record
                SET task_status = ?, completed_at = NOW()
                WHERE id = ?
                """,
                taskStatus,
                taskRecordId
        );
    }

    private void updateRequestState(Long requestId, String status, String nodeCode, String nodeName) {
        jdbcTemplate.update("""
                UPDATE request_form
                SET status = ?, current_node_code = ?, current_node_name = ?, updated_at = NOW(), updated_by = ?
                WHERE id = ?
                """,
                status,
                nodeCode,
                nodeName,
                DEFAULT_OPERATOR_ID,
                requestId
        );
    }

    private WorkflowTransition nextTransition(String currentNodeCode) {
        if ("handler_accept".equals(currentNodeCode)) {
            return new WorkflowTransition("processing", "project_manager_approve", "项目负责人审批");
        }
        if ("project_manager_approve".equals(currentNodeCode)) {
            return new WorkflowTransition("processing", "manager_approve", "分管领导审批");
        }
        if ("manager_approve".equals(currentNodeCode)) {
            return new WorkflowTransition("processing", "execution", "执行中");
        }
        return new WorkflowTransition("completed", "completed", "已完成");
    }

    private ApprovalActionResponse buildResponse(Long requestId, String action, String processStatus, String currentNodeName) {
        ApprovalActionResponse response = new ApprovalActionResponse();
        response.setRequestId(requestId);
        response.setAction(action);
        response.setProcessStatus(processStatus);
        response.setCurrentNodeName(currentNodeName);
        return response;
    }

    private record WorkflowTransition(String status, String nodeCode, String nodeName) {
    }

    private record RequestWorkflowState(Long requestId, String status, String currentNodeCode, String currentNodeName) {
    }
}
