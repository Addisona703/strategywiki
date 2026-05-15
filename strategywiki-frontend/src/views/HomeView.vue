<script setup lang="ts">
import { ChatLineRound, Compass, DataAnalysis } from '@element-plus/icons-vue'
</script>

<template>
  <section class="home-hero">
    <div class="hero-media" aria-hidden="true" />
    <div class="hero-content">
      <p class="eyebrow">Civilization-style MVP</p>
      <h1>StrategyWiki Copilot</h1>
      <p>
        面向策略游戏玩家的 AI 助手，把攻略知识库、确定性策略规则和局势输入合在一个可演示的工作台里。
      </p>
      <div class="hero-actions">
        <RouterLink class="primary-link" to="/chat">
          <el-icon><ChatLineRound /></el-icon>
          智能问答
        </RouterLink>
        <RouterLink class="secondary-link" to="/situation">
          <el-icon><Compass /></el-icon>
          局势分析
        </RouterLink>
      </div>
    </div>
  </section>

  <section class="home-band">
    <div class="metric-strip">
      <article>
        <span>RAG</span>
        <strong>攻略片段召回</strong>
      </article>
      <article>
        <span>Rules</span>
        <strong>内置策略命中</strong>
      </article>
      <article>
        <span>Logs</span>
        <strong>检索过程留痕</strong>
      </article>
    </div>

    <div class="feature-grid">
      <RouterLink to="/chat" class="feature-tile">
        <el-icon><ChatLineRound /></el-icon>
        <h2>智能问答</h2>
        <p>问新手入门、机制解释、文明打法和路线选择，回答会返回引用来源。</p>
      </RouterLink>
      <RouterLink to="/situation" class="feature-tile">
        <el-icon><DataAnalysis /></el-icon>
        <h2>局势分析</h2>
        <p>提交文明、目标、回合、城市、地形和邻居威胁，生成下一阶段行动建议。</p>
      </RouterLink>
    </div>
  </section>
</template>
