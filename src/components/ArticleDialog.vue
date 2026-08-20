<template>
    <el-dialog
        :title="props.articleId ? '编辑文章' : '新增文章'"
        v-model="visible"
        width="80%"
        @closed="resetForm"
    >
    <el-form :model="formData" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="文章标题" prop="title">
            <el-input v-model="formData.title" placeholder="请输入文章标题" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="所属分类" prop="categoryId">
            <el-select v-model="formData.categoryId" placeholder="请选择所属分类">
                <el-option v-for="item in categoryies" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
        </el-form-item>
        <el-form-item label="文章摘要" prop="summary">
            <el-input v-model="formData.summary" type="textarea" placeholder="请输入文章摘要(可选)" maxlength="1000" show-word-limit :rows="4" />
        </el-form-item>
        <el-form-item label="标签" prop="tags">
            <el-select v-model="formData.tags" placeholder="请输入文章标签(多个标签用逗号隔开)"
             multiple filterable allow-create style="width: 100%;" >
             <el-option v-for="tag in commonTags" :key="tag" :label="tag" :value="tag" />
            </el-select>
        </el-form-item>
        <el-form-item label="封面图片">
            <div class="cover-uploader">
                <el-upload
                    class="avatar-uploader"
                    action="#"
                    :http-request="handleUploadRequest"
                    :accept="'image/*'"
                    :show-file-list="false"
                >
                <div v-if="!imgUrl" class="cover-placeholder">
                    <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
                    <p>点击上传封面图片</p>
                </div>
                <img v-else :src="imgUrl" class="cover-image" alt="封面图片" />
                </el-upload>
                <div v-if="imgUrl" class="cover-remove" >
                  <el-button type="danger" size="small" @click="removeCover">移除封面</el-button>
                </div>
            </div>
        </el-form-item>
        <el-form-item label="文章内容" prop="content">
            <RichTextEditor v-model="formData.content" 
            placeholder="请输入文章内容"
            :maxCharCount="5000"
            @change="handleChange"
            @created="handleCreated"
            />
        </el-form-item>
    </el-form>
    <div v-if="btuPreview" class="preview-container">
        <div class="preview-title">文章预览</div>
        <div class="preview-content" v-html="formData.content"></div>
    </div>
    <template #footer>
        <el-button @click="btuPreview = !btuPreview">{{btuPreview ? '关闭预览' : '预览'}}</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">确定</el-button>
        <el-button @click="visible = false">取消</el-button>
    </template>
    </el-dialog>
</template>
<script setup>
import { ref, reactive, computed, nextTick, watch } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import { uploadFile, articleCreate, getArticleDetail, articleUpdate } from '@/api/admin'
import RichTextEditor from '@/components/RichTextEditor.vue'

const props = defineProps({
    modelValue: {
        type: Boolean,
        default: false
    },
    categoryies: {
        type: Array,
        default: () => []
    },
    articleId: {
        type: [String, Number],
        default: ''
    }
})
const emit = defineEmits(['update:modelValue', 'success'])

const visible = computed({
    get: () => props.modelValue,
    set: (val) => emit('update:modelValue', val)
})

// 加载文章详情
const loadArticleDetail = async () => {
    if (!props.articleId) return
    try {
        const res = await getArticleDetail(props.articleId)
        const detail = res.data || res
        if (detail) {
            // tags 字符串转数组用于多选框显示
            const tagsArr = detail.tags
                ? (Array.isArray(detail.tags) ? detail.tags : detail.tags.split(',').filter(t => t))
                : []
            Object.assign(formData, {
                id: detail.id,
                title: detail.title || '',
                content: detail.content || '',
                coverImage: detail.coverImage || '',
                categoryId: detail.categoryId || 0,
                summary: detail.summary || '',
                tags: tagsArr
            })
            // 设置封面预览
            if (formData.coverImage) {
                await loadCoverImage(formData.coverImage)
            }
            // 等待富文本编辑器实例就绪后设置内容
            nextTick(() => {
                if (editorInstance.value && formData.content) {
                    // editorInstance 可能是 WangEditor 内部实例或父组件暴露对象
                    if (typeof editorInstance.value.setHtml === 'function') {
                        editorInstance.value.setHtml(formData.content)
                    } else if (typeof editorInstance.value.setContent === 'function') {
                        editorInstance.value.setContent(formData.content)
                    }
                }
            })
        }
    } catch (err) {
        console.error('加载文章详情失败:', err)
        ElMessage.error('加载文章详情失败')
    }
}

// 监听 articleId 和可见性，自动加载详情
watch(
    () => [props.articleId, visible.value],
    ([newId, newVisible]) => {
        if (newVisible && newId) {
            loadArticleDetail()
        }
    }
)

const formRef = ref()
const loading = ref(false)
const btuPreview = ref(false)
const editorInstance = ref(null)
const imgUrl = ref('')

const formData = reactive({
    title: "",
    content: "",
    coverImage: "",
    categoryId: 0,
    summary: "",
    tags: [],
    id: ""
})

const rules = reactive({
    title: [
        { required: true, message: '请输入文章标题', trigger: 'blur' },
        { max: 200, message: '文章标题最多200个字符', trigger: 'blur' }
    ],
    categoryId: [
        { required: true, message: '请选择所属分类', trigger: 'change' }
    ],
    content: [
        { required: true, message: '请输入文章内容', trigger: 'blur' },
        { min: 1, max: 5000, message: '文章内容长度必须在1到5000之间', trigger: 'blur' }
    ]
})

const commonTags = [
  '情绪管理', '焦虑', '抑郁', '压力', '睡眠', 
  '冥想', '正念', '放松', '心理健康', '自我成长',
  '人际关系', '工作压力', '学习方法', '生活技巧'
]

const removeCover = () => {
    imgUrl.value = ''
    formData.coverImage = ''
}

const loadCoverImage = async (coverPath) => {
    if (!coverPath) return
    console.log('loadCoverImage 输入路径:', coverPath)
    
    if (coverPath.startsWith('http')) {
        imgUrl.value = coverPath
        return
    }
    
    const cleanPath = coverPath.replace(/^\/+/, '')
    const token = localStorage.getItem('token')
    const headers = {}
    if (token) {
        headers['token'] = token
    }
    
    // coverImage 示例: files/business/article/1786074065254.jpg
    // 后端文件访问路径就是 /files/xxx，Vite 已配置 /files 代理
    const url = `/${cleanPath}`
    console.log('请求图片 URL:', url)
    
    try {
        const res = await axios.get(url, {
            baseURL: '',
            headers,
            responseType: 'blob'
        })
        const blob = res.data
        console.log('响应 type:', blob.type, 'size:', blob.size)
        
        if (blob.type && blob.type.startsWith('image/') && blob.size > 100) {
            imgUrl.value = URL.createObjectURL(blob)
            console.log('✅ 封面加载成功')
        } else {
            const text = await blob.text()
            console.log('响应内容(非图片):', text.slice(0, 300))
            imgUrl.value = url
        }
    } catch (err) {
        console.log('加载失败:', err.response?.status, err.message)
        imgUrl.value = url
    }
}

const resetForm = () => {
    // 清理 blob URL，防止内存泄漏
    if (imgUrl.value && imgUrl.value.startsWith('blob:')) {
        URL.revokeObjectURL(imgUrl.value)
    }
    Object.assign(formData, {
        title: "",
        content: "",
        coverImage: "",
        categoryId: 0,
        summary: "",
        tags: [],
        id: ""
    })
    imgUrl.value = ''
    btuPreview.value = false
    editorInstance.value = null
    formRef.value?.clearValidate()
}

const handleSubmit = async () => {
    try {
        await formRef.value.validate()
        loading.value = true
        
        const submitData = {
            ...formData,
            tags: Array.isArray(formData.tags) ? formData.tags.join(',') : formData.tags
        }
        console.log('提交数据:', submitData)
        
        const isEdit = !!props.articleId
        const res = isEdit
            ? await articleUpdate(props.articleId, submitData)
            : await articleCreate(submitData)
        console.log(isEdit ? '编辑响应:' : '新增响应:', res)
        
        ElMessage.success(isEdit ? '编辑成功' : '新增成功')
        visible.value = false
        emit('success')
    } catch (err) {
        console.error('提交失败:', err)
        ElMessage.error(err?.message || '提交失败')
    } finally {
        loading.value = false
    }
}

const handleCreated = (editor) => {
    editorInstance.value = editor
    // 编辑器就绪后，如果已有内容则填充
    if (formData.content) {
        nextTick(() => {
            if (typeof editor.setHtml === 'function') {
                editor.setHtml(formData.content)
            } else if (typeof editor.setContent === 'function') {
                editor.setContent(formData.content)
            }
        })
    }
}

const handleChange = (data) => {
    // RichTextEditor change 回调参数: { html, text }
    // 这里不需要再赋值，因为 v-model 已经双向绑定了 formData.content
}

const handleUploadRequest = async (options) => {
    const { file } = options
    if (!file.type.startsWith('image/')) {
        ElMessage.error('请上传图片文件')
        options.onError(new Error('请上传图片文件'))
        return
    }
    if (file.size / 1024 / 1024 > 5) {
        ElMessage.error('图片大小不能超过5MB')
        options.onError(new Error('图片大小不能超过5MB'))
        return
    }
    
    // 先显示本地预览
    imgUrl.value = URL.createObjectURL(file)
    
    try {
        const businessId = crypto.randomUUID()
        const fileRes = await uploadFile(file, { businessId })
        // 使用 JSON.parse 确保获取真实值而非 Proxy
        const resData = JSON.parse(JSON.stringify(fileRes))
        console.log('上传结果:', resData)
        console.log('上传结果 data:', resData.data)
        
        // filePath 是后端返回的相对路径
        const fileUrl = resData.data?.filePath || resData.data?.url || resData.data?.fileUrl || ''
        console.log('获取到的文件URL:', fileUrl)
        
        // 直接赋值，确保触发响应式更新
        formData.coverImage = fileUrl
        console.log('formData.coverImage:', formData.coverImage)
        
        options.onSuccess(fileRes, file)
    } catch (err) {
        console.error('上传失败:', err)
        ElMessage.error('上传失败')
        options.onError(err)
    }
}
</script>
<style scoped>
.cover-placeholder {
    display: flex;
    justify-content: center;
    align-items: center;
    width: 200px;
    height: 120px;
    background-color: #f5f5f5;
    color: #999;
    flex-direction: column;
    cursor: pointer;
    border: 1px dashed #d9d9d9;
    border-radius: 4px;
}
.cover-placeholder:hover {
    border-color: #409eff;
    color: #409eff;
}
.cover-placeholder p {
    margin: 8px 0 0 0;
    font-size: 12px;
}
.cover-image {
    width: 200px;
    height: 120px;
    object-fit: cover;
    border-radius: 4px;
}
.preview-container {
    margin-top: 20px;
    padding: 20px;
    border: 1px solid #eee;
    border-radius: 8px;
}
.preview-title {
    font-size: 16px;
    font-weight: bold;
    margin-bottom: 12px;
    padding-bottom: 8px;
    border-bottom: 1px solid #eee;
}
.preview-content {
    line-height: 1.8;
}
.preview-content :deep(img) {
    max-width: 100%;
}
</style>
