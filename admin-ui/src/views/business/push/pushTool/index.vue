<template>
  <div class="p-2">
    <el-card shadow="never" class="mb-3">
      <template #header>
        <span>刷新用户推送队列</span>
      </template>
      <el-form :inline="true" label-width="100px">
        <el-form-item label="应用包">
          <el-select v-model="refreshPackageId" placeholder="请选择应用包" clearable style="width: 240px">
            <el-option
              v-for="item in packageOptions"
              :key="String(item.packageId)"
              :label="item.packageAlias"
              :value="String(item.packageId)"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="refreshLoading" v-hasPermi="['business:pushTool:exec']" @click="handleRefresh">
            刷新队列
          </el-button>
        </el-form-item>
      </el-form>
      <div v-if="refreshResult" class="tip">结果：入队 {{ refreshResult.count ?? 0 }} 人（packageId={{ refreshResult.packageId }}）</div>
    </el-card>

    <el-card shadow="never" class="mb-3">
      <template #header>
        <span>指定用户推送</span>
      </template>
      <el-form :inline="true" label-width="100px">
        <el-form-item label="推送类型">
          <el-select v-model="testForm.pushDataType" placeholder="请选择" style="width: 200px">
            <el-option
              v-for="dict in push_data_type"
              :key="dict.value"
              :label="dict.label"
              :value="parseInt(dict.value)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="通知方式">
          <el-select v-model="testForm.noticeType" placeholder="默认通知" clearable style="width: 160px">
            <el-option
              v-for="dict in push_notice_type"
              :key="dict.value"
              :label="dict.label"
              :value="parseInt(dict.value)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="用户ID">
          <el-input v-model="testForm.userId" placeholder="userId" style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="testLoading" v-hasPermi="['business:pushTool:exec']" @click="handleTestPush">
            推送
          </el-button>
        </el-form-item>
      </el-form>
      <div v-if="testResult" class="tip">结果：发送 {{ testResult.count ?? 0 }}（userId={{ testResult.userId }}）</div>
    </el-card>

    <el-card shadow="never" class="mb-3">
      <template #header>
        <div class="card-head">
          <span>队列监控</span>
          <el-button
            type="primary"
            link
            :loading="queueLoading"
            v-hasPermi="['business:pushTool:list']"
            @click="handleQueueLen"
          >
            刷新
          </el-button>
        </div>
      </template>
      <el-descriptions :column="2" border class="mb-3" style="max-width: 640px">
        <el-descriptions-item label="事件队列">{{ queueInfo?.noticeEventLen ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="设备推送队列">{{ queueInfo?.pushMessageLen ?? '-' }}</el-descriptions-item>
      </el-descriptions>
      <div class="sub-title">用户待推队列（启用的用户队列配置）</div>
      <el-table v-loading="queueLoading" :data="queueInfo?.userQueues || []" border size="small" style="max-width: 640px">
        <el-table-column label="应用包" prop="packageAlias" min-width="160" />
        <el-table-column label="packageId" prop="packageId" min-width="120" />
        <el-table-column label="队列长度" prop="length" width="120" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup name="PushTool" lang="ts">
import { PackageConfigVO, selectPackageConfig } from '@/api/business/base/packageConfig/index';
import {
  PushToolQueue,
  PushToolResult,
  queueLen,
  refreshUserCache,
  testPush
} from '@/api/business/push/pushTool';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const { push_data_type, push_notice_type } = toRefs<any>(
  proxy?.useDict('push_data_type', 'push_notice_type')
);

const packageOptions = ref<PackageConfigVO[]>([]);
const refreshPackageId = ref<string>();
const refreshLoading = ref(false);
const testLoading = ref(false);
const queueLoading = ref(false);
const refreshResult = ref<PushToolResult>();
const testResult = ref<PushToolResult>();
const queueInfo = ref<PushToolQueue>();

const testForm = reactive({
  pushDataType: undefined as number | undefined,
  noticeType: undefined as number | undefined,
  userId: ''
});

const loadPackages = async () => {
  const res = await selectPackageConfig();
  packageOptions.value = res.data || [];
};

const handleRefresh = async () => {
  if (!refreshPackageId.value) {
    proxy?.$modal.msgWarning('请选择应用包');
    return;
  }
  refreshLoading.value = true;
  try {
    const res = await refreshUserCache(refreshPackageId.value);
    refreshResult.value = res.data;
    proxy?.$modal.msgSuccess('刷新完成');
    await handleQueueLen();
  } finally {
    refreshLoading.value = false;
  }
};

const handleTestPush = async () => {
  if (testForm.pushDataType == null) {
    proxy?.$modal.msgWarning('请选择推送类型');
    return;
  }
  if (!testForm.userId) {
    proxy?.$modal.msgWarning('请填写用户ID');
    return;
  }
  testLoading.value = true;
  try {
    const res = await testPush({
      userId: testForm.userId,
      pushDataType: testForm.pushDataType,
      noticeType: testForm.noticeType
    });
    testResult.value = res.data;
    proxy?.$modal.msgSuccess('已入队');
    await handleQueueLen();
  } finally {
    testLoading.value = false;
  }
};

const handleQueueLen = async () => {
  queueLoading.value = true;
  try {
    const res = await queueLen();
    queueInfo.value = res.data;
  } finally {
    queueLoading.value = false;
  }
};

onMounted(async () => {
  await loadPackages();
  await handleQueueLen();
});
</script>

<style scoped>
.tip {
  color: var(--el-text-color-secondary);
  font-size: 13px;
  margin-top: 4px;
}
.mb-3 {
  margin-bottom: 12px;
}
.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.sub-title {
  font-size: 13px;
  color: var(--el-text-color-regular);
  margin-bottom: 8px;
}
</style>
