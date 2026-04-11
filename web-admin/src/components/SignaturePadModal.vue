<template>
  <div class="signature-modal-backdrop" @click.self="emit('close')">
    <div class="signature-modal">
      <div class="section-title-row">
        <div>
          <h3>手写签名</h3>
          <p class="section-subtitle">请在下方签名区域直接手写，确认后系统会自动保存为签名记录。</p>
        </div>
      </div>

      <div class="signature-board">
        <canvas
          ref="canvasRef"
          class="signature-canvas"
          @pointerdown="startDrawing"
          @pointermove="draw"
          @pointerup="stopDrawing"
          @pointerleave="stopDrawing"
        />
      </div>

      <div class="toolbar-actions">
        <button class="glass-button" type="button" @click="clearCanvas">清空重写</button>
        <button class="glass-button" type="button" @click="emit('close')">取消</button>
        <button class="primary-button" type="button" @click="confirmSignature">确认签名</button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { nextTick, onMounted, ref } from "vue";

const emit = defineEmits<{
  close: [];
  confirm: [File];
}>();

const canvasRef = ref<HTMLCanvasElement | null>(null);
const drawing = ref(false);
const hasStroke = ref(false);

onMounted(async () => {
  await nextTick();
  initCanvas();
});

function initCanvas() {
  const canvas = canvasRef.value;
  if (!canvas) {
    return;
  }

  const rect = canvas.getBoundingClientRect();
  const ratio = window.devicePixelRatio || 1;
  canvas.width = Math.floor(rect.width * ratio);
  canvas.height = Math.floor(rect.height * ratio);

  const ctx = canvas.getContext("2d");
  if (!ctx) {
    return;
  }

  ctx.scale(ratio, ratio);
  ctx.lineCap = "round";
  ctx.lineJoin = "round";
  ctx.lineWidth = 2.6;
  ctx.strokeStyle = "#0f172a";
  ctx.fillStyle = "#ffffff";
  ctx.fillRect(0, 0, rect.width, rect.height);
}

function getContext() {
  return canvasRef.value?.getContext("2d") ?? null;
}

function getPoint(event: PointerEvent) {
  const canvas = canvasRef.value;
  if (!canvas) {
    return { x: 0, y: 0 };
  }
  const rect = canvas.getBoundingClientRect();
  return {
    x: event.clientX - rect.left,
    y: event.clientY - rect.top
  };
}

function startDrawing(event: PointerEvent) {
  const ctx = getContext();
  if (!ctx) {
    return;
  }
  drawing.value = true;
  hasStroke.value = true;
  const point = getPoint(event);
  ctx.beginPath();
  ctx.moveTo(point.x, point.y);
}

function draw(event: PointerEvent) {
  if (!drawing.value) {
    return;
  }
  const ctx = getContext();
  if (!ctx) {
    return;
  }
  const point = getPoint(event);
  ctx.lineTo(point.x, point.y);
  ctx.stroke();
}

function stopDrawing() {
  drawing.value = false;
}

function clearCanvas() {
  hasStroke.value = false;
  initCanvas();
}

function confirmSignature() {
  const canvas = canvasRef.value;
  if (!canvas || !hasStroke.value) {
    return;
  }

  canvas.toBlob((blob) => {
    if (!blob) {
      return;
    }
    const file = new File([blob], `signature-${Date.now()}.png`, { type: "image/png" });
    emit("confirm", file);
  }, "image/png");
}
</script>
