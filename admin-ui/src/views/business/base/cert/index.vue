<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter" :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div v-show="showSearch" class="search">
        <el-form ref="queryFormRef" :model="queryParams" :inline="true" label-width="80px">
          <el-form-item label="凭证类型" prop="certType">
            <el-select v-model="queryParams.certType" placeholder="请选择凭证类型" clearable style="width: 220px">
              <el-option v-for="item in certTypeOptions" :key="item.type" :label="item.label" :value="item.type" />
            </el-select>
          </el-form-item>
          <el-form-item label="凭证 key" prop="certKey">
            <el-input v-model="queryParams.certKey" placeholder="请输入凭证 key" clearable style="width: 240px" @keyup.enter="handleQuery" />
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
            <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['business:cert:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate()" v-hasPermi="['business:cert:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['business:cert:remove']">删除</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>
      </template>

      <el-table v-loading="loading" :data="certList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="140">
          <template #default="scope">
            <el-tooltip content="JSON" placement="top">
              <el-button link type="primary" icon="Comment" @click="handleJson(scope.row)" v-hasPermi="['business:cert:query']"></el-button>
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['business:cert:edit']"></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top">
              <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['business:cert:remove']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="主键ID" align="center" prop="id" width="100" />
        <el-table-column label="凭证类型" align="center" prop="certType" width="120">
          <template #default="scope">
            <span>{{ formatCertType(scope.row.certType) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="凭证 key" align="center" prop="certKey" min-width="220" show-overflow-tooltip />
        <el-table-column label="版本号" align="center" prop="version" width="100" />
        <el-table-column label="更新时间" align="center" prop="updateTime" min-width="160">
          <template #default="scope">
            <span>{{ proxy.parseTime(scope.row.updateTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" align="center" prop="createTime" min-width="160">
          <template #default="scope">
            <span>{{ proxy.parseTime(scope.row.createTime) }}</span>
          </template>
        </el-table-column>
      </el-table>

      <pagination v-show="total > 0" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" :total="total" @pagination="getList" />
    </el-card>

    <el-dialog :title="dialog.title" v-model="dialog.visible" width="760px" append-to-body>
      <el-form ref="certFormRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="凭证类型" prop="certType">
          <el-select v-model="form.certType" placeholder="请选择凭证类型" style="width: 100%">
            <el-option v-for="item in certTypeOptions" :key="item.type" :label="item.label" :value="item.type" />
          </el-select>
        </el-form-item>
        <el-form-item label="凭证 key" prop="certKey">
          <el-input v-model="form.certKey" placeholder="请输入唯一凭证 key" maxlength="255" show-word-limit />
        </el-form-item>
        <el-form-item label="凭证内容" prop="certContent">
          <el-input v-model="form.certContent" type="textarea" :rows="14" placeholder="请输入凭证内容" />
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
  <JsonView v-model="showJsonDialog" :data="jsonData" title="凭证详情" />
</template>

<script setup name="Cert" lang="ts">
import { addCert, CertForm, CertQuery, CertTypeVO, CertVO, delCert, getCert, getCertJson, listCert, selectCertType, updateCert } from '@/api/business/base/cert';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const certTypeOptions = ref<CertTypeVO[]>([]);

const certList = ref<CertVO[]>([]);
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
const certFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

const initFormData: CertForm = {
  id: undefined,
  certType: undefined,
  certKey: undefined,
  certContent: undefined
};

const data = reactive<PageData<CertForm, CertQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    certType: undefined,
    certKey: undefined,
    params: {}
  },
  rules: {
    certType: [{ required: true, message: '凭证类型不能为空', trigger: 'change' }],
    certKey: [{ required: true, message: '凭证 key 不能为空', trigger: 'blur' }],
    certContent: [{ required: true, message: '凭证内容不能为空', trigger: 'blur' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

const formatCertType = (value?: number) => {
  return certTypeOptions.value.find((item) => item.type === Number(value))?.label || value || '-';
};

const loadCertTypeOptions = async () => {
  const res = await selectCertType();
  certTypeOptions.value = res.data || [];
};

const getList = async () => {
  loading.value = true;
  const res = await listCert(queryParams.value).finally(() => {
    loading.value = false;
  });
  certList.value = res.rows;
  total.value = res.total;
};

const cancel = () => {
  reset();
  dialog.visible = false;
};

const reset = () => {
  form.value = { ...initFormData };
  certFormRef.value?.resetFields();
};

const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
};

const resetQuery = () => {
  queryFormRef.value?.resetFields();
  handleQuery();
};

const handleSelectionChange = (selection: CertVO[]) => {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length !== 1;
  multiple.value = !selection.length;
};

const handleAdd = () => {
  reset();
  dialog.visible = true;
  dialog.title = '新增凭证';
};

const handleUpdate = async (row?: CertVO) => {
  reset();
  const _id = row?.id || ids.value[0];
  const res = await getCert(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = '修改凭证';
};

const handleJson = async (row?: CertVO) => {
  const _id = row?.id || ids.value[0];
  const res = await getCertJson(_id);
  jsonData.value = res.data;
  showJsonDialog.value = true;
};

const submitForm = () => {
  certFormRef.value?.validate(async (valid: boolean) => {
    if (!valid) {
      return;
    }
    buttonLoading.value = true;
    if (form.value.id) {
      await updateCert(form.value).finally(() => (buttonLoading.value = false));
    } else {
      await addCert(form.value).finally(() => (buttonLoading.value = false));
    }
    proxy?.$modal.msgSuccess('操作成功');
    dialog.visible = false;
    await getList();
  });
};

const handleDelete = async (row?: CertVO) => {
  const _ids = row?.id || ids.value;
  await proxy?.$modal.confirm('是否确认删除凭证编号为"' + _ids + '"的数据项？').finally(() => (loading.value = false));
  await delCert(_ids);
  proxy?.$modal.msgSuccess('删除成功');
  await getList();
};

onMounted(() => {
  loadCertTypeOptions();
  getList();
});
</script>
