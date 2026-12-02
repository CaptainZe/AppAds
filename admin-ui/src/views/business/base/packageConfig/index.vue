<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter"
      :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div class="search" v-show="showSearch">
        <el-form :model="queryParams" ref="queryFormRef" :inline="true" label-width="68px">
          <el-form-item label="平台" prop="platform">
            <el-select v-model="queryParams.platform" placeholder="请选择平台" clearable>
              <el-option v-for="dict in client_os" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="分包名" prop="packageName">
            <el-input v-model="queryParams.packageName" placeholder="请输入分包名" clearable style="width: 240px"
              @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="包ID" prop="packageId" label-width="100px">
            <el-input v-model="queryParams.packageId" placeholder="请输入分包逻辑包ID" clearable style="width: 240px"
              @keyup.enter="handleQuery" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd"
              v-hasPermi="['business:packageConfig:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()"
              v-hasPermi="['business:packageConfig:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()"
              v-hasPermi="['business:packageConfig:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport"
              v-hasPermi="['business:packageConfig:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="packageConfigList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="JSON" placement="top">
              <el-button link type="primary" icon="Comment" @click="handleJson(scope.row)"
                v-hasPermi="['business:packageConfig:query']"></el-button>
            </el-tooltip>
            <el-tooltip content="复制" placement="top">
              <el-button link type="primary" icon="TopRight" @click="handleUpdate(scope.row, 'copy')"
                v-hasPermi="['business:packageConfig:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
                v-hasPermi="['business:packageConfig:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
                v-hasPermi="['business:packageConfig:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="主键ID" align="center" prop="id" v-if="false" />
        <el-table-column label="平台" align="center" prop="platform">
          <template #default="scope">
            <dict-tag :options="client_os" :value="scope.row.platform" />
          </template>
        </el-table-column>
        <el-table-column label="包名" align="center" prop="packageName" />
        <el-table-column label="包ID" align="center" prop="packageId" />
        <el-table-column label="包别名" align="center" prop="packageAlias" />
        <el-table-column label="默认国家" align="center" prop="defaultCountry">
          <template #default="scope">
            <dict-tag :options="app_support_country" :value="scope.row.defaultCountry" />
          </template>
        </el-table-column>
        <el-table-column label="支持的国家列表" align="center" prop="country" :width="300">
          <template #default="scope">
            <dict-tag :options="app_support_country" :value="scope.row.country ? scope.row.country.split(',') : []" />
          </template>
        </el-table-column>
        <el-table-column label="状态" align="center" prop="status">
          <template #default="scope">
            <dict-tag :options="package_config_status" :value="scope.row.status" />
          </template>
        </el-table-column>
        <el-table-column label="数据上报ID" align="center" prop="dataId" />
        <el-table-column label="推送凭证" align="center" prop="pushCertKey" :show-overflow-tooltip="true" min-width="140" />
        <el-table-column label="GCS域名" align="center" prop="gcsDomain" :show-overflow-tooltip="true" />
        <el-table-column label="创建时间" align="center" prop="createTime">
          <template #default="scope">
            <span>{{ proxy.parseTime(scope.row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="更新时间" align="center" prop="updateTime">
          <template #default="scope">
            <span>{{ proxy.parseTime(scope.row.updateTime) }}</span>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>

    <el-dialog :title="dialog.title" v-model="dialog.visible" width="800px" append-to-body>
      <el-form ref="packageConfigFormRef" :model="form" :rules="rules" label-width="130px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="分包名" prop="packageName">
              <el-input v-model="form.packageName" placeholder="请输入分包名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="平台" prop="platform">
              <el-select v-model="form.platform" placeholder="请选择平台">
                <el-option v-for="dict in client_os" :key="dict.value" :label="dict.label"
                  :value="parseInt(dict.value)"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="分包逻辑ID" prop="packageId">
              <el-input v-model="form.packageId" placeholder="请输入分包逻辑包ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分包别名" prop="packageAlias">
              <el-input v-model="form.packageAlias" placeholder="请输入分包别名" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="默认国家" prop="defaultCountry">
          <el-radio-group v-model="form.defaultCountry">
            <el-radio v-for="dict in app_support_country" :key="dict.value" :label="dict.value">{{ dict.label
              }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="支持的国家" prop="country">
          <el-checkbox-group v-model="countryArr">
            <el-checkbox v-for="dict in app_support_country" :key="dict.value" :label="dict.value">
              {{ dict.label }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="服务端Key" prop="serverKey">
          <el-input v-model="form.serverKey" placeholder="请求头部Sign签名使用" />
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="数据上报ID" prop="dataId">
              <el-input v-model="form.dataId" placeholder="请输入数据上报ID, 运营提供" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="数据上报Key" prop="dataKey">
              <el-input v-model="form.dataKey" placeholder="请输入数据上报Key, 运营提供" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="上报请求地址" prop="dataUrl">
          <el-input v-model="form.dataUrl" placeholder="请输入数据上报URL" />
        </el-form-item>
        <el-form-item label="GCS域名" prop="gcsDomain">
          <el-input v-model="form.gcsDomain" placeholder="请输入GCS对应的CDN域名" />
        </el-form-item>
        <el-form-item label="推送凭证" prop="pushCertKey">
          <el-select v-model="form.pushCertKey" placeholder="请选择推送凭证（biz_cert type=推送）" clearable filterable style="width: 100%">
            <el-option v-for="item in pushCertOptions" :key="item.certKey" :label="item.certKey" :value="item.certKey" />
          </el-select>
        </el-form-item>
        <template v-if="form.platform === 2">
          <el-row>
            <el-col :span="12">
              <el-form-item label="APNS Team ID" prop="apnsTeamId">
                <el-input v-model="form.apnsTeamId" placeholder="iOS APNS Team ID" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="APNS Key ID" prop="apnsKeyId">
                <el-input v-model="form.apnsKeyId" placeholder="iOS APNS Key ID（可与凭证 key 不同）" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="APNS Bundle ID" prop="apnsBundleId">
            <el-input v-model="form.apnsBundleId" placeholder="iOS Bundle ID / topic" />
          </el-form-item>
        </template>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态">
            <el-option v-for="dict in package_config_status" :key="dict.value" :label="dict.label"
              :value="parseInt(dict.value)"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
    <JsonView v-model="showJsonDialog" :data="jsonData" title="分包详情" />
  </div>
</template>

<script setup name="PackageConfig" lang="ts">
import {
  addPackageConfig,
  delPackageConfig,
  getPackageConfig,
  getPackageConfigJson,
  getPackageConfigKey,
  listPackageConfig,
  PackageConfigForm,
  PackageConfigVO,
  updatePackageConfig,
  PackageConfigQuery
} from '@/api/business/base/packageConfig/index';
import { CertVO, selectCertByType } from '@/api/business/base/cert';

/** 推送凭证类型：与后端 CertTypeEnum.PUSH 一致 */
const CERT_TYPE_PUSH = 2;

const showJsonDialog = ref(false);
const jsonData = ref<any>(null);
const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const { client_os, app_support_country, package_config_status } = toRefs<any>(
  proxy?.useDict('client_os', 'app_support_country', 'package_config_status')
);

const packageConfigList = ref<PackageConfigVO[]>([]);
const pushCertOptions = ref<CertVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const packageConfigFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: PackageConfigForm = {
  id: undefined,
  platform: undefined,
  packageName: undefined,
  packageId: undefined,
  packageAlias: undefined,
  defaultCountry: undefined,
  country: [] as string[],
  serverKey: undefined,
  dataId: undefined,
  dataKey: undefined,
  dataUrl: undefined,
  gcsDomain: undefined,
  pushCertKey: undefined,
  apnsTeamId: undefined,
  apnsBundleId: undefined,
  apnsKeyId: undefined,
  status: 1
};

const data = reactive<PageData<PackageConfigForm, PackageConfigQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    platform: undefined,
    packageName: undefined,
    packageId: undefined,
    params: {}
  },
  rules: {
    platform: [{ required: true, message: '平台不能为空', trigger: 'change' }],
    packageName: [{ required: true, message: '分包名不能为空', trigger: 'blur' }],
    packageId: [{ required: true, message: '分包逻辑包ID不能为空', trigger: 'blur' }],
    packageAlias: [{ required: true, message: '分包别名不能为空', trigger: 'blur' }],
    defaultCountry: [{ required: true, message: '默认国家不能为空', trigger: 'change' }],
    country: [{ required: true, message: '支持的国家列表不能为空', trigger: 'blur' }],
    serverKey: [{ required: true, message: '服务端key不能为空', trigger: 'blur' }],
    status: [{ required: true, message: '状态不能为空', trigger: 'change' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

const loadPushCertOptions = async () => {
  const res = await selectCertByType(CERT_TYPE_PUSH);
  pushCertOptions.value = res.data || [];
};

const getList = async () => {
  loading.value = true;
  const res = await listPackageConfig(queryParams.value);
  packageConfigList.value = res.rows;
  total.value = res.total;
  loading.value = false;
};

const cancel = () => {
  reset();
  dialog.visible = false;
};

const reset = () => {
  form.value = { ...initFormData };
  packageConfigFormRef.value?.resetFields();
};

const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
};

const resetQuery = () => {
  queryFormRef.value?.resetFields();
  handleQuery();
};

const handleSelectionChange = (selection: PackageConfigVO[]) => {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
};

const handleAdd = async () => {
  reset();
  await loadPushCertOptions();
  const res = await getPackageConfigKey();
  form.value.serverKey = res.data.serverKey;
  dialog.visible = true;
  dialog.title = '添加分包配置';
};

const handleUpdate = async (row: PackageConfigVO | null = null, type: string = 'edit') => {
  reset();
  await loadPushCertOptions();
  const _id = row?.id || ids.value[0];
  const res = await getPackageConfig(_id);
  Object.assign(form.value, res.data);
  form.value.country = res.data.country.split(',');
  dialog.visible = true;
  dialog.title = '修改分包配置';
  if (type !== 'edit') {
    dialog.title = '复制分包配置';
    form.value.id = null;
  }
};

const handleJson = async (row?: PackageConfigVO) => {
  const _id = row?.id || ids.value[0];
  const res = await getPackageConfigJson(_id);
  jsonData.value = res.data;
  showJsonDialog.value = true;
};

const countryArr = computed<string[]>({
  get: () =>
    Array.isArray(form.value.country)
      ? (form.value.country as string[])
      : form.value.country
        ? String(form.value.country).split(',')
        : [],
  set: (v: string[]) => {
    form.value.country = v;
  }
});

const submitForm = () => {
  packageConfigFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      form.value.country = (form.value.country as string[]).join(',');
      if (form.value.id) {
        await updatePackageConfig(form.value).finally(() => (buttonLoading.value = false));
      } else {
        await addPackageConfig(form.value).finally(() => (buttonLoading.value = false));
      }
      proxy?.$modal.msgSuccess('修改成功');
      dialog.visible = false;
      await getList();
    }
  });
};

const handleDelete = async (row?: PackageConfigVO) => {
  const _ids = row?.id || ids.value;
  await proxy?.$modal.confirm('是否确认删除分包配置编号为"' + _ids + '"的数据项？').finally(() => (loading.value = false));
  await delPackageConfig(_ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

const handleExport = () => {
  proxy?.download(
    'business/packageConfig/export',
    {
      ...queryParams.value
    },
    `packageConfig_${new Date().getTime()}.xlsx`
  );
};

onMounted(() => {
  getList();
});
</script>
