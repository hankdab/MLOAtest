<template>
  <div class="page-stack">
    <section class="hero-card detail-hero">
      <div>
        <div class="hero-chip">审批详情</div>
        <h2>{{ detail?.title ?? "审批单据" }}</h2>
        <p>{{ detail?.content || "查看审批信息、手写签名、抄送和加签处理进度。" }}</p>
      </div>
      <div class="hero-metrics">
        <div class="metric-card">
          <span>项目</span>
          <strong class="metric-text">{{ detail?.projectName || "未关联项目" }}</strong>
        </div>
        <div class="metric-card">
          <span>当前节点</span>
          <strong class="metric-text">{{ detail?.currentNodeName || "待流转" }}</strong>
        </div>
        <div class="metric-card">
          <span>状态</span>
          <strong class="metric-text">{{ processStatusLabel(detail?.processStatus) }}</strong>
        </div>
      </div>
    </section>

    <section class="detail-grid">
      <article class="table-card">
        <div class="section-title-row">
          <div>
            <h3>审批操作</h3>
            <p class="section-subtitle">审批意见、手写签名、加签和抄送都会写入审批留痕。</p>
          </div>
          <span class="status-badge" :class="statusClass(detail?.processStatus)">{{ processStatusLabel(detail?.processStatus) }}</span>
        </div>

        <div class="form-grid">
          <label class="field-box field-box--full">
            <span>审批意见</span>
            <textarea v-model="comment" rows="5" placeholder="请输入审批意见"></textarea>
          </label>

          <div class="field-box">
            <span>手写签名</span>
            <div class="signature-actions">
              <button class="glass-button" type="button" @click="signatureVisible = true">打开签名板</button>
              <span class="signature-status" :class="{ 'is-ready': !!signatureName }">
                {{ signatureName ? "已完成签名" : "尚未签名" }}
              </span>
            </div>
            <div v-if="signaturePreviewUrl" class="signature-preview-card">
              <img :src="signaturePreviewUrl" alt="手写签名预览" class="signature-preview-image" />
              <small class="field-tip">{{ signatureName }}</small>
            </div>
            <small v-else class="field-tip">点击打开签名板，直接在页面中手写签名并自动上传。</small>
          </div>

          <label class="field-box">
            <span>加签审批人</span>
            <select v-model.number="addsignUserId">
              <option v-for="user in selectableUsers" :key="user.id" :value="user.id">
                {{ user.name }} / {{ user.role }}
              </option>
            </select>
          </label>

          <div class="field-box field-box--full">
            <span>抄送对象</span>
            <div class="selection-cards selection-cards--compact">
              <button
                v-for="user in selectableUsers"
                :key="user.id"
                type="button"
                class="selection-card selection-card--compact"
                :class="{ 'is-selected': ccUserIds.includes(user.id) }"
                @click="toggleCcUser(user.id)"
              >
                <strong>{{ user.name }}</strong>
                <small>{{ user.role }}</small>
              </button>
            </div>
          </div>
        </div>

        <div class="approval-actions action-wrap">
          <button class="glass-button" :disabled="submitting" @click="runAction('cc')">抄送</button>
          <button class="glass-button" :disabled="submitting" @click="runAction('addsign')">加签</button>
          <button class="glass-button danger-light" :disabled="submitting" @click="runAction('reject')">驳回</button>
          <button class="glass-button" :disabled="submitting" @click="runAction('return')">退回</button>
          <button class="primary-button" :disabled="submitting" @click="runAction('agree')">
            {{ submitting ? "处理中..." : "同意并签核" }}
          </button>
        </div>

        <div v-if="actionResult" class="result-card">
          <div class="result-title">操作结果</div>
          <p>动作：{{ actionLabel(actionResult.action) }}</p>
          <p>状态：{{ processStatusLabel(actionResult.processStatus) }}</p>
          <p>当前节点：{{ actionResult.currentNodeName }}</p>
        </div>
      </article>

      <article class="timeline-card">
        <div class="section-title-row">
          <div>
            <h3>审批进度</h3>
            <p class="section-subtitle">展示申请提交、审批处理、抄送和加签全过程。</p>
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

    <SignaturePadModal
      v-if="signatureVisible"
      @close="signatureVisible = false"
      @confirm="saveSignature"
    />
  </div>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from "vue";
import { useRoute } from "vue-router";
import SignaturePadModal from "@/components/SignaturePadModal.vue";
import {
  approveAddsign,
  approveAgree,
  approveCc,
  approveReject,
  approveReturn,
  type ApprovalActionResponse
} from "@/api/approval-action";
import { fetchRequestDetail, type RequestDetail } from "@/api/request";
import { uploadSignature } from "@/api/upload";

const route = useRoute();
const detail = ref<RequestDetail | null>(null);
const comment = ref("同意，符合当前业务要求。");
const signatureFileId = ref<number | undefined>();
const signatureName = ref("");
const signaturePreviewUrl = ref("");
const signatureVisible = ref(false);
const addsignUserId = ref<number>(2);
const ccUserIds = ref<number[]>([3, 5]);
const actionResult = ref<ApprovalActionResponse | null>(null);
const submitting = ref(false);

const selectableUsers = [
  { id: 2, name: "陈建国", role: "项目负责人" },
  { id: 3, name: "李海涛", role: "分管领导" },
  { id: 5, name: "王静", role: "经办员" },
  { id: 8, name: "赵敏", role: "预算审核" }
];

onMounted(async () => {
  await reloadDetail();
});

onBeforeUnmount(() => {
  if (signaturePreviewUrl.value) {
    URL.revokeObjectURL(signaturePreviewUrl.value);
  }
});

async function saveSignature(file: File) {
  const response = await uploadSignature(file);
  signatureFileId.value = response.data.fileId;
  signatureName.value = response.data.fileName;

  if (signaturePreviewUrl.value) {
    URL.revokeObjectURL(signaturePreviewUrl.value);
  }
  signaturePreviewUrl.value = URL.createObjectURL(file);
  signatureVisible.value = false;
}

async function runAction(action: "agree" | "reject" | "return" | "addsign" | "cc") {
  const requestId = Number(route.params.id);
  submitting.value = true;

  try {
    if (action === "agree") {
      const response = await approveAgree(requestId, { comment: comment.value, signatureFileId: signatureFileId.value });
      actionResult.value = response.data;
      await reloadDetail();
      return;
    }

    if (action === "reject") {
      const response = await approveReject(requestId, { comment: comment.value, signatureFileId: signatureFileId.value });
      actionResult.value = response.data;
      await reloadDetail();
      return;
    }

    if (action === "return") {
      const response = await approveReturn(requestId, { comment: comment.value, signatureFileId: signatureFileId.value });
      actionResult.value = response.data;
      await reloadDetail();
      return;
    }

    if (action === "addsign") {
      const response = await approveAddsign(requestId, { comment: comment.value, targetUserId: addsignUserId.value });
      actionResult.value = response.data;
      await reloadDetail();
      return;
    }

    const response = await approveCc(requestId, { comment: comment.value, targetUserIds: ccUserIds.value });
    actionResult.value = response.data;
    await reloadDetail();
  } finally {
    submitting.value = false;
  }
}

function toggleCcUser(userId: number) {
  if (ccUserIds.value.includes(userId)) {
    ccUserIds.value = ccUserIds.value.filter((item) => item !== userId);
    return;
  }
  ccUserIds.value = [...ccUserIds.value, userId];
}

async function reloadDetail() {
  const response = await fetchRequestDetail(Number(route.params.id));
  detail.value = response.data;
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

function actionLabel(action?: string) {
  if (action === "agree") {
    return "同意";
  }
  if (action === "reject") {
    return "驳回";
  }
  if (action === "return") {
    return "退回";
  }
  if (action === "addsign") {
    return "加签";
  }
  if (action === "cc") {
    return "抄送";
  }
  return action || "已处理";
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
</script>
