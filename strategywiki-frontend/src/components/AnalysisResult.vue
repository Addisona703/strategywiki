<script setup lang="ts">
import { Compass, Warning, List, Cpu, OfficeBuilding, Lock } from '@element-plus/icons-vue'
import type { SituationAnalyzeResponse } from '@/api/types'
import MarkdownBlock from './MarkdownBlock.vue'
import ModelTrace from './ModelTrace.vue'

defineProps<{
  result: SituationAnalyzeResponse | null
}>()

const sections = [
  { key: 'priorities', title: '优先级', icon: List },
  { key: 'techSuggestions', title: '科技建议', icon: Cpu },
  { key: 'citySuggestions', title: '城市 / 区域', icon: OfficeBuilding },
  { key: 'militarySuggestions', title: '军事建议', icon: Lock },
  { key: 'risks', title: '风险提醒', icon: Warning },
] as const
</script>

<template>
  <section class="analysis-panel">
    <div v-if="result" class="analysis-content">
      <div class="panel-title result-title">
        <el-icon><Compass /></el-icon>
        <h2>皇家推演密报</h2>
      </div>
      <div class="summary-strip">
        <el-icon><Compass /></el-icon>
        <strong>{{ result.summary }}</strong>
      </div>

      <ModelTrace :chat-model="result.chatModel" :embedding-model="result.embeddingModel" />

      <div class="recommendation-grid">
        <article v-for="section in sections" :key="section.key" class="recommendation-card">
          <div class="panel-title small">
            <el-icon><component :is="section.icon" /></el-icon>
            <h3>{{ section.title }}</h3>
          </div>
          <ul v-if="result[section.key].length">
            <li v-for="item in result[section.key]" :key="item">{{ item }}</li>
          </ul>
          <p v-else class="empty-copy">暂无结构化建议</p>
        </article>
      </div>

      <div class="answer-block">
        <h2>完整分析</h2>
        <MarkdownBlock :content="result.answer" typewriter :typewriter-speed="12" />
      </div>
    </div>
    <div v-else class="empty-state">
      <h2>AWAITING INTELLIGENCE</h2>
      <p>在左侧呈报情报，顾问将在此展示帝国发展方略。</p>
    </div>
  </section>
</template>
