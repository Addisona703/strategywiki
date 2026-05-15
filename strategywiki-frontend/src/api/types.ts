export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface SourceInfo {
  chunkId: number
  documentId: number
  documentTitle: string
  sourceUrl?: string
  chunkIndex?: number
  score: number
}

export interface AiModelInfo {
  provider: string
  model: string
}

export interface ChatResponse {
  sessionId: string
  messageId: number
  answer: string
  chatModel: AiModelInfo
  embeddingModel: AiModelInfo
  sources: SourceInfo[]
}

export interface ChatRequest {
  sessionId?: string
  message: string
}

export interface SituationAnalyzeRequest {
  game: string
  civilization: string
  goal: string
  turn?: number
  cityCount?: number
  terrains: string[]
  neighbor?: string
  neighborThreat?: string
  description?: string
}

export interface MatchedRuleInfo {
  ruleId: number
  name: string
  priority: number
  explanation: string
  recommendations: string[]
  risks: string[]
}

export interface SituationAnalyzeResponse {
  sessionId: string
  messageId: number
  summary: string
  priorities: string[]
  techSuggestions: string[]
  citySuggestions: string[]
  militarySuggestions: string[]
  risks: string[]
  answer: string
  chatModel: AiModelInfo
  embeddingModel: AiModelInfo
  matchedRules: MatchedRuleInfo[]
  sources: SourceInfo[]
}
