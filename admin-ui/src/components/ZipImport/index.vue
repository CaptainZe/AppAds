<template>
    <el-dialog v-model="dialogVisible" :title="title" width="400px" append-to-body @close="handleClose">
      <el-upload
        ref="uploadRef"
        :limit="limit"
        :accept="accept"
        :headers="headers"
        :action="uploadUrl"
        :disabled="isUploading"
        :on-progress="handleFileUploadProgress"
        :on-success="handleFileSuccess"
        :on-error="handleFileError"
        :auto-upload="false"
        :showUpdateSupport="true"
        drag
      >
        <el-icon class="el-icon--upload">
          <i-ep-upload-filled />
        </el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="text-center el-upload__tip">
            <span>{{ fileTypeTip }}</span>
          </div>
        </template>
      </el-upload>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" :loading="isUploading" @click="handleSubmit">确 定</el-button>
          <el-button @click="handleClose">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </template>
  
  <script setup lang="ts">
  import { propTypes } from '@/utils/propTypes';
  import { globalHeaders } from '@/utils/request';
  import type { UploadFile, UploadFiles, UploadProgressEvent, UploadRawFile } from 'element-plus';
  
  const props = defineProps({
    // 是否显示对话框
    modelValue: propTypes.bool.def(false),
    // 对话框标题
    title: propTypes.string.def('图片zip导入'),
    // 上传地址
    url: propTypes.string.def(''),
    // 文件类型限制，例如 '.xlsx, .xls'
    accept: propTypes.string.def('.zip'),
    fileTypeTip: propTypes.string.def('仅允许导入zip格式文件。'),
    // 上传文件数量限制
    limit: propTypes.number.def(1),
    // 额外的请求参数（对象形式，会拼接到URL上）
    extraParams: propTypes.object.def(() => ({}))
  });
  
  const emit = defineEmits<{
    'update:modelValue': [value: boolean];
    success: [response: any, file: UploadFile];
    error: [error: Error, file: UploadFile];
    progress: [event: UploadProgressEvent, file: UploadFile];
  }>();
  const dialogVisible = computed({
    get: () => props.modelValue,
    set: (val) => emit('update:modelValue', val)
  });
  
  const updateSupport = ref(0);
  const isUploading = ref(false);
  const uploadRef = ref<ElUploadInstance>();
  const headers = ref(globalHeaders());
  
  // 构建上传URL
  const uploadUrl = computed(() => {
    let url = props.url;
    if (!url) {
      return '';
    }
  
    // 收集所有查询参数
    const params: Record<string, any> = { ...props.extraParams };
    // 构建查询字符串
    const queryString = Object.entries(params)
      .map(([key, value]) => `${key}=${value}`)
      .join('&');
  
    // 添加查询参数到URL
    if (queryString) {
      const separator = url.includes('?') ? '&' : '?';
      url += `${separator}${queryString}`;
    }
  
    return url;
  });
  
  // 文件上传进度
  const handleFileUploadProgress = (event: UploadProgressEvent, file: UploadFile) => {
    isUploading.value = true;
    emit('progress', event, file);
  };
  
  // 文件上传成功
  const handleFileSuccess = (response: any, file: UploadFile) => {
    isUploading.value = false;
    uploadRef.value?.handleRemove(file);
    emit('success', response, file);
  };
  
  // 文件上传失败
  const handleFileError = (error: Error, file: UploadFile) => {
    isUploading.value = false;
    emit('error', error, file);
  };
  
  // 提交上传
  const handleSubmit = () => {
    uploadRef.value?.submit();
  };
  
  // 关闭对话框
  const handleClose = () => {
    dialogVisible.value = false;
    updateSupport.value = 0;
    isUploading.value = false;
    // 清空文件列表
    uploadRef.value?.clearFiles();
  };
  
  // 暴露方法给父组件
  defineExpose({
    submit: handleSubmit,
    clearFiles: () => uploadRef.value?.clearFiles()
  });
  </script>
  
  <style lang="scss" scoped>
  .el-upload__tip {
    margin-top: 10px;
    color: #606266;
    font-size: 12px;
    line-height: 1.5;
  
    .el-checkbox {
      margin-right: 5px;
    }
  }
  </style>
  
  