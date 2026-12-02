<template>
  <el-config-provider :locale="appStore.locale" :size="appStore.size">
    <router-view :key="routerViewKey" />
  </el-config-provider>
</template>

<script setup lang="ts">
import { useSettingsStore } from '@/store/modules/settings';
import { handleThemeStyle } from '@/utils/theme';
import { useAppStore } from '@/store/modules/app';

const appStore = useAppStore();
const route = useRoute();
const LAYOUT_ROUTE_KEY = 'app-layout';
const NON_LAYOUT_ROOT_PATHS = new Set(['/login', '/401', '/redirect', '/:pathMatch(.*)*']);

// 后台菜单共用同一个 Layout key，避免跨一级目录切换时重建 Layout 导致页面缓存失效。
// 这里不能直接 import Layout，否则会和 router/index.ts 形成初始化循环引用。
const routerViewKey = computed(() => {
  const rootRoute = route.matched[0];
  const rootPath = rootRoute?.path || route.path;
  if (!NON_LAYOUT_ROOT_PATHS.has(rootPath)) {
    return LAYOUT_ROUTE_KEY;
  }
  return (rootRoute?.name || rootPath) as string;
});

onMounted(() => {
  nextTick(() => {
    // 初始化主题样式
    handleThemeStyle(useSettingsStore().theme);
  });
});
</script>