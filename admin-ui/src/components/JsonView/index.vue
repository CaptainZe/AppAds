<template>
    <el-dialog :title="title || 'JSON数据'" v-model="visible" width="800px" append-to-body>
      <div class="json-view-container">
        <el-scrollbar height="500px">
          <pre class="json-content">{{ formattedJson }}</pre>
        </el-scrollbar>
        <div class="json-actions">
          <el-button type="primary" @click="copyJson">复制</el-button>
          <el-button @click="close">关闭</el-button>
        </div>
      </div>
    </el-dialog>
  </template>
  
  <script setup lang="ts">
  const props = defineProps({
    title: {
      type: String,
      default: 'JSON数据'
    },
    modelValue: {
      type: Boolean,
      default: false
    },
    data: {
      type: [Object, Array, String],
      default: () => null
    },
    indentSize: {
      type: Number,
      default: 2
    }
  });
  
  const emits = defineEmits(['update:modelValue']);
  
  const visible = computed({
    get: () => props.modelValue,
    set: (val) => emits('update:modelValue', val)
  });
  
  const formattedJson = computed(() => {
    try {
      if (!props.data) return '';
      
      let jsonObj;
      if (typeof props.data === 'string') {
        jsonObj = JSON.parse(props.data);
      } else {
        jsonObj = props.data;
      }
      
      return JSON.stringify(jsonObj, null, props.indentSize);
    } catch (e) {
      return String(props.data);
    }
  });
  
  const copyJson = async () => {
    try {
      await navigator.clipboard.writeText(formattedJson.value);
      ElMessage.success('复制成功');
    } catch (e) {
      ElMessage.error('复制失败');
    }
  };
  
  const close = () => {
    visible.value = false
  };
  </script>
  
  <style lang="scss" scoped>
  .json-view-container {
    .json-content {
      margin: 0;
      padding: 16px;
      background-color: #f5f5f5;
      border-radius: 4px;
      font-family: 'Courier New', monospace;
      font-size: 14px;
      line-height: 1.6;
      white-space: pre-wrap;
      word-wrap: break-word;
      color: #333;
      
      &:deep(.string) {
        color: #42b983;
      }
      
      &:deep(.number) {
        color: #e6a23c;
      }
      
      &:deep(.boolean) {
        color: #f56c6c;
      }
      
      &:deep(.null) {
        color: #909399;
      }
    }
    
    .json-actions {
      margin-top: 16px;
      text-align: right;
    }
  }
  </style>