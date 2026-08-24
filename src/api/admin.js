import service from '@/utils/request'

export function login(data) {
  return service.post('/user/login', data)
}

export function categoryTree() {
  return service.get('/knowledge/category/tree')
}

export function articlePage(params) {
  return service.get('/knowledge/article/page', { params })
}

export function uploadFile(file, businessInfo) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('businessType', 'ARTICLE')
  formData.append('businessId', businessInfo.businessId)
  formData.append('businessFile', 'cover')

  return service.post('/file/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function articleCreate(data) {
  return service.post('/knowledge/article', data)
}

export function getArticleDetail(id) {
  return service.get('/knowledge/article/' + id)
}

export function articleUpdate(id, data) {
  return service.put('/knowledge/article/' + id, data)
}

export function articlePublish(id, data) {
  return service.put('/knowledge/article/' + id + '/status', data)
}

export function articleDelete(id) {
  return service.delete('/knowledge/article/' + id)
}

export function getConsultations(params) {
  return service.get('/psychological-chat/sessions', { params })
}

export function getConsultationMessages(sessionId) {
  return service.get(`/psychological-chat/sessions/${sessionId}/messages`)
}

export function getEmotionDiaryPage(params) {
  return service.get('/emotion-diary/admin/page', { params })
}

export function deleteEmotionDiary(id) {
  return service.delete(`/emotion-diary/admin/${id}`)
}

export function getOverview() {
  return service.get('/data-analytics/overview')
}

export function logout() {
  return service.post('/user/logout')
}
