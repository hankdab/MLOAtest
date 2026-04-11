<template>
  <div class="page-stack">
    <section class="hero-card detail-hero channel-hero channel-hero--external">
      <div>
        <div class="hero-chip hero-chip--external">外部客户入口</div>
        <h2>外部报事提交</h2>
        <p>
          外部用户只需填写时间、类型和需求说明，系统会自动流转到内部对应业务条线，
          由经办员受理并继续进入正式审批流程。
        </p>
        <div class="channel-tags">
          <span class="channel-tag">极简填写</span>
          <span class="channel-tag">自动派发</span>
          <span class="channel-tag">前置触发</span>
        </div>
      </div>
      <div class="hero-metrics">
        <div class="metric-card">
          <span>流转方式</span>
          <strong class="metric-text">自动匹配条线</strong>
        </div>
        <div class="metric-card">
          <span>填写负担</span>
          <strong class="metric-text">最少字段</strong>
        </div>
      </div>
    </section>

    <section class="toolbar-card">
      <div class="toolbar-title">
        <h2>提交信息</h2>
        <p>提交成功后会自动生成内部待受理单，由经办员继续补充详细业务资料。</p>
      </div>

      <form class="form-grid" @submit.prevent="submitForm">
        <label class="field-box">
          <span>申请日期</span>
          <input v-model="form.requestDate" type="date" />
        </label>

        <label class="field-box">
          <span>申请类型</span>
          <select v-model="form.requestType">
            <option value="purchase">采购申请</option>
            <option value="repair">维修申请</option>
            <option value="project">项目申请</option>
          </select>
        </label>

        <label class="field-box field-box--full">
          <span>需求说明</span>
          <textarea v-model="form.demandDesc" rows="6" placeholder="请简要说明需求内容、时间要求或现场情况"></textarea>
        </label>

        <div class="toolbar-actions">
          <button type="button" class="glass-button" @click="resetForm">重置</button>
          <button type="submit" class="primary-button">提交并自动流转</button>
        </div>
      </form>

      <div v-if="submitResult" class="result-card">
        <div class="result-title">提交成功</div>
        <p>单号：{{ submitResult.requestNo }}</p>
        <p>业务条线：{{ submitResult.businessLineName }}</p>
        <p>当前节点：{{ submitResult.currentNodeName }}</p>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { createExternalSimpleRequest, type RequestCreateResponse } from "@/api/request";

const today = new Date().toISOString().slice(0, 10);

const form = reactive({
  requestDate: today,
  requestType: "purchase",
  demandDesc: ""
});

const submitResult = ref<RequestCreateResponse | null>(null);

async function submitForm() {
  const response = await createExternalSimpleRequest({
    requestDate: form.requestDate,
    requestType: form.requestType,
    demandDesc: form.demandDesc
  });
  submitResult.value = response.data;
}

function resetForm() {
  form.requestDate = today;
  form.requestType = "purchase";
  form.demandDesc = "";
  submitResult.value = null;
}
</script>
