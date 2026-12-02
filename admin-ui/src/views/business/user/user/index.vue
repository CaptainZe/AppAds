<template>
  <div class="p-2">
    <transition :enter-active-class="proxy?.animate.searchAnimate.enter"
      :leave-active-class="proxy?.animate.searchAnimate.leave">
      <div class="search" v-show="showSearch">
        <el-form :model="queryParams" ref="queryFormRef" :inline="true" label-width="110px">
          <el-form-item label="用户ID" prop="id">
            <el-input v-model="queryParams.id" placeholder="请输入用户ID" clearable style="width: 240px"
              @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="归属分包" prop="packageName">
            <el-select v-model="queryParams.packageName" placeholder="请选择归属分包" clearable style="width: 240px">
              <el-option v-for="dict in packageConfigList" :key="dict.packageName" :label="dict.packageAlias"
                :value="dict.packageName"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="注册国家" prop="joinCountry">
            <el-input v-model="queryParams.joinCountry" placeholder="请输入国家码" clearable style="width: 240px"
              @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="上次使用国家" prop="lastCountry">
            <el-input v-model="queryParams.lastCountry" placeholder="请输入国家码" clearable style="width: 240px"
              @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="平台" prop="platform">
            <el-select v-model="queryParams.platform" placeholder="请选择平台" clearable style="width: 240px">
              <el-option v-for="dict in client_os" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="用户类型" prop="userType">
            <el-select v-model="queryParams.userType" placeholder="请选择用户类型" clearable style="width: 240px">
              <el-option v-for="dict in user_type" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="账号类型" prop="accountType">
            <el-select v-model="queryParams.accountType" placeholder="请选择账号类型" clearable style="width: 240px">
              <el-option v-for="dict in user_account_type" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="存在token" prop="haveToken">
            <el-select v-model="queryParams.haveToken" placeholder="请选择" clearable style="width: 240px">
              <el-option v-for="dict in yes_or_no" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="FCM令牌" prop="fcmToken">
            <el-input v-model="queryParams.fcmToken" placeholder="请输入fcmToken" clearable style="width: 240px"
              @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="设备ID" prop="deviceId">
            <el-input v-model="queryParams.deviceId" placeholder="请输入设备ID" clearable style="width: 240px"
              @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="第三方账号" prop="accountId">
            <el-input v-model="queryParams.accountId" placeholder="请输入第三方账号" clearable style="width: 240px"
              @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="客户端版本" prop="appVersion">
            <el-input v-model="queryParams.appVersion" placeholder="请输入客户端版本" clearable style="width: 240px"
              @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="注册时间" style="width: 308px">
            <el-date-picker v-model="dateRangeJoinTime" value-format="YYYY-MM-DD HH:mm:ss" type="daterange"
              range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"
              :default-time="[new Date(2000, 1, 1, 0, 0, 0), new Date(2000, 1, 1, 23, 59, 59)]" />
          </el-form-item>
          <el-form-item label="活跃时间" style="width: 308px">
            <el-date-picker v-model="dateRangeLastTime" value-format="YYYY-MM-DD HH:mm:ss" type="daterange"
              range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"
              :default-time="[new Date(2000, 1, 1, 0, 0, 0), new Date(2000, 1, 1, 23, 59, 59)]" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
    </transition>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="userList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="100">
          <template #default="scope">
            <el-tooltip content="JSON" placement="top">
              <el-button link type="primary" icon="Comment" @click="handleJson(scope.row)"
                v-hasPermi="['bizUser:user:query']"></el-button>
            </el-tooltip>
            <el-tooltip content="修改" placement="top">
              <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)"
                v-hasPermi="['bizUser:user:edit']"></el-button>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="用户ID" align="center" prop="id" />
        <el-table-column label="用户类型" align="center" prop="userType">
          <template #default="scope">
            <dict-tag :options="user_type" :value="scope.row.userType" />
          </template>
        </el-table-column>
        <el-table-column label="账号类型" align="center" prop="accountType">
          <template #default="scope">
            <dict-tag :options="user_account_type" :value="scope.row.accountType" />
          </template>
        </el-table-column>
        <el-table-column label="壳包名" align="center" prop="packageName">
          <template #default="scope">
            {{ packageConfigList.find(item => item.packageName === scope.row.packageName)?.packageAlias ||
              scope.row.packageName }}
          </template>
        </el-table-column>
        <el-table-column label="平台" align="center" prop="platform">
          <template #default="scope">
            <dict-tag :options="client_os" :value="scope.row.platform" />
          </template>
        </el-table-column>
        <el-table-column label="用户语言" align="center" prop="appLang" />
        <el-table-column label="用户时区" align="center" prop="timeZone" />
        <el-table-column label="客户端版本" align="center" prop="appVersion" />
        <el-table-column label="注册IP" align="center" prop="joinIp" />
        <el-table-column label="最近活跃IP" align="center" prop="lastIp" />
        <el-table-column label="注册国家" align="center" prop="joinCountry" />
        <el-table-column label="最近活跃国家" align="center" prop="lastCountry" />
        <el-table-column label="最近活跃城市" align="center" prop="city" />
        <el-table-column label="注册时间" align="center" prop="joinTime" width="180">
          <template #default="scope">
            <span>{{ parseTime(toMs(scope.row.joinTime)) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="最近活跃时间" align="center" prop="lastTime" width="180">
          <template #default="scope">
            <span>{{ parseTime(toMs(scope.row.lastTime)) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="设备ID" align="center" prop="deviceId" min-width="120" show-overflow-tooltip />
        <el-table-column label="设备型号" align="center" prop="deviceModel" />
      </el-table>

      <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize" @pagination="getList" />
    </el-card>
    <el-dialog :title="dialog.title" v-model="dialog.visible" width="500px" append-to-body>
      <el-form ref="userFormRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户类型" prop="userType">
          <el-select v-model="form.userType" placeholder="请选择用户类型">
            <el-option v-for="dict in user_type" :key="dict.value" :label="dict.label"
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
    <JsonView v-model="showJsonDialog" :data="jsonData" title="用户详情" />
  </div>
</template>

<script setup name="BizUser" lang="ts">
import { getUser, getUserJson, listUser, updateUser, UserForm, UserVO, UserQuery } from '@/api/business/user/user/index';
import { PackageConfigVO, selectPackageConfig } from '@/api/business/base/packageConfig/index';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const { user_type, user_account_type, client_os, yes_or_no } =
  toRefs<any>(proxy?.useDict('user_type', 'user_account_type', 'client_os', 'yes_or_no'));
const showJsonDialog = ref(false);
const jsonData = ref<any>(null);
const userList = ref<UserVO[]>([]);
const buttonLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref<Array<string | number>>([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const dateRangeJoinTime = ref<[DateModelType, DateModelType]>(['', '']);
const dateRangeLastTime = ref<[DateModelType, DateModelType]>(['', '']);
const packageConfigList = ref<PackageConfigVO[]>([]);
const queryFormRef = ref<ElFormInstance>();
const userFormRef = ref<ElFormInstance>();

const dialog = reactive<DialogOption>({
  visible: false,
  title: ''
});

/** MySQL/ES 可能存秒；parseTime 需要毫秒 */
const toMs = (t?: number) => {
  if (t == null) return t;
  return t < 1_000_000_000_000 ? t * 1000 : t;
};

const initFormData: UserForm = {
  id: undefined,
  userType: undefined,
}
const data = reactive<PageData<UserForm, UserQuery>>({
  form: { ...initFormData },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    id: undefined,
    userType: undefined,
    accountType: undefined,
    packageName: undefined,
    platform: undefined,
    joinCountry: undefined,
    lastCountry: undefined,
    appVersion: undefined,
    deviceId: undefined,
    haveToken: undefined,
    fcmToken: undefined,
    accountId: undefined,
    params: {
      joinTime: undefined,
      lastTime: undefined,
    }
  },
  rules: {
    id: [
      { required: true, message: "用户ID不能为空", trigger: "blur" }
    ],
    userType: [
      { required: true, message: "用户类型不能为空", trigger: "change" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

const getList = async () => {
  const configRes = await selectPackageConfig();
  packageConfigList.value = configRes.data;
  loading.value = true;
  queryParams.value.params = {};
  proxy?.addDateRange(queryParams.value, dateRangeJoinTime.value, 'JoinTime');
  proxy?.addDateRange(queryParams.value, dateRangeLastTime.value, 'LastTime');
  const res = await listUser(queryParams.value);
  userList.value = res.rows;
  total.value = res.total;
  loading.value = false;
}

const cancel = () => {
  reset();
  dialog.visible = false;
}

const reset = () => {
  form.value = { ...initFormData };
  userFormRef.value?.resetFields();
}

const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
}

const resetQuery = () => {
  dateRangeJoinTime.value = ['', ''];
  dateRangeLastTime.value = ['', ''];
  queryFormRef.value?.resetFields();
  handleQuery();
}

const handleSelectionChange = (selection: UserVO[]) => {
  ids.value = selection.map(item => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

const handleUpdate = async (row?: UserVO) => {
  reset();
  const _id = row?.id || ids.value[0]
  const res = await getUser(_id);
  Object.assign(form.value, res.data);
  dialog.visible = true;
  dialog.title = "修改用户";
}

const handleJson = async (row?: UserVO) => {
  const _id = row?.id || ids.value[0]
  const res = await getUserJson(_id);
  jsonData.value = res.data;
  showJsonDialog.value = true;
}

const submitForm = () => {
  userFormRef.value?.validate(async (valid: boolean) => {
    if (valid) {
      buttonLoading.value = true;
      await updateUser(form.value).finally(() => buttonLoading.value = false);
      proxy?.$modal.msgSuccess("修改成功");
      dialog.visible = false;
      await getList();
    }
  });
}

onMounted(() => {
  getList();
});
</script>
