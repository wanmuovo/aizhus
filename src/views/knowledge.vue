<template>
        <div class="knowledge-container">
            <div class="header-section">
                 <div class="header-content">
                   <el-image :src="userImg1" style="width: 60px; height: 60px" />
                   <h1>知识库</h1>
                 </div>
           </div>
           <div class="content">
            <!-- 左左侧菜单 -->
             <div class="recommend-section">
               <div class="section-title">
                 推荐阅读
               </div>
               <div class="recommend-list">
                 <div v-for="item in recommendList" :key="item.id" class="recommend-item" @click="goToArticle(item.id)">
                     <h4>{{item.title}}</h4>
                     <p class="read-count">
                       <el-icon><Histogram /></el-icon>
                        阅读量： {{item.readCount}}
                     </p>
                   
                 </div>
               </div>
             </div>
             <!-- 右右侧文章列表 -->
             <div class="article-list">

                <div v-for="item in articleList" :key="item.id" class="article-item" @click="goToArticle(item.id)">
                     <el-image  style="width: 220px; height: 150px; margin-right: 10px; flex-shrink: 0;" :src="getImage(item.coverImage)"
                     />
                     <div class="info">
                         <div class="title">
                             <h3>{{item.title}}</h3>
                             <el-tag plain type="primary">{{item.categoryName}}</el-tag>
                         </div>
                         <div class="meta-item">
                           <el-icon><User /></el-icon>
                           <span>{{ item.authorName || '匿名' }}</span>
                         </div>
                         <div class="meta-item">
                           <el-icon><Calendar /></el-icon>
                           <span>{{ formatDate(item.publishedAt) }}</span>
                         </div>
                         <div class="meta-item">
                           <el-icon><View /></el-icon>
                           <span>观看人数：{{ item.readCount || 0 }}</span>
                         </div>
                     </div>
                     
                 </div>
             </div>
           </div>
            <!-- 分页 -->
             <div class="pagination-wrapper">
               <el-pagination
                style="margin-top: 25px;"
                :page-size="pagination.pageSize"
                :current-page="pagination.currentPage"
                background
                layout="prev, pager, next"
                :total="pagination.total"
                @current-change="handleChange"
                  />
                  </div>
        </div>
</template>

<script setup>
import { ref , reactive, onMounted } from 'vue'
import { Histogram, User, Calendar, View } from '@element-plus/icons-vue'
import userImg1 from '@/assets/images/book.png'
import { getKnowledgeArticlePage} from '@/api/frontend'
import { useRouter } from 'vue-router'
import { baseUploadUrl } from '@/config'

const router = useRouter()



//推荐列表
const recommendList = ref([])
const count = ref(0)

//右边文章列表
const pagination = reactive({
    currentPage: 1,
    pageSize: 10,
    total: 0
})

const articleList = ref([])

//获取文章列表数据
const getPageList = () => {
     const params = {
        sortField:'publishedAt',
        sortDirection:'desc',
        currentPage: pagination.currentPage,
        size: pagination.pageSize
     }
     getKnowledgeArticlePage(params).then(res => {
        console.log('文章列表响应:', res)
        const result = res.data || res
        const list = result.records || result.list || result.articleList || result.items || []
        const total = result.total || result.totalCount || 0
        articleList.value = Array.isArray(list) ? list : []
        pagination.total = total
        console.log('解析后的文章列表:', articleList.value, '总数:', total)
     })
}

//获取推荐阅读
const getRecommendList = () => {
    const params = {
      sortField:'readCount',
      sortDirection:'desc',
      currentPage: 1,
      size: 10
    }
    getKnowledgeArticlePage(params).then(res => {
        console.log('推荐阅读响应:', res)
        const result = res.data || res
        const list = result.records || result.list || result.articleList || result.items || []
        recommendList.value = Array.isArray(list) ? list : []
        console.log('解析后的推荐列表:', recommendList.value)
    })
}

onMounted(() => {
    getRecommendList()
    getPageList()
})


//获取封面图片
const getImage = (url) => {
    if (!url) return 'https://file.itndedu.com/psychology_ai.png'
    if (url.startsWith('http://') || url.startsWith('https://')) return url
    return baseUploadUrl + url
}

//格式化日期
const formatDate = (dateStr) => {
    if (!dateStr) return ''
    const date = new Date(dateStr)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
}

//分页
const handleChange = (val) => {
    pagination.currentPage = val
    getPageList()
}

//分页大小
const handleSizeChange = (val) => {
    pagination.pageSize = val
    getPageList()
}


//跳转文章详情
const goToArticle = (id) => {
    router.push(`/knowledge/article/${id}`)
}





</script>

<style lang="scss" scoped>
.knowledge-container {
    background: linear-gradient(135deg, #fafbfc 0%, #f7f9fc 50%, #f2f6fa 100%);
    .header-section {
        background: linear-gradient(135deg, #f59e0b 0%, #8b5cf6 100%);
        color: white;
        padding: 48px;
        .header-content {
            display: flex;
            align-items: center;
            gap: 12px;
        }
    }
    .content {
        display: flex;
        gap: 20px;
        margin: 0 auto;
        width: 1200px;
        padding: 20px;
        align-items: flex-start;
        .recommend-section {
            width: 280px;
            background: white;
            border-radius: 12px;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
            padding: 15px;
            display: flex;
            flex-direction: column;
            height: fit-content;
            max-height: 80vh;
            .section-title {
                font-size: 16px;
                font-weight: 600;
                color: #374151;
                margin-bottom: 15px;
                display: flex;
                align-items: center;
                gap: 5px;
                flex-shrink: 0;
            }
            .recommend-list {
                display: flex;
                flex-direction: column;
                gap: 1rem;
                overflow-y: auto;
                .recommend-item {
                    border-left: 4px solid #f59e0b;
                    padding-left: 10px;
                    padding-right: 5px;
                    cursor: pointer;
                    h4 {
                        margin: 0;
                        font-size: 14px;
                        font-weight: 500;
                        color: #1f2937;
                        line-height: 100%;
                        word-break: break-word;
                        overflow-wrap: break-word;
                    }
                    .read-count {
                        margin-top: 8px;
                        font-size: 12px;
                        color: #6b7280;
                        display: flex;
                        align-items: center;
                        gap: 5px;
                    }
                }
            }
        }
        .article-list {
            flex: 1;
            .article-item {
                background: white;
                border-radius: 12px;
                box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
                padding: 15px;
                margin-bottom: 20px;
                display: flex;
                .info {
                    flex: 1;
                    display: flex;
                    flex-direction: column;
                    gap: 8px;
                    .title {
                        display: flex;
                        align-items: center;
                        gap: 10px;
                        margin-bottom: 2px;
                        h3 {
                            margin: 0;
                            font-size: 18px;
                            font-weight: 600;
                            color: #1f2937;
                        }
                    }
                    .meta-item {
                        margin-top: 0;
                        font-size: 12px;
                        color: #6b7280;
                        display: flex;
                        align-items: center;
                        gap: 5px;
                    }
                }
            }
        }
    }
    .pagination-wrapper {
        display: flex;
        justify-content: center;
        padding-bottom: 30px;
    }
}
</style>
