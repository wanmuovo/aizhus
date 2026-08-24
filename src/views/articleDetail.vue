<template>
    <div class="articleDetail-container">
        <div class="header-section">
                 <div class="header-content">
                   <el-button text @click="goBack" style="color: white; font-size: 16px;">
                       <el-icon><ArrowLeft /></el-icon>
                       返回
                   </el-button>
                   <h1>知识文章详情</h1>
                 </div>
           </div>
        <div class="content" v-loading="loading">
            <div class="diary-card" v-if="article">
                <div class="sub-title">
                    <el-tag plain type="primary" class="category-tag" v-if="article.categoryName">{{ article.categoryName }}</el-tag>
                </div>
                <h2 class="article-title">{{ article.title }}</h2>
                <div class="flex-box" style="margin-bottom: 20px; color: #6b7280; font-size: 14px;">
                    <div class="item">
                        <el-icon><User /></el-icon>
                        <span>{{ article.authorName || '匿名' }}</span>
                    </div>
                    <div class="item">
                        <el-icon><Calendar /></el-icon>
                        <span>{{ formatDate(article.publishedAt) }}</span>
                    </div>
                    <div class="item">
                        <el-icon><View /></el-icon>
                        <span>阅读量：{{ article.readCount || 0 }}</span>
                    </div>
                </div>
                <div class="article-cover" v-if="article.coverImage" style="margin-bottom: 20px;">
                    <el-image :src="getImage(article.coverImage)" fit="cover" style="width: 100%; border-radius: 8px;" />
                </div>
                <div v-if="article.summary" class="summary-content">
                    {{ article.summary }}
                </div>
                <div class="content-wrapper" v-html="article.content" style="margin-top: 20px;"></div>
            </div>
            <el-empty v-else-if="!loading" description="文章不存在或已删除" />
        </div>
    </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, User, Calendar, View } from '@element-plus/icons-vue'
import { getKnowledgeArticleDetail } from '@/api/frontend'
import { baseUploadUrl } from '@/config'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const article = ref(null)

const getImage = (url) => {
    if (!url) return 'https://file.itndedu.com/psychology_ai.png'
    // 如果是完整URL直接返回
    if (url.startsWith('http://') || url.startsWith('https://')) return url
    return baseUploadUrl + url
}

const formatDate = (dateStr) => {
    if (!dateStr) return ''
    const date = new Date(dateStr)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
}

const goBack = () => {
    router.back()
}

const loadArticleDetail = async () => {
    const id = route.params.id
    console.log('文章ID:', id)
    if (!id) return
    loading.value = true
    try {
        const res = await getKnowledgeArticleDetail(id)
        console.log('文章详情完整响应:', res)
        article.value = res.data
        console.log('解析后的文章:', article.value)
    } catch (error) {
        console.error('获取文章详情失败:', error)
    } finally {
        loading.value = false
    }
}

onMounted(() => {
    loadArticleDetail()
})
</script>
<style lang="scss" scoped>
.articleDetail-container {
    background: linear-gradient(135deg, #fafbfc 0%, #f7f9fc 50%, #f2f6fa 100%);
    min-height: calc(100vh - 130px);
    .flex-box {
        display: flex;
        align-items: center;
        .item {
            margin-right: 20px;
            display: flex;
            align-items: center;
            gap: 5px;
            span {
                margin-left: 0;
            }
        }
    }
    .header-section {
        background: linear-gradient(135deg, #f59e0b 0%, #8b5cf6 100%);
        color: white;
        padding: 24px 48px;
        .header-content {
            width: 980px;
            margin: 0 auto;
            display: flex;
            align-items: center;
            gap: 20px;
            h1 {
                margin: 0;
                font-size: 24px;
                font-weight: 600;
            }
        }
    }
    .content {
        margin: 0 auto;
        width: 980px;
        padding: 20px;
        .diary-card {
            margin-bottom: 20px;
            background: white;
            border-radius: 10px;
            padding: 30px;
            box-shadow: 0 4px 6px rgba(0, 0, 0, 0.05);
            .sub-title {
                margin-top: 0;
                display: flex;
                align-items: center;
                .category-tag {
                    margin-right: 20px;
                }
            }
            .article-title {
                font-size: 28px;
                font-weight: bold;
                color: #111827;
                margin-top: 20px;
                margin-bottom: 15px;
            }
            .summary-content {
                background: rgba(245, 158, 11, 0.1);
                border-left: 4px solid #f59e0b;
                padding: 15px 20px;
                border-radius: 0 8px 8px 0;
                position: relative;
                font-size: 15px;
                color: #374151;
                line-height: 1.6;
            }
            .content-wrapper {
                font-size: 15px;
                color: #374151;
                line-height: 1.8;
                :deep(img) {
                    max-width: 100%;
                    height: auto;
                    border-radius: 8px;
                    margin: 15px 0;
                }
                :deep(p) {
                    margin-bottom: 15px;
                }
                :deep(h1),
                :deep(h2),
                :deep(h3),
                :deep(h4),
                :deep(h5),
                :deep(h6) {
                    margin: 25px 0 15px;
                    color: #111827;
                    font-weight: 600;
                }
                :deep(h2) {
                    font-size: 22px;
                    border-bottom: 2px solid #e5e7eb;
                    padding-bottom: 8px;
                }
                :deep(h3) {
                    font-size: 18px;
                }
                :deep(ul),
                :deep(ol) {
                    padding-left: 20px;
                    margin-bottom: 15px;
                }
                :deep(li) {
                    margin-bottom: 8px;
                }
            }
        }
    }
}
</style>
