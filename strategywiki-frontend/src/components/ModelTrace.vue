<script setup lang="ts">
import { Cpu, Connection } from '@element-plus/icons-vue'
import type { AiModelInfo } from '@/api/types'

defineProps<{
  chatModel?: AiModelInfo
  embeddingModel?: AiModelInfo
}>()
</script>

<template>
  <div v-if="chatModel || embeddingModel" class="model-trace" aria-label="AI 调用链">
    <span v-if="chatModel">
      <el-icon><Cpu /></el-icon>
      Chat: {{ chatModel.provider }} / {{ chatModel.model }}
    </span>
    <span v-if="embeddingModel">
      <el-icon><Connection /></el-icon>
      Embedding: {{ embeddingModel.provider }} / {{ embeddingModel.model }}
    </span>
  </div>
</template>
