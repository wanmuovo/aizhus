import request from '@/utils/request'

export function register(data) {
    return request.post('/user/add', data)
}

export function startConsultationSession(data) {
    return request.post('/psychological-chat/session/start', data)
}

export function getConsultations(params) {
    return request.get('/psychological-chat/sessions', { params })
}

export function deleteSession(sessionId) {
    return request.delete(`/psychological-chat/sessions/${sessionId}`)
}
export function getMessages(sessionId) {
    return request.get(`/psychological-chat/sessions/${sessionId}/messages`)
}

export function getEmotion(sessionId) {
    return request.get(`/psychological-chat/sessions/${sessionId}/emotion`, { hideError: true })
}

export function submitEmotionDiary(data) {
    return request.post('/emotion-diary', data)
}

export function getKnowledgeArticlePage(params) {
    return request.get('/knowledge/article/page', { params })
}

export function getKnowledgeArticleDetail(id) {
    return request.get(`/knowledge/article/${id}`)
}
