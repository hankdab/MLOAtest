import http from "./http";
import type { PageData } from "./request";

export interface ApprovalItem {
  requestId: number;
  requestNo: string;
  projectName: string;
  requestType: string;
  currentNodeName: string;
  processStatus: string;
  requestDate: string;
}

export function fetchTodoApprovals(params?: Record<string, string | number | undefined>) {
  return http.get("/approvals/todo", { params }) as Promise<{
    code: number;
    message: string;
    data: PageData<ApprovalItem>;
  }>;
}
