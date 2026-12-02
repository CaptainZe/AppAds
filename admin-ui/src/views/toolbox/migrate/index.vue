<template>
  <div class="p-2">
    <el-alert
      class="mb-3"
      type="info"
      :closable="false"
      title="业务外工具：app-vd JSON 迁移。文案请先离线补全语言；视频 url 原样入库；封面导入时转存本站 GCS（不写 org、失败整条跳过、不压缩）。压缩请用下方单独入口。"
    />

    <el-card shadow="never" class="mb-3">
      <template #header>
        <span>导入 VD 推送文案 JSON</span>
      </template>
      <el-form :inline="true" label-width="100px">
        <el-form-item label="目标包">
          <el-select v-model="contentPackageId" placeholder="请选择（可用全部包 0）" filterable style="width: 260px">
            <el-option
              v-for="item in packageOptions"
              :key="String(item.packageId)"
              :label="item.packageAlias"
              :value="String(item.packageId)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="JSON 文件">
          <input ref="contentFileRef" type="file" accept=".json,application/json" @change="onContentFile" />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            :loading="contentLoading"
            v-hasPermi="['toolbox:migrate:importContent']"
            @click="handleImportContent"
          >
            导入文案
          </el-button>
        </el-form-item>
      </el-form>
      <div v-if="contentResult" class="tip" v-html="contentResult" />
    </el-card>

    <el-card shadow="never" class="mb-3">
      <template #header>
        <span>导入 VD 推送视频 JSON</span>
      </template>
      <el-form :inline="true" label-width="100px">
        <el-form-item label="目标包">
          <el-select v-model="videoPackageId" placeholder="请选择应用包" filterable style="width: 260px">
            <el-option
              v-for="item in packageOptions"
              :key="'v-' + String(item.packageId)"
              :label="item.packageAlias"
              :value="String(item.packageId)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="JSON 文件">
          <input ref="videoFileRef" type="file" accept=".json,application/json" @change="onVideoFile" />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            :loading="videoLoading"
            v-hasPermi="['toolbox:migrate:importVideo']"
            @click="handleImportVideo"
          >
            导入视频
          </el-button>
        </el-form-item>
      </el-form>
      <div class="tip">导入时转存封面到本站 image_url（不写 org_image_url）；转存失败整条不入库。视频地址 url 不下载。</div>
      <div v-if="videoResult" class="tip" v-html="videoResult" />
    </el-card>

    <el-card shadow="never" class="mb-3">
      <template #header>
        <span>推送视频封面压缩</span>
      </template>
      <el-form :inline="true" label-width="100px">
        <el-form-item label="视频 ID">
          <el-input v-model="assignId" placeholder="留空=全表" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button
            type="warning"
            :loading="compressLoading"
            v-hasPermi="['toolbox:migrate:compressImage']"
            @click="handleCompress"
          >
            启动压缩（异步）
          </el-button>
        </el-form-item>
      </el-form>
      <div class="tip">对已入库的 image_url 做压缩后回写；不做外链转存。进度见 ads-admin 日志 compressImage。</div>
    </el-card>
  </div>
</template>

<script setup name="ToolboxMigrate" lang="ts">
import { PackageConfigVO, selectPackageConfigWithAll } from '@/api/business/base/packageConfig/index';
import {
  compressNoticeVideoImage,
  importVdNoticeContent,
  importVdNoticeVideo
} from '@/api/toolbox/migrate/index';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const packageOptions = ref<PackageConfigVO[]>([]);
const contentPackageId = ref('');
const videoPackageId = ref('');
const contentFile = ref<File | null>(null);
const videoFile = ref<File | null>(null);
const contentFileRef = ref<HTMLInputElement | null>(null);
const videoFileRef = ref<HTMLInputElement | null>(null);
const contentLoading = ref(false);
const videoLoading = ref(false);
const compressLoading = ref(false);
const contentResult = ref('');
const videoResult = ref('');
const assignId = ref('');

const loadPackages = async () => {
  const res = await selectPackageConfigWithAll();
  packageOptions.value = res.data || [];
};

const onContentFile = (e: Event) => {
  const input = e.target as HTMLInputElement;
  contentFile.value = input.files?.[0] || null;
};

const onVideoFile = (e: Event) => {
  const input = e.target as HTMLInputElement;
  videoFile.value = input.files?.[0] || null;
};

const handleImportContent = async () => {
  if (!contentPackageId.value) {
    proxy?.$modal.msgError('请选择目标包');
    return;
  }
  if (!contentFile.value) {
    proxy?.$modal.msgError('请选择 JSON 文件');
    return;
  }
  contentLoading.value = true;
  contentResult.value = '';
  try {
    const res = await importVdNoticeContent(contentPackageId.value, contentFile.value);
    contentResult.value = (res as any).data || (res as any).msg || '完成';
    proxy?.$modal.msgSuccess('文案导入已执行');
  } finally {
    contentLoading.value = false;
  }
};

const handleImportVideo = async () => {
  if (!videoPackageId.value) {
    proxy?.$modal.msgError('请选择目标包');
    return;
  }
  if (!videoFile.value) {
    proxy?.$modal.msgError('请选择 JSON 文件');
    return;
  }
  videoLoading.value = true;
  videoResult.value = '';
  try {
    const res = await importVdNoticeVideo(videoPackageId.value, videoFile.value);
    videoResult.value = (res as any).data || (res as any).msg || '完成';
    proxy?.$modal.msgSuccess('视频导入已执行');
  } finally {
    videoLoading.value = false;
  }
};

const handleCompress = async () => {
  compressLoading.value = true;
  try {
    await compressNoticeVideoImage(assignId.value || undefined);
    proxy?.$modal.msgSuccess('已提交压缩任务，请看服务端日志');
  } finally {
    compressLoading.value = false;
  }
};

onMounted(() => {
  loadPackages();
});
</script>

<style scoped>
.tip {
  color: var(--el-text-color-secondary);
  font-size: 13px;
  line-height: 1.6;
  white-space: pre-wrap;
}
.mb-3 {
  margin-bottom: 12px;
}
</style>
