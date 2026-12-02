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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:noticeConf:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:noticeConf:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:noticeConf:remove']">删除</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="dataList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="操作" align="center" width="140">
          <template #default="scope">
            <el-tooltip content="JSON" placement="top">
              <el-button link type="primary" icon="Comment" @click="handleJson(scope.row)" v-hasPermi="['business:noticeConf:query']" />
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:noticeConf:edit']" />
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:noticeConf:remove']" />
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="应用包" align="center" prop="packageId" min-width="140">
          <template #default="scope">
            <span>{{ packageLabel(scope.row.packageId) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="触发时段" align="center" prop="triggerTimeSlot" width="130">
          <template #default="scope">
            <dict-tag :options="notice_trigger_time_slot" :value="scope.row.triggerTimeSlot" />
          </template>
        </el-table-column>
        <el-table-column label="版本窗[>=,<)" align="center" min-width="140">
          <template #default="scope">
            <span>{{ scope.row.minVersion }} ~ {{ scope.row.maxVersion }}</span>
          </template>
        </el-table-column>
        <el-table-column label="间隔ms" align="center" prop="sendInterval" width="90" />
        <el-table-column label="数据类型" align="center" prop="pushDataType" width="110">
          <template #default="scope">
            <dict-tag :options="push_data_type" :value="scope.row.pushDataType" />
          </template>
        </el-table-column>
        <el-table-column label="推送方式" align="center" prop="noticeType" width="100">
          <template #default="scope">
            <dict-tag :options="push_notice_type" :value="scope.row.noticeType" />
          </template>
        </el-table-column>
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
      <el-form ref="formRef" :model="form" :rules="rules" label-width="130px">
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="应用包" prop="packageId">
              <el-select v-model="form.packageId" placeholder="请选择应用包" style="width: 100%">
                <el-option v-for="item in packageOptions" :key="item.packageId" :label="item.packageAlias" :value="item.packageId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
                <el-option v-for="dict in notice_enable_status" :key="dict.value" :label="dict.label" :value="parseInt(dict.value)" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="触发时间" prop="triggerTimeSlot">
              <el-select v-model="form.triggerTimeSlot" placeholder="请选择触发时段" style="width: 100%">
                <el-option
                  v-for="dict in notice_trigger_time_slot"
                  :key="dict.value"
                  :label="dict.label"
                  :value="parseInt(dict.value)"
                />
              </el-select>
              <div class="el-form-item-tip">
                每档约 10 分钟（小时内）；保存时在该档秒区间内随机落库，调度约每 10 分钟扫近 600 秒窗口。
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="发送间隔ms" prop="sendInterval">
              <el-input-number v-model="form.sendInterval" :min="1" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="起始版本(>=)" prop="minVersion">
              <el-input-number v-model="form.minVersion" :min="0" controls-position="right" style="width: 100%" />
              <div class="el-form-item-tip">0 表示不限制</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="截止版本(<)" prop="maxVersion">
              <el-input-number v-model="form.maxVersion" :min="0" controls-position="right" style="width: 100%" />
              <div class="el-form-item-tip">0 表示不限制；区间 [起始, 截止)</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="数据类型" prop="pushDataType">
              <el-select v-model="form.pushDataType" style="width: 100%">
                <el-option v-for="dict in push_data_type" :key="dict.value" :label="dict.label" :value="parseInt(dict.value)" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="推送方式" prop="noticeType">
              <el-select v-model="form.noticeType" placeholder="请选择推送方式" style="width: 100%">
                <el-option v-for="dict in push_notice_type" :key="dict.value" :label="dict.label" :value="parseInt(dict.value)" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开始小时" prop="beginHour">
              <el-input-number v-model="form.beginHour" :min="0" :max="23" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束小时" prop="endHour">
              <el-input-number v-model="form.endHour" :min="0" :max="23" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="指定小时" prop="assignHours">
              <el-input v-model="form.assignHours" placeholder="可选，用 | 分隔，如 10|12" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确定</el-button>
          <el-button @click="cancel">取消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
  <JsonView v-model="showJsonDialog" :data="jsonData" title="推送任务详情" />
</template>

<script setup name="NoticeConf" lang="ts">
import {
  addNoticeConf,
  delNoticeConf,
  getNoticeConf,
  getNoticeConfJson,
  listNoticeConf,
  NoticeConfForm,
  NoticeConfQuery,
  NoticeConfVO,
  updateNoticeConf
} from '@/api/business/push/noticeConf';
import { PackageConfigVO, selectPackageConfig } from '@/api/business/base/packageConfig/index';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const { push_notice_type, notice_enable_status, push_data_type, notice_trigger_time_slot } = toRefs<any>(
  proxy?.useDict('push_notice_type', 'notice_enable_status', 'push_data_type', 'notice_trigger_time_slot')
);

const packageOptions = ref<PackageConfigVO[]>([]);
const dataList = ref<NoticeConfVO[]>([]);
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

const initFormData: NoticeConfForm = {
  id: undefined,
  packageId: undefined,
  minVersion: 0,
  maxVersion: 0,
  triggerTimeSlot: 0,
  status: 1,
  sendInterval: 1,
  pushDataType: 1,
  noticeType: 0,
  assignHours: '',
  beginHour: 0,
  endHour: 0
};

const data = reactive<PageData<NoticeConfForm, NoticeConfQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    packageId: undefined,
    status: undefined,
    pushDataType: undefined,
    params: {}
  },
  rules: {
    packageId: [{ required: true, message: '应用包不能为空', trigger: 'change' }],
    triggerTimeSlot: [{ required: true, message: '触发时间不能为空', trigger: 'change' }],
    status: [{ required: true, message: '状态不能为空', trigger: 'change' }],
    noticeType: [{ required: true, message: '推送方式不能为空', trigger: 'change' }]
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
  const res = await listNoticeConf(queryParams.value).finally(() => {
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

const handleSelectionChange = (selection: NoticeConfVO[]) => {
  ids.value = selection.map((item) => item.id as string | number);
  single.value = selection.length !== 1;
  multiple.value = !selection.length;
};

const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = '新增推送任务';
};

const handleUpdate = async (row?: NoticeConfVO) => {
  reset();
  const _id = row?.id || ids.value[0];
  const res = await getNoticeConf(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = '修改推送任务';
};

const handleJson = async (row?: NoticeConfVO) => {
  const _id = row?.id || ids.value[0];
  const res = await getNoticeConfJson(_id);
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
      await updateNoticeConf(form.value).finally(() => (buttonLoading.value = false));
    } else {
      await addNoticeConf(form.value).finally(() => (buttonLoading.value = false));
    }
    proxy?.$modal.msgSuccess('操作成功');
    dialog.visible = false;
    await getList();
  });
};

const handleDelete = async (row?: NoticeConfVO) => {
  const _ids = row?.id || ids.value;
  await proxy?.$modal.confirm('是否确认删除推送任务编号为"' + _ids + '"的数据项？').finally(() => (loading.value = false));
  await delNoticeConf(_ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

onMounted(() => {
  loadPackages();
  getList();
});
</script>
