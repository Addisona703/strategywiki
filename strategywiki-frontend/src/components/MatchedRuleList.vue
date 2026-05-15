<script setup lang="ts">
import { Aim } from '@element-plus/icons-vue'
import type { MatchedRuleInfo } from '@/api/types'

defineProps<{
  rules: MatchedRuleInfo[]
}>()
</script>

<template>
  <section class="side-panel" aria-labelledby="matched-rule-title">
    <div class="panel-title">
      <el-icon><Aim /></el-icon>
      <h2 id="matched-rule-title">命中规则</h2>
    </div>

    <div v-if="rules.length" class="rule-list">
      <article v-for="rule in rules" :key="rule.ruleId" class="rule-item">
        <div class="rule-heading">
          <strong>{{ rule.name }}</strong>
          <span>P{{ rule.priority }}</span>
        </div>
        <p>{{ rule.explanation }}</p>
        <ul>
          <li v-for="item in rule.recommendations" :key="item">{{ item }}</li>
        </ul>
      </article>
    </div>
    <p v-else class="empty-copy">暂无命中规则</p>
  </section>
</template>
