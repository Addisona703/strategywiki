<script setup lang="ts">
import { ref } from 'vue'
import { Check, Close, ChatDotRound, Promotion } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { submitFeedback } from '@/api/client'

const props = defineProps<{
  messageId?: number
}>()

const comment = ref('')
const submitting = ref(false)
const submitted = ref<'like' | 'dislike' | null>(null)

async function send(rating: 'like' | 'dislike') {
  if (!props.messageId || submitting.value) {
    return
  }
  submitting.value = true
  try {
    await submitFeedback(props.messageId, rating, comment.value)
    submitted.value = rating
    ElMessage.success('反馈已记录')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '反馈提交失败')
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <section v-if="messageId" class="feedback-bar" aria-label="回答反馈">
    <div class="feedback-actions">
      <el-button :icon="Check" :loading="submitting && submitted === 'like'" @click="send('like')">
        有帮助
      </el-button>
      <el-button :icon="Close" :loading="submitting && submitted === 'dislike'" @click="send('dislike')">
        不准确
      </el-button>
    </div>
    <el-input
      v-model="comment"
      :prefix-icon="ChatDotRound"
      maxlength="500"
      placeholder="可补充反馈备注"
      show-word-limit
    >
      <template #append>
        <el-button :icon="Promotion" :disabled="!comment.trim() || !messageId" @click="send('like')" />
      </template>
    </el-input>
  </section>
</template>
