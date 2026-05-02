import request from '@/api/axios'

const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

// ==================== AI 会话相关 API ====================

export function getSessions() {
  return request({
    url: '/ai/chat/sessions',
    method: 'get'
  })
}

export function createSession(data?: { title?: string }) {
  return request({
    url: '/ai/chat/sessions',
    method: 'post',
    data: data || {}
  })
}

export function getMessages(sessionId: number) {
  return request({
    url: `/ai/chat/sessions/${sessionId}/messages`,
    method: 'get'
  })
}

export function deleteSession(sessionId: number) {
  return request({
    url: `/ai/chat/sessions/${sessionId}`,
    method: 'delete'
  })
}

export function updateSessionTitle(sessionId: number, title: string) {
  return request({
    url: `/ai/chat/sessions/${sessionId}/title`,
    method: 'put',
    data: { title }
  })
}

/**
 * 流式问答（SSE）
 * 使用 fetch + EventSource 实现流式接收
 */
export function chatStream(
  sessionId: number,
  message: string,
  onChunk: (chunk: string) => void,
  onDone: () => void,
  onError: (err: any) => void
) {
  const token = localStorage.getItem('token')
  const url = `${BASE_URL}/ai/chat/sessions/${sessionId}/chat`

  fetch(url, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {})
    },
    body: JSON.stringify({ message })
  })
    .then(async (response) => {
      if (!response.ok) {
        onError(new Error(`HTTP ${response.status}`))
        return
      }
      const reader = response.body?.getReader()
      const decoder = new TextDecoder('utf-8')
      if (!reader) {
        onError(new Error('No response body'))
        return
      }

      while (true) {
        const { done, value } = await reader.read()
        if (done) {
          onDone()
          break
        }
        const text = decoder.decode(value, { stream: true })
        // SSE 格式：data: ...\n\n
        const lines = text.split('\n')
        for (const line of lines) {
          if (line.startsWith('data:')) {
            const chunk = line.slice(5).trim()
            if (chunk && chunk !== '[DONE]') {
              onChunk(chunk)
            }
          } else if (line.trim() && !line.startsWith(':')) {
            // plain text stream
            onChunk(line)
          }
        }
      }
    })
    .catch(onError)
}
