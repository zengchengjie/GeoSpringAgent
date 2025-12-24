<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <h2>GeoAgent 登录</h2>
        </div>
      </template>

      <el-form 
        ref="loginFormRef" 
        :model="loginForm" 
        :rules="loginRules" 
        label-width="0px"
        class="login-form"
      >
        <el-form-item prop="username">
          <el-input 
            v-model="loginForm.username" 
            type="text" 
            auto-complete="off" 
            placeholder="用户名"
            prefix-icon="User"
          ></el-input>
        </el-form-item>

        <el-form-item prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            auto-complete="off" 
            placeholder="密码"
            prefix-icon="Lock"
            @keyup.enter="handleLogin"
          ></el-input>
        </el-form-item>

        <el-form-item>
          <el-button 
            type="primary" 
            style="width: 100%;" 
            :loading="loading" 
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form-item>

        <div class="tips">
          <p>测试账号：</p>
          <p>普通用户：user / password</p>
          <p>管理员：admin / password</p>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

export default {
  name: 'Login',
  setup() {
    const store = useStore()
    const router = useRouter()
    const loginForm = reactive({
      username: '',
      password: ''
    })

    const loginRules = {
      username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
      password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
    }

    const loading = ref(false)
    const loginFormRef = ref(null)

    const handleLogin = () => {
      loginFormRef.value.validate(valid => {
        if (valid) {
          loading.value = true
          store.dispatch('login', loginForm)
            .then(() => {
              ElMessage.success('登录成功')
              router.push('/dashboard')
            })
            .catch(error => {
              ElMessage.error(error.response?.data || '登录失败')
            })
            .finally(() => {
              loading.value = false
            })
        }
      })
    }

    return {
      loginForm,
      loginRules,
      loading,
      handleLogin,
      loginFormRef
    }
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #6a11cb 0%, #2575fc 100%);
}

.login-card {
  width: 400px;
  border-radius: 8px;
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.card-header {
  text-align: center;
}

.card-header h2 {
  margin: 0;
  color: #409EFF;
}

.login-form {
  padding: 20px 0;
}

.tips {
  margin-top: 20px;
  font-size: 14px;
  color: #909399;
  text-align: center;
  line-height: 1.6;
}
</style>
