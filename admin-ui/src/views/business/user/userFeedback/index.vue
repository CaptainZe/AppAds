<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter"
      :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div class="search" v-show="showSearch">
        <el-form :model="queryParams" ref="queryFormRef" :inline="true" label-width="86px">
          <el-form-item label="用户ID" prop="userId">
            <el-input v-model="queryParams.userId" placeholder="请输入用户ID" clearable style="width: 220px"
              @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="内容" prop="content">
            <el-input v-model="queryParams.content" placeholder="反馈内容" clearable style="width: 220px"
              @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="平台" prop="platform">
            <el-select v-model="queryParams.platform" placeholder="请选择平台" clearable style="width: 160px">
              <el-option v-for="dict in client_os" :key="dict.value" :label="dict.label" :value="Number(dict.value)" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
    </transition>
    <el-card shadow="never">
      <template #header>
        <el-row :gutter="10">
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport"
              v-hasPermi="['business:userFeedback:export']">导出</el-button>
          </el-col>
        </el-row>
      </template>
      <el-table v-loading="loading" :data="feedbackList">
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="110" fixed="left">
          <template #default="scope">
            <el-tooltip content="详情" placement="top">
              <el-button link type="primary" icon="View" @click="handleDetail(scope.row)"
                v-hasPermi="['business:userFeedback:query']" />
            </el-tooltip>
            <el-tooltip content="JSON" placement="top">
              <el-button link type="primary" icon="Comment" @click="handleJson(scope.row)"
                v-hasPermi="['business:userFeedback:query']" />
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="ID" align="center" prop="id" width="90" />
        <el-table-column label="用户ID" align="center" prop="userId" width="120" />
        <el-table-column label="归属应用" align="center" prop="packageName" min-width="140" show-overflow-tooltip>
          <template #default="scope">{{ scope.row.packageName || scope.row.packageId || '-' }}</template>
        </el-table-column>
        <el-table-column label="问题描述" align="center" prop="content" min-width="260" show-overflow-tooltip />
        <el-table-column label="邮箱" align="center" prop="email" min-width="160" show-overflow-tooltip>
          <template #default="scope">{{ scope.row.email || '-' }}</template>
        </el-table-column>
        <el-table-column label="附件" align="center" prop="files" min-width="140" show-overflow-tooltip>
          <template #default="scope">{{ scope.row.files || '-' }}</template>
        </el-table-column>
        <el-table-column label="版本号" align="center" prop="appVersion" width="120" />
        <el-table-column label="平台" align="center" prop="platform" width="110">
          <template #default="scope">
            <dict-tag :options="client_os" :value="scope.row.platform" />
          </template>
        </el-table-column>
        <el-table-column label="设备型号" align="center" prop="deviceModel" min-width="160" show-overflow-tooltip />
        <el-table-column label="反馈时间" align="center" prop="createTime" width="180">
          <template #default="scope">
            <span>{{ proxy?.parseTime(scope.row.createTime) }}</span>
          </template>
        </el-table-column>
      </el-table>
      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <el-dialog title="反馈详情" v-model="detailDialog.visible" width="820px" append-to-body>
      <el-descriptions v-if="feedbackDetail" :column="2" border>
        <el-descriptions-item label="反馈ID">{{ feedbackDetail.id }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ feedbackDetail.userId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="归属应用">{{ feedbackDetail.packageName || feedbackDetail.packageId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="平台">
          <dict-tag :options="client_os" :value="feedbackDetail.platform" />
        </el-descriptions-item>
        <el-descriptions-item label="版本号">{{ feedbackDetail.appVersion || '-' }}</el-descriptions-item>
        <el-descriptions-item label="系统版本">{{ feedbackDetail.osVersion || '-' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱" :span="2">{{ feedbackDetail.email || '-' }}</el-descriptions-item>
        <el-descriptions-item label="问题描述" :span="2">
          <span class="pre-line">{{ feedbackDetail.content || '-' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="附件" :span="2">{{ feedbackDetail.files || '-' }}</el-descriptions-item>
        <el-descriptions-item label="设备型号">{{ feedbackDetail.deviceModel || '-' }}</el-descriptions-item>
        <el-descriptions-item label="IP">{{ feedbackDetail.ip || '-' }}</el-descriptions-item>
        <el-descriptions-item label="语言/国家">{{ feedbackDetail.appLang || '-' }} / {{ feedbackDetail.country || '-' }}</el-descriptions-item>
        <el-descriptions-item label="反馈时间" :span="2">{{ proxy?.parseTime(feedbackDetail.createTime) || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailDialog.visible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
    <JsonView v-model="showJsonDialog" :data="jsonData" title="反馈数据详情" />
  </div>
</template>

<script setup name="UserFeedback" lang="ts">
import {
  UserFeedbackQuery,
  UserFeedbackVO,
  getUserFeedback,
  getUserFeedbackJson,
  listUserFeedback
} from '@/api/business/user/userFeedback/index';

const showJsonDialog = ref(false);
const jsonData = ref<any>(null);
const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const { client_os } = toRefs<any>(proxy?.useDict('client_os'));

const feedbackList = ref<UserFeedbackVO[]>([]);
const feedbackDetail = ref<UserFeedbackVO>();
const loading = ref(true);
const showSearch = ref(true);
const total = ref(0);
const queryFormRef = ref<ElFormInstance>();

const detailDialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const data = reactive<PageData<any, UserFeedbackQuery>>({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    userId: undefined,
    content: undefined,
    platform: undefined,
    params: {}
  },
  rules: {}
});
const { queryParams } = toRefs(data);

const getList = async () => {
  loading.value = true;
  try {
    const res = await listUserFeedback(queryParams.value);
    feedbackList.value = res.rows;
    total.value = res.total;
  } finally {
    loading.value = false;
  }
};

const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
};

const resetQuery = () => {
  queryFormRef.value?.resetFields();
  handleQuery();
};

const handleDetail = async (row?: UserFeedbackVO) => {
  const res = await getUserFeedback(row?.id as string | number);
  feedbackDetail.value = res.data;
  detailDialog.visible = true;
};

const handleJson = async (row?: UserFeedbackVO) => {
  const res = await getUserFeedbackJson(row?.id as string | number);
  jsonData.value = res.data;
  showJsonDialog.value = true;
};

const handleExport = () => {
  proxy?.download('business/userFeedback/export', {
    ...queryParams.value
  }, `userFeedback_${new Date().getTime()}.xlsx`);
};

onMounted(() => {
  getList();
});
</script>

<style scoped>
.pre-line {
  white-space: pre-line;
}
</style>
