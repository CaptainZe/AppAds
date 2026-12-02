<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="search">
        <el-form ref="queryFormRef" :model="queryParams" :inline="true" label-width="90px">
          <el-form-item label="应用包" prop="packageId">
            <el-select v-model="queryParams.packageId" placeholder="请选择应用包" clearable style="width: 220px">
              <el-option v-for="item in packageOptions" :key="item.packageId" :label="item.packageAlias" :value="item.packageId" />
            </el-select>
          </el-form-item>
          <el-form-item label="类型" prop="type">
            <el-select v-model="queryParams.type" placeholder="类型" clearable style="width: 140px">
              <el-option v-for="dict in push_data_type" :key="dict.value" :label="dict.label" :value="parseInt(dict.value)" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="queryParams.status" placeholder="状态" clearable style="width: 140px">
              <el-option v-for="dict in notice_enable_status" :key="dict.value" :label="dict.label" :value="parseInt(dict.value)" />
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
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:noticeVideo:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:noticeVideo:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:noticeVideo:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['business:noticeVideo:export']">导出</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Upload" @click="handleImport" v-hasPermi="['business:noticeVideo:import']">导入</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="dataList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="操作" align="center" width="140">
          <template #default="scope">
            <el-tooltip content="JSON" placement="top">
              <el-button link type="primary" icon="Comment" @click="handleJson(scope.row)" v-hasPermi="['business:noticeVideo:query']" />
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:noticeVideo:edit']" />
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:noticeVideo:remove']" />
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="应用包" align="center" prop="packageId" min-width="140">
          <template #default="scope">
            <span>{{ packageLabel(scope.row.packageId) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="类型" align="center" prop="type" width="100">
          <template #default="scope">
            <dict-tag :options="push_data_type" :value="scope.row.type" />
          </template>
        </el-table-column>
        <el-table-column label="封面" align="center" prop="imageUrl" width="90">
          <template #default="scope">
            <el-image v-if="scope.row.imageUrl" :src="scope.row.imageUrl" style="width: 40px; height: 40px" fit="cover" />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="视频地址" align="center" prop="url" min-width="200" show-overflow-tooltip>
          <template #default="scope">
            <el-link
              v-if="scope.row.url"
              type="primary"
              :href="scope.row.url"
              target="_blank"
              rel="noopener noreferrer"
              :underline="false"
            >
              {{ scope.row.url }}
            </el-link>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="排序" align="center" prop="orderNum" width="80" />
        <el-table-column label="状态" align="center" prop="status" width="90">
          <template #default="scope">
            <dict-tag :options="notice_enable_status" :value="scope.row.status" />
          </template>
        </el-table-column>
        <el-table-column label="更新时间" align="center" prop="updateTime" min-width="160">
          <template #default="scope">
            <span>{{ proxy.parseTime(scope.row.updateTime) }}</span>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </el-card>

    <el-dialog :title="dialog.title" v-model="dialog.visible" width="720px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="应用包" prop="packageId">
          <el-select v-model="form.packageId" placeholder="请选择应用包" style="width: 100%">
            <el-option v-for="item in packageOptions" :key="item.packageId" :label="item.packageAlias" :value="item.packageId" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" style="width: 100%">
            <el-option v-for="dict in push_data_type" :key="dict.value" :label="dict.label" :value="parseInt(dict.value)" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option v-for="dict in notice_enable_status" :key="dict.value" :label="dict.label" :value="parseInt(dict.value)" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序号" prop="orderNum">
          <el-input-number v-model="form.orderNum" :min="0" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="视频地址" prop="url">
          <el-input v-model="form.url" placeholder="视频 URL" />
        </el-form-item>
        <el-form-item label="封面" prop="imageUrl">
          <ImageUpload v-model="form.imageUrl" :limit="1" />
        </el-form-item>
        <el-form-item label="封面原图" prop="orgImageUrl">
          <ImageUpload v-model="form.orgImageUrl" :limit="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确定</el-button>
          <el-button @click="cancel">取消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
  <JsonView v-model="showJsonDialog" :data="jsonData" title="推送视频详情" />
  <DataImport
    v-model="upload.open"
    title="推送视频导入"
    :url="upload.url"
    template-url="business/noticeVideo/importTemplate"
    template-file-name="noticeVideo_template.xlsx"
    :default-update-support="1"
    @success="handleFileSuccess"
  />
</template>

<script setup name="NoticeVideo" lang="ts">
import {
  addNoticeVideo,
  delNoticeVideo,
  getNoticeVideo,
  getNoticeVideoJson,
  listNoticeVideo,
  NoticeVideoForm,
  NoticeVideoQuery,
  NoticeVideoVO,
  updateNoticeVideo
} from '@/api/business/push/noticeVideo';
import { PackageConfigVO, selectPackageConfigWithAll } from '@/api/business/base/packageConfig/index';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const { notice_enable_status, push_data_type } = toRefs<any>(proxy?.useDict('notice_enable_status', 'push_data_type'));

const packageOptions = ref<PackageConfigVO[]>([]);
const dataList = ref<NoticeVideoVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const showJsonDialog = ref(false);
const jsonData = ref<any>(null);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const formRef = ref<ElFormInstance>();
const dialog = reactive<DialogOption>({ visible: false, title: '' });
const upload = reactive({
  open: false,
  url: import.meta.env.VITE_APP_BASE_API + '/business/noticeVideo/import'
});

const initFormData: NoticeVideoForm = {
  id: undefined,
  packageId: undefined,
  type: 1,
  imageUrl: '',
  orgImageUrl: '',
  url: '',
  orderNum: 0,
  status: 1
};

const data = reactive<PageData<NoticeVideoForm, NoticeVideoQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    packageId: undefined,
    type: undefined,
    status: undefined,
    params: {}
  },
  rules: {
    packageId: [{ required: true, message: '应用包不能为空', trigger: 'change' }],
    type: [{ required: true, message: '类型不能为空', trigger: 'change' }],
    url: [{ required: true, message: '视频地址不能为空', trigger: 'blur' }],
    status: [{ required: true, message: '状态不能为空', trigger: 'change' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

const packageLabel = (packageId?: string | number) =>
  packageOptions.value.find((item) => String(item.packageId) === String(packageId ?? ''))?.packageAlias ||
  (packageId != null && packageId !== '' ? String(packageId) : '-');

const loadPackages = async () => {
  const res = await selectPackageConfigWithAll();
  packageOptions.value = res.data || [];
};

const getList = async () => {
  loading.value = true;
  const res = await listNoticeVideo(queryParams.value).finally(() => {
    loading.value = false;
  });
  dataList.value = res.rows;
  total.value = res.total;
};

const cancel = () => {
  reset();
  dialog.visible = false;
};

const reset = () => {
  form.value = { ...initFormData };
  formRef.value?.resetFields();
};

const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
};

const resetQuery = () => {
  queryFormRef.value?.resetFields();
  handleQuery();
};

const handleSelectionChange = (selection: NoticeVideoVO[]) => {
  ids.value = selection.map((item) => item.id as string | number);
  single.value = selection.length !== 1;
  multiple.value = !selection.length;
};

const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = '新增推送视频';
};

const handleUpdate = async (row?: NoticeVideoVO) => {
  reset();
  const _id = row?.id || ids.value[0];
  const res = await getNoticeVideo(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = '修改推送视频';
};

const handleJson = async (row?: NoticeVideoVO) => {
  const _id = row?.id || ids.value[0];
  const res = await getNoticeVideoJson(_id);
  jsonData.value = res.data;
  showJsonDialog.value = true;
};

const submitForm = () => {
  formRef.value?.validate(async (valid: boolean) => {
    if (!valid) {
      return;
    }
    buttonLoading.value = true;
    if (form.value.id) {
      await updateNoticeVideo(form.value).finally(() => (buttonLoading.value = false));
    } else {
      await addNoticeVideo(form.value).finally(() => (buttonLoading.value = false));
    }
    proxy?.$modal.msgSuccess('操作成功');
    dialog.visible = false;
    await getList();
  });
};

const handleDelete = async (row?: NoticeVideoVO) => {
  const _ids = row?.id || ids.value;
  await proxy?.$modal.confirm('是否确认删除推送视频编号为"' + _ids + '"的数据项？').finally(() => (loading.value = false));
  await delNoticeVideo(_ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

const handleExport = () => {
  proxy?.download('business/noticeVideo/export', { ...queryParams.value }, `noticeVideo_${new Date().getTime()}.xlsx`);
};

const handleImport = () => {
  upload.open = true;
};

const handleFileSuccess = () => {
  upload.open = false;
  getList();
};

onMounted(() => {
  loadPackages();
  getList();
});
</script>
