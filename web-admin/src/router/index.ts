import { createRouter, createWebHistory } from "vue-router";

const routes = [
  {
    path: "/",
    component: () => import("@/layouts/AdminLayout.vue"),
    children: [
      {
        path: "",
        name: "dashboard",
        component: () => import("@/views/dashboard/DashboardView.vue")
      },
      {
        path: "requests",
        name: "requests",
        component: () => import("@/views/request/RequestListView.vue")
      },
      {
        path: "requests/:id",
        name: "request-detail",
        component: () => import("@/views/request/RequestDetailView.vue")
      },
      {
        path: "approvals",
        name: "approvals",
        component: () => import("@/views/approval/ApprovalTodoView.vue")
      },
      {
        path: "approvals/:id",
        name: "approval-detail",
        component: () => import("@/views/approval/ApprovalDetailView.vue")
      },
      {
        path: "external/simple-request",
        name: "external-simple-request",
        component: () => import("@/views/external/ExternalSimpleRequestView.vue")
      },
      {
        path: "internal/purchase-request",
        name: "internal-purchase-request",
        component: () => import("@/views/internal/InternalPurchaseRequestView.vue")
      }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

export default router;
