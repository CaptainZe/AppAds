<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="search">
        <el-form ref="queryFormRef" :model="queryParams" :inline="true" label-width="100px">
          <el-form-item label="应用包" prop="packageId">
            <el-select v-model="queryParams.packageId" placeholder="请选择应用包" clearable style="width: 220px">
              <el-option v-for="item in packageOptions" :key="item.packageId" :label="item.packageAlias" :value="item.packageId" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:noticeUserConf:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:noticeUserConf:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:noticeUserConf:remove']">删除</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="dataList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="操作" align="center" width="140">
          <template #default="scope">
            <el-tooltip content="JSON" placement="top">
              <el-button link type="primary" icon="Comment" @click="handleJson(scope.row)" v-hasPermi="['business:noticeUserConf:query']" />
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:noticeUserConf:edit']" />
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:noticeUserConf:remove']" />
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="应用包" align="center" prop="packageId" min-width="160">
          <template #default="scope">
            <span>{{ packageLabel(scope.row.packageId) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="起始版本(>=)" align="center" prop="minVersion" width="120" />
        <el-table-column label="最大活跃天数" align="center" prop="activeDays" width="120" />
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

    <el-dialog :title="dialog.title" v-model="dialog.visible" width="560px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="130px">
        <el-form-item label="应用包" prop="packageId">
          <el-select v-model="form.packageId" placeholder="请选择应用包（一包一条）" style="width: 100%">
            <el-option v-for="item in packageOptions" :key="item.packageId" :label="item.packageAlias" :value="item.packageId" />
          </el-select>
        </el-form-item>
        <el-form-item label="起始版本(>=)" prop="minVersion">
          <el-input-number v-model="form.minVersion" :min="0" controls-position="right" style="width: 100%" />
          <div class="el-form-item-tip">0 表示不限制</div>
        </el-form-item>
        <el-form-item label="最大活跃天数" prop="activeDays">
          <el-input-number v-model="form.activeDays" :min="0" controls-position="right" style="width: 100%" />
          <div class="el-form-item-tip">0 表示不限制</div>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option v-for="dict in notice_enable_status" :key="dict.value" :label="dict.label" :value="parseInt(dict.value)" />
          </el-select>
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
  <JsonView v-model="showJsonDialog" :data="jsonData" title="用户队列配置详情" />
</template>

<script setup name="NoticeUserConf" lang="ts">
import {
  addNoticeUserConf,
  delNoticeUserConf,
  getNoticeUserConf,
  getNoticeUserConfJson,
  listNoticeUserConf,
  NoticeUserConfForm,
  NoticeUserConfQuery,
  NoticeUserConfVO,
  updateNoticeUserConf
} from '@/api/business/push/noticeUserConf';
import { PackageConfigVO, selectPackageConfig } from '@/api/business/base/packageConfig/index';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const { notice_enable_status } = toRefs<any>(proxy?.useDict('notice_enable_status'));

const packageOptions = ref<PackageConfigVO[]>([]);
const dataList = ref<NoticeUserConfVO[]>([]);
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

const initFormData: NoticeUserConfForm = {
  id: undefined,
  packageId: undefined,
  minVersion: 0,
  activeDays: 0,
  status: 1
};

const data = reactive<PageData<NoticeUserConfForm, NoticeUserConfQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    packageId: undefined,
    status: undefined,
    params: {}
  },
  rules: {
    packageId: [{ required: true, message: '应用包不能为空', trigger: 'change' }],
    status: [{ required: true, message: '状态不能为空', trigger: 'change' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

const packageLabel = (packageId?: string) => packageOptions.value.find((item) => item.packageId === packageId)?.packageAlias || packageId || '-';

const loadPackages = async () => {
  const res = await selectPackageConfig();
  packageOptions.value = res.data || [];
};

const getList = async () => {
  loading.value = true;
  const res = await listNoticeUserConf(queryParams.value).finally(() => {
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

const handleSelectionChange = (selection: NoticeUserConfVO[]) => {
  ids.value = selection.map((item) => item.id as string | number);
  single.value = selection.length !== 1;
  multiple.value = !selection.length;
};

const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = '新增用户队列配置';
};

const handleUpdate = async (row?: NoticeUserConfVO) => {
  reset();
  const _id = row?.id || ids.value[0];
  const res = await getNoticeUserConf(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = '修改用户队列配置';
};

const handleJson = async (row?: NoticeUserConfVO) => {
  const _id = row?.id || ids.value[0];
  const res = await getNoticeUserConfJson(_id);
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
      await updateNoticeUserConf(form.value).finally(() => (buttonLoading.value = false));
    } else {
      await addNoticeUserConf(form.value).finally(() => (buttonLoading.value = false));
    }
    proxy?.$modal.msgSuccess('操作成功');
    dialog.visible = false;
    await getList();
  });
};

const handleDelete = async (row?: NoticeUserConfVO) => {
  const _ids = row?.id || ids.value;
  await proxy?.$modal.confirm('是否确认删除用户队列配置编号为"' + _ids + '"的数据项？').finally(() => (loading.value = false));
  await delNoticeUserConf(_ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

onMounted(() => {
  loadPackages();
  getList();
});
</script>
