<template>
  <div class="page-stack">
    <section class="hero-card detail-hero channel-hero channel-hero--internal">
      <div>
        <div class="hero-chip hero-chip--internal">内部标准流程</div>
        <h2>内部采购申请</h2>
        <p>
          内部员工有独立的采购申请入口，不会跳到外部报事页面。
          当前页面支持模板选择、项目选择、采购明细、人力搬运费、其他费用和附件留痕，提交后直接进入内部审批链。
        </p>
        <div class="channel-tags">
          <span class="channel-tag">模板填报</span>
          <span class="channel-tag">项目选择</span>
          <span class="channel-tag">附件留痕</span>
        </div>
      </div>
      <div class="hero-metrics">
        <div class="metric-card">
          <span>申请模式</span>
          <strong class="metric-text">内部采购专用</strong>
        </div>
        <div class="metric-card">
          <span>当前总额</span>
          <strong class="metric-text">{{ formatAmount(totalAmount) }}</strong>
        </div>
      </div>
    </section>

    <section class="toolbar-card">
      <div class="toolbar-title">
        <h2>填写申请</h2>
        <p>默认带出当天日期，可手动修改；模板和项目改成选择式输入，减少录入错误。</p>
      </div>

      <form class="form-grid" @submit.prevent="submitForm">
        <div class="field-box field-box--full">
          <span>选择模板</span>
          <div class="selection-cards">
            <button
              v-for="template in templateOptions"
              :key="template.id"
              type="button"
              class="selection-card"
              :class="{ 'is-selected': form.templateId === template.id }"
              @click="selectTemplate(template)"
            >
              <strong>{{ template.name }}</strong>
              <small>{{ template.description }}</small>
            </button>
          </div>
        </div>

        <label class="field-box">
          <span>申请日期</span>
          <input v-model="form.requestDate" type="date" />
        </label>

        <label class="field-box">
          <span>选择项目</span>
          <select v-model.number="form.projectId">
            <option v-for="project in projectOptions" :key="project.id" :value="project.id">
              {{ project.projectName }} / {{ project.managerName }}
            </option>
          </select>
        </label>

        <label class="field-box">
          <span>采购用途</span>
          <input v-model="form.purchasePurpose" type="text" />
        </label>

        <label class="field-box">
          <span>联系人</span>
          <input v-model="form.contactName" type="text" />
        </label>

        <label class="field-box">
          <span>联系电话</span>
          <input v-model="form.contactMobile" type="text" />
        </label>

        <label class="field-box">
          <span>人力搬运费</span>
          <input v-model.number="form.laborHandlingFee" type="number" min="0" step="0.01" />
        </label>

        <label class="field-box">
          <span>其他附加费用</span>
          <input v-model.number="form.otherExtraFee" type="number" min="0" step="0.01" />
        </label>

        <article class="table-card field-box--full embedded-card">
          <div class="section-title-row">
            <div>
              <h3>采购明细</h3>
              <p class="section-subtitle">按行录入品名、规格、单位、数量和单价。</p>
            </div>
          </div>
          <div class="table-row table-head detail-table-head purchase-grid">
            <span>品名</span>
            <span>规格</span>
            <span>单位</span>
            <span>数量</span>
            <span>单价</span>
            <span>小计</span>
          </div>
          <div class="table-row detail-table-head purchase-grid" v-for="(item, index) in form.items" :key="index">
            <input v-model="item.itemName" type="text" />
            <input v-model="item.itemSpec" type="text" />
            <input v-model="item.itemUnit" type="text" />
            <input v-model.number="item.itemQty" type="number" min="0.01" step="0.01" />
            <input v-model.number="item.itemPrice" type="number" min="0" step="0.01" />
            <div class="amount-cell">{{ formatAmount(item.itemQty * item.itemPrice) }}</div>
          </div>
          <div class="toolbar-actions">
            <button type="button" class="glass-button" @click="addItem">新增明细</button>
          </div>
        </article>

        <AttachmentUploader
          label="上传佐证材料"
          file-type="evidence_photo"
          @uploaded="handleUploadedFiles"
        />

        <div class="toolbar-actions">
          <button type="button" class="glass-button" @click="resetForm">重置</button>
          <button type="submit" class="primary-button">提交采购申请</button>
        </div>
      </form>

      <div v-if="submitResult" class="result-card">
        <div class="result-title">提交成功</div>
        <p>单号：{{ submitResult.requestNo }}</p>
        <p>业务条线：{{ submitResult.businessLineName }}</p>
        <p>当前节点：{{ submitResult.currentNodeName }}</p>
        <p>已上传附件数：{{ uploadedFiles.length }}</p>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import AttachmentUploader from "@/components/AttachmentUploader.vue";
import { fetchProjects, type ProjectItem } from "@/api/project";
import { createInternalPurchaseRequest, type RequestCreateResponse } from "@/api/request";
import type { UploadResponse } from "@/api/upload";

const today = new Date().toISOString().slice(0, 10);

const templateOptions = [
  {
    id: 1,
    name: "工程材料",
    description: "适用于施工材料、基础耗材、现场补货。"
  },
  {
    id: 2,
    name: "设备配件",
    description: "适用于设备零件、机电配件、维修替换件。"
  },
  {
    id: 3,
    name: "办公采购",
    description: "适用于办公用品、低值易耗和行政采购。"
  }
];

function createDefaultItem() {
  return {
    itemName: "",
    itemSpec: "",
    itemUnit: "项",
    itemQty: 1,
    itemPrice: 0,
    remark: ""
  };
}

const projectOptions = ref<ProjectItem[]>([]);
const form = reactive({
  templateId: 1,
  requestDate: today,
  projectId: 1,
  purchasePurpose: "项目施工材料采购",
  contactName: "周颖",
  contactMobile: "13800138000",
  laborHandlingFee: 1200,
  otherExtraFee: 600,
  items: [createDefaultItem()]
});

const uploadedFiles = ref<UploadResponse[]>([]);
const submitResult = ref<RequestCreateResponse | null>(null);

const totalAmount = computed(() => {
  const itemTotal = form.items.reduce((sum, item) => sum + item.itemQty * item.itemPrice, 0);
  return itemTotal + Number(form.laborHandlingFee || 0) + Number(form.otherExtraFee || 0);
});

onMounted(async () => {
  const response = await fetchProjects();
  projectOptions.value = response.data.list;
  if (projectOptions.value.length && !projectOptions.value.some((item) => item.id === form.projectId)) {
    form.projectId = projectOptions.value[0].id;
  }
});

function selectTemplate(template: (typeof templateOptions)[number]) {
  form.templateId = template.id;
  if (template.id === 1) {
    form.purchasePurpose = "项目施工材料采购";
  } else if (template.id === 2) {
    form.purchasePurpose = "设备配件采购";
  } else {
    form.purchasePurpose = "办公物资采购";
  }
}

function formatAmount(value: number) {
  return new Intl.NumberFormat("zh-CN", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  }).format(value);
}

function addItem() {
  form.items.push(createDefaultItem());
}

function handleUploadedFiles(files: UploadResponse[]) {
  uploadedFiles.value = files;
}

async function submitForm() {
  const response = await createInternalPurchaseRequest({
    templateId: form.templateId,
    requestDate: form.requestDate,
    projectId: form.projectId,
    purchasePurpose: form.purchasePurpose,
    contactName: form.contactName,
    contactMobile: form.contactMobile,
    laborHandlingFee: Number(form.laborHandlingFee),
    otherExtraFee: Number(form.otherExtraFee),
    items: form.items.map((item) => ({
      itemName: item.itemName,
      itemSpec: item.itemSpec,
      itemUnit: item.itemUnit,
      itemQty: Number(item.itemQty),
      itemPrice: Number(item.itemPrice),
      remark: item.remark
    }))
  });
  submitResult.value = response.data;
}

function resetForm() {
  form.templateId = 1;
  form.requestDate = today;
  form.projectId = projectOptions.value[0]?.id ?? 1;
  form.purchasePurpose = "项目施工材料采购";
  form.contactName = "周颖";
  form.contactMobile = "13800138000";
  form.laborHandlingFee = 1200;
  form.otherExtraFee = 600;
  form.items = [createDefaultItem()];
  uploadedFiles.value = [];
  submitResult.value = null;
}
</script>
