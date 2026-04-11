<template>
  <div class="page-stack">
    <section class="hero-card detail-hero">
      <div>
        <div class="hero-chip">{{ typeLabelMap[detail?.requestType || ""] ?? detail?.requestType }}</div>
        <h2>{{ detail?.title ?? "申请详情" }}</h2>
        <p>{{ detail?.content || "查看申请基础信息、采购明细和审批进度。" }}</p>
      </div>
      <div class="hero-metrics">
        <div class="metric-card">
          <span>单号</span>
          <strong class="metric-text">{{ detail?.requestNo }}</strong>
        </div>
        <div class="metric-card">
          <span>当前节点</span>
          <strong class="metric-text">{{ detail?.currentNodeName || "待流转" }}</strong>
        </div>
        <div class="metric-card">
          <span>总金额</span>
          <strong class="metric-text">{{ formatAmount(detail?.totalAmount ?? 0) }}</strong>
        </div>
      </div>
    </section>

    <section class="detail-grid">
      <article class="table-card">
        <div class="section-title-row">
          <div>
            <h3>基础信息</h3>
            <p class="section-subtitle">费用、申请人、项目和当前处理状态汇总。</p>
          </div>
          <span class="status-badge" :class="statusClass(detail?.processStatus)">{{ processStatusLabel(detail?.processStatus) }}</span>
        </div>
        <div class="detail-info-grid">
          <div><span>项目</span><strong>{{ detail?.projectName || "未关联项目" }}</strong></div>
          <div><span>申请人</span><strong>{{ detail?.applicantName }}</strong></div>
          <div><span>申请日期</span><strong>{{ detail?.requestDate }}</strong></div>
          <div><span>处理状态</span><strong>{{ processStatusLabel(detail?.processStatus) }}</strong></div>
          <div><span>搬运费</span><strong>{{ formatAmount(detail?.laborHandlingFee ?? 0) }}</strong></div>
          <div><span>其他费用</span><strong>{{ formatAmount(detail?.otherExtraFee ?? 0) }}</strong></div>
        </div>
      </article>

      <article class="timeline-card">
        <div class="section-title-row">
          <div>
            <h3>审批进度</h3>
            <p class="section-subtitle">按时间展示提交、审批、抄送和加签记录。</p>
          </div>
        </div>
        <div
          class="timeline-item"
          :class="timelineClass(item.status)"
          v-for="item in detail?.timeline ?? []"
          :key="item.nodeName + item.operateTime + item.operatorName"
        >
          <span class="timeline-dot" :class="timelineDotClass(item.status)"></span>
          <div class="timeline-content">
            <div class="timeline-head">
              <strong>{{ item.nodeName }}</strong>
              <span class="timeline-action">{{ item.actionText }}</span>
            </div>
            <p>{{ item.operatorName }} · {{ item.operateTime }}</p>
          </div>
        </div>
      </article>
    </section>

    <section class="table-card">
      <div class="section-title-row">
        <div>
          <h3>采购明细</h3>
          <p class="section-subtitle">展示品名、规格、数量、单价和小计。</p>
        </div>
      </div>
      <div class="table-row table-head detail-table-head">
        <span>品名</span>
        <span>规格</span>
        <span>单位</span>
        <span>数量</span>
        <span>单价</span>
        <span>小计</span>
      </div>
      <div class="table-row detail-table-head" v-for="item in detail?.items ?? []" :key="item.itemName + item.itemSpec">
        <span>{{ item.itemName }}</span>
        <span>{{ item.itemSpec || "-" }}</span>
        <span>{{ item.itemUnit || "-" }}</span>
        <span>{{ item.itemQty }}</span>
        <span>{{ formatAmount(item.itemPrice) }}</span>
        <span>{{ formatAmount(item.itemAmount) }}</span>
      </div>
      <div v-if="!(detail?.items?.length)" class="empty-hint">当前申请暂无采购明细。</div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRoute } from "vue-router";
import { fetchRequestDetail, type RequestDetail } from "@/api/request";

const route = useRoute();
const detail = ref<RequestDetail | null>(null);

const typeLabelMap: Record<string, string> = {
  purchase: "采购申请",
  repair: "维修申请",
  project: "项目申请"
};

function formatAmount(value: number) {
  return new Intl.NumberFormat("zh-CN", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  }).format(value);
}

function processStatusLabel(status?: string) {
  if (status === "completed") {
    return "已完成";
  }
  if (status === "rejected") {
    return "已驳回";
  }
  if (status === "returned") {
    return "已退回";
  }
  return "审批中";
}

function statusClass(status?: string) {
  if (status === "completed") {
    return "is-success";
  }
  if (status === "rejected" || status === "returned") {
    return "is-warning";
  }
  return "is-progress";
}

function timelineClass(status?: string) {
  if (status === "done") {
    return "is-done";
  }
  if (status === "processing") {
    return "is-current";
  }
  if (status === "warning") {
    return "is-warning";
  }
  return "";
}

function timelineDotClass(status?: string) {
  if (status === "done") {
    return "is-done-dot";
  }
  if (status === "processing") {
    return "is-current-dot";
  }
  if (status === "warning") {
    return "is-warning-dot";
  }
  return "";
}

onMounted(async () => {
  const response = await fetchRequestDetail(Number(route.params.id));
  detail.value = response.data;
});
</script>
