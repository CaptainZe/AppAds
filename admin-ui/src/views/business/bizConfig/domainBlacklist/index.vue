<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="search">
        <el-form ref="queryFormRef" :model="queryParams" :inline="true" label-width="90px">
          <el-form-item label="域名" prop="domain">
            <el-input v-model="queryParams.domain" placeholder="域名" clearable style="width: 200px" @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="名称" prop="name">
            <el-input v-model="queryParams.name" placeholder="名称" clearable style="width: 180px" @keyup.enter="handleQuery" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:domainBlacklist:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:domainBlacklist:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:domainBlacklist:remove']">删除</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="dataList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="操作" align="center" width="140">
          <template #default="scope">
            <el-tooltip content="JSON" placement="top">
              <el-button link type="primary" icon="Comment" @click="handleJson(scope.row)" v-hasPermi="['business:domainBlacklist:query']" />
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:domainBlacklist:edit']" />
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:domainBlacklist:remove']" />
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="域名" align="center" prop="domain" min-width="200" show-overflow-tooltip />
        <el-table-column label="名称" align="center" prop="name" min-width="140" show-overflow-tooltip />
        <el-table-column label="更新时间" align="center" prop="updateTime" min-width="160">
          <template #default="scope">
            <span>{{ proxy.parseTime(scope.row.updateTime) }}</span>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </el-card>

    <el-dialog :title="dialog.title" v-model="dialog.visible" width="560px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="域名" prop="domain">
          <el-input v-model="form.domain" placeholder="例如 example.com" />
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="域名名称" />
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
  <JsonView v-model="showJsonDialog" :data="jsonData" title="域名黑名单详情" />
</template>

<script setup name="DomainBlacklist" lang="ts">
import {
  addDomainBlacklist,
  delDomainBlacklist,
  DomainBlacklistForm,
  DomainBlacklistQuery,
  DomainBlacklistVO,
  getDomainBlacklist,
  getDomainBlacklistJson,
  listDomainBlacklist,
  updateDomainBlacklist
} from '@/api/business/bizConfig/domainBlacklist';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const dataList = ref<DomainBlacklistVO[]>([]);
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

const initFormData: DomainBlacklistForm = {
  id: undefined,
  domain: '',
  name: ''
};

const data = reactive<PageData<DomainBlacklistForm, DomainBlacklistQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    domain: undefined,
    name: undefined,
    params: {}
  },
  rules: {
    domain: [{ required: true, message: '域名不能为空', trigger: 'blur' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

const getList = async () => {
  loading.value = true;
  const res = await listDomainBlacklist(queryParams.value).finally(() => {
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

const handleSelectionChange = (selection: DomainBlacklistVO[]) => {
  ids.value = selection.map((item) => item.id as string | number);
  single.value = selection.length !== 1;
  multiple.value = !selection.length;
};

const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = '新增域名黑名单';
};

const handleUpdate = async (row?: DomainBlacklistVO) => {
  reset();
  const _id = row?.id || ids.value[0];
  const res = await getDomainBlacklist(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = '修改域名黑名单';
};

const handleJson = async (row?: DomainBlacklistVO) => {
  const _id = row?.id || ids.value[0];
  const res = await getDomainBlacklistJson(_id);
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
      await updateDomainBlacklist(form.value).finally(() => (buttonLoading.value = false));
    } else {
      await addDomainBlacklist(form.value).finally(() => (buttonLoading.value = false));
    }
    proxy?.$modal.msgSuccess('操作成功');
    dialog.visible = false;
    await getList();
  });
};

const handleDelete = async (row?: DomainBlacklistVO) => {
  const _ids = row?.id || ids.value;
  await proxy?.$modal.confirm('是否确认删除域名黑名单编号为"' + _ids + '"的数据项？').finally(() => (loading.value = false));
  await delDomainBlacklist(_ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

onMounted(() => {
  getList();
});
</script>
