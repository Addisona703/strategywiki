import axios from 'axios'
import type { ApiResponse, ChatRequest, ChatResponse, SituationAnalyzeRequest, SituationAnalyzeResponse } from './types'

const http = axios.create({
  baseURL: '/api',
  timeout: 120_000,
})

http.interceptors.response.use((response) => {
  const payload = response.data as ApiResponse<unknown>
  if (payload && typeof payload.code === 'number') {
    if (payload.code !== 0) {
      return Promise.reject(new Error(payload.message || '请求失败'))
    }
    response.data = payload.data
  }
  return response
})

export function postChat(request: ChatRequest) {
  return http.post<ChatResponse>('/chat', request).then((response) => response.data)
}

export function analyzeSituation(request: SituationAnalyzeRequest) {
  return http.post<SituationAnalyzeResponse>('/situation/analyze', request).then((response) => response.data)
}

export function submitFeedback(messageId: number, rating: 'like' | 'dislike', comment?: string) {
  return http.post('/feedback', { messageId, rating, comment }).then((response) => response.data)
}
