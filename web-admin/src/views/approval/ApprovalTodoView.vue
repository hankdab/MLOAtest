<template>
  <div class="page-stack">
    <section class="toolbar-card approval-focus">
      <div class="toolbar-title">
        <h2>待我审批</h2>
        <p>聚焦当前节点、关联项目和处理状态，帮助审批人更快进入上下文。</p>
      </div>
      <div class="approval-actions">
        <button class="glass-button">抄送</button>
        <button class="glass-button">加签</button>
        <button class="glass-button danger-light">驳回</button>
        <button class="primary-button">同意并签核</button>
      </div>
    </section>

    <section class="timeline-card">
      <div class="section-title-row">
        <div>
          <h3>待审批队列</h3>
          <p class="section-subtitle">点击条目可直接进入审批详情页查看完整单据与时间线。</p>
        </div>
      </div>
      <div class="timeline-item approval-link" v-for="item in items" :key="item.requestId" @click="goDetail(item.requestId)">
        <span class="timeline-dot" :class="item.processStatus === 'processing' ? 'is-current-dot' : 'is-done-dot'"></span>
        <div class="timeline-content">
          <div class="timeline-head">
            <strong>{{ item.projectName || "未关联项目" }} / {{ typeLabelMap[item.requestType] ?? item.requestType }}</strong>
            <span class="timeline-action">{{ item.currentNodeName }}</span>
          </div>
          <p>{{ item.requestNo }} · {{ item.requestDate }}</p>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { fetchTodoApprovals, type ApprovalItem } from "@/api/approval";

const items = ref<ApprovalItem[]>([]);
const router = useRouter();

const typeLabelMap: Record<string, string> = {
  purchase: "采购申请",
  repair: "维修申请",
  project: "项目申请"
};

onMounted(async () => {
  const response = await fetchTodoApprovals({ processStatus: "processing" });
  items.value = response.data.list;
});

function goDetail(id: number) {
  router.push(`/approvals/${id}`);
}
</script>
