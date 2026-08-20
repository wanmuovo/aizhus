<template>
  <div>
    <PageHead title="知识文章">
      <template #buttons>
        <el-button type="primary">新增</el-button>
        <el-button type="primary">删除</el-button>
      </template>
    </PageHead>
    <TableSearch :formItem="formItem" @search="handleSearch"></TableSearch>
  </div>
</template>
<script setup>
import { reactive, onMounted } from 'vue'
import PageHead from '../components/PageHead.vue'
import TableSearch from '../components/TableSearch.vue'
import { categoryTree, articlePage } from '@/api/admin'

const formItem = reactive([
  { comp: 'input', label: '文章标题', prop: 'title', placeholder: '请输入文章标题' },
  { comp: 'select', label: '分类', prop: 'categoryId', placeholder: '请选择分类' },
  { comp: 'select', label: '状态', prop: 'status', placeholder: '请选择状态', options: [
    { label: '全部', value: 0 },
    { label: '草稿', value: 1 },
    { label: '已发布', value: 2 },
    { label: '已下架', value: 3 }
  ]}
])

const pagination = reactive({
    currentPage: 1,
    size: 10,
    total: 0
})

const handleSearch = async (formData) => {
    const params = {
        ...pagination,
        ...formData
    }
    try {
        const data = await articlePage(params)
        console.log(data, '文章列表数据')
    } catch (err) {
        console.error('获取文章列表失败', err)
    }
}

const categoryMap = reactive({})

onMounted(async () => {
    try {
        const res = await categoryTree()
        const list = res.data || []
        if (!Array.isArray(list)) return
        formItem[1].options = list.map(item => {
            categoryMap[item.id] = item.categoryName
            return { label: item.categoryName, value: item.id }
        })
        handleSearch({})
    } catch (err) {
        console.error('加载分类数据失败', err)
    }
})
</script>
<style scoped>
</style>
