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
              <el-option v-for="dict in biz_enable_status" :key="dict.value" :label="dict.label" :value="parseInt(dict.value)" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:adsUserControl:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:adsUserControl:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:adsUserControl:remove']">删除</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="dataList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="操作" align="center" width="180">
          <template #default="scope">
            <el-tooltip content="JSON" placement="top">
              <el-button link type="primary" icon="Comment" @click="handleJson(scope.row)" v-hasPermi="['business:adsUserControl:query']" />
            </el-tooltip>
            <el-tooltip content="Redis标记" placement="top">
              <el-button link type="primary" icon="Coin" @click="handleRedisMark(scope.row)" v-hasPermi="['business:adsUserControl:query']" />
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:adsUserControl:edit']" />
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:adsUserControl:remove']" />
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="应用包" align="center" prop="packageId" min-width="160">
          <template #default="scope">
            <span>{{ packageLabel(scope.row.packageId) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="版本集人数上限" align="center" prop="threshold" width="130" />
        <el-table-column label="白名单userId" align="center" prop="testUserIds" min-width="160" show-overflow-tooltip />
        <el-table-column label="后门userId" align="center" prop="forceUserIds" min-width="160" show-overflow-tooltip />
        <el-table-column label="DP强制设备" align="center" prop="dpForceDeviceIds" min-width="160" show-overflow-tooltip />
        <el-table-column label="后门类型" align="center" prop="forceUserType" width="100">
          <template #default="scope">
            <dict-tag :options="user_type" :value="scope.row.forceUserType" />
          </template>
        </el-table-column>
        <el-table-column label="状态" align="center" prop="status" width="90">
          <template #default="scope">
            <dict-tag :options="biz_enable_status" :value="scope.row.status" />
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

    <el-dialog :title="dialog.title" v-model="dialog.visible" width="620px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="140px">
        <el-form-item label="应用包" prop="packageId">
          <el-select v-model="form.packageId" placeholder="请选择应用包（一包一条，无ALL）" style="width: 100%">
            <el-option v-for="item in packageOptions" :key="item.packageId" :label="item.packageAlias" :value="item.packageId" />
          </el-select>
        </el-form-item>
        <el-form-item label="版本集人数上限" prop="threshold">
          <el-input-number v-model="form.threshold" :min="1" controls-position="right" style="width: 100%" />
          <div class="el-form-item-tip">仅约束「包+版本」非广告 Redis 人数；整包集合不限</div>
        </el-form-item>
        <el-form-item label="白名单userId" prop="testUserIds">
          <el-input v-model="form.testUserIds" type="textarea" :rows="2" placeholder="多个用 | 分隔；名单内不受非广告强制" />
        </el-form-item>
        <el-form-item label="后门userId" prop="forceUserIds">
          <el-input v-model="form.forceUserIds" type="textarea" :rows="2" placeholder="多个用 | 分隔；命中则直接返回后门类型（不写库）" />
        </el-form-item>
        <el-form-item label="后门类型" prop="forceUserType">
          <el-select v-model="form.forceUserType" placeholder="请选择后门用户类型" style="width: 100%">
            <el-option v-for="dict in user_type" :key="dict.value" :label="dict.label" :value="parseInt(dict.value)" />
          </el-select>
        </el-form-item>
        <el-form-item label="DP强制设备" prop="dpForceDeviceIds">
          <el-input
            v-model="form.dpForceDeviceIds"
            type="textarea"
            :rows="4"
            placeholder="一行一个 deviceId；命中则 init 返回 dpForce=1"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option v-for="dict in biz_enable_status" :key="dict.value" :label="dict.label" :value="parseInt(dict.value)" />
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
    <el-dialog title="非广告 Redis 标记" v-model="redisDialog.visible" width="680px" append-to-body>
      <div v-loading="redisLoading">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="应用包">{{ packageLabel(redisMark?.packageId) }}</el-descriptions-item>
          <el-descriptions-item label="包名">{{ redisMark?.packageName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="整包标记人数">
            <span>{{ redisMark?.packageSize ?? 0 }}</span>
            <el-button
              class="ml-3"
              type="danger"
              link
              v-hasPermi="['business:adsUserControl:edit']"
              @click="handleClearPackageMark"
            >
              清空整包
            </el-button>
          </el-descriptions-item>
        </el-descriptions>
        <div class="mt-4 mb-2">包+版本标记集合</div>
        <el-table :data="redisMark?.versions || []" size="small" empty-text="暂无版本标记">
          <el-table-column label="应用版本" prop="appVersion" min-width="140" />
          <el-table-column label="人数" prop="size" width="100" align="center" />
          <el-table-column label="操作" width="100" align="center">
            <template #default="scope">
              <el-button
                type="danger"
                link
                v-hasPermi="['business:adsUserControl:edit']"
                @click="handleClearVersionMark(scope.row.appVersion)"
              >
                清空
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <template #footer>
        <el-button @click="redisDialog.visible = false">关闭</el-button>
        <el-button type="primary" :loading="redisLoading" @click="refreshRedisMark">刷新</el-button>
      </template>
    </el-dialog>
  </div>
  <JsonView v-model="showJsonDialog" :data="jsonData" title="广告用户控制详情" />
</template>

<script setup name="AdsUserControl" lang="ts">
import {
  addAdsUserControl,
  clearAdsRedisPackageMark,
  clearAdsRedisPackageVersionMark,
  delAdsUserControl,
  getAdsRedisMark,
  getAdsUserControl,
  getAdsUserControlJson,
  listAdsUserControl,
  AdsRedisMarkVO,
  AdsUserControlForm,
  AdsUserControlQuery,
  AdsUserControlVO,
  updateAdsUserControl
} from '@/api/business/user/adsUserControl';
import { PackageConfigVO, selectPackageConfig } from '@/api/business/base/packageConfig/index';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const { biz_enable_status, user_type } = toRefs<any>(proxy?.useDict('biz_enable_status', 'user_type'));

const packageOptions = ref<PackageConfigVO[]>([]);
const dataList = ref<AdsUserControlVO[]>([]);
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
const redisDialog = reactive<DialogOption>({ visible: false, title: '' });
const redisLoading = ref(false);
const redisMark = ref<AdsRedisMarkVO | null>(null);
const redisMarkId = ref<string | number | undefined>(undefined);

const initFormData: AdsUserControlForm = {
  id: undefined,
  packageId: undefined,
  threshold: 20,
  testUserIds: '',
  forceUserIds: '',
  forceUserType: 0,
  dpForceDeviceIds: '',
  status: 1
};

const data = reactive<PageData<AdsUserControlForm, AdsUserControlQuery>>({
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
    threshold: [{ required: true, message: '版本集人数上限不能为空', trigger: 'blur' }],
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
  const res = await listAdsUserControl(queryParams.value).finally(() => {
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

const handleSelectionChange = (selection: AdsUserControlVO[]) => {
  ids.value = selection.map((item) => item.id as string | number);
  single.value = selection.length !== 1;
  multiple.value = !selection.length;
};

const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = '新增广告用户控制';
};

const handleUpdate = async (row?: AdsUserControlVO) => {
  reset();
  const _id = row?.id || ids.value[0];
  const res = await getAdsUserControl(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = '修改广告用户控制';
};

const handleJson = async (row?: AdsUserControlVO) => {
  const _id = row?.id || ids.value[0];
  const res = await getAdsUserControlJson(_id);
  jsonData.value = res.data;
  showJsonDialog.value = true;
};

const refreshRedisMark = async () => {
  if (redisMarkId.value == null) {
    return;
  }
  redisLoading.value = true;
  try {
    const res = await getAdsRedisMark(redisMarkId.value);
    redisMark.value = res.data || null;
  } finally {
    redisLoading.value = false;
  }
};

const handleRedisMark = async (row?: AdsUserControlVO) => {
  redisMarkId.value = row?.id || ids.value[0];
  redisMark.value = null;
  redisDialog.visible = true;
  await refreshRedisMark();
};

const handleClearPackageMark = async () => {
  if (redisMarkId.value == null) {
    return;
  }
  await proxy?.$modal.confirm('确认清空该包「整包」非广告 Redis 标记？此操作不可恢复。');
  await clearAdsRedisPackageMark(redisMarkId.value);
  proxy?.$modal.msgSuccess('已清空整包标记');
  await refreshRedisMark();
};

const handleClearVersionMark = async (appVersion?: string) => {
  if (redisMarkId.value == null || !appVersion) {
    return;
  }
  await proxy?.$modal.confirm('确认清空版本「' + appVersion + '」的非广告 Redis 标记？此操作不可恢复。');
  await clearAdsRedisPackageVersionMark(redisMarkId.value, appVersion);
  proxy?.$modal.msgSuccess('已清空版本标记');
  await refreshRedisMark();
};

const submitForm = () => {
  formRef.value?.validate(async (valid: boolean) => {
    if (!valid) {
      return;
    }
    buttonLoading.value = true;
    if (form.value.id) {
      await updateAdsUserControl(form.value).finally(() => (buttonLoading.value = false));
    } else {
      await addAdsUserControl(form.value).finally(() => (buttonLoading.value = false));
    }
    proxy?.$modal.msgSuccess('操作成功');
    dialog.visible = false;
    await getList();
  });
};

const handleDelete = async (row?: AdsUserControlVO) => {
  const _ids = row?.id || ids.value;
  await proxy?.$modal.confirm('是否确认删除广告用户控制编号为"' + _ids + '"的数据项？').finally(() => (loading.value = false));
  await delAdsUserControl(_ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

onMounted(() => {
  loadPackages();
  getList();
});
</script>
