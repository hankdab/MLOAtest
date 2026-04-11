package com.mulin.oa.modules.request.service;

import com.mulin.oa.common.api.PageResult;
import com.mulin.oa.modules.request.dto.ExternalSimpleRequestCreateRequest;
import com.mulin.oa.modules.request.dto.InternalPurchaseRequestCreateRequest;
import com.mulin.oa.modules.request.dto.PurchaseItemDetailDto;
import com.mulin.oa.modules.request.dto.RequestCreateResponse;
import com.mulin.oa.modules.request.dto.RequestDetailDto;
import com.mulin.oa.modules.request.dto.RequestSummaryDto;
import com.mulin.oa.modules.request.dto.RequestTimelineDto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RequestDemoService {

    private static final Long INTERNAL_APPLICANT_ID = 1L;
    private static final Long EXTERNAL_APPLICANT_ID = 900001L;
    private static final Long DEFAULT_BUSINESS_LINE_ID = 1L;
    private static final Long DEFAULT_DEPT_ID = 1L;

    private final RequestPersistenceRepository requestPersistenceRepository;
    private final List<RequestSummaryDto> requests = List.of(
            createSummary(1L, "CG20260410001", 1L, "城市更新项目", "purchase", "周颖", "internal", "2026-04-10", "processing", new BigDecimal("28600.00")),
            createSummary(2L, "WX20260409002", 2L, "机电维修项目", "repair", "新城运营中心", "external", "2026-04-09", "completed", new BigDecimal("6400.00")),
            createSummary(3L, "XM20260408003", 3L, "新园区部署项目", "project", "木林建设集团", "external", "2026-04-08", "processing", new BigDecimal("120000.00"))
    );

    public RequestDemoService(RequestPersistenceRepository requestPersistenceRepository) {
        this.requestPersistenceRepository = requestPersistenceRepository;
    }

    public PageResult<RequestSummaryDto> list(Long projectId,
                                              String requestType,
                                              String processStatus,
                                              String dateStart,
                                              String dateEnd,
                                              String applicantType,
                                              String keyword,
                                              long pageNo,
                                              long pageSize) {
        List<RequestSummaryDto> persisted = requestPersistenceRepository.findRequests(
                projectId, requestType, processStatus, dateStart, dateEnd, applicantType, keyword);
        if (!persisted.isEmpty()) {
            return PageResult.<RequestSummaryDto>builder()
                    .list(persisted)
                    .total(persisted.size())
                    .pageNo(pageNo)
                    .pageSize(pageSize)
                    .build();
        }

        String normalizedKeyword = keyword == null ? "" : keyword.toLowerCase(Locale.ROOT);
        LocalDate start = parseDate(dateStart);
        LocalDate end = parseDate(dateEnd);

        List<RequestSummaryDto> filtered = requests.stream()
                .filter(item -> projectId == null || projectId.equals(item.getProjectId()))
                .filter(item -> requestType == null || requestType.isBlank() || requestType.equalsIgnoreCase(item.getRequestType()))
                .filter(item -> processStatus == null || processStatus.isBlank() || processStatus.equalsIgnoreCase(item.getProcessStatus()))
                .filter(item -> applicantType == null || applicantType.isBlank() || applicantType.equalsIgnoreCase(item.getApplicantType()))
                .filter(item -> normalizedKeyword.isBlank()
                        || item.getProjectName().toLowerCase(Locale.ROOT).contains(normalizedKeyword)
                        || item.getRequestNo().toLowerCase(Locale.ROOT).contains(normalizedKeyword)
                        || item.getApplicantName().toLowerCase(Locale.ROOT).contains(normalizedKeyword))
                .filter(item -> inRange(LocalDate.parse(item.getRequestDate()), start, end))
                .collect(Collectors.toList());

        return PageResult.<RequestSummaryDto>builder()
                .list(filtered)
                .total(filtered.size())
                .pageNo(pageNo)
                .pageSize(pageSize)
                .build();
    }

    public List<RequestSummaryDto> latest() {
        List<RequestSummaryDto> persisted = requestPersistenceRepository.findRequests(
                null, null, null, null, null, null, null);
        return persisted.isEmpty() ? requests : persisted;
    }

    @Transactional
    public RequestCreateResponse createExternalSimple(ExternalSimpleRequestCreateRequest request) {
        String businessLineName = switch (request.getRequestType()) {
            case "repair" -> "维修服务条线";
            case "project" -> "项目实施条线";
            default -> "工程采购条线";
        };
        Long businessLineId = switch (request.getRequestType()) {
            case "repair" -> 2L;
            case "project" -> 3L;
            default -> 1L;
        };
        String requestNo = "EXT" + request.getRequestDate().format(DateTimeFormatter.BASIC_ISO_DATE)
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmss"));
        long requestId = requestPersistenceRepository.insertExternalSimple(
                requestNo,
                request.getRequestType(),
                request.getRequestDate(),
                request.getDemandDesc(),
                EXTERNAL_APPLICANT_ID,
                businessLineId,
                "经办员受理",
                "外部简报-" + request.getRequestType()
        );

        return new RequestCreateResponse(
                requestId,
                requestNo,
                "processing",
                businessLineName,
                "经办员受理"
        );
    }

    @Transactional
    public RequestCreateResponse createInternalPurchase(InternalPurchaseRequestCreateRequest request) {
        BigDecimal purchaseAmount = request.getItems().stream()
                .map(item -> item.getItemQty().multiply(item.getItemPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal finalTotalAmount = purchaseAmount
                .add(request.getLaborHandlingFee())
                .add(request.getOtherExtraFee());
        String requestNo = "CG" + request.getRequestDate().format(DateTimeFormatter.BASIC_ISO_DATE)
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmss"));
        long requestId = requestPersistenceRepository.insertInternalPurchase(
                requestNo,
                request,
                INTERNAL_APPLICANT_ID,
                DEFAULT_BUSINESS_LINE_ID,
                DEFAULT_DEPT_ID,
                "内部采购申请",
                purchaseAmount,
                finalTotalAmount
        );

        return new RequestCreateResponse(
                requestId,
                requestNo,
                "processing",
                "工程采购条线",
                "项目负责人审批"
        );
    }

    public RequestDetailDto detail(Long id) {
        RequestDetailDto persisted = requestPersistenceRepository.findRequestDetail(id);
        if (persisted != null) {
            return persisted;
        }

        if (id != null && id == 1L) {
            RequestDetailDto detail = new RequestDetailDto();
            detail.setId(1L);
            detail.setRequestNo("CG20260410001");
            detail.setRequestType("purchase");
            detail.setApplicantType("internal");
            detail.setApplicantName("周颖");
            detail.setProjectName("城市更新项目");
            detail.setRequestDate("2026-04-10");
            detail.setProcessStatus("processing");
            detail.setTitle("工程材料采购申请");
            detail.setContent("用于城市更新项目现场施工材料补货");
            detail.setTotalAmount(new BigDecimal("28600.00"));
            detail.setLaborHandlingFee(new BigDecimal("1200.00"));
            detail.setOtherExtraFee(new BigDecimal("600.00"));
            detail.setCurrentNodeName("项目负责人审批");
            detail.setItems(List.of(
                    createItem("钢材", "HRB400", "吨", new BigDecimal("2.00"), new BigDecimal("6500.00"), new BigDecimal("13000.00"), "一阶段施工"),
                    createItem("电缆", "YJV-4*95", "米", new BigDecimal("300.00"), new BigDecimal("42.00"), new BigDecimal("12600.00"), "临时配电")
            ));
            detail.setTimeline(List.of(
                    createTimeline("申请提交", "已提交", "周颖", "2026-04-10 09:10", "done"),
                    createTimeline("经办员受理", "已受理", "陈静", "2026-04-10 09:40", "done"),
                    createTimeline("项目负责人审批", "审批中", "陈建国", "2026-04-10 10:05", "processing")
            ));
            return detail;
        }

        RequestDetailDto detail = new RequestDetailDto();
        detail.setId(id);
        detail.setRequestNo("REQ" + id);
        detail.setRequestType("project");
        detail.setApplicantType("external");
        detail.setApplicantName("木林建设集团");
        detail.setProjectName("新园区部署项目");
        detail.setRequestDate("2026-04-08");
        detail.setProcessStatus("processing");
        detail.setTitle("项目申请");
        detail.setContent("外部极简报事提交后，由内部补充形成的项目申请单。");
        detail.setTotalAmount(new BigDecimal("120000.00"));
        detail.setLaborHandlingFee(BigDecimal.ZERO);
        detail.setOtherExtraFee(BigDecimal.ZERO);
        detail.setCurrentNodeName("分管领导审批");
        detail.setItems(List.of());
        detail.setTimeline(List.of(
                createTimeline("外部提交", "已提交", "木林建设集团", "2026-04-08 14:20", "done"),
                createTimeline("经办员受理", "已补充资料", "王静", "2026-04-08 15:10", "done"),
                createTimeline("分管领导审批", "审批中", "李海涛", "2026-04-09 10:30", "processing")
        ));
        return detail;
    }

    private static RequestSummaryDto createSummary(Long id,
                                                   String requestNo,
                                                   Long projectId,
                                                   String projectName,
                                                   String requestType,
                                                   String applicantName,
                                                   String applicantType,
                                                   String requestDate,
                                                   String processStatus,
                                                   BigDecimal totalAmount) {
        RequestSummaryDto summary = new RequestSummaryDto();
        summary.setId(id);
        summary.setRequestNo(requestNo);
        summary.setProjectId(projectId);
        summary.setProjectName(projectName);
        summary.setRequestType(requestType);
        summary.setApplicantName(applicantName);
        summary.setApplicantType(applicantType);
        summary.setRequestDate(requestDate);
        summary.setProcessStatus(processStatus);
        summary.setTotalAmount(totalAmount);
        return summary;
    }

    private static PurchaseItemDetailDto createItem(String itemName,
                                                    String itemSpec,
                                                    String itemUnit,
                                                    BigDecimal itemQty,
                                                    BigDecimal itemPrice,
                                                    BigDecimal itemAmount,
                                                    String remark) {
        PurchaseItemDetailDto item = new PurchaseItemDetailDto();
        item.setItemName(itemName);
        item.setItemSpec(itemSpec);
        item.setItemUnit(itemUnit);
        item.setItemQty(itemQty);
        item.setItemPrice(itemPrice);
        item.setItemAmount(itemAmount);
        item.setRemark(remark);
        return item;
    }

    private static RequestTimelineDto createTimeline(String nodeName,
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
