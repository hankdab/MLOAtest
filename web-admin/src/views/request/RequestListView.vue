<template>
  <div class="page-stack">
    <section class="toolbar-card">
      <div class="toolbar-title">
        <h2>申请管理</h2>
        <p>支持按项目、类型、日期跨度和审批状态筛选，并支持后续接入批量导出。</p>
      </div>
      <div class="filter-grid">
        <div class="filter-pill">项目</div>
        <div class="filter-pill">类型</div>
        <div class="filter-pill">日期跨度</div>
        <div class="filter-pill">审批中 / 已完成</div>
      </div>
      <div class="toolbar-actions">
        <button class="glass-button">筛选查询</button>
        <button class="glass-button">重置</button>
        <button class="primary-button">批量导出</button>
      </div>
    </section>

    <section class="table-card">
      <div class="table-row table-head">
        <span>单号</span>
        <span>项目</span>
        <span>类型</span>
        <span>申请日期</span>
        <span>状态</span>
        <span>金额</span>
      </div>
      <div class="table-row is-clickable" v-for="item in rows" :key="item.id" @click="goDetail(item.id)">
        <span class="link-text">{{ item.requestNo }}</span>
        <span>{{ item.projectName || "未关联项目" }}</span>
        <span>{{ typeLabelMap[item.requestType] ?? item.requestType }}</span>
        <span>{{ item.requestDate }}</span>
        <span>
          <i :class="['status-dot', item.processStatus === 'completed' ? 'is-completed' : 'is-processing']" />
          {{ item.processStatus === "completed" ? "已完成" : "审批中" }}
        </span>
        <span>{{ formatAmount(item.totalAmount) }}</span>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { fetchRequests, type RequestItem } from "@/api/request";

const rows = ref<RequestItem[]>([]);
const router = useRouter();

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

onMounted(async () => {
  const response = await fetchRequests();
  rows.value = response.data.list;
});

function goDetail(id: number) {
  router.push(`/requests/${id}`);
}
</script>
