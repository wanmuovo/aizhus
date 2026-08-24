<template>
  <div class="consultation-container">
    <div class="sidebar">
      <!-- AI助手信息 -->
      <div class="ai-assistant-info">
        <div class="breathing-circle">
          <el-image :src="robotImg" style="width: 25px; height: 25px;" />
        </div>
         <h3 class="assistant-name">万慕AI助手</h3>
         <div class="online-status">
           <div class="status-dot"></div>
           <span>在线服务中</span>
         </div>
      </div>
      <!-- 情绪花园 -->
       <div class="emotion-garden">
           <div class="garden-header">
              <div class="garden-title">情绪花园</div>
           </div>
           <div class="emotion-info">
              <div class="emotion-primary">{{ currentEmotion.primaryEmotion }}</div>
              <div class="emotion-score">{{ currentEmotion.emotionScore }}</div>
           </div>
           <div class="warm-tips">
             <div class="emotion-status-text">
               <span class="status-label">今天感觉</span>
               <span class="status-emotion">{{ currentEmotion.isNegative ? '需要关注' : '很不错' }}</span>
             </div>
             <div class="emotion-intensity">
                <span class="intensity-dots">
                  <span v-for="dot in 3" :key="dot" class="dot" :class="{'active': dot <= getIntensityClass(currentEmotion.emotionScore)}"></span>
                </span>
                <span class="intensity-text">{{ getRiskText(currentEmotion.riskLevel) }}</span>
           </div>
              <!-- 温馨小卡片 -->
           <div class="warm-suggestion" v-if="currentEmotion.suggestion">
             <div class="suggestion-icon">💝</div>
             <div class="suggestion-content">
                <div class="suggestion-title">给你的小建议</div>
                <div class="suggestion-text">{{ currentEmotion.suggestion }}</div>
             </div>
           </div>

           <div class="healing-actions" v-if="currentEmotion.improvementSuggestions.length > 0">
               <div class="actions-title">治愈小行动</div>
               <div class="actions-list">
                  <div class="action-item" v-for="action in currentEmotion.improvementSuggestions" :key="action">
                    <div class="action-icon">✨</div>
                    <div class="action-text">{{ action }}</div>
                  </div>
               </div>
           </div>
           <!-- 风险提示 -->
            <div class="risk-notice" v-if="currentEmotion.isNegative  && currentEmotion.riskLevel > 1">
                 <div class="notice-icon">🤗</div>
                 <div class="notice-content">
                    <div class="notice-title">温馨提示</div>
                    <div class="notice-text">{{ currentEmotion.riskDescription }}</div>
                 </div>
            </div>
           </div>
            
       </div>
      <!-- 会话列表 -->
       <div class="session-history">
           <h4 class="session-title">会话列表</h4>
           <div class="session-list">
            <div v-for="session in sessionList" :key="session.id" @click="handleSessionClick(session)" class="session-item">
               <div class="session-info">
                 <div class="session-title">
                  <span>{{ session.sessionTitle }}</span>
                  <div class="session-meta">
                    <span class="session-time">{{ session.lastMessageTime }}</span>
                  </div>
                  <div class="session-preview">
                    {{ session.lastMessageContent }}
                  </div>
                  <div class="session-stats">
                    <span>
                      <el-icon>
                         <ChatRound />
                      </el-icon>
                      {{ session.messageCount || 0 }}
                    </span>
                    <span>
                      <el-icon>
                         <Clock />
                      </el-icon>
                      {{ session.durationMinutes || 0 }}分钟
                    </span>
                  </div>
                 </div>
                 <div class="session-actions">
                  <el-button text type="danger" size="small" @click.stop="handleDeleteSession(session)">
                    <el-icon>
                      <DeleteFilled />
                    </el-icon>
                  </el-button>
                 </div>
               </div>
            </div>
           </div>
       </div>
    </div>
    <div class="chat-main">
      <!-- 聊天内容 -->
       <div class="chat-header">
        <div class="header-left">
          <div class="chat-avatar">
            <el-image :src="userImg1" style="width: 30px; height: 30px;" />
          </div>
          <div class="chat-info">
             <h2>万慕AI助手</h2>
             <p>您的心理健康AI助手</p>
          </div>
          </div>
          <el-button circle @click="createNewFrontendSession" title="新建会话">
            <el-icon>
                <Plus />
            </el-icon>
          </el-button>
        </div>
        <div class="chat-messages">
          <!-- 欢迎用语 -->
          <div class="message-item ai-message" v-if="messageConfig.length === 0">
             <div class="message-avatar">
              <el-image :src="robotImg" style="width: 18px; height: 18px;" />
             </div>
             <div class="message-content">
                <div class="message-button">
                  <p>欢迎来到心理健康AI助手，我是万慕AI助手，您的心理健康助手，我会尽力为您提供专业的心理健康服务。有任何问题，请随时联系我。</p>
                </div>
                <div class="message-time">
                 刚刚
                </div>
             </div>
          </div>
          <!-- 消息列表 -->
          <div v-for="message in messageConfig" :key="message.id" class="message-item" :class="{'user-message': message.senderType === 1, 'ai-message': message.senderType === 2}">
               <div class="message-avatar">
                <el-image v-if="message.senderType === 1" style="width: 18px; height: 18px;" :src="userImg" />
                <el-image v-if="message.senderType === 2" style="width: 18px; height: 18px;" :src="robotImg" />
               </div>
               <div class="message-content">
                  <div class="message-bubble">
                    <!-- ai正在思考中... -->
                     <div v-if="message.senderType === 2 && isAiTyping && !message.content" class="typing-indicator">
                        <div class="typing-dot"></div>
                        <div class="typing-dot"></div>
                        <div class="typing-dot"></div>
                     </div>
                     <!-- ai错误提示 -->
                     <div v-else-if="message.isError" class="error-message">
                       <p>{{ message.content }}</p>
                     </div>
                     <!-- ai回复 -->
                        <MarkdownRenderer v-else-if="message.senderType === 2 && !message.isError" :content="message.content" :is-ai-message="true" />
                        <p v-else-if="message.content" v-html="formatMessageContent(message.content)"></p>
                  </div>
                  <div class="message-time">{{ message.senderType === 2 && isAiTyping && message === messageConfig[messageConfig.length - 1] ? '正在思考中...' : message.createdAt}}</div>
               </div>
          </div>
          <!-- 消息列表结束 -->
        </div>
        <div class="chat-input">
          <!-- 消息输入框 -->
           <div class="input-container">
             <el-input v-model="userMessage" type="textarea" :rows="3" :disabled="isAiTyping"
             @keydown="handleKeyDown"
             class="message-input"
             placeholder="请输入您的问题" clearable></el-input>
             <div class="input-footer">
                 <span>按Enter发送，Shift+Enter换行</span>
                 <span>{{ userMessage.length }}/500</span>
             </div>
           </div>
            <el-button :disabled="!userMessage.trim() || userMessage.length > 500" type="primary" class="send-btn" @click="sendMessage">
               <el-icon>
              <Promotion />
            </el-icon>
            </el-button>
          
           
        </div>
       </div>
    </div>
</template>

<script setup>
import { ChatRound, Clock, DeleteFilled, Plus, Promotion } from '@element-plus/icons-vue'
import { ref, onMounted } from 'vue'
import { startConsultationSession, getConsultations, deleteSession, getMessages, getEmotion } from '@/api/frontend'
import { ElMessage } from 'element-plus'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'
import {fetchEventSource} from '@microsoft/fetch-event-source'


const robotImg = new URL('../assets/images/robot-fill.png', import.meta.url).href
const userImg1 = new URL('../assets/images/like.png', import.meta.url).href
const userImg = new URL('../assets/images/users.png', import.meta.url).href

const isAiTyping = ref(false)

const handleKeyDown = (e) => {
    if (e.key === 'Enter' && !e.shiftKey && !isAiTyping.value) {
        e.preventDefault()
        sendMessage()
    }
}


// 情绪花园

const defaultEmotion = {
    primaryEmotion: '中性',
    emotionScore: 50,
    isNegative: false,
    riskLevel: 0,
    suggestion: '情绪状态平稳',
    improvementSuggestions: [],
    riskDescription: '',
}

const currentEmotion = ref({ ...defaultEmotion })

const parseEmotionData = (value) => {
    if (!value) {
        return {}
    }
    if (typeof value === 'string') {
        try {
            return JSON.parse(value)
        } catch {
            return {}
        }
    }
    return value
}

const normalizeSuggestions = (value) => {
    if (Array.isArray(value)) {
        return value.filter(Boolean)
    }
    if (typeof value === 'string') {
        try {
            const parsed = JSON.parse(value)
            if (Array.isArray(parsed)) {
                return parsed.filter(Boolean)
            }
        } catch {
            return value.split(/[\n,，；;]/).map(item => item.trim()).filter(Boolean)
        }
    }
    return []
}

const normalizeEmotion = (payload = {}) => {
    const parsedPayload = parseEmotionData(payload)
    const rawData = parseEmotionData(parsedPayload.aiEmotionAnalysis || parsedPayload.emotionAnalysis || parsedPayload.analysis) 
    const data = {
        ...parsedPayload,
        ...rawData,
    }
    const moodScore = Number(data.moodScore ?? data.mood_score)
    const rawScore = data.emotionScore ?? data.emotion_score ?? data.score ?? data.sentimentScore
    let emotionScore = Number(rawScore)

    if (!Number.isFinite(emotionScore)) {
        emotionScore = Number.isFinite(moodScore) ? moodScore * 10 : defaultEmotion.emotionScore
    }
    if (emotionScore <= 10 && emotionScore > 0) {
        emotionScore *= 10
    }
    emotionScore = Math.max(0, Math.min(100, Math.round(emotionScore)))

    const primaryEmotion = data.primaryEmotion
        || data.primary_emotion
        || data.dominantEmotion
        || data.dominant_emotion
        || data.emotion
        || defaultEmotion.primaryEmotion

    const negativeValue = data.isNegative ?? data.is_negative ?? data.negative
    const isNegative = typeof negativeValue === 'boolean'
        ? negativeValue
        : typeof negativeValue === 'string'
            ? negativeValue === 'true'
            : emotionScore < 50

    const inferredRiskLevel = emotionScore < 30 ? 3 : emotionScore < 50 ? 2 : emotionScore < 65 ? 1 : 0
    const riskLevel = Number(data.riskLevel ?? data.risk_level ?? inferredRiskLevel)

    return {
        primaryEmotion,
        emotionScore,
        isNegative,
        riskLevel: Number.isFinite(riskLevel) ? riskLevel : inferredRiskLevel,
        suggestion: data.suggestion || data.advice || (isNegative ? '先照顾好当下的感受，可以尝试深呼吸或短暂休息' : '状态不错，继续保持这份稳定'),
        improvementSuggestions: normalizeSuggestions(data.improvementSuggestions || data.improvement_suggestions || data.suggestions),
        riskDescription: data.riskDescription || data.risk_description || '',
    }
}

const resetEmotionGarden = () => {
    currentEmotion.value = { ...defaultEmotion }
}

const loadSessionEmotion = (sessionId) => {
     // 情绪数据不是必须的，失败时使用默认值即可
     getEmotion(sessionId).then(res => {
        const data = res.data || {}
        currentEmotion.value = normalizeEmotion(data)
     }).catch(() => {
        // 会话还没有情绪分析数据时，使用默认值
        resetEmotionGarden()
     })
}

const getIntensityClass =(score) => {
    if(score >=61){
        return 3
    }
    if(score >=31){
        return 2
    }
    return 1
}

const getRiskText =(classNum) => {
    switch(classNum){
        case 0:
            return '正常'
        case 1:
            return '关注'
        case 2:
            return '预警'
        case 3:
            return '危险'
        default:
            return '正常'
    }
}






//简单的换行逻辑
const formatMessageContent = (content) => {
    return content.replace(/\n/g, '<br>')
}


const userMessage = ref('')

//定义对话消息数据
const messageConfig = ref([])

//获取会话数据
const handleSessionClick = (session) => {
   console.log('切换到会话，完整session对象：', JSON.parse(JSON.stringify(session)))
   // 先中止上一次的连接
   if (abortController) {
       abortController.abort()
       abortController = null
   }
   isAiTyping.value = false
   // 清空消息列表
   messageConfig.value = []
   
   // 确定正确的sessionId字段（优先sessionId，其次id）
   const realSessionId = session.sessionId || session.id
   console.log('使用的sessionId：', realSessionId)
   
   // 加载会话情绪
   loadSessionEmotion(realSessionId)
   //更新当前会话
   const newSession = {
       sessionId: realSessionId,
       status: "ACTIVE",
       sessionTitle: session.sessionTitle,
   }
   currentSession.value = newSession
   
   getMessages(realSessionId).then(res => {
        console.log('会话消息接口返回:', res)
        const data = res.data || {}
        const records = data.records || data.list || data.rows || data || []
        // 转换字段名，确保和前端一致
        messageConfig.value = records.map(msg => ({
            ...msg,
            senderType: msg.senderType || msg.senserType,
            createdAt: msg.createdAt || msg.createTime,
            isError: false
        }))
    }).catch(err => {
        console.error('获取历史消息失败：', err)
    })
}

//删除
const handleDeleteSession = (session) =>{
    const sessionId = session.sessionId || session.id
    deleteSession(sessionId).then(res => {
        ElMessage.success('删除成功')
        // 如果删除的是当前会话，新建空白会话
        if (currentSession.value && (currentSession.value.sessionId === sessionId)) {
            createNewFrontendSession()
        }
        getConsultationsList()
    }).catch(err => {
        console.error('删除会话失败：', err)
    })

}



// 定义一个当前会话对象
const currentSession = ref(null)

// 定义一个会话列表对象
const sessionList = ref([])

// 全局AbortController，用于取消上一次的SSE连接
let abortController = null

// 新建会话
const createNewFrontendSession = () => {
    // 先中止上一次的连接
    if (abortController) {
        abortController.abort()
        abortController = null
    }
    isAiTyping.value = false
    // 清空消息列表
    messageConfig.value = []
    resetEmotionGarden()
    // 创建会话对象
    const newSession = {
        sessionId: 'temp_' + Date.now(),
        status: 'TEMP',
        sessionTitle: '新对话',
    }
    // 将新会话对象赋值给当前会话对象
    currentSession.value = newSession
}

// 发送消息
const sendMessage = () => {
    const message = userMessage.value.trim()
    if (!message) {
        return
    }
    if (isAiTyping.value) {
        ElMessage({
            message: 'AI助手正在处理中，请稍后再发送',
        })
        return
    }
    userMessage.value = ''

    // 如果没有会话或者是临时会话，就需要创建新的会话
    if (!currentSession.value || currentSession.value.status === 'TEMP') {
        startNewSession(message)
    } else {
        // 已有会话，直接发送消息
        //添加用户消息
        messageConfig.value.push({
            id: Date.now(),
            content: message,
            senderType: 1,
            createdAt: new Date().toLocaleString(),
        })
        //开始流式对话
        startAIResponse(currentSession.value.sessionId, message)
    }
}

const getConsultationsList = () => {
    getConsultations({
        pageNum: 1,
        pageSize: 10,
    }).then(res => {
        console.log('会话列表接口返回:', res)
        const data = res.data || {}
        sessionList.value = data.records || data.list || data.rows || []
    })
}

const startNewSession = (message) => {
    // 构建会话参数
    const sessionParams = {
        initialMessage: message
    }
    if (currentSession.value && currentSession.value.sessionTitle === '新对话') {
        sessionParams.sessionTitle = `万慕AI助手 - ${new Date().toLocaleString()}`
    } else if (currentSession.value) {
        // 如果历史会话记录
        sessionParams.sessionTitle = currentSession.value.sessionTitle
    }
    // 调用开始会话接口
    startConsultationSession(sessionParams).then(res => {
        console.log(res)
        const resData = res.data || res
        const sessionData = {
            sessionId: resData.sessionId,
            status: resData.status,
            sessionTitle: sessionParams.sessionTitle,
        }
        if (currentSession.value && currentSession.value.status === 'TEMP') {
            // 更新为正式会话状态
            Object.assign(currentSession.value, sessionData)
        } else {
            // 将新会话对象赋值给当前会话对象
            currentSession.value = sessionData
        }
        // 获取会话列表
        getConsultationsList()

       //添加用户消息
       messageConfig.value.push({
        id: Date.now(),
        content: message,
        senderType: 1,
        createdAt: new Date().toLocaleString(),
       })
       // 加载会话情绪
       loadSessionEmotion(sessionData.sessionId)
        //开始流式对话
        startAIResponse(sessionData.sessionId, message)
    })
}

const startAIResponse = (sessionId, message, retryCount = 0) => {
    if(isAiTyping.value){
        ElMessage({
            message: 'AI助手正在处理中，请稍后再发送',
        })
        return
    }
    
    // 先中止上一次的连接
    if (abortController) {
        abortController.abort()
        abortController = null
    }
    
    isAiTyping.value = true

    const aiMessage = {
        id: 'ai_'+Date.now()+'_'+Math.random().toString(36).substr(2, 10),
        content: '',
        senderType: 2,
        createdAt: new Date().toLocaleString(),
        isError: false
    }
    messageConfig.value.push(aiMessage)

    console.log('开始流式请求，参数：', { sessionId, userMessage: message, retryCount })
    
    //调用流式接口
    abortController = new AbortController()
    const ctrl = abortController
    
    fetchEventSource('/api/psychological-chat/stream',{
        method:'POST',
        headers:{
            'Content-Type':'application/json',
            'token': localStorage.getItem('token') || '',
        },
        body:JSON.stringify({
            sessionId,
            userMessage: message
        }),
        signal: ctrl.signal,
        openWhenHidden: true,
        onopen: async (response) => {
            console.log('SSE连接打开，状态：', response.status, response.statusText)
            console.log('响应头content-type：', response.headers.get('content-type'))
            if(response.ok) {
                return
            }
            // 读取错误响应内容
            const errorText = await response.text().catch(() => '')
            console.error('SSE连接失败，响应内容：', errorText)
            
            // 如果是401/403，token失效
            if (response.status === 401 || response.status === 403) {
                ElMessage.error('登录已过期，请重新登录')
                localStorage.removeItem('token')
                setTimeout(() => {
                    window.location.href = '/auth/login'
                }, 1000)
                throw new Error('登录已过期')
            }
            
            throw new Error(`连接失败: ${response.status} ${response.statusText}`)
        },
        onmessage: (event) => {
            const raw = event.data ? event.data.trim() : ''
            if(!raw) return
            const eventName = event.event || 'message'
            //当前会话AI消息
            const currentAiMessage = messageConfig.value[messageConfig.value.length - 1]
            
            if(eventName === 'done' || eventName === 'end' || raw === '[DONE]'){
                console.log('SSE流结束，刷新情绪数据和会话列表')
                isAiTyping.value = false
                ctrl.abort()
                abortController = null
                // AI回复完成后重新加载情绪数据和刷新会话列表
                if (currentSession.value && currentSession.value.sessionId) {
                    loadSessionEmotion(currentSession.value.sessionId)
                    getConsultationsList()
                }
                return
            }
            
            try {
                const payload = JSON.parse(raw)
                console.log('解析后的payload：', payload)
                // 兼容不同的返回格式
                let content = ''
                let isError = false
                let errorMsg = ''
                let needNewSession = false
                
                if (payload.code !== undefined) {
                    // 标准格式 {code, data, message}
                    const codeStr = String(payload.code)
                    if (codeStr === '200' || payload.code === 200) {
                        content = payload.data?.content || payload.data?.message || payload.content || payload.msg || ''
                    } else if (codeStr === '401' || codeStr === '403') {
                        isError = true
                        errorMsg = '登录已过期，请重新登录'
                        localStorage.removeItem('token')
                        setTimeout(() => {
                            window.location.href = '/auth/login'
                        }, 1000)
                    } else {
                        isError = true
                        errorMsg = payload.message || payload.msg || '对话服务异常，请稍后重试'
                        // 如果是会话相关错误，可能需要新建会话
                        if (errorMsg.includes('繁忙') || errorMsg.includes('异常') || errorMsg.includes('会话')) {
                            needNewSession = true
                        }
                    }
                } else if (payload.content) {
                    // 直接返回 {content: "..."}
                    content = payload.content
                } else if (payload.data) {
                    content = typeof payload.data === 'string' ? payload.data : (payload.data.content || payload.data.message || '')
                } else if (typeof payload === 'string') {
                    content = payload
                }
                
                if (isError) {
                    handleError(errorMsg)
                    ctrl.abort()
                    abortController = null
                    
                    // 如果是会话错误且重试次数不超过1次，尝试创建新会话重试
                    if (needNewSession && retryCount < 1) {
                        console.log('会话异常，尝试创建新会话重试')
                        ElMessage.warning('会话已过期，正在创建新会话...')
                        // 重置当前会话为临时状态，触发新建会话流程
                        currentSession.value = {
                            sessionId: 'temp_' + Date.now(),
                            status: 'TEMP',
                            sessionTitle: '新对话',
                        }
                        setTimeout(() => {
                            sendMessageWithContent(message)
                        }, 500)
                    }
                    return
                }
                
                if (content) {
                    currentAiMessage.content += content
                }
            } catch(e) {
                console.log('非JSON格式，直接追加内容：', raw, e)
                // 非JSON格式，直接追加内容
                if (raw !== '[DONE]') {
                    currentAiMessage.content += raw
                }
            }
        },
        onerror: (err) => {
            console.error('SSE错误：', err)
            const errMsg = err?.message || err || '网络连接异常'
            handleError(errMsg)
            isAiTyping.value = false
            ctrl.abort()
            abortController = null
            // 不抛出错误，防止自动重试
        },
        onclose: () => {
            console.log('SSE连接关闭')
            isAiTyping.value = false
            abortController = null
        }
      })
 }

// 用于重试时发送消息（避免清空输入框）
const sendMessageWithContent = (message) => {
    if (!message) {
        return
    }
    if (isAiTyping.value) {
        return
    }
    // 如果没有会话或者是临时会话，就需要创建新的会话
    if (!currentSession.value || currentSession.value.status === 'TEMP') {
        startNewSession(message)
    } else {
        // 已有会话，直接发送消息
        messageConfig.value.push({
            id: Date.now(),
            content: message,
            senderType: 1,
            createdAt: new Date().toLocaleString(),
        })
        startAIResponse(currentSession.value.sessionId, message, 1)
    }
}
    
//错误处理函数
const handleError = (error) => {
    //当前会话的AI消息
    const aiMessage = messageConfig.value[messageConfig.value.length - 1]
    if(aiMessage){
        aiMessage.content = error || 'AI助手回复错误，请重试'
        aiMessage.isError = true
    }
    isAiTyping.value = false
    ElMessage.error(error || 'AI助手回复错误，请重试')
}

  
   






onMounted(() => {
    createNewFrontendSession()
    getConsultationsList()
})
</script>

<style lang="scss" scoped>
.consultation-container {
    margin: 0 auto;
    width: 1200px;
    display: flex;
    gap: 20px;
    padding: 20px;
    .sidebar {
        width: 320px;
        .ai-assistant-info {
            margin-bottom: 20px;
            background: linear-gradient(135deg, rgba(255, 255, 255, 0.9) 0%, rgba(255, 252, 248, 0.95) 100%);
            border-radius: 16px;
            padding: 16px;
            box-shadow: 0 8px 32px rgba(251, 146, 60, 0.06), 0 2px 8px rgba(0, 0, 0, 0.04);
            border: 1px solid rgba(251, 146, 60, 0.08);
            backdrop-filter: blur(10px);
            transition: all 0.3s ease;
            .breathing-circle {
                width: 60px;
                height: 60px;
                background: linear-gradient(135deg, #fb923c 0%, #f59e0b 100%);
                border-radius: 50%;
                display: flex;
                align-items: center;
                justify-content: center;
                margin: 0 auto 12px;
                animation: breathing 4s ease-in-out infinite;
                box-shadow: 0 6px 24px rgba(251, 146, 60, 0.25);
                position: relative;
            }
            .assistant-name {
                font-size: 16px;
                font-weight: 700;
                background: linear-gradient(135deg, #fb923c, #f59e0b);
                -webkit-background-clip: text;
                -webkit-text-fill-color: transparent;
                text-align: center;
                background-clip: text;
                margin: 0 0 12px;
            }
            .online-status {
                display: flex;
                align-items: center;
                justify-content: center;
                color: #059669;
                font-size: 12px;
                font-weight: 600;
                .status-dot {
                    width: 10px;
                    height: 10px;
                    background: #059669;
                    border-radius: 50%;
                    margin-right: 8px;
                    animation: pulse 2s infinite;
                    box-shadow: 0 0 8px rgba(5, 150, 105, 0.4);
                }
            }
        }
        .session-history {
            background: white;
            border-radius: 16px;
            padding: 16px;
            box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
            margin-bottom: 20px;
            min-height: 250px;
            display: flex;
            flex-direction: column;
            .section-title {
                font-size: 16px;
                font-weight: 600;
                color: #333;
                margin: 0 0 16px;
                display: flex;
                align-items: center;
                justify-content: space-between;
                
            }
            .session-list {
                overflow-y: auto;
                max-height: 200px;
                scrollbar-width: thin;
                scrollbar-color: rgba(64, 150, 255, 0.3) transparent;
                .session-item {
                    position: relative;
                    display: flex;
                    align-items: flex-start;
                    gap: 12px;
                    padding: 12px;
                    margin-bottom: 8px;
                    border-radius: 12px;
                    cursor: pointer;
                    transition: all 0.3s ease;
                    border: 2px solid transparent;
                    &:hover {
                        background: #f8f9ff;
                        border-color: #e6f0ff;
                    }
                    &.active {
                        background: #e6f0ff;
                        border-color: #4096ff;
                    }
                    .session-info {
                        flex: 1;
                        .session-title {
                            font-weight: 500;
                            font-size: 14px;
                            color: #333;
                            margin-bottom: 4px;
                            white-space: nowrap;
                            overflow: hidden;
                            text-overflow: ellipsis;
                            .session-meta {
                                display: flex;
                                align-items: center;
                                gap: 8px;
                                margin-bottom: 6px;
                                .session-time {
                                    font-size: 12px;
                                    color: #999;
                                }
                            }
                            .session-preview {
                                width: 200px;
                                font-size: 12px;
                                color: #666;
                                margin-bottom: 6px;
                                white-space: nowrap;
                                overflow: hidden;
                                text-overflow: ellipsis;
                            }
                            .session-stats {
                                display: flex;
                                align-items: center;
                                gap: 12px;
                                span {
                                    font-size: 12px;
                                    color: #999;
                                    display: flex;
                                    align-items: center;
                                    gap: 4px;
                                }
                            }
                        }
                        .session-actions {
                            position: absolute;
                            top: 10px;
                            right: 12px;
                        }
                    }
                }
                .no-sessions-text {
                    text-align: center;
                    font-size: 14px;
                    color: #999;
                }
            }
        }
        .emotion-garden {
            background: linear-gradient(135deg, #fef9e7 0%, #fcf4e6 50%, #f6f0e8 100%);
            border-radius: 20px;
            padding: 16px;
            margin-bottom: 20px;
            box-shadow: 0 8px 32px rgba(252, 244, 230, 0.8);
            border: 1px solid rgba(255, 255, 255, 0.2);
            position: relative;
            overflow: hidden;
            min-height: 300px;
            
            .garden-header {
                display: flex;
                align-items: center;
                justify-content: space-between;
                margin-bottom: 20px;
                position: relative;
                z-index: 2;
                .garden-title {
                    display: flex;
                    align-items: center;
                    gap: 8px;
                    font-size: 16px;
                    font-weight: 600;
                    color: #8b4513;
                }
            }
            .emotion-info {
                margin: 0 auto;
                width: 80px;
                height: 80px;
                border-radius: 50%;
                display: flex;
                flex-direction: column;
                align-items: center;
                justify-content: center;
                z-index: 10;
                box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
                border: 2px solid rgba(255, 255, 255, 0.8);
                background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 50%, #fecfef 100%);
                color: #fff;
                .emotion-primary {
                    font-size: 15px;
                    font-weight: 600;
                    line-height: 1;
                    margin-bottom: 2px;
                }
                .emotion-score {
                    font-size: 14px;
                    font-weight: 700;
                    opacity: 0.9;
                }
            }
            .warm-tips {
                text-align: center;
                margin-bottom: 16px;
                .emotion-status-text {
                    margin-bottom: 12px;
                    .status-label {
                        font-size: 14px;
                        color: #8b7355;
                        margin-right: 8px;
                    }
                    .status-emotion {
                        font-size: 16px;
                        font-weight: 600;
                        padding: 4px 12px;
                        border-radius: 16px;
                        display: inline-block;
                    }
                }
                .emotion-intensity {
                    margin-bottom: 16px;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    gap: 8px;
                    .intensity-dots {
                        display: flex;
                        gap: 4px;
                        .dot {
                            width: 8px;
                            height: 8px;
                            border-radius: 50%;
                            background: #e0e0e0;
                            transition: all 0.3s ease;
                            &.active {
                                background: linear-gradient(135deg, #ff9a9e, #fecfef);
                                transform: scale(1.2);
                                box-shadow: 0 2px 8px rgba(255, 154, 158, 0.4);
                            }
                        }
                    }
                    .intensity-text {
                        font-size: 12px;
                        color: #8b7355;
                        font-weight: 500;
                    }
                }
                .warm-suggestion {
                    background: linear-gradient(135deg, rgba(255, 255, 255, 0.95), rgba(255, 255, 255, 0.8));
                    border-radius: 16px;
                    padding: 12px;
                    margin-bottom: 16px;
                    display: flex;
                    align-items: flex-start;
                    gap: 10px;
                    border: 1px solid rgba(255, 255, 255, 0.6);
                    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.08);
                    .suggestion-icon {
                        font-size: 20px;
                        flex-shrink: 0;
                        margin-top: 2px;
                    }
                    .suggestion-content {
                        text-align: left;
                        flex: 1;
                        .suggestion-title {
                            font-size: 14px;
                            font-weight: 600;
                            color: #8b7355;
                            margin-bottom: 6px;
                        }
                        .suggestion-text {
                            font-size: 13px;
                            color: #6b5b47;
                            line-height: 1.5;
                        }
                    }
                }
                .healing-actions {
                    margin-bottom: 16px;
                    .actions-title {
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        gap: 8px;
                        font-size: 14px;
                        font-weight: 600;
                        color: #8b7355;
                        margin-bottom: 16px;
                    }
                    .actions-list {
                        display: flex;
                        flex-direction: column;
                        gap: 10px;
                        .action-item {
                            background: linear-gradient(135deg, rgba(255, 255, 255, 0.9), rgba(255, 255, 255, 0.7));
                            border-radius: 12px;
                            padding: 12px;
                            display: flex;
                            align-items: center;
                            gap: 10px;
                            border: 1px solid rgba(255, 255, 255, 0.5);
                            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
                            text-align: left;
                            .action-icon {
                                font-size: 14px;
                                color: #ffd700;
                                flex-shrink: 0;
                            }
                            .action-text {
                                font-size: 12px;
                                color: #6b5b47;
                                line-height: 1.4;
                                flex: 1;
                            }
                        }
                    }
                }
                .risk-notice {
                    background: linear-gradient(135deg, #fff9e6, #ffeaa7);
                    border-radius: 16px;
                    padding: 16px;
                    display: flex;
                    align-items: flex-start;
                    gap: 12px;
                    border: 1px solid rgba(255, 234, 167, 0.6);
                    box-shadow: 0 6px 20px rgba(255, 234, 167, 0.3);
                    .notice-icon {
                        font-size: 20px;
                        flex-shrink: 0;
                        margin-top: 2px;
                    }
                    .notice-content {
                        flex: 1;
                        .notice-title {
                            font-size: 14px;
                            font-weight: 600;
                            color: #d4840f;
                            margin-bottom: 6px;
                        }
                        .notice-text {
                            font-size: 13px;
                            color: #b8740c;
                            line-height: 1.5;
                        }
                    }
                }
            }
        }
    }
    .chat-main {
        background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(255, 252, 250, 0.98) 100%);
        border-radius: 20px;
        box-shadow: 0 12px 40px rgba(251, 146, 60, 0.08), 0 4px 16px rgba(0, 0, 0, 0.04);
        border: 1px solid rgba(251, 146, 60, 0.1);
        backdrop-filter: blur(10px);
        display: flex;
        flex-direction: column;
        overflow: hidden;
        flex: 1;
        .chat-header {
            background: linear-gradient(135deg, #fb923c 0%, #f59e0b 100%);
            color: white;
            padding: 20px 24px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            position: relative;
            flex-shrink: 0;
            .header-left {
                display: flex;
                align-items: center;
                .chat-avatar {
                    width: 48px;
                    height: 48px;
                    background: rgba(255, 255, 255, 0.25);
                    border-radius: 50%;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    margin-right: 16px;
                    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
                    position: relative;
                    z-index: 1;
                }
                .chat-info {
                    h2 {
                        font-size: 20px;
                        font-weight: 700;
                        margin-bottom: 4px;
                    }
                    p {
                        font-size: 14px;
                    }
                }
            }
        }
        .chat-messages {
            flex: 1;
            overflow-y: auto;
            padding: 24px;
            display: flex;
            flex-direction: column;
            gap: 16px;
            background: linear-gradient(135deg, rgba(255, 255, 255, 0.02) 0%, rgba(255, 252, 248, 0.05) 100%);
            min-height: 0;
            max-height: calc(100vh - 200px);
            scrollbar-width: thin;
            scrollbar-color: rgba(251, 146, 60, 0.3) transparent;
            .message-item {
                display: flex;
                align-items: flex-start;
                gap: 12px;
                .message-avatar {
                    width: 32px;
                    height: 32px;
                    border-radius: 50%;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    font-size: 14px;
                    color: white;
                    flex-shrink: 0;
                }
                &.ai-message {
                    .message-avatar {
                        background: linear-gradient(135deg, #fb923c, #f59e0b);
                        box-shadow: 0 4px 12px rgba(251, 146, 60, 0.3);
                    }
                }
                &.user-message {
                    .message-avatar {
                        background: linear-gradient(135deg, #6b7280, #4b5563);
                        box-shadow: 0 4px 12px rgba(107, 114, 128, 0.3);
                    }
                }
                .message-content {
                    max-width: 70%;
                    .message-bubble {
                        background: linear-gradient(135deg, rgba(255, 255, 255, 0.9) 0%, rgba(255, 252, 248, 0.95) 100%);
                        border-radius: 16px;
                        padding: 12px 16px;
                        position: relative;
                        animation: fadeInUp 0.4s ease-out;
                        border: 1px solid rgba(251, 146, 60, 0.1);
                        box-shadow: 0 4px 16px rgba(251, 146, 60, 0.05);
                        .typing-indicator {
                            display: flex;
                            gap: 4px;
                            padding: 8px 0;
                            .typing-dot {
                                width: 8px;
                                height: 8px;
                                background: #ccc;
                                border-radius: 50%;
                                animation: typing 1.5s ease-in-out infinite;
                                &:nth-child(2) {
                                    animation-delay: 0.2s;
                                }
                                &:nth-child(3) {
                                    animation-delay: 0.4s;
                                }   
                            }
                        }
                        /* 错误消息样式 */
                        .error-message {
                            background: linear-gradient(135deg, #FEF2F2 0%, #FECACA 100%);
                            border: 1px solid #F87171;
                            border-radius: 12px;
                            padding: 12px 16px;
                            color: #991B1B;
                            font-weight: 500;
                            display: flex;
                            align-items: center;
                            gap: 8px;
                        }
                    }
                    .message-time {
                        font-size: 12px;
                        color: #999;
                        margin-top: 4px;
                    }
                }
            }
        }
        .chat-input {
            border-top: 1px solid rgba(251, 146, 60, 0.1);
            padding: 20px 24px;
            display: flex;
            gap: 12px;
            align-items: flex-end;
            background: linear-gradient(135deg, rgba(255, 255, 255, 0.5) 0%, rgba(255, 252, 248, 0.7) 100%);
            backdrop-filter: blur(10px);
            flex-shrink: 0;
            .input-container {
                flex: 1;
            }
            .input-footer {
                display: flex;
                justify-content: space-between;
                align-items: center;
                font-size: 12px;
                color: #78716c;
                font-weight: 500;
            }
            .send-btn {
                height: 60px;
                width: 60px;
                border-radius: 16px;
                background: linear-gradient(135deg, #fb923c 0%, #f59e0b 100%) !important;
                border: none !important;
                box-shadow: 0 6px 20px rgba(251, 146, 60, 0.25);
                transition: all 0.3s ease;
            }

        }

    }
}
</style>
