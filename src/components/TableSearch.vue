<template>
  <el-form ref="ruleFormRef" :model="searchForm" label-width="80px">
    <el-row :gutter="16">
      <el-col
        v-for="item in formItemAttr"
        :key="item.prop"
        v-bind="item.col"
      >
        <el-form-item :label="item.label" :prop="item.prop">
          <!-- input 类型 -->
          <el-input
            v-if="item.comp === 'input'"
            v-model="searchForm[item.prop]"
            :placeholder="item.placeholder"
            clearable
            style="width: 100%"
          />
          <!-- select 类型：el-option 必须在 el-select 内部 -->
          <el-select
            v-else-if="item.comp === 'select'"
            v-model="searchForm[item.prop]"
            :placeholder="item.placeholder"
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="opt in item.options"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-form-item>
      </el-col>
    </el-row>

    <!-- 按钮区：单独一行 -->
    <el-row>
      <el-col :span="24">
        <el-form-item label-width="0">
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-col>
    </el-row>
  </el-form>
</template>

<script setup>
import { reactive, ref, computed } from 'vue'

const ruleFormRef = ref()

const props = defineProps({
  formItem: {
    type: Array,
    default: () => []
  }
})
const emit = defineEmits(['search', 'reset'])

// 用 map 返回新数组，不修改 props
const formItemAttr = computed(() => {
  return props.formItem.map(item => ({
    ...item,
    col: { xs: 24, sm: 12, md: 8, lg: 6, xl: 6 }
  }))
})

// 根据 formItem 动态生成 searchForm，默认值为空
const initSearchForm = () => {
  const form = {}
  props.formItem.forEach(item => {
    form[item.prop] = ''
  })
  return form
}
const searchForm = reactive(initSearchForm())

const handleSearch = () => {
    console.log(searchForm)
  emit('search', { ...searchForm })
}

const handleReset = () => {
    console.log(ruleFormRef.value)
  Object.assign(searchForm, initSearchForm())
  emit('reset')
}
</script>
