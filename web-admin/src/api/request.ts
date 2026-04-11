import http from "./http";

export interface RequestItem {
  id: number;
  requestNo: string;
  projectId: number;
  projectName: string;
  requestType: string;
  applicantName: string;
  applicantType: string;
  requestDate: string;
  processStatus: string;
  totalAmount: number;
}

export interface RequestTimelineItem {
  nodeName: string;
  actionText: string;
  operatorName: string;
  operateTime: string;
  status: string;
}

export interface RequestDetailItem {
  itemName: string;
  itemSpec: string;
  itemUnit: string;
  itemQty: number;
  itemPrice: number;
  itemAmount: number;
  remark?: string;
}

export interface RequestDetail {
  id: number;
  requestNo: string;
  requestType: string;
  applicantType: string;
  applicantName: string;
  projectName: string;
  requestDate: string;
  processStatus: string;
  title: string;
  content: string;
  totalAmount: number;
  laborHandlingFee: number;
  otherExtraFee: number;
  currentNodeName: string;
  items: RequestDetailItem[];
  timeline: RequestTimelineItem[];
}

export interface PageData<T> {
  list: T[];
  total: number;
  pageNo: number;
  pageSize: number;
}

export interface RequestCreateResponse {
  id: number;
  requestNo: string;
  processStatus: string;
  businessLineName: string;
  currentNodeName: string;
}

export function fetchRequests(params?: Record<string, string | number | undefined>) {
  return http.get("/requests", { params }) as Promise<{
    code: number;
    message: string;
    data: PageData<RequestItem>;
  }>;
}

export function fetchRequestDetail(id: number) {
  return http.get(`/requests/${id}`) as Promise<{
    code: number;
    message: string;
    data: RequestDetail;
  }>;
}

export function createExternalSimpleRequest(payload: {
  requestDate: string;
  requestType: string;
  demandDesc: string;
}) {
  return http.post("/requests/external/simple", payload) as Promise<{
    code: number;
    message: string;
    data: RequestCreateResponse;
  }>;
}

export function createInternalPurchaseRequest(payload: {
  templateId: number;
  requestDate: string;
  projectId: number;
  purchasePurpose: string;
  contactName: string;
  contactMobile: string;
  laborHandlingFee: number;
  otherExtraFee: number;
  items: Array<{
    itemName: string;
    itemSpec?: string;
    itemUnit?: string;
    itemQty: number;
    itemPrice: number;
    remark?: string;
  }>;
}) {
  return http.post("/requests/internal/purchase", payload) as Promise<{
    code: number;
    message: string;
    data: RequestCreateResponse;
  }>;
}
