<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import SituationForm from '@/components/SituationForm.vue'
import AnalysisResult from '@/components/AnalysisResult.vue'
import MatchedRuleList from '@/components/MatchedRuleList.vue'
import SourceList from '@/components/SourceList.vue'
import { analyzeSituation } from '@/api/client'
import type { SituationAnalyzeRequest, SituationAnalyzeResponse } from '@/api/types'

const loading = ref(false)
const result = ref<SituationAnalyzeResponse | null>(null)

async function submit(payload: SituationAnalyzeRequest) {
  loading.value = true
  try {
    result.value = await analyzeSituation(payload)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '局势分析失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="situation-page">
    <SituationForm :loading="loading" @submit="submit" />
    <AnalysisResult :result="result" />
    <aside class="situation-side">
      <MatchedRuleList :rules="result?.matchedRules ?? []" />
      <SourceList :sources="result?.sources ?? []" />
    </aside>
  </div>
</template>
