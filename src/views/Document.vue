<template>
  <div>
    <PageHead title="知识文章">
      <template #buttons>
        <el-button type="primary" @click="handleAdd">新增</el-button>
        <el-button type="primary">删除</el-button>
      </template>
    </PageHead>
    <TableSearch :formItem="formItem" @search="handleSearch" />
    <el-table :data="tableData" style="width: 100%;">
      <el-table-column width="300" fixed="left" label="文章标题">
        <template #default="scope">
          <div style="display: flex; align-items: center;">
            <el-icon><Clock /></el-icon>
            <span>{{ scope.row.title }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column width="200" label="分类">
        <template #default="scope">
          <div style="display: flex; align-items: center;">
            <el-icon><Clock /></el-icon>
            <span>{{ categoryMap[scope.row.categoryId] }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="authorName" label="作者" width="150" />
      <el-table-column prop="readCount" label="阅读量" width="150" />
      <el-table-column label="发布时间" width="180">
        <template #default="scope">
          <span>{{ formatTime(scope.row) }}</span>
        </template>
      </el-table-column>
      <el-table-column width="240" fixed="right" label="操作">
        <template #default="scope">
          <el-button text type="primary" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button @click="handlePublish(scope.row)" v-if="scope.row.status === 0 || scope.row.status === 2" text type="success">发布</el-button>
          <el-button @click="handleDown(scope.row)" v-if="scope.row.status === 1" text type="danger">下架</el-button>
          <el-button @click="handleDelete(scope.row)" text type="danger">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      style="margin-top: 25px;"
      :page-size="pagination.size"
      background
      layout="prev, pager, next"
      :total="pagination.total"
      @change="handleChange"
      @size-change="handleSizeChange"
    />
    <ArticleDialog
      v-model="dialogVisible"
      :categoryies="categoryies"
      :article-id="editingArticleId"
      @success="handleSuccess"
    />
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import PageHead from '../components/PageHead.vue'
import TableSearch from '../components/TableSearch.vue'
import { categoryTree, articlePage, articlePublish, articleDelete } from '@/api/admin'
import ArticleDialog from '../components/ArticleDialog.vue'
import { ElMessageBox, ElMessage } from 'element-plus'

const formItem = reactive([
  { comp: 'input', label: '文章标题', prop: 'title', placeholder: '请输入文章标题' },
  { comp: 'select', label: '分类', prop: 'categoryId', placeholder: '请选择分类' },
  { comp: 'select', label: '状态', prop: 'status', placeholder: '请选择状态', options: [
    { label: '全部', value: '' },
    { label: '已发布', value: 1 },
    { label: '已下架', value: 2 },
    { label: '草稿', value: 0 }
  ]}
])

const pagination = reactive({
  currentPage: 1,
  size: 7,
  total: 0
})

const dialogVisible = ref(false)
const editingArticleId = ref('')

const handleAdd = () => {
  editingArticleId.value = ''
  dialogVisible.value = true
}

const handleEdit = (row) => {
  editingArticleId.value = row.id
  dialogVisible.value = true
}

const handleSuccess = () => {
  editingArticleId.value = ''
  pagination.currentPage = 1
  handleSearch({})
}

const handlePublish = (row) => {
  ElMessageBox.confirm(
    '确认发布文章 "' + row.title + '" 吗？',
    '提示',
    { type: 'info' }
  ).then(() => {
    articlePublish(row.id, { status: 1 }).then(res => {
      if (res.code === 200) {
        ElMessage.success('发布成功')
        handleSearch(searchParams.value)
      }
    })
  })
}

const handleDown = (row) => {
  ElMessageBox.confirm(
    '确认下架文章 "' + row.title + '" 吗？',
    '提示',
    { type: 'warning' }
  ).then(() => {
    articlePublish(row.id, { status: 2 }).then(res => {
      if (res.code === 200) {
        ElMessage.success('下架成功')
        handleSearch(searchParams.value)
      }
    })
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(
    '确认删除文章 "' + row.title + '" 吗？',
    '提示',
    { type: 'danger' }
  ).then(() => {
    articleDelete(row.id).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        handleSearch(searchParams.value)
      }
    })
  })
}

const searchParams = ref({})
const handleSearch = async (formData) => {
  searchParams.value = formData
  const params = {
    currentPage: pagination.currentPage,
    size: pagination.size,
    ...formData
  }
  try {
    const res = await articlePage(params)
    const result = res.data || res
    const list = result.records || result.list || result.articleList || result.items || []
    const total = result.total || result.totalCount || 0

    tableData.value = Array.isArray(list) ? list : []
    pagination.total = total
  } catch (err) {
    console.error('获取文章列表失败', err)
  }
}

const handleChange = (val) => {
  pagination.currentPage = val
  handleSearch(searchParams.value)
}

const handleSizeChange = (val) => {
  pagination.size = val
  pagination.currentPage = 1
  handleSearch(searchParams.value)
}

const formatTime = (row) => {
  const timeValue = row.publishedAt || row.publishTime || row.createdAt || row.createTime || row.updateTime || ''
  if (!timeValue) return '-'
  if (typeof timeValue === 'string' && isNaN(Date.parse(timeValue))) {
    return timeValue
  }
  const date = new Date(timeValue)
  if (isNaN(date.getTime())) return '-'
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  const h = String(date.getHours()).padStart(2, '0')
  const min = String(date.getMinutes()).padStart(2, '0')
  return y + '-' + m + '-' + d + ' ' + h + ':' + min
}

const categoryMap = reactive({})
const categoryies = ref([])
const tableData = ref([])

onMounted(async () => {
  try {
    const res = await categoryTree()
    const list = res.data || []
    if (!Array.isArray(list)) return
    categoryies.value = list.map(item => {
      categoryMap[item.id] = item.categoryName
      return { label: item.categoryName, value: item.id }
    })
    formItem[1].options = categoryies.value
    handleSearch({})
  } catch (err) {
    console.error('加载分类数据失败', err)
  }
})
</script>
<style scoped>
</style>
