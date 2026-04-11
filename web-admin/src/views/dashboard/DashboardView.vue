<template>
  <div class="page-stack">
    <section class="hero-card">
      <div>
        <div class="hero-chip">Apple 风格启发的企业工作台</div>
        <h2>把审批、项目、预算与导出放在同一块清晰的操作界面里</h2>
        <p>
          当前工作台已经接入待审批、处理中、已完成统计，并为项目筛选、类型筛选、日期跨度筛选和批量导出预留了统一入口，
          后续可以直接继续叠加真实业务指标和消息提醒。
        </p>
      </div>
      <div class="hero-metrics">
        <div class="metric-card">
          <span>待处理事项</span>
          <strong>{{ processingCount }}</strong>
        </div>
        <div class="metric-card">
          <span>审批中</span>
          <strong>{{ processingCount }}</strong>
        </div>
        <div class="metric-card">
          <span>已完成</span>
          <strong>{{ completedCount }}</strong>
        </div>
      </div>
    </section>

    <section class="stats-grid">
      <article class="soft-card">
        <div class="soft-card__label">预算预警</div>
        <div class="soft-card__value">6</div>
        <p>超预算和临界预算项目集中提醒，便于提前干预。</p>
      </article>
      <article class="soft-card">
        <div class="soft-card__label">抄送提醒</div>
        <div class="soft-card__value">12</div>
        <p>按项目和业务条线查看抄送留痕与协同进度。</p>
      </article>
      <article class="soft-card">
        <div class="soft-card__label">本周申请</div>
        <div class="soft-card__value">{{ requestCount }}</div>
        <p>包含外部极简报事与内部采购申请两类主要入口。</p>
      </article>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { fetchDashboardOverview } from "@/api/dashboard";

const requestCount = ref(0);
const processingCount = ref(0);
const completedCount = ref(0);

onMounted(async () => {
  const response = await fetchDashboardOverview();
  requestCount.value = response.data.requestCount;
  processingCount.value = response.data.processingCount;
  completedCount.value = response.data.completedCount;
});
</script>
