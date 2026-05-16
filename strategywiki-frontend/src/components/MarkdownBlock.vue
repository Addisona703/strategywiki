<script setup lang="ts">
import MarkdownIt from 'markdown-it'
import { computed, onBeforeUnmount, ref, watch } from 'vue'

const props = defineProps<{
  content: string
  typewriter?: boolean
  typewriterSpeed?: number
}>()

const md = new MarkdownIt({
  html: false,
  linkify: true,
  breaks: true,
})

const displayedContent = ref(props.content || '')
let timer: number | undefined

const prefersReducedMotion = typeof window !== 'undefined'
  && window.matchMedia?.('(prefers-reduced-motion: reduce)').matches

const shouldType = computed(() => Boolean(props.typewriter) && !prefersReducedMotion)
const html = computed(() => md.render(displayedContent.value || ''))
const isTyping = computed(() => shouldType.value && displayedContent.value.length < (props.content || '').length)

watch(
  () => props.content,
  (content, previousContent) => {
    const nextContent = content || ''
    window.clearInterval(timer)

    if (!shouldType.value || !nextContent) {
      displayedContent.value = nextContent
      return
    }

    if (previousContent && nextContent.startsWith(previousContent) && displayedContent.value.length <= nextContent.length) {
      startTyping(nextContent, displayedContent.value.length)
      return
    }

    displayedContent.value = ''
    startTyping(nextContent, 0)
  },
  { immediate: true },
)

onBeforeUnmount(() => {
  window.clearInterval(timer)
})

function startTyping(target: string, startIndex: number) {
  let index = Math.max(0, Math.min(startIndex, target.length))
  displayedContent.value = target.slice(0, index)

  timer = window.setInterval(() => {
    const step = target.charCodeAt(index) > 255 ? 2 : 3
    index = Math.min(index + step, target.length)
    displayedContent.value = target.slice(0, index)

    if (index >= target.length) {
      window.clearInterval(timer)
    }
  }, props.typewriterSpeed ?? 18)
}
</script>

<template>
  <div class="markdown-body typewriter-body" :class="{ 'is-typing': isTyping }">
    <div v-html="html" />
    <span v-if="isTyping" class="typewriter-cursor" aria-hidden="true" />
  </div>
</template>
