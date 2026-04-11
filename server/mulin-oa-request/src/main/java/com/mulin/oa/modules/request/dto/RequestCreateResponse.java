package com.mulin.oa.modules.request.dto;

public class RequestCreateResponse {

    private Long id;
    private String requestNo;
    private String processStatus;
    private String businessLineName;
    private String currentNodeName;

    public RequestCreateResponse() {
    }

    public RequestCreateResponse(Long id,
                                 String requestNo,
                                 String processStatus,
                                 String businessLineName,
                                 String currentNodeName) {
        this.id = id;
        this.requestNo = requestNo;
        this.processStatus = processStatus;
        this.businessLineName = businessLineName;
        this.currentNodeName = currentNodeName;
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

    public String getProcessStatus() {
        return processStatus;
    }

    public void setProcessStatus(String processStatus) {
        this.processStatus = processStatus;
    }

    public String getBusinessLineName() {
        return businessLineName;
    }

    public void setBusinessLineName(String businessLineName) {
        this.businessLineName = businessLineName;
    }

    public String getCurrentNodeName() {
        return currentNodeName;
    }

    public void setCurrentNodeName(String currentNodeName) {
        this.currentNodeName = currentNodeName;
    }
}
