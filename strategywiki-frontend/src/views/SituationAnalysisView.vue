<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Aim,
  ArrowLeft,
  CircleCheck,
  Compass,
  Cpu,
  EditPen,
  Flag,
  Grid,
  Guide,
  Loading,
  MapLocation,
  Memo,
  Reading,
  WarnTriangleFilled,
  Warning,
} from '@element-plus/icons-vue'
import MarkdownBlock from '@/components/MarkdownBlock.vue'
import { analyzeSituation } from '@/api/client'
import type { SituationAnalyzeRequest, SituationAnalyzeResponse } from '@/api/types'

const router = useRouter()
const loading = ref(false)
const result = ref<SituationAnalyzeResponse | null>(null)

const formData = reactive({
  civilization: '德国',
  goal: '科技胜利',
  turn: 45,
  cityCount: 4,
  terrains: ['山脉', '丘陵'] as string[],
  neighbor: '阿兹特克',
  threat: '高',
  description: '我不知道接下来该补兵还是铺学院',
})

const allTerrains = ['山脉', '丘陵', '河流', '海洋', '雨林', '沙漠', '泛滥平原']
const threatLevels = ['低', '中', '高']

const mergedPriorities = computed(() => {
  if (!result.value) {
    return []
  }

  const items = [
    ...result.value.priorities,
    ...result.value.techSuggestions,
    ...result.value.citySuggestions,
    ...result.value.militarySuggestions,
  ].filter(Boolean)

  return Array.from(new Set(items))
})

function toggleTerrain(terrain: string) {
  const index = formData.terrains.indexOf(terrain)
  if (index >= 0) {
    formData.terrains.splice(index, 1)
    return
  }
  formData.terrains.push(terrain)
}

function validateForm() {
  if (!formData.civilization.trim()) {
    ElMessage.warning('陛下，请填写您所领导的文明。')
    return false
  }
  if (!formData.goal.trim()) {
    ElMessage.warning('陛下，请选择帝国的国策目标。')
    return false
  }
  if (formData.terrains.length === 0) {
    ElMessage.warning('陛下，请至少选择一项核心地形特征，以便星盘推演。')
    return false
  }
  return true
}

async function submit() {
  if (!validateForm() || loading.value) {
    return
  }

  loading.value = true
  result.value = null

  try {
    const payload: SituationAnalyzeRequest = {
      game: '文明6',
      civilization: formData.civilization,
      goal: formData.goal,
      turn: formData.turn,
      cityCount: formData.cityCount,
      terrains: formData.terrains,
      neighbor: formData.neighbor,
      neighborThreat: formData.threat,
      description: formData.description,
    }
    result.value = await analyzeSituation(payload)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '星盘推演失败，请重试。')
  } finally {
    loading.value = false
  }
}

function goBack() {
  router.push('/')
}
</script>

<template>
  <div class="civ-situation-page">
    <div class="hex-bg" aria-hidden="true"></div>
    <div class="civ-light" aria-hidden="true"></div>

    <div class="civ-shell">
      <header class="civ-header">
        <button class="back-button" type="button" aria-label="返回首页" @click="goBack">
          <el-icon :size="20"><ArrowLeft /></el-icon>
          <span>返回大殿</span>
        </button>

        <div class="title-lockup">
          <el-icon :size="26"><MapLocation /></el-icon>
          <h1>帝国星盘 · 局势分析</h1>
        </div>

        <div class="header-spacer" aria-hidden="true"></div>
      </header>

      <main class="civ-main">
        <section class="intel-panel civ-border-glow" aria-labelledby="intel-title">
          <h2 id="intel-title" class="panel-heading">
            <el-icon :size="21"><EditPen /></el-icon>
            呈报疆域情报
          </h2>

          <div class="form-scroll custom-scrollbar">
            <div class="form-grid">
              <label class="field">
                <span>领导文明</span>
                <input v-model="formData.civilization" class="civ-input" type="text" placeholder="如：德国" />
              </label>

              <label class="field">
                <span>国策目标</span>
                <select v-model="formData.goal" class="civ-input">
                  <option value="科技胜利">科技胜利 (Science)</option>
                  <option value="文化胜利">文化胜利 (Culture)</option>
                  <option value="征服胜利">征服胜利 (Domination)</option>
                  <option value="宗教胜利">宗教胜利 (Religion)</option>
                </select>
              </label>
            </div>

            <div class="form-grid">
              <label class="field">
                <span>当前纪元 (回合)</span>
                <input v-model.number="formData.turn" class="civ-input" type="number" min="1" />
              </label>

              <label class="field">
                <span>城池数量</span>
                <input v-model.number="formData.cityCount" class="civ-input" type="number" min="1" />
              </label>
            </div>

            <div class="field">
              <span class="field-title">
                <el-icon :size="15"><Guide /></el-icon>
                核心地形特征
              </span>
              <div class="terrain-grid" role="group" aria-label="核心地形特征选择">
                <button
                  v-for="terrain in allTerrains"
                  :key="terrain"
                  class="terrain-chip"
                  :class="{ selected: formData.terrains.includes(terrain) }"
                  type="button"
                  :aria-pressed="formData.terrains.includes(terrain)"
                  @click="toggleTerrain(terrain)"
                >
                  {{ terrain }}
                </button>
              </div>
            </div>

            <div class="form-grid">
              <label class="field">
                <span>主要邻邦</span>
                <input v-model="formData.neighbor" class="civ-input" type="text" placeholder="如：阿兹特克" />
              </label>

              <div class="field">
                <span>军事威胁研判</span>
                <div class="threat-control" role="radiogroup" aria-label="军事威胁研判">
                  <button
                    v-for="level in threatLevels"
                    :key="level"
                    class="threat-button"
                    :class="[{ active: formData.threat === level }, `threat-${level}`]"
                    type="button"
                    role="radio"
                    :aria-checked="formData.threat === level"
                    @click="formData.threat = level"
                  >
                    {{ level }}
                  </button>
                </div>
              </div>
            </div>

            <label class="field">
              <span>呈报详述 (疑难)</span>
              <textarea
                v-model="formData.description"
                class="civ-input textarea"
                placeholder="描述您当前的困境或犹豫之处..."
              />
            </label>
          </div>

          <button class="submit-button" :class="{ loading }" type="button" :disabled="loading" @click="submit">
            <template v-if="loading">
              <el-icon class="spin" :size="21"><Loading /></el-icon>
              星盘推演中...
            </template>
            <template v-else>
              <el-icon :size="22"><Compass /></el-icon>
              开启局势推演
            </template>
          </button>
        </section>

        <section class="result-panel" aria-live="polite">
          <div v-if="!result && !loading" class="empty-oracle">
            <el-icon :size="72"><Compass /></el-icon>
            <p class="empty-title">AWAITING INTELLIGENCE</p>
            <p>在左侧呈报情报，顾问将在此展示帝国发展方略。</p>
          </div>

          <div v-if="loading" class="loading-oracle">
            <div class="oracle-sigil">
              <el-icon class="pulse-ring" :size="112"><Grid /></el-icon>
              <el-icon class="inner-ring" :size="86"><Grid /></el-icon>
              <el-icon class="map-glyph" :size="34"><MapLocation /></el-icon>
            </div>
            <p>皇家智库正在匹配战局法则...</p>
            <div class="loading-steps">
              <span>检索卷宗...</span>
              <span>解析地理...</span>
              <span>兵法推演...</span>
            </div>
          </div>

          <div v-if="result && !loading" class="report-scroll custom-scrollbar">
            <div class="report-title">
              <div class="report-heading">
                <el-icon :size="30"><Memo /></el-icon>
                <h2>皇家推演密报</h2>
              </div>

              <div class="trace-row">
                <span v-if="result.chatModel">
                  <el-icon :size="13"><Cpu /></el-icon>
                  {{ result.chatModel.provider }} / {{ result.chatModel.model }}
                </span>
                <span v-if="result.embeddingModel">
                  Embedding: {{ result.embeddingModel.provider }} / {{ result.embeddingModel.model }}
                </span>
                <span v-if="result.sessionId">Session: {{ result.sessionId.slice(0, 10) }}</span>
                <span v-if="result.messageId">Msg: {{ result.messageId }}</span>
              </div>
            </div>

            <section class="summary-card">
              <h3>
                <el-icon :size="17"><Flag /></el-icon>
                局势洞察
              </h3>
              <p>{{ result.summary }}</p>
            </section>

            <section v-if="result.risks.length">
              <h3 class="section-heading danger-heading">
                <el-icon :size="17"><Warning /></el-icon>
                帝国危机预警
              </h3>
              <div class="risk-list">
                <div v-for="(risk, index) in result.risks" :key="`${risk}-${index}`" class="risk-card">
                  <el-icon :size="20"><WarnTriangleFilled /></el-icon>
                  <p>{{ risk }}</p>
                </div>
              </div>
            </section>

            <section v-if="mergedPriorities.length">
              <h3 class="section-heading">
                <el-icon :size="17"><Aim /></el-icon>
                未来纪元方略 (20-30回合)
              </h3>
              <ul class="priority-list">
                <li v-for="(item, index) in mergedPriorities" :key="`${item}-${index}`">
                  <strong>{{ index + 1 }}.</strong>
                  <span>{{ item }}</span>
                </li>
              </ul>
            </section>

            <section v-if="result.answer" class="answer-card">
              <h3>
                <el-icon :size="17"><Reading /></el-icon>
                完整顾问密报
              </h3>
              <MarkdownBlock :content="result.answer" />
            </section>

            <div class="evidence-grid">
              <section>
                <h3 class="evidence-heading">
                  <el-icon :size="15"><CircleCheck /></el-icon>
                  触发兵法规则
                </h3>
                <div class="evidence-stack">
                  <article v-for="rule in result.matchedRules" :key="rule.ruleId" class="rule-chip">
                    <div class="rule-topline">
                      <strong>[{{ rule.name }}]</strong>
                      <span>P: {{ rule.priority }}</span>
                    </div>
                    <p>{{ rule.explanation }}</p>
                    <small v-if="rule.recommendations.length">推演结论：{{ rule.recommendations.join('；') }}</small>
                    <small v-if="rule.risks.length" class="rule-risk">风险：{{ rule.risks.join('；') }}</small>
                  </article>
                  <p v-if="!result.matchedRules.length" class="empty-copy">本次推演未命中特定底层规则。</p>
                </div>
              </section>

              <section>
                <h3 class="evidence-heading">
                  <el-icon :size="15"><Reading /></el-icon>
                  知识库溯源
                </h3>
                <div class="evidence-stack">
                  <article v-for="source in result.sources" :key="source.chunkId" class="source-chip">
                    <div class="source-topline">
                      <span>《{{ source.documentTitle }}》</span>
                      <strong>{{ (source.score * 100).toFixed(1) }}%</strong>
                    </div>
                    <small>
                      Chunk #{{ source.chunkIndex ?? source.chunkId }}
                      <template v-if="source.sourceUrl"> · {{ source.sourceUrl }}</template>
                    </small>
                  </article>
                  <p v-if="!result.sources.length" class="empty-copy">皇家书库暂无相关卷宗记录。</p>
                </div>
              </section>
            </div>
          </div>
        </section>
      </main>
    </div>
  </div>
</template>

<style scoped>
.civ-situation-page {
  position: relative;
  min-height: calc(100dvh - 73px);
  overflow: hidden;
  background: #111820;
  color: #e5e5e5;
  font-family: "Noto Serif SC", ui-serif, Georgia, serif;
}

.hex-bg {
  position: absolute;
  inset: 0;
  z-index: 0;
  opacity: 0.08;
  pointer-events: none;
  background-image: url("data:image/svg+xml,%3Csvg width='60' height='103.92304845413263' viewBox='0 0 60 103.92304845413263' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M30 103.92304845413263L0 86.60254037844386L0 51.96152422706631L30 34.64101615137754L60 51.96152422706631L60 86.60254037844386Z' stroke='%23d4af37' stroke-width='1' fill='none'/%3E%3Cpath d='M30 51.96152422706631L0 34.64101615137754L0 0L30 -17.32050807568877L60 0L60 34.64101615137754Z' stroke='%23d4af37' stroke-width='1' fill='none'/%3E%3C/svg%3E");
  background-size: 120px 207px;
}

.civ-light {
  position: absolute;
  top: -170px;
  left: 50%;
  z-index: 0;
  width: min(820px, 90vw);
  height: 720px;
  transform: translateX(-50%);
  pointer-events: none;
  background: radial-gradient(circle, rgba(212, 175, 55, 0.2), rgba(17, 24, 32, 0) 64%);
  filter: blur(60px);
}

.civ-shell {
  position: relative;
  z-index: 1;
  display: flex;
  width: min(1280px, 100%);
  min-height: calc(100dvh - 73px);
  margin: 0 auto;
  flex-direction: column;
  overflow: hidden;
  padding: 16px clamp(14px, 2vw, 24px) 22px;
}

.civ-header {
  display: grid;
  flex: 0 0 auto;
  grid-template-columns: minmax(130px, 1fr) auto minmax(130px, 1fr);
  align-items: center;
  gap: 16px;
  margin-bottom: 22px;
  padding: 14px 0 16px;
  border-bottom: 1px solid rgba(212, 175, 55, 0.3);
}

.back-button,
.title-lockup,
.panel-heading,
.field-title,
.submit-button,
.report-heading,
.trace-row span,
.summary-card h3,
.section-heading,
.evidence-heading {
  display: inline-flex;
  align-items: center;
}

.back-button {
  width: fit-content;
  min-height: 44px;
  gap: 9px;
  border: 0;
  background: transparent;
  color: #aeb5b8;
  cursor: pointer;
  font-weight: 700;
  transition: color 180ms ease;
}

.back-button:hover,
.back-button:focus-visible {
  color: #d4af37;
}

.title-lockup {
  justify-content: center;
  gap: 12px;
  color: #d4af37;
}

.title-lockup h1 {
  margin: 0;
  color: transparent;
  background: linear-gradient(90deg, #fde047, #d4af37);
  background-clip: text;
  -webkit-background-clip: text;
  font-size: clamp(20px, 2.6vw, 28px);
  font-weight: 900;
  line-height: 1.2;
}

.civ-main {
  display: grid;
  min-height: 0;
  flex: 1 1 auto;
  grid-template-columns: minmax(360px, 0.82fr) minmax(0, 1fr);
  gap: 24px;
}

.intel-panel,
.result-panel {
  min-height: 0;
  overflow: hidden;
  border-radius: 3px;
}

.intel-panel {
  display: flex;
  flex-direction: column;
  padding: clamp(18px, 2vw, 24px);
  border: 1px solid rgba(212, 175, 55, 0.42);
  background: rgba(28, 36, 44, 0.9);
}

.civ-border-glow {
  box-shadow: 0 0 10px rgba(212, 175, 55, 0.18), inset 0 0 20px rgba(0, 0, 0, 0.48);
  transition: border-color 180ms ease, box-shadow 180ms ease;
}

.civ-border-glow:hover {
  border-color: #fde047;
  box-shadow: 0 0 22px rgba(212, 175, 55, 0.38), inset 0 0 20px rgba(0, 0, 0, 0.48);
}

.panel-heading {
  flex: 0 0 auto;
  gap: 9px;
  margin: 0 0 20px;
  padding-bottom: 11px;
  border-bottom: 1px solid rgba(212, 175, 55, 0.2);
  color: #fde047;
  font-size: 21px;
  font-weight: 850;
}

.form-scroll {
  display: grid;
  min-height: 0;
  flex: 1 1 auto;
  gap: 20px;
  overflow-y: auto;
  padding-right: 4px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.field {
  display: grid;
  gap: 7px;
}

.field span,
.field-title {
  color: rgba(212, 175, 55, 0.82);
  font-size: 14px;
  font-weight: 700;
}

.field-title {
  gap: 5px;
}

.civ-input {
  width: 100%;
  min-height: 44px;
  border: 1px solid rgba(212, 175, 55, 0.3);
  border-radius: 3px;
  outline: none;
  background: #111820;
  color: #e7e3d7;
  padding: 9px 11px;
  transition: border-color 180ms ease, box-shadow 180ms ease;
}

.civ-input:focus {
  border-color: #d4af37;
  box-shadow: 0 0 0 3px rgba(212, 175, 55, 0.14);
}

.textarea {
  min-height: 104px;
  resize: none;
  line-height: 1.65;
}

.terrain-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.terrain-chip {
  min-height: 36px;
  border: 1px solid #39414b;
  border-radius: 3px;
  background: #111820;
  color: #aeb4b8;
  cursor: pointer;
  padding: 7px 12px;
  transition: border-color 160ms ease, background 160ms ease, color 160ms ease;
}

.terrain-chip:hover,
.terrain-chip.selected {
  border-color: #d4af37;
  background: rgba(212, 175, 55, 0.2);
  color: #fde047;
}

.threat-control {
  display: flex;
  min-height: 44px;
  overflow: hidden;
  border: 1px solid rgba(212, 175, 55, 0.3);
  border-radius: 3px;
  background: #111820;
}

.threat-button {
  flex: 1 1 0;
  border: 0;
  background: transparent;
  color: #8a9298;
  cursor: pointer;
  transition: background 160ms ease, color 160ms ease;
}

.threat-button:hover {
  background: rgba(255, 255, 255, 0.04);
}

.threat-button.active {
  background: rgba(212, 175, 55, 0.2);
  color: #fde047;
}

.threat-button.threat-高.active {
  background: rgba(127, 29, 29, 0.58);
  color: #fca5a5;
}

.submit-button {
  justify-content: center;
  min-height: 54px;
  flex: 0 0 auto;
  gap: 9px;
  margin-top: 22px;
  border: 1px solid #fde047;
  border-radius: 4px;
  background: linear-gradient(90deg, #b48600, #d4af37, #b48600);
  color: #111820;
  cursor: pointer;
  font-size: 18px;
  font-weight: 900;
  letter-spacing: 0.08em;
  transition: box-shadow 180ms ease, opacity 180ms ease;
}

.submit-button:hover:not(:disabled),
.submit-button:focus-visible:not(:disabled) {
  box-shadow: 0 0 20px rgba(212, 175, 55, 0.6);
}

.submit-button:disabled,
.submit-button.loading {
  border-color: #374151;
  background: #1f2933;
  color: #7b838a;
  cursor: not-allowed;
}

.spin {
  animation: spin 1s linear infinite;
}

.result-panel {
  position: relative;
  border: 1px solid rgba(212, 175, 55, 0.22);
  background: rgba(17, 24, 32, 0.62);
}

.empty-oracle {
  display: grid;
  height: 100%;
  min-height: 420px;
  place-items: center;
  align-content: center;
  padding: 32px;
  color: rgba(156, 163, 175, 0.72);
  text-align: center;
}

.empty-oracle .el-icon {
  margin-bottom: 16px;
  color: rgba(212, 175, 55, 0.28);
}

.empty-title {
  margin: 0 0 9px;
  color: rgba(212, 175, 55, 0.58);
  font-family: "Cinzel", serif;
  font-size: 18px;
  font-weight: 800;
}

.loading-oracle {
  position: absolute;
  inset: 0;
  z-index: 5;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(17, 24, 32, 0.84);
  backdrop-filter: blur(8px);
  text-align: center;
}

.oracle-sigil {
  position: relative;
  display: grid;
  width: 132px;
  height: 132px;
  place-items: center;
}

.pulse-ring,
.inner-ring,
.map-glyph {
  position: absolute;
}

.pulse-ring {
  color: rgba(212, 175, 55, 0.22);
  animation: ping 1.8s cubic-bezier(0, 0, 0.2, 1) infinite;
}

.inner-ring {
  color: #d4af37;
  animation: pulse 1.8s ease-in-out infinite;
}

.map-glyph {
  color: #fde047;
}

.loading-oracle p {
  margin: 24px 0 0;
  color: #d4af37;
  font-size: 18px;
  font-weight: 800;
}

.loading-steps {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 12px;
  margin-top: 14px;
  color: #aeb5b8;
  font-size: 12px;
}

.report-scroll {
  height: 100%;
  max-height: calc(100dvh - 178px);
  overflow-y: auto;
  padding: clamp(18px, 2vw, 24px);
}

.report-title {
  display: grid;
  gap: 12px;
  margin-bottom: 22px;
  padding-bottom: 15px;
  border-bottom: 1px solid rgba(212, 175, 55, 0.3);
}

.report-heading {
  gap: 11px;
  color: #d4af37;
}

.report-heading h2 {
  margin: 0;
  color: #fde047;
  font-size: clamp(23px, 2.6vw, 28px);
  font-weight: 900;
}

.trace-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.trace-row span {
  min-height: 28px;
  gap: 5px;
  border: 1px solid #374151;
  border-radius: 3px;
  background: #1c242c;
  color: #9ca3af;
  font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
  font-size: 11px;
  padding: 5px 8px;
}

.summary-card,
.answer-card {
  margin-bottom: 22px;
  border-radius: 4px;
}

.summary-card {
  padding: 16px;
  border-left: 4px solid #d4af37;
  background: rgba(28, 36, 44, 0.56);
}

.summary-card h3,
.section-heading,
.answer-card h3 {
  gap: 8px;
  margin: 0 0 11px;
  color: #d4af37;
  font-size: 16px;
  font-weight: 850;
}

.summary-card p,
.risk-card p {
  margin: 0;
  color: #e5e7eb;
  font-size: 15px;
  line-height: 1.75;
}

.section-heading {
  width: 100%;
  padding-bottom: 7px;
  border-bottom: 1px solid rgba(212, 175, 55, 0.2);
}

.danger-heading {
  border-bottom-color: rgba(127, 29, 29, 0.5);
  color: #f87171;
}

.risk-list {
  display: grid;
  gap: 10px;
  margin-bottom: 22px;
}

.risk-card {
  display: flex;
  gap: 12px;
  border: 1px solid rgba(127, 29, 29, 0.42);
  border-radius: 4px;
  background: rgba(127, 29, 29, 0.16);
  padding: 15px;
  color: #ef4444;
}

.risk-card p {
  color: rgba(254, 202, 202, 0.92);
}

.priority-list {
  display: grid;
  gap: 12px;
  margin: 0 0 22px;
  padding: 0;
  list-style: none;
}

.priority-list li {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  border: 1px solid rgba(212, 175, 55, 0.12);
  border-radius: 4px;
  background: #111820;
  padding: 12px;
  transition: border-color 160ms ease;
}

.priority-list li:hover {
  border-color: rgba(212, 175, 55, 0.42);
}

.priority-list strong {
  color: #d4af37;
}

.priority-list span {
  color: #d1d5db;
  font-size: 15px;
  line-height: 1.65;
}

.answer-card {
  border: 1px solid rgba(212, 175, 55, 0.2);
  background: rgba(28, 36, 44, 0.42);
  padding: 16px;
}

.evidence-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  padding-top: 18px;
  border-top: 1px solid rgba(212, 175, 55, 0.2);
}

.evidence-heading {
  gap: 5px;
  margin: 0 0 10px;
  color: #aeb5b8;
  font-size: 14px;
  font-weight: 800;
}

.evidence-stack {
  display: grid;
  gap: 9px;
}

.rule-chip,
.source-chip {
  display: grid;
  gap: 7px;
  border: 1px solid #1f2937;
  border-radius: 4px;
  background: #111820;
  padding: 10px;
  font-size: 12px;
}

.rule-topline,
.source-topline {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
}

.rule-topline strong {
  color: #d4af37;
}

.rule-topline span,
.source-topline strong {
  flex: 0 0 auto;
  border-radius: 3px;
  background: rgba(212, 175, 55, 0.12);
  color: #d4af37;
  padding: 2px 6px;
}

.rule-chip p {
  margin: 0;
  color: #cbd5e1;
  line-height: 1.55;
}

.rule-chip small,
.source-chip small {
  color: #8f979d;
  line-height: 1.55;
}

.rule-risk {
  color: #fca5a5 !important;
}

.source-topline span {
  min-width: 0;
  color: #d1d5db;
}

.empty-copy {
  margin: 0;
  color: #64717a;
  font-size: 12px;
}

.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}

.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}

.custom-scrollbar::-webkit-scrollbar-thumb {
  border-radius: 4px;
  background: rgba(212, 175, 55, 0.55);
}

.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #fde047;
}

:deep(.markdown-body) {
  color: #d1d5db;
}

:deep(.markdown-body h1),
:deep(.markdown-body h2),
:deep(.markdown-body h3) {
  color: #d4af37;
}

:deep(.markdown-body strong) {
  color: #fde047;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@keyframes pulse {
  0%,
  100% {
    opacity: 1;
  }
  50% {
    opacity: 0.46;
  }
}

@keyframes ping {
  75%,
  100% {
    opacity: 0;
    transform: scale(1.16);
  }
}

@media (prefers-reduced-motion: reduce) {
  *,
  *::before,
  *::after {
    animation: none !important;
    scroll-behavior: auto !important;
    transition-duration: 0.01ms !important;
  }
}

@media (max-width: 1040px) {
  .civ-situation-page,
  .civ-shell {
    min-height: auto;
  }

  .civ-main {
    grid-template-columns: 1fr;
  }

  .intel-panel,
  .result-panel {
    min-height: 520px;
  }

  .report-scroll {
    max-height: none;
  }
}

@media (max-width: 720px) {
  .civ-shell {
    padding-inline: 12px;
  }

  .civ-header {
    grid-template-columns: 1fr;
    justify-items: start;
  }

  .title-lockup {
    justify-content: flex-start;
  }

  .header-spacer {
    display: none;
  }

  .form-grid,
  .evidence-grid {
    grid-template-columns: 1fr;
  }

  .rule-topline,
  .source-topline {
    flex-direction: column;
  }
}
</style>
