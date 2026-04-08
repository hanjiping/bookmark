<template>
  <div class="login-container">
    <div class="login-box">
      <h2 class="title">📑 书签管理器</h2>
      
      <!-- 登录表单 -->
      <el-form
        v-if="isLogin"
        :model="loginForm"
        :rules="loginRules"
        ref="loginForm"
        class="form"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="用户名"
            prefix-icon="el-icon-user"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="密码"
            prefix-icon="el-icon-lock"
            size="large"
            @keyup.enter.native="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            style="width: 100%"
            :loading="loading"
            @click="handleLogin"
          >登录</el-button>
        </el-form-item>
        <div class="switch-link">
          还没有账号？<el-button type="text" @click="isLogin = false">立即注册</el-button>
        </div>
      </el-form>

      <!-- 注册表单 -->
      <el-form
        v-else
        :model="registerForm"
        :rules="registerRules"
        ref="registerForm"
        class="form"
      >
        <el-form-item prop="username">
          <el-input
            v-model="registerForm.username"
            placeholder="用户名（3-50个字符）"
            prefix-icon="el-icon-user"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="密码（至少6个字符）"
            prefix-icon="el-icon-lock"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="确认密码"
            prefix-icon="el-icon-lock"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="email">
          <el-input
            v-model="registerForm.email"
            placeholder="邮箱（可选）"
            prefix-icon="el-icon-message"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="nickname">
          <el-input
            v-model="registerForm.nickname"
            placeholder="昵称（可选）"
            prefix-icon="el-icon-star-on"
            size="large"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            style="width: 100%"
            :loading="loading"
            @click="handleRegister"
          >注册</el-button>
        </el-form-item>
        <div class="switch-link">
          已有账号？<el-button type="text" @click="isLogin = true">立即登录</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'Login',
  data() {
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.registerForm.password) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }

    return {
      isLogin: true,
      loading: false,
      loginForm: {
        username: '',
        password: ''
      },
      registerForm: {
        username: '',
        password: '',
        confirmPassword: '',
        email: '',
        nickname: ''
      },
      loginRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' }
        ]
      },
      registerRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 50, message: '用户名长度必须在3-50之间', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 100, message: '密码长度必须至少6个字符', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请确认密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ],
        email: [
          { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }
        ]
      }
    }
  },
  methods: {
    async handleLogin() {
      this.$refs.loginForm.validate(async (valid) => {
        if (!valid) return

        this.loading = true
        try {
          const response = await axios.post('/api/auth/login', this.loginForm)
          
          // 保存token和用户信息
          localStorage.setItem('token', response.data.token)
          localStorage.setItem('username', response.data.username)
          localStorage.setItem('nickname', response.data.nickname)
          localStorage.setItem('role', response.data.role)
          localStorage.setItem('userId', response.data.userId)
          
          this.$message.success('登录成功')
          this.$router.push('/')
        } catch (error) {
          const errorMessage = error.response?.data?.message || error.message || '登录失败'
          this.$message.error(errorMessage)
          console.error('登录错误:', error)
        } finally {
          this.loading = false
        }
      })
    },

    async handleRegister() {
      this.$refs.registerForm.validate(async (valid) => {
        if (!valid) return

        this.loading = true
        try {
          const registerData = {
            username: this.registerForm.username,
            password: this.registerForm.password,
            email: this.registerForm.email,
            nickname: this.registerForm.nickname
          }
          
          await axios.post('/api/auth/register', registerData)
          
          this.$message.success('注册成功，请登录')
          this.isLogin = true
          this.registerForm = {
            username: '',
            password: '',
            confirmPassword: '',
            email: '',
            nickname: ''
          }
        } catch (error) {
          const errorMessage = error.response?.data?.message || error.message || '注册失败'
          this.$message.error(errorMessage)
          console.error('注册错误:', error)
        } finally {
          this.loading = false
        }
      })
    }
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  background: white;
  padding: 40px;
  border-radius: 10px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
  width: 450px;
  max-width: 90%;
}

.title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
  font-size: 28px;
}

.form {
  margin-top: 20px;
}

.switch-link {
  text-align: center;
  margin-top: 15px;
  color: #666;
}
</style>
