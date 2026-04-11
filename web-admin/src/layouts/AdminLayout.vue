<template>
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <div class="brand-block">
        <div class="brand-mark">M</div>
        <div>
          <div class="brand-title">Mulin OA</div>
          <div class="brand-subtitle">Intelligent Approval Hub</div>
        </div>
      </div>

      <nav class="nav-links">
        <RouterLink to="/" class="nav-link" active-class="is-active">工作台</RouterLink>
        <RouterLink to="/approvals" class="nav-link" active-class="is-active">待我审批</RouterLink>
        <RouterLink to="/requests" class="nav-link" active-class="is-active">申请管理</RouterLink>
        <RouterLink to="/internal/purchase-request" class="nav-link" active-class="is-active">内部采购</RouterLink>
        <RouterLink to="/external/simple-request" class="nav-link" active-class="is-active">外部报事</RouterLink>
      </nav>
    </aside>

    <main class="admin-main">
      <header class="topbar">
        <div>
          <div class="page-eyebrow">Mulin OA Platform</div>
          <h1 class="page-title">审批协同管理平台</h1>
        </div>
        <div class="topbar-actions">
          <button class="glass-button">批量导出</button>

          <input
            ref="avatarInputRef"
            class="hidden-file-input"
            type="file"
            accept="image/*"
            @change="handleAvatarChange"
          />

          <button class="user-chip" type="button" @click="avatarInputRef?.click()">
            <img v-if="avatarUrl" :src="avatarUrl" alt="用户头像" class="user-chip__avatar" />
            <span v-else class="user-chip__fallback">{{ userInitials }}</span>
            <span class="user-chip__info">
              <strong>{{ user?.realName || "当前用户" }}</strong>
              <small>{{ user?.deptName || "点击上传头像" }}</small>
            </span>
          </button>
        </div>
      </header>

      <section class="content-panel">
        <RouterView />
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { RouterLink, RouterView } from "vue-router";
import {
  fetchCurrentUser,
  resolveUserAvatarUrl,
  uploadCurrentUserAvatar,
  type UserProfile
} from "@/api/auth";

const user = ref<UserProfile | null>(null);
const avatarInputRef = ref<HTMLInputElement | null>(null);

const userInitials = computed(() => {
  const value = user.value?.realName?.trim();
  return value ? value.slice(0, 1) : "U";
});

const avatarUrl = computed(() => resolveUserAvatarUrl(user.value?.avatarUrl));

onMounted(async () => {
  const response = await fetchCurrentUser();
  user.value = response.data;
});

async function handleAvatarChange(event: Event) {
  const target = event.target as HTMLInputElement;
  const file = target.files?.[0];
  if (!file) {
    return;
  }

  const response = await uploadCurrentUserAvatar(file);
  user.value = response.data;
  target.value = "";
}
</script>
