<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter"
      :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div class="search" v-show="showSearch">
        <el-form :model="queryParams" ref="queryFormRef" :inline="true" label-width="68px">
          <el-form-item label="文案key" prop="textKey">
            <el-input v-model="queryParams.textKey" placeholder="请输入文案key" clearable style="width: 240px"
              @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="类型" prop="type">
            <el-select v-model="queryParams.type" placeholder="请选择类型" clearable>
              <el-option v-for="dict in front_or_back" :key="dict.value" :label="dict.label"
                :value="parseInt(dict.value)"></el-option>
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
              v-hasPermi="['business:appCopy:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()"
              v-hasPermi="['business:appCopy:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()"
              v-hasPermi="['business:appCopy:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleExport"
              v-hasPermi="['business:appCopy:export']">导出</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Upload" @click="handleImport"
              v-hasPermi="['business:appCopy:import']">导入</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="appCopyList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template #default="scope">
            <el-tooltip content="JSON" placement="top">
              <el-button link type="primary" icon="Comment" @click="handleJson(scope.row)"
                v-hasPermi="['business:appCopy:query']"></el-button>
            </el-tooltip>
            <el-tooltip content="复制" placement="top">
              <el-button link type="primary" icon="TopRight" @click="handleUpdate(scope.row, 'copy')"
                v-hasPermi="['business:appCopy:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
                v-hasPermi="['business:appCopy:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)"
                v-hasPermi="['business:appCopy:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="主键ID" align="center" prop="id" />
        <el-table-column label="类型" align="center" prop="type">
          <template #default="scope">
            <dict-tag :options="front_or_back" :value="scope.row.type" />
          </template>
        </el-table-column>
        <el-table-column label="文案key" align="center" prop="textKey" />
        <el-table-column label="内容" align="center" prop="textContent">
          <template #default="{ row }">
            <el-tooltip :content="displayMultiLangText(row.textContent)" placement="top" effect="dark">
              <span>{{ formatContent(row.textContent) }}</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="文案说明" align="center" prop="description" />
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="800px" append-to-body>
      <el-form ref="appCopyFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择类型">
            <el-option v-for="dict in front_or_back" :key="dict.value" :label="dict.label"
              :value="parseInt(dict.value)"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="文案key" prop="textKey">
          <el-input v-model="form.textKey" placeholder="请输入文案key，唯一" />
        </el-form-item>
        <el-form-item label="文案配置" prop="textContent">
          <TextMultiLanguage v-model="form.textContent" :appMultiLanguage="app_multi_language"/>
        </el-form-item>
        <el-form-item label="文案说明" prop="description">
          <el-input v-model="form.description" placeholder="请输入文案说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
    <JsonView v-model="showJsonDialog" :data="jsonData" title="文案配置详情" />
    <DataImport v-model="upload.open" title="文案配置导入" :url="upload.url" template-url="business/appCopy/importTemplate"
      template-file-name="appCopy_template.xlsx" @success="handleFileSuccess" />
  </div>
</template>

<script setup name="AppCopy" lang="ts">
import {
  addAppCopy,
  AppCopyForm,
  AppCopyVO,
  delAppCopy,
  getAppCopy,
  getAppCopyJson,
  listAppCopy,
  updateAppCopy, AppCopyQuery
} from '@/api/business/base/appCopy/index';
import { displayMultiLangText } from '@/utils/copyJson';
const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const { app_multi_language, front_or_back } =
  toRefs<any>(proxy?.useDict('app_multi_language', 'front_or_back'));
const showJsonDialog = ref(false);
const jsonData = ref<any>(null);
const appCopyList = ref<AppCopyVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const queryFormRef = ref<ElFormInstance>();
const appCopyFormRef = ref<ElFormInstance>();
const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});
const formatContent = (val?: string) => {
  const text = displayMultiLangText(val);
  if (!text) return '';
  return text.length > 50 ? text.slice(0, 50) + '...' : text;
};
const handleImport = () => {
  upload.open = true;
};
const upload = reactive({
  open: false,
  url: import.meta.env.VITE_APP_BASE_API + '/business/appCopy/import'
});
const handleFileSuccess = (response: any) => {
  ElMessageBox.alert("<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" + response.msg + '</div>', '导入结果', {
    dangerouslyUseHTMLString: true
  });
  upload.open = false;
  getList();
};
const initFormData: AppCopyForm = {
  id: undefined,
  type: undefined,
  textKey: undefined,
  textContent: undefined,
  description: undefined,
}
const data = reactive<PageData<AppCopyForm, AppCopyQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    textKey: undefined,
    type: undefined,
    params: {
    }
  },
  rules: {
    id: [
      { required: true, message: "主键ID不能为空", trigger: "blur" }
    ],
    type: [
      { required: true, message: "类型不能为空", trigger: "change" }
    ],
    textKey: [
      { required: true, message: "文案key不能为空", trigger: "blur" }
    ],
    textContent: [
      { required: true, message: "文案配置不能为空", trigger: "blur" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

const getList = async () => {
  loading.value = true;
  const res = await listAppCopy(queryParams.value);
  appCopyList.value = res.rows;
  total.value = res.total;
  loading.value = false;
}

const cancel = () => {
  reset();
  dialog.visible = false;
}

const reset = () => {
  form.value = { ...initFormData };
  appCopyFormRef.value?.resetFields();
}

const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
}

const resetQuery = () => {
  queryFormRef.value?.resetFields();
  handleQuery();
}

const handleSelectionChange = (selection: AppCopyVO[]) => {
  ids.value = selection.map(item => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = "添加APP文案管理";
}
const handleUpdate = async (row: AppCopyVO | null = null, type: string = 'edit') => {
  reset();
  const _id = row?.id || ids.value[0]
  const res = await getAppCopy(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改APP文案管理";
  if (type !== 'edit') {
    dialog.title = "复制APP文案管理";
    form.value.id = null;
  }
}
const handleJson = async (row?: AppCopyVO) => {
  const _id = row?.id || ids.value[0]
  const res = await getAppCopyJson(_id);
  jsonData.value = res.data;
  showJsonDialog.value = true;
}

const submitForm = () => {
  appCopyFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      if (form.value.id) {
        await updateAppCopy(form.value).finally(() => buttonLoading.value = false);
      } else {
        await addAppCopy(form.value).finally(() => buttonLoading.value = false);
      }
      proxy?.$modal.msgSuccess("修改成功");
      dialog.visible = false;
      await getList();
    }
  });
}

const handleDelete = async (row?: AppCopyVO) => {
  const _ids = row?.id || ids.value;
  await proxy?.$modal.confirm('是否确认删除APP文案管理编号为"' + _ids + '"的数据项？').finally(() => loading.value = false);
  await delAppCopy(_ids);
  proxy?.$modal.msgSuccess("删除成功");
  await getList();
}

const handleExport = () => {
  proxy?.download('business/appCopy/export', {
    ...queryParams.value
  }, `appCopy_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList();
});
</script>
