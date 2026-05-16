<script setup lang="ts">
import { ChatLineRound, Compass, DataAnalysis } from '@element-plus/icons-vue'
</script>

<template>
  <section class="home-hero">
    <div class="hero-icons" aria-hidden="true">
      <el-icon><DataAnalysis /></el-icon>
      <span />
      <el-icon><Compass /></el-icon>
    </div>
    <div class="hero-content">
      <p class="eyebrow">Civilization-style MVP</p>
      <h1>StrategyWiki Copilot</h1>
      <div class="hero-title-rule">
        <span />
        <strong>策略游戏智能助手</strong>
        <span />
      </div>
      <p>
        经天纬地，运筹帷幄。基于 AI 知识库的智能问答与局势推演，助你建立经得起时间考验的伟大文明。
      </p>
    </div>
  </section>

  <section class="home-band">
    <div class="feature-grid">
      <RouterLink to="/chat" class="feature-tile">
        <el-icon><ChatLineRound /></el-icon>
        <h2>智能问答</h2>
        <p>向皇家顾问询问新手入门、机制解释、文明打法和路线选择，回答会返回引用来源。</p>
        <strong>开启咨询</strong>
      </RouterLink>
      <RouterLink to="/situation" class="feature-tile">
        <el-icon><DataAnalysis /></el-icon>
        <h2>局势分析</h2>
        <p>呈递文明、目标、回合、城市、地形和邻居威胁，推演下一个时代的行动计划。</p>
        <strong>推演局势</strong>
      </RouterLink>
    </div>

    <div class="capability-strip">
      <span><el-icon><ChatLineRound /></el-icon>问攻略</span>
      <i />
      <span><el-icon><DataAnalysis /></el-icon>查机制</span>
      <i />
      <span><el-icon><Compass /></el-icon>学新手玩法</span>
      <i />
      <span><el-icon><DataAnalysis /></el-icon>分析当前局势</span>
    </div>

    <p class="home-footnote">Powered by Spring Boot &amp; RAG Architecture | Version 0.1 MVP</p>
  </section>
</template>
