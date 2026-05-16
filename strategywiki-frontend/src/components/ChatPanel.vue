<script setup lang="ts">
import { computed, ref } from 'vue'
import { Connection, Promotion, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { openChatStream } from '@/api/stream'
import { postChat } from '@/api/client'
import type { AiModelInfo, ChatResponse, SourceInfo } from '@/api/types'
import MarkdownBlock from './MarkdownBlock.vue'
import FeedbackButtons from './FeedbackButtons.vue'
import ModelTrace from './ModelTrace.vue'

const emit = defineEmits<{
  sources: [sources: SourceInfo[]]
}>()

const question = ref('德国适合走科技胜利吗？')
const sessionId = ref<string>()
const messageId = ref<number>()
const chatModel = ref<AiModelInfo>()
const embeddingModel = ref<AiModelInfo>()
const answer = ref('')
const loading = ref(false)
const streamMode = ref(true)
const sampleQuestions = [
  '我是文明新手，这个游戏怎么玩？',
  '德国适合走科技胜利吗？',
  '山脉对学院有什么帮助？',
  '前期怎么防阿兹特克？',
]

const canSubmit = computed(() => question.value.trim().length > 0 && !loading.value)

async function submit() {
  const text = question.value.trim()
  if (!text || loading.value) {
    return
  }
  answer.value = ''
  messageId.value = undefined
  emit('sources', [])
  loading.value = true

  if (streamMode.value) {
    openChatStream(sessionId.value, text, {
      onMeta: (meta) => {
        sessionId.value = meta.sessionId
        messageId.value = meta.messageId
        chatModel.value = meta.chatModel
        embeddingModel.value = meta.embeddingModel
      },
      onAnswer: (value) => {
        answer.value = value
      },
      onSources: (sources) => emit('sources', sources),
      onError: (message) => {
        ElMessage.error(message)
        loading.value = false
      },
      onDone: () => {
        loading.value = false
      },
    })
    return
  }

  try {
    const response: ChatResponse = await postChat({ sessionId: sessionId.value, message: text })
    sessionId.value = response.sessionId
    messageId.value = response.messageId
    chatModel.value = response.chatModel
    embeddingModel.value = response.embeddingModel
    answer.value = response.answer
    emit('sources', response.sources)
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '问答请求失败')
  } finally {
    loading.value = false
  }
}

function pickSample(text: string) {
  question.value = text
}

function resetChat() {
  sessionId.value = undefined
  messageId.value = undefined
  chatModel.value = undefined
  embeddingModel.value = undefined
  answer.value = ''
  emit('sources', [])
}
</script>

<template>
  <section class="chat-panel">
    <div class="tool-header">
      <div>
        <p class="eyebrow">Royal Advisor</p>
        <h1>皇家顾问 · 智能问答</h1>
      </div>
      <div class="toolbar-actions">
        <el-switch
          v-model="streamMode"
          active-text="SSE"
          inactive-text="POST"
          inline-prompt
          :active-icon="Connection"
          :inactive-icon="Search"
        />
        <el-tooltip content="新建对话" placement="bottom">
          <el-button :icon="Refresh" circle aria-label="新建对话" @click="resetChat" />
        </el-tooltip>
      </div>
    </div>

    <div class="sample-row" aria-label="示例问题">
      <button v-for="sample in sampleQuestions" :key="sample" type="button" @click="pickSample(sample)">
        {{ sample }}
      </button>
    </div>

    <article class="advisor-intro">
      <span class="advisor-avatar">SW</span>
      <p>陛下，欢迎回到帝国议事厅。请下达问题，我会先检索知识库卷宗，再给出可追溯的策略建议。</p>
    </article>

    <el-input
      v-model="question"
      type="textarea"
      :rows="5"
      maxlength="1000"
      show-word-limit
      resize="none"
      placeholder="向顾问下达指令... 例如：我是文明新手，这个游戏怎么玩？"
      @keydown.ctrl.enter.prevent="submit"
    />

    <div class="submit-row">
      <el-button type="primary" size="large" :icon="Promotion" :loading="loading" :disabled="!canSubmit" @click="submit">
        发送指令
      </el-button>
    </div>

    <ModelTrace :chat-model="chatModel" :embedding-model="embeddingModel" />

    <article class="answer-card">
      <div v-if="loading && !answer" class="skeleton-lines" aria-label="正在生成回答">
        <span />
        <span />
        <span />
      </div>
      <MarkdownBlock v-else-if="answer" :content="answer" typewriter :typewriter-speed="14" />
      <div v-else class="empty-state compact">
        <h2>等待你的问题</h2>
        <p>适合问新手入门、机制解释、文明打法和路线取舍。</p>
      </div>
    </article>

    <FeedbackButtons :message-id="messageId" />
  </section>
</template>
