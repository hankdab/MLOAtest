package com.mulin.oa.modules.workflow.service;

import com.mulin.oa.modules.workflow.dto.ApprovalActionRequest;
import com.mulin.oa.modules.workflow.dto.ApprovalActionResponse;
import com.mulin.oa.modules.workflow.dto.ApprovalAddsignRequest;
import com.mulin.oa.modules.workflow.dto.ApprovalCcRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApprovalActionDemoService {

    private final ApprovalPersistenceRepository approvalPersistenceRepository;

    public ApprovalActionDemoService(ApprovalPersistenceRepository approvalPersistenceRepository) {
        this.approvalPersistenceRepository = approvalPersistenceRepository;
    }

    @Transactional
    public ApprovalActionResponse agree(Long requestId, ApprovalActionRequest request) {
        return approvalPersistenceRepository.agree(requestId, request.getComment(), request.getSignatureFileId());
    }

    @Transactional
    public ApprovalActionResponse reject(Long requestId, ApprovalActionRequest request) {
        return approvalPersistenceRepository.reject(requestId, request.getComment(), request.getSignatureFileId());
    }

    @Transactional
    public ApprovalActionResponse returnBack(Long requestId, ApprovalActionRequest request) {
        return approvalPersistenceRepository.returnBack(requestId, request.getComment(), request.getSignatureFileId());
    }

    @Transactional
    public ApprovalActionResponse addsign(Long requestId, ApprovalAddsignRequest request) {
        return approvalPersistenceRepository.addsign(requestId, request.getTargetUserId(), request.getComment());
    }

    @Transactional
    public ApprovalActionResponse cc(Long requestId, ApprovalCcRequest request) {
        return approvalPersistenceRepository.cc(requestId, request.getTargetUserIds(), request.getComment());
    }
}
