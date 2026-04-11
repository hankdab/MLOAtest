<template>
  <div class="field-box field-box--full">
    <span>{{ label }}</span>

    <input
      ref="inputRef"
      class="hidden-file-input"
      type="file"
      multiple
      @change="handleChange"
    />

    <div class="upload-trigger-card">
      <div>
        <strong>上传佐证材料</strong>
        <small class="field-tip">支持批量上传图片、报价单或现场附件，上传后会作为审批留痕保存。</small>
      </div>
      <button class="glass-button" type="button" :disabled="uploading" @click="openPicker">
        {{ uploading ? "上传中..." : "选择文件" }}
      </button>
    </div>

    <div v-if="items.length" class="upload-list">
      <div class="upload-item" v-for="item in items" :key="item.fileId">
        <div>
          <strong>{{ item.fileName }}</strong>
          <small>{{ fileTypeLabel(item.fileType) }}</small>
        </div>
        <span class="upload-size">{{ formatSize(item.size) }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { uploadFile, type UploadResponse } from "@/api/upload";

const props = defineProps<{
  label: string;
  fileType?: string;
}>();

const emit = defineEmits<{
  uploaded: [UploadResponse[]];
}>();

const inputRef = ref<HTMLInputElement | null>(null);
const items = ref<UploadResponse[]>([]);
const uploading = ref(false);

function openPicker() {
  inputRef.value?.click();
}

async function handleChange(event: Event) {
  const target = event.target as HTMLInputElement;
  const files = Array.from(target.files ?? []);
  if (!files.length) {
    return;
  }

  uploading.value = true;
  try {
    const uploaded: UploadResponse[] = [];
    for (const file of files) {
      const response = await uploadFile(file, props.fileType ?? "other_file");
      uploaded.push(response.data);
    }

    items.value = uploaded;
    emit("uploaded", uploaded);
  } finally {
    uploading.value = false;
    target.value = "";
  }
}

function fileTypeLabel(fileType: string) {
  if (fileType === "image" || fileType === "evidence_photo") {
    return "图片附件";
  }
  if (fileType === "quote") {
    return "报价资料";
  }
  if (fileType === "signature") {
    return "签名文件";
  }
  return "业务附件";
}

function formatSize(size: number) {
  if (size < 1024) {
    return `${size} B`;
  }
  if (size < 1024 * 1024) {
    return `${(size / 1024).toFixed(1)} KB`;
  }
  return `${(size / 1024 / 1024).toFixed(1)} MB`;
}
</script>
