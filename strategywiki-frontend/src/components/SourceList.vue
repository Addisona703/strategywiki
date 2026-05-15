<script setup lang="ts">
import { Collection } from '@element-plus/icons-vue'
import type { SourceInfo } from '@/api/types'

defineProps<{
  sources: SourceInfo[]
}>()
</script>

<template>
  <section class="side-panel" aria-labelledby="source-list-title">
    <div class="panel-title">
      <el-icon><Collection /></el-icon>
      <h2 id="source-list-title">引用来源</h2>
    </div>

    <div v-if="sources.length" class="source-list">
      <article v-for="source in sources" :key="`${source.documentId}-${source.chunkId}`" class="source-item">
        <strong>{{ source.documentTitle }}</strong>
        <span>Chunk {{ source.chunkIndex ?? source.chunkId }}</span>
        <small>相关度 {{ Math.round((source.score ?? 0) * 100) }}%</small>
      </article>
    </div>
    <p v-else class="empty-copy">暂无引用来源</p>
  </section>
</template>
