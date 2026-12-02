<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter"
      :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div class="search" v-show="showSearch">
        <el-form :model="queryParams" ref="queryFormRef" :inline="true" label-width="68px">
          <el-form-item label="平台" prop="os">
            <el-select v-model="queryParams.os" placeholder="请选择平台" clearable>
              <el-option v-for="dict in client_os" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="外部版本号" label-width="85px" prop="clientVersion">
            <el-input v-model="queryParams.clientVersion" placeholder="请输入外部版本号" clearable style="width: 240px"
              @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="升级方式" prop="forceUpdate">
            <el-select v-model="queryParams.forceUpdate" placeholder="请选择升级方式" clearable>
              <el-option v-for="dict in force_update_type" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
              <el-option v-for="dict in logic_data_status" :key="dict.value" :label="dict.label" :value="dict.value" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd"
              v-hasPermi="['business:appVersion:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()"
              v-hasPermi="['business:appVersion:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()"
              v-hasPermi="['business:appVersion:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport"
              v-hasPermi="['business:appVersion:export']">导出</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-dropdown @command="handleBatch" v-hasPermi="['business:appVersion:edit']">
              <el-button type="primary">
                批量操作<i class="el-icon-arrow-down el-icon--right"></i>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-for="dict in logic_data_status"  :command="dict.value">{{ dict.label
                    }}</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="appVersionList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="JSON" placement="top">
              <el-button link type="primary" icon="Comment" @click="handleJson(scope.row)"
                v-hasPermi="['business:appVersion:query']"></el-button>
            </el-tooltip>
            <el-tooltip content="复制" placement="top">
              <el-button link type="primary" icon="TopRight" @click="handleUpdate(scope.row,'copy')"
                v-hasPermi="['business:appVersion:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
                v-hasPermi="['business:appVersion:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
                v-hasPermi="['business:appVersion:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="" align="center" prop="id" v-if="false" />
        <el-table-column label="平台" align="center" prop="os">
          <template #default="scope">
            <dict-tag :options="client_os" :value="scope.row.os" />
          </template>
        </el-table-column>
        <el-table-column label="包名" align="center" prop="packageName" />
        <el-table-column label="内部版本号" align="center" prop="versionId" />
        <el-table-column label="外部版本号" align="center" prop="clientVersion" />

        <el-table-column label="生效起始版本" align="center" prop="beginVersion" />
        <el-table-column label="生效截止版本" align="center" prop="endVersion" />
        <el-table-column label="生效时间" align="center" prop="publishTime">
          <template #default="scope">
            <span>{{ proxy.parseTime(scope.row.publishTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="升级方式" align="center" prop="forceUpdate">
          <template #default="scope">
            <dict-tag :options="force_update_type" :value="scope.row.forceUpdate" />
          </template>
        </el-table-column>
        <el-table-column label="通知类型" align="center" prop="remindType">
          <template #default="scope">
            <dict-tag :options="remind_type" :value="scope.row.remindType" />
          </template>
        </el-table-column>
        <el-table-column label="更新方式" align="center" prop="updateMethod">
          <template #default="scope">
            <dict-tag :options="update_method" :value="scope.row.updateMethod" />
          </template>
        </el-table-column>
        <el-table-column label="状态" align="center" prop="status">
          <template #default="scope">
            <dict-tag :options="logic_data_status" :value="scope.row.status" />
          </template>
        </el-table-column>
        <el-table-column label="创建时间" align="center" prop="createTime">
          <template #default="scope">
            <span>{{ proxy.parseTime(scope.row.createTime) }}</span>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <!-- 添加或修改App版本管理对话框 -->
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="900px" append-to-body>
      <el-form ref="appVersionFormRef" :model="form" :rules="rules" label-width="140px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="归属分包" prop="packageName">
              <el-select v-model="form.packageName" placeholder="请选择平台">
                <el-option v-for="dict in packageConfigList" :key="dict.packageName" :label="dict.packageAlias"
                  :value="dict.packageName"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="平台" prop="os">
              <el-select v-model="form.os" placeholder="请选择平台">
                <el-option v-for="dict in client_os" :key="dict.value" :label="dict.label"
                  :value="parseInt(dict.value)"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="内部版本号" prop="versionId">
              <el-input v-model="form.versionId" placeholder="请输入内部版本号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="外部版本号" prop="clientVersion">
              <el-input v-model="form.clientVersion" placeholder="请输入外部版本号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="生效起始版本(>=)" prop="beginVersion">
              <el-input v-model="form.beginVersion" placeholder="请输入生效起始版本" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="生效截止版本(<=)" prop="endVersion">
              <el-input v-model="form.endVersion" placeholder="请输入生效截止版本" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="生效时间" prop="publishTime">
              <el-date-picker v-model="form.publishTime" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="升级方式" prop="forceUpdate">
              <el-select v-model="form.forceUpdate" placeholder="请选择升级方式">
                <el-option value="">请选择</el-option>
                <el-option v-for="dict in force_update_type" :key="dict.value" :label="dict.label"
                  :value="parseInt(dict.value)"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="通知类型" prop="remindType">
              <el-select v-model="form.remindType" placeholder="请选择通知类型">
                <el-option value="">请选择</el-option>
                <el-option v-for="dict in remind_type" :key="dict.value" :label="dict.label"
                  :value="parseInt(dict.value)"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="更新方式" prop="updateMethod">
              <el-select v-model="form.updateMethod" placeholder="请选择更新方式">
                <el-option value="">请选择</el-option>
                <el-option v-for="dict in update_method" :key="dict.value" :label="dict.label"
                  :value="parseInt(dict.value)"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="下载地址" prop="downloadUrl">
          <el-input v-model="form.downloadUrl" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="重定向地址" prop="redirectUrl">
          <el-input v-model="form.redirectUrl" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="弹窗标题" prop="title">
          <TextMultiLanguage v-model="form.title" :appMultiLanguage="app_multi_language"/>
        </el-form-item>
        <el-form-item label="弹窗简介" prop="contents">
          <TextMultiLanguage v-model="form.contents" :appMultiLanguage="app_multi_language"/>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio v-for="dict in logic_data_status" :key="dict.value" :label="parseInt(dict.value)">{{ dict.label
            }}</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
    <JsonView v-model="showJsonDialog" :data="jsonData" title="版本配置详情" />
  </div>
</template>

<script setup name="AppVersion" lang="ts">
import {
  addAppVersion,
  AppVersionForm,
  AppVersionVO,
  delAppVersion,
  getAppVersion,
  getAppVersionJson,
  listAppVersion,updateAppVersionStatus,
  updateAppVersion,AppVersionQuery
} from '@/api/business/base/appVersion/index';
import {PackageConfigVO, selectPackageConfig} from '@/api/business/base/packageConfig/index';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const { logic_data_status, remind_type, client_os, force_update_type, update_method, app_multi_language } =
  toRefs<any>(proxy?.useDict('logic_data_status', 'remind_type', 'client_os', 'force_update_type', 'update_method', 'app_multi_language'));
const showJsonDialog = ref(false);
const jsonData = ref<any>(null);
const appVersionList = ref<AppVersionVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const packageConfigList = ref<PackageConfigVO[]>([]);
const queryFormRef = ref<ElFormInstance>();
const appVersionFormRef = ref<ElFormInstance>();
const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});
const initFormData: AppVersionForm = {
  id: undefined,
  os: undefined,
  versionId: undefined,
  clientVersion: undefined,
  packageName: undefined,
  title: undefined,
  contents: undefined,
  beginVersion: undefined,
  endVersion: undefined,
  publishTime: undefined,
  forceUpdate: undefined,
  remindType: undefined,
  updateMethod: undefined,
  status: undefined,
  downloadUrl: undefined,
  redirectUrl: undefined,
}
const data = reactive<PageData<AppVersionForm, AppVersionQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    os: undefined,
    clientVersion: undefined,
    forceUpdate: undefined,
    status: undefined,
    params: {
    }
  },
  rules: {
    id: [
      { required: true, message: "不能为空", trigger: "blur" }
    ],
    os: [
      { required: true, message: "平台不能为空", trigger: "blur" }
    ],
    clientVersion: [
      { required: true, message: "外部版本号不能为空", trigger: "blur" }
    ],
    packageName: [
      { required: true, message: "壳包名称不能为空", trigger: "blur" }
    ],
    forceUpdate: [
      { required: true, message: "升级方式不能为空", trigger: "blur" }
    ],
    status: [
      { required: true, message: "状态不能为空", trigger: "change" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询App版本管理列表 */
const getList = async () => {
  loading.value = true;
  const configRes = await selectPackageConfig();
  packageConfigList.value = configRes.data;
  const res = await listAppVersion(queryParams.value);
  appVersionList.value = res.rows;
  total.value = res.total;
  loading.value = false;
}

/** 取消按钮 */
const cancel = () => {
  reset();
  dialog.visible = false;
}

/** 表单重置 */
const reset = async () => {
  // 重置这两个list
  
  const res = await selectPackageConfig();
  packageConfigList.value = res.data;
  form.value = { ...initFormData };
  appVersionFormRef.value?.resetFields();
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
const handleSelectionChange = (selection: AppVersionVO[]) => {
  ids.value = selection.map(item => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加版本管理";
}

/** 修改按钮操作 */
const handleUpdate = async (row: AppVersionVO | null = null, type: string = 'edit') => {
  reset();
  const _id = row?.id || ids.value[0]
  const res = await getAppVersion(_id);
  Object.assign(form.value, res.data);
  // 库内存秒；日期控件需要毫秒
  if (form.value.publishTime && String(form.value.publishTime).length === 10) {
    form.value.publishTime = Number(form.value.publishTime) * 1000;
  }
  dialog.visible = true;
  dialog.title = "修改版本管理";
  if (type !== 'edit') {
    form.value.id = null;
    dialog.title = "复制版本管理";
  }
}
/** json按钮操作 */
const handleJson = async (row?: AppVersionVO) => {
  const _id = row?.id || ids.value[0]
  const res = await getAppVersionJson(_id);
  jsonData.value = res.data;
  showJsonDialog.value = true;
}

/** 提交按钮 */
const submitForm = () => {
  appVersionFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      // 库字段 publish_time 为秒级 int，不可传毫秒
      form.value.publishTime = Math.floor(new Date(form.value.publishTime).getTime() / 1000);
      if (form.value.id) {
        await updateAppVersion(form.value).finally(() => buttonLoading.value = false);
      } else {
        await addAppVersion(form.value).finally(() => buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("修改成功");
      dialog.visible = false;
      await getList();
    }
  });
}
const handleBatch = async (command: string) => { 
  if(!ids.value.length){
    proxy?.$modal.msgError("请选择需要批量的数据");
    return;
  }
  await updateAppVersionStatus(ids.value.map(id => String(id)),command).finally(() => buttonLoading.value = false);
  proxy?.$modal.msgSuccess("操作成功");
  await getList();
};
/** 删除按钮操作 */
const handleDelete = async (row?: AppVersionVO) => {
  const _ids = row?.id || ids.value;
  await proxy?.$modal.confirm('是否确认删除App版本管理编号为"' + _ids + '"的数据项？').finally(() => loading.value = false);
  await delAppVersion(_ids);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

/** 导出按钮操作 */
const handleExport = () => {
  proxy?.download('business/appVersion/export', {
    ...queryParams.value
  }, `appVersion_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});
</script>
