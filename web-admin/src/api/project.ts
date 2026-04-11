import http from "./http";

export interface ProjectItem {
  id: number;
  projectCode: string;
  projectName: string;
  businessLineId: number;
  businessLineName: string;
  managerName: string;
  budgetAmount: number;
  usedBudgetAmount: number;
  status: string;
}

export function fetchProjects(params?: Record<string, string | number | undefined>) {
  return http.get("/projects", { params }) as Promise<{
    code: number;
    message: string;
    data: {
      list: ProjectItem[];
      total: number;
      pageNo: number;
      pageSize: number;
    };
  }>;
}
