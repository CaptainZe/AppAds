<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter"
      :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div class="search" v-show="showSearch">
        <el-form :model="queryParams" ref="queryFormRef" :inline="true" label-width="68px">
          <el-form-item label="应用包" prop="packageId">
            <el-select v-model="queryParams.packageId" placeholder="请选择应用包" clearable>
              <el-option v-for="dict in packageConfigList" :key="dict.packageId" :label="dict.packageAlias"
                  :value="dict.packageId"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="类型" prop="type">
            <el-select v-model="queryParams.type" placeholder="请选择类型" clearable>
              <el-option v-for="dict in front_or_back" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="参数Key" prop="configKey">
            <el-input v-model="queryParams.configKey" placeholder="请输入参数配置属性标识" clearable style="width: 240px"
              @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="参数说明" prop="configRemark">
            <el-input v-model="queryParams.configRemark" placeholder="请输入参数配置说明" clearable style="width: 240px"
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
              v-hasPermi="['business:appConfig:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()"
              v-hasPermi="['business:appConfig:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()"
              v-hasPermi="['business:appConfig:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport"
              v-hasPermi="['business:appConfig:export']">导出</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Upload" @click="handleImport"
              v-hasPermi="['business:appConfig:import']">导入</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="appConfigList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="JSON" placement="top">
              <el-button link type="primary" icon="Comment" @click="handleJson(scope.row)"
                v-hasPermi="['business:appConfig:query']"></el-button>
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
                v-hasPermi="['business:appConfig:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
                v-hasPermi="['business:appConfig:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="主键ID" align="center" prop="id" v-if="false" />
        <el-table-column label="应用包" align="center" prop="packageId">
          <template #default="scope">
            <span>{{packageConfigList.find(item => item.packageId === scope.row.packageId)?.packageAlias}}</span>
          </template>
        </el-table-column>
        <el-table-column label="类型" align="center" prop="type">
          <template #default="scope">
            <dict-tag :options="front_or_back" :value="scope.row.type" />
          </template>
        </el-table-column>
        <el-table-column label="参数Key" align="center" prop="configKey" />
        <el-table-column label="参数值" align="center" prop="configValue" />
        <el-table-column label="参数说明" align="center" prop="configRemark" />
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改APP参数配置管理对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="appConfigFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="应用包" prop="packageId">
          <el-select v-model="form.packageId" placeholder="请选择应用包">
            <el-option v-for="dict in packageConfigList" :key="dict.packageId" :label="dict.packageAlias"
                  :value="dict.packageId"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择类型">
            <el-option v-for="dict in front_or_back" :key="dict.value" :label="dict.label"
              :value="parseInt(dict.value)"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="参数Key" prop="configKey">
          <el-input v-model="form.configKey" placeholder="请输入参数配置属性标识" />
        </el-form-item>
        <el-form-item label="参数值" prop="configValue">
          <el-input v-model="form.configValue" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="参数说明" prop="configRemark">
          <el-input v-model="form.configRemark" type="textarea" placeholder="请输入内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
    <JsonView v-model="showJsonDialog" :data="jsonData" title="参数配置详情" />
    <DataImport v-model="upload.open" title="参数配置导入" :url="upload.url" template-url="admin/appConfig/importTemplate"
      template-file-name="appConfig_template.xlsx" @success="handleFileSuccess" />
  </div>
</template>

<script setup name="AppConfig" lang="ts">
import {
  addAppConfig,
  AppConfigForm,
  AppConfigVO,
  delAppConfig,
  getAppConfig,
  getAppConfigJson,
  listAppConfig,
  updateAppConfig,AppConfigQuery
} from '@/api/business/base/appConfig/index';
import {PackageConfigVO, selectPackageConfigWithAll} from '@/api/business/base/packageConfig/index';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const { front_or_back } = toRefs<any>(proxy?.useDict('front_or_back'));
const showJsonDialog = ref(false);
const jsonData = ref<any>(null);
const appConfigList = ref<AppConfigVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const packageConfigList = ref<PackageConfigVO[]>([]);

const queryFormRef = ref<ElFormInstance>();
const appConfigFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: AppConfigForm = {
  id: undefined,
  packageId: undefined,
  type: undefined,
  configKey: undefined,
  configValue: undefined,
  configRemark: undefined,
}
const data = reactive<PageData<AppConfigForm, AppConfigQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    packageId: undefined,
    type: undefined,
    configKey: undefined,
    configRemark: undefined,
    params: {
    }
  },
  rules: {
    id: [
      { required: true, message: "主键不能为空", trigger: "blur" }
    ],
    packageId: [
      { required: true, message: "分包逻辑不能为空", trigger: "change" }
    ],
    type: [
      { required: true, message: "类型不能为空", trigger: "change" }
    ],
    configKey: [
      { required: true, message: "参数配置属性标识不能为空", trigger: "blur" }
    ],
    configValue: [
      { required: true, message: "参数配置属性值不能为空", trigger: "blur" }
    ],
    configRemark: [
      { required: true, message: "参数配置说明不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询APP参数配置管理列表 */
const getList = async () => {
  loading.value = true;
  const res = await listAppConfig(queryParams.value);
  appConfigList.value = res.rows;
  total.value = res.total;
  loading.value = false;
}

/** 取消按钮 */
const cancel = () => {
  reset();
  dialog.visible = false;
}

/** 表单重置 */
const reset = () => {
  form.value = { ...initFormData };
  getAppList();
  appConfigFormRef.value?.resetFields();
}

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
const resetQuery = () => {
  queryFormRef.value?.resetFields();
  handleQuery();
}

/** 多选框选中数据 */
const handleSelectionChange = (selection: AppConfigVO[]) => {
  ids.value = selection.map(item => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加APP参数配置管理";
}

/** 修改按钮操作 */
const handleUpdate = async (row?: AppConfigVO) => {
  reset();
  const _id = row?.id || ids.value[0]
  const res = await getAppConfig(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改APP参数配置管理";
}
/** json按钮操作 */
const handleJson = async (row?: AppConfigVO) => {
  const _id = row?.id || ids.value[0]
  const res = await getAppConfigJson(_id);
  jsonData.value = res.data;
  showJsonDialog.value = true;
}

/** 提交按钮 */
const submitForm = () => {
  appConfigFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.id) {
        await updateAppConfig(form.value).finally(() => buttonLoading.value = false);
      } else {
        await addAppConfig(form.value).finally(() => buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("修改成功");
      dialog.visible = false;
      await getList();
    }
  });
}

/** 删除按钮操作 */
const handleDelete = async (row?: AppConfigVO) => {
  const _ids = row?.id || ids.value;
  await proxy?.$modal.confirm('是否确认删除APP参数配置管理编号为"' + _ids + '"的数据项？').finally(() => loading.value = false);
  await delAppConfig(_ids);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导入按钮操作 */
const handleImport = () => {
  upload.open = true;
};
const upload = reactive({
  open: false,
  url: import.meta.env.VITE_APP_BASE_API + '/admin/appConfig/import'
});
const handleFileSuccess = (response: { msg?: string }) => {
  ElMessageBox.alert("<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" + response.msg + '</div>', '导入结果', {
    dangerouslyUseHTMLString: true
  });
  upload.open = false;
  getList();
};

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('admin/appConfig/export', {
    ...queryParams.value
  }, `appConfig_${new Date().getTime()}.xlsx`)
}

const getAppList = async () => {
  const configRes = await selectPackageConfigWithAll();
  packageConfigList.value = configRes.data;
}

onMounted(() => {
  getAppList();
  getList();
});
</script>
