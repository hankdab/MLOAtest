import http from "./http";

export interface ApprovalActionResponse {
  requestId: number;
  action: string;
  processStatus: string;
  currentNodeName: string;
}

export function approveAgree(requestId: number, payload: { comment: string; signatureFileId?: number }) {
  return http.post(`/approvals/${requestId}/agree`, payload) as Promise<{
    code: number;
    message: string;
    data: ApprovalActionResponse;
  }>;
}

export function approveReject(requestId: number, payload: { comment: string; signatureFileId?: number }) {
  return http.post(`/approvals/${requestId}/reject`, payload) as Promise<{
    code: number;
    message: string;
    data: ApprovalActionResponse;
  }>;
}

export function approveReturn(requestId: number, payload: { comment: string; signatureFileId?: number }) {
  return http.post(`/approvals/${requestId}/return`, payload) as Promise<{
    code: number;
    message: string;
    data: ApprovalActionResponse;
  }>;
}

export function approveAddsign(requestId: number, payload: { comment?: string; targetUserId: number }) {
  return http.post(`/approvals/${requestId}/addsign`, payload) as Promise<{
    code: number;
    message: string;
    data: ApprovalActionResponse;
  }>;
}

export function approveCc(requestId: number, payload: { comment?: string; targetUserIds: number[] }) {
  return http.post(`/approvals/${requestId}/cc`, payload) as Promise<{
    code: number;
    message: string;
    data: ApprovalActionResponse;
  }>;
}
