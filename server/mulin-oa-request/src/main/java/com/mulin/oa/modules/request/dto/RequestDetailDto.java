package com.mulin.oa.modules.request.dto;

import java.math.BigDecimal;
import java.util.List;
public class RequestDetailDto {

    private Long id;
    private String requestNo;
    private String requestType;
    private String applicantType;
    private String applicantName;
    private String projectName;
    private String requestDate;
    private String processStatus;
    private String title;
    private String content;
    private BigDecimal totalAmount;
    private BigDecimal laborHandlingFee;
    private BigDecimal otherExtraFee;
    private String currentNodeName;
    private List<PurchaseItemDetailDto> items;
    private List<RequestTimelineDto> timeline;

    public RequestDetailDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRequestNo() {
        return requestNo;
    }

    public void setRequestNo(String requestNo) {
        this.requestNo = requestNo;
    }

    public String getRequestType() {
        return requestType;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public String getApplicantType() {
        return applicantType;
    }

    public void setApplicantType(String applicantType) {
        this.applicantType = applicantType;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public void setApplicantName(String applicantName) {
        this.applicantName = applicantName;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(String requestDate) {
        this.requestDate = requestDate;
    }

    public String getProcessStatus() {
        return processStatus;
    }

    public void setProcessStatus(String processStatus) {
        this.processStatus = processStatus;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getLaborHandlingFee() {
        return laborHandlingFee;
    }

    public void setLaborHandlingFee(BigDecimal laborHandlingFee) {
        this.laborHandlingFee = laborHandlingFee;
    }

    public BigDecimal getOtherExtraFee() {
        return otherExtraFee;
    }

    public void setOtherExtraFee(BigDecimal otherExtraFee) {
        this.otherExtraFee = otherExtraFee;
    }

    public String getCurrentNodeName() {
        return currentNodeName;
    }

    public void setCurrentNodeName(String currentNodeName) {
        this.currentNodeName = currentNodeName;
    }

    public List<PurchaseItemDetailDto> getItems() {
        return items;
    }

    public void setItems(List<PurchaseItemDetailDto> items) {
        this.items = items;
    }

    public List<RequestTimelineDto> getTimeline() {
        return timeline;
    }

    public void setTimeline(List<RequestTimelineDto> timeline) {
        this.timeline = timeline;
    }
}
