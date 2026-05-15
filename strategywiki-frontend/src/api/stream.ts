import type { AiModelInfo, SourceInfo } from './types'

export interface ChatStreamHandlers {
  onMeta?: (meta: { sessionId: string; messageId: number; chatModel: AiModelInfo; embeddingModel: AiModelInfo }) => void
  onAnswer?: (answer: string) => void
  onSources?: (sources: SourceInfo[]) => void
  onError?: (message: string) => void
  onDone?: () => void
}

export function openChatStream(sessionId: string | undefined, message: string, handlers: ChatStreamHandlers) {
  const params = new URLSearchParams({ message })
  if (sessionId) {
    params.set('sessionId', sessionId)
  }

  const source = new EventSource(`/api/chat/stream?${params.toString()}`)
  source.addEventListener('meta', (event) => handlers.onMeta?.(JSON.parse((event as MessageEvent).data)))
  source.addEventListener('answer', (event) => handlers.onAnswer?.((event as MessageEvent).data))
  source.addEventListener('sources', (event) => handlers.onSources?.(JSON.parse((event as MessageEvent).data)))
  source.addEventListener('error', (event) => {
    handlers.onError?.((event as MessageEvent).data || '流式问答失败')
    source.close()
  })
  source.addEventListener('done', () => {
    handlers.onDone?.()
    source.close()
  })
  source.onerror = () => {
    handlers.onError?.('连接中断，请稍后重试')
    source.close()
  }
  return source
}
