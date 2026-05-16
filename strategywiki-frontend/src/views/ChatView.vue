<script setup lang="ts">
import { ref } from 'vue'
import ChatPanel from '@/components/ChatPanel.vue'
import SourceList from '@/components/SourceList.vue'
import type { SourceInfo } from '@/api/types'

const sources = ref<SourceInfo[]>([])
</script>

<template>
  <div class="workspace-page">
    <div class="workspace-main">
      <ChatPanel @sources="sources = $event" />
    </div>
    <SourceList :sources="sources" />
  </div>
</template>
