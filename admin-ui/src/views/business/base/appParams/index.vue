<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter"
      :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div class="search" v-show="showSearch">
        <el-form :model="queryParams" ref="queryFormRef" :inline="true" label-width="80px">
          <el-form-item label="归属分包" prop="packageId">
            <el-select v-model="queryParams.packageId" placeholder="请选择分包" clearable filterable style="width: 240px">
              <el-option v-for="dict in packageConfigList" :key="dict.packageId" :label="dict.packageAlias"
                :value="dict.packageId" />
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
              v-hasPermi="['business:appParams:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()"
              v-hasPermi="['business:appParams:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()"
              v-hasPermi="['business:appParams:remove']">删除</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="appParamsList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="140">
          <template #default="scope">
            <el-tooltip content="JSON" placement="top">
              <el-button link type="primary" icon="Comment" @click="handleJson(scope.row)"
                v-hasPermi="['business:appParams:query']"></el-button>
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
                v-hasPermi="['business:appParams:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
                v-hasPermi="['business:appParams:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="归属分包" align="center" prop="packageId">
          <template #default="scope">
            <span>{{ packageConfigList.find((item) => item.packageId === scope.row.packageId)?.packageAlias || scope.row.packageId }}</span>
          </template>
        </el-table-column>
        <el-table-column label="参数条数" align="center" prop="keyCount" width="100" />
        <el-table-column label="操作人" align="center" prop="operator" />
        <el-table-column label="更新时间" align="center" prop="updateTime">
          <template #default="scope">
            <span>{{ proxy.parseTime(scope.row.updateTime) }}</span>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>

    <el-dialog :title="dialog.title" v-model="dialog.visible" width="820px" append-to-body>
      <el-form ref="appParamsFormRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="归属分包" prop="packageId">
          <el-select v-model="form.packageId" placeholder="请选择分包" filterable style="width: 100%">
            <el-option v-for="dict in packageConfigList" :key="dict.packageId" :label="dict.packageAlias"
              :value="dict.packageId" />
          </el-select>
        </el-form-item>
        <el-form-item label="参数列表" required>
          <div style="width: 100%">
            <el-button type="primary" plain icon="Plus" size="small" @click="addParamRow">添加参数</el-button>
            <el-table :data="form.paramList" style="margin-top: 8px" border>
              <el-table-column label="Key" min-width="160">
                <template #default="scope">
                  <el-input v-model="scope.row.key" placeholder="key" />
                </template>
              </el-table-column>
              <el-table-column label="Value" min-width="200">
                <template #default="scope">
                  <el-input v-model="scope.row.value" placeholder="value" />
                </template>
              </el-table-column>
              <el-table-column label="备注" min-width="160">
                <template #default="scope">
                  <el-input v-model="scope.row.remark" placeholder="remark" />
                </template>
              </el-table-column>
              <el-table-column label="操作" width="80" align="center">
                <template #default="scope">
                  <el-button link type="danger" icon="Delete" @click="removeParamRow(scope.$index)" />
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
    <JsonView v-model="showJsonDialog" :data="jsonData" title="客户端参数详情" />
  </div>
</template>

<script setup name="AppParams" lang="ts">
import {
  addAppParams,
  AppParamItem,
  AppParamsForm,
  AppParamsQuery,
  AppParamsVO,
  delAppParams,
  getAppParams,
  getAppParamsJson,
  listAppParams,
  updateAppParams
} from '@/api/business/base/appParams/index';
import { PackageConfigVO, selectPackageConfig } from '@/api/business/base/packageConfig/index';

const showJsonDialog = ref(false);
const jsonData = ref<any>(null);
const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const packageConfigList = ref<PackageConfigVO[]>([]);
const appParamsList = ref<AppParamsVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);

const queryFormRef = ref<ElFormInstance>();
const appParamsFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: AppParamsForm = {
  id: undefined,
  packageId: undefined,
  paramList: [{ key: '', value: '', remark: '' }]
};

const data = reactive<PageData<AppParamsForm, AppParamsQuery>>({
  form: { ...initFormData, paramList: [{ key: '', value: '', remark: '' }] },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    packageId: undefined,
    params: {}
  },
  rules: {
    packageId: [{ required: true, message: '归属分包不能为空', trigger: 'change' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

const getList = async () => {
  loading.value = true;
  const res = await listAppParams(queryParams.value);
  appParamsList.value = res.rows;
  total.value = res.total;
  loading.value = false;
};

const loadPackages = async () => {
  const res = await selectPackageConfig();
  packageConfigList.value = res.data || [];
};

const cancel = () => {
  reset();
  dialog.visible = false;
};

const reset = () => {
  form.value = { ...initFormData, paramList: [{ key: '', value: '', remark: '' }] };
  appParamsFormRef.value?.resetFields();
};

const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
};

const resetQuery = () => {
  queryFormRef.value?.resetFields();
  handleQuery();
};

const handleSelectionChange = (selection: AppParamsVO[]) => {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
};

const addParamRow = () => {
  if (!form.value.paramList) {
    form.value.paramList = [];
  }
  form.value.paramList.push({ key: '', value: '', remark: '' });
};

const removeParamRow = (index: number) => {
  form.value.paramList?.splice(index, 1);
  if (!form.value.paramList?.length) {
    addParamRow();
  }
};

const handleAdd = async () => {
  reset();
  await loadPackages();
  dialog.visible = true;
  dialog.title = '添加客户端参数';
};

const handleUpdate = async (row?: AppParamsVO) => {
  reset();
  await loadPackages();
  const _id = row?.id || ids.value[0];
  const res = await getAppParams(_id);
  Object.assign(form.value, res.data);
  if (!form.value.paramList?.length) {
    form.value.paramList = [{ key: '', value: '', remark: '' }];
  }
  dialog.visible = true;
  dialog.title = '修改客户端参数';
};

const handleJson = async (row?: AppParamsVO) => {
  const _id = row?.id || ids.value[0];
  const res = await getAppParamsJson(_id);
  jsonData.value = res.data;
  showJsonDialog.value = true;
};

const submitForm = () => {
  appParamsFormRef.value?.validate(async (valid: boolean) => {
    if (!valid) {
      return;
    }
    const rows = (form.value.paramList || []).filter((item: AppParamItem) => item.key && item.key.trim());
    if (!rows.length) {
      proxy?.$modal.msgError('请至少配置一项参数');
      return;
    }
    buttonLoading.value = true;
    const payload = { ...form.value, paramList: rows };
    try {
      if (form.value.id) {
        await updateAppParams(payload);
      } else {
        await addAppParams(payload);
      }
      proxy?.$modal.msgSuccess('操作成功');
      dialog.visible = false;
      await getList();
    } finally {
      buttonLoading.value = false;
    }
  });
};

const handleDelete = async (row?: AppParamsVO) => {
  const _ids = row?.id || ids.value;
  await proxy?.$modal.confirm('是否确认删除客户端参数编号为"' + _ids + '"的数据项？').finally(() => (loading.value = false));
  await delAppParams(_ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

onMounted(async () => {
  await loadPackages();
  await getList();
});
</script>
