<template>
  <div :class="{ 'has-logo': showLogo }" :style="{ backgroundColor: bgColor }">
    <logo v-if="showLogo" :collapse="isCollapse" />
    <el-scrollbar :class="sideTheme" wrap-class="scrollbar-wrapper">
      <el-menu
        ref="menuRef"
        key="sidebar-menu"
        :default-active="menuActiveIndex"
        :collapse="isCollapse"
        :background-color="bgColor"
        :text-color="textColor"
        :unique-opened="true"
        :active-text-color="theme"
        :collapse-transition="false"
        :popper-offset="12"
        mode="vertical"
      >
        <sidebar-item v-for="(r, index) in sidebarRouters" :key="`${r.path}-${index}`" :item="r" :base-path="r.path" />
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script setup lang="ts">
import Logo from './Logo.vue';
import SidebarItem from './SidebarItem.vue';
import variables from '@/assets/styles/variables.module.scss';
import {useAppStore} from '@/store/modules/app';
import {useSettingsStore} from '@/store/modules/settings';
import {usePermissionStore} from '@/store/modules/permission';
import {RouteRecordRaw} from 'vue-router';

defineOptions({
  name: 'SideBar'
});

const route = useRoute();
const appStore = useAppStore();
const settingsStore = useSettingsStore();
const permissionStore = usePermissionStore();

// 使用 shallowRef 来避免深度响应式，减少不必要的重新渲染
const sidebarRoutersRef = shallowRef<RouteRecordRaw[]>([]);
watch(() => permissionStore.getSidebarRoutes(), (newRoutes) => {
  // 只有当路由列表真正改变时才更新
  if (JSON.stringify(newRoutes.map(r => r.path)) !== JSON.stringify(sidebarRoutersRef.value.map(r => r.path))) {
    sidebarRoutersRef.value = newRoutes;
  }
}, { immediate: true, deep: false });

const sidebarRouters = computed(() => sidebarRoutersRef.value);

const showLogo = computed(() => settingsStore.sidebarLogo);
const sideTheme = computed(() => settingsStore.sideTheme);
const theme = computed(() => settingsStore.theme);
const isCollapse = computed(() => !appStore.sidebar.opened);

// 使用 ref 引用菜单组件
const menuRef = ref<InstanceType<typeof import('element-plus').ElMenu>>();

// 使用稳定的 ref 存储 activeIndex，减少响应式更新
const menuActiveIndex = ref<string>('');

let updateTimer: ReturnType<typeof setTimeout> | null = null;

// 监听路由变化，延迟更新 activeIndex，避免菜单重新渲染
watch(() => {
  const { meta, path } = route;
  return meta.activeMenu || path;
}, (newActiveMenu) => {
  // 如果值相同，不更新
  if (newActiveMenu === menuActiveIndex.value) return;
  
  // 清除之前的定时器
  if (updateTimer) {
    clearTimeout(updateTimer);
  }
  
  // 最小延迟更新，确保路由切换和 DOM 更新完成
  // 缩短延迟时间，让菜单状态更快更新
  nextTick(() => {
    updateTimer = setTimeout(() => {
      menuActiveIndex.value = newActiveMenu;
      updateTimer = null;
    }, 10);
  });
}, { immediate: true });

const bgColor = computed(() => (sideTheme.value === 'theme-dark' ? variables.menuBackground : variables.menuLightBackground));
const textColor = computed(() => (sideTheme.value === 'theme-dark' ? variables.menuColor : variables.menuLightColor));

// 组件卸载时清理定时器
onBeforeUnmount(() => {
  if (updateTimer) {
    clearTimeout(updateTimer);
    updateTimer = null;
  }
});
</script>

<style lang="scss" scoped>
// 完全禁用所有菜单相关的过渡动画，让菜单立即展开
:deep(.el-menu--inline) {
  transition: none !important;
  transition-duration: 0s !important;
  animation: none !important;
  animation-duration: 0s !important;
}

:deep(.el-sub-menu) {
  .el-menu--inline {
    transition: none !important;
    transition-duration: 0s !important;
    animation: none !important;
    animation-duration: 0s !important;
  }
  
  &.is-opened .el-menu--inline {
    transition: none !important;
    transition-duration: 0s !important;
    animation: none !important;
    animation-duration: 0s !important;
  }
  
  &:not(.is-opened) .el-menu--inline {
    transition: none !important;
    transition-duration: 0s !important;
    animation: none !important;
    animation-duration: 0s !important;
  }
}

:deep(.el-sub-menu__icon-arrow) {
  transition: transform 0s !important;
  transition-duration: 0s !important;
}

:deep(.el-menu-item) {
  transition: none !important;
  transition-duration: 0s !important;
}

// 覆盖所有可能的过渡属性
:deep(*) {
  &[style*="transition"],
  &[style*="animation"] {
    transition: none !important;
    animation: none !important;
  }
}
</style>
