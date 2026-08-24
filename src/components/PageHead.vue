<template>
  <div>
    <div class="page-head">
        <p class="page-title">{{ props.title }}</p>
        <div class="page-actions">
           <slot name="buttons"></slot>
        </div>
    </div>
  </div>
</template>
<script setup>
const props = defineProps({
  title: {
    type: String,
    default: '默认标题'
  }
})
</script>
<style scoped>
.page-head {
    margin-bottom: 15px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px;
    background-color: #ffffff;
}
.page-title {
    font-size: 18px;
    font-weight: bold;
}
.page-actions {
    display: flex;
}
</style>
