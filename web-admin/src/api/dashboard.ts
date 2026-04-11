import http from "./http";

export interface DashboardOverview {
  requestCount: number;
  processingCount: number;
  completedCount: number;
}

export function fetchDashboardOverview() {
  return http.get("/requests/dashboard-overview") as Promise<{
    code: number;
    message: string;
    data: DashboardOverview;
  }>;
}
