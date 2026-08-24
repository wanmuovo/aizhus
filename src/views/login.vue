<template>
  <div class="container">
    <div class="title">
        <div class="back-home">
            <el-icon>
                <Back />
            </el-icon>
            <span @click="router.push('/')">返回</span>
        </div>
        <div class="title-text">
            <h2>登录您的账号</h2>
            <p>请输入您的账号和密码以登录</p>
        </div>
    </div>
    <div class="form-container">
        <el-form
           ref="ruleFormRef"
           :model="formData"
           :rules="rules"
           label-position="top"
           >
            <el-form-item label="用户名或邮箱" prop="username">
                <el-input v-model="formData.username" size="large" placeholder="请输入账号" />
            </el-form-item>
            <el-form-item label="密码" prop="password">
                <el-input v-model="formData.password" size="large" type="password" show-password placeholder="请输入密码" />
            </el-form-item>
            <el-button class="btn" size="large" type="primary" @click="submitForm">登录</el-button>
        </el-form>
        <div class="footer">
            <p>还没有账户？<router-link to="/auth/register">去注册</router-link></p>
        </div>
    </div>
  </div>
</template>
<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '@/api/admin'

const router = useRouter()
const ruleFormRef = ref()
const formData = reactive({
    username: '',
    password: ''
})


const rules = reactive({
    username: [
        { required: true, message: '请输入账号', trigger: 'blur' }
    ],
    password: [
        { required: true, message: '请输入密码', trigger: 'blur' }
    ]
})

const submitForm = async () => {
    if (!ruleFormRef.value) return
    try {
        const valid = await ruleFormRef.value.validate()
        if (!valid) return
        const res = await login(formData)
        // res 结构: { code, data: { token, userInfo }, msg } 或 { code, data: { data: { token } }, msg }
        const resData = res.data || res
        const token = resData?.token || resData?.data?.token
        const userInfo = resData?.userInfo || resData?.data?.userInfo || {}
        
        if (!token) {
            ElMessage.error(res.msg || '登录失败')
            return
        }
        localStorage.setItem('token', token)
        localStorage.setItem('userInfo', JSON.stringify(userInfo))
        ElMessage.success('登录成功')
        // 登录成功后，根据角色跳转不同的页面
        if (userInfo.role === 'admin') {
            router.push('/back/dashboard')
        } else {
            router.push('/back/emotional')
        }
    } catch (err) {
        if (err !== false && err.message) {
            ElMessage.error(err.message || '登录失败，请稍后重试')
        }
    }
}
</script>
<style scoped lang="scss">
.container {
    width: 50%;
    padding-left: 100px;
    .title {
        .back-home {
            margin-bottom: 42px;
        }
        .title-text {
            text-align: center;
            h2 {
                font-size: 25px;
                margin-bottom: 7px;
            }
            p {
                margin-bottom: 10px;
                font-size: 13px;
                color: #666666;
            }
        }
    }
    .form-container {
        .btn {
            margin-top: 14px;
            width: 100%;
        }
        .footer {
            margin-top: 14px;
            text-align: center;
        }
    }
}
</style>
