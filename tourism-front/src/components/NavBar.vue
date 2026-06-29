<template>
  <el-header class="nav-header">
    <div class="nav-container">
      <div class="logo" @click="$router.push('/')">乐游旅游</div>
      <el-menu mode="horizontal" :default-active="activeMenu" router class="nav-menu">
        <el-menu-item index="/">首页</el-menu-item>
        <el-menu-item index="/tour">旅游线路</el-menu-item>
        <el-menu-item index="/article">旅游资讯</el-menu-item>
      </el-menu>
      <div class="nav-right">
        <template v-if="token">
          <el-dropdown @command="handleCommand">
            <span class="user-info">{{ nickname || '用户' }} <el-icon><ArrowDown /></el-icon></span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="user">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button type="primary" size="small" @click="showLogin = true">登录</el-button>
          <el-button size="small" @click="showReg = true">注册</el-button>
        </template>
      </div>
    </div>

    <el-dialog v-model="showLogin" title="用户登录" width="400px">
      <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showLogin = false">取消</el-button>
        <el-button type="primary" @click="handleLogin" :loading="loginLoading">登录</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showReg" title="用户注册" width="400px">
      <el-form :model="regForm" :rules="regRules" ref="regFormRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="regForm.username" placeholder="3-20位用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="regForm.password" type="password" placeholder="6-20位密码" show-password />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="regForm.nickname" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReg = false">取消</el-button>
        <el-button type="primary" @click="handleRegister" :loading="regLoading">注册</el-button>
      </template>
    </el-dialog>
  </el-header>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { login, register, getUserInfo } from '../api/auth'

const router = useRouter()
const route = useRoute()
const token = ref(localStorage.getItem('token') || '')
const nickname = ref('')
const activeMenu = computed(() => {
  if (route.path.startsWith('/tour')) return '/tour'
  if (route.path.startsWith('/article')) return '/article'
  return '/'
})

const showLogin = ref(false)
const showReg = ref(false)
const loginLoading = ref(false)
const regLoading = ref(false)
const loginFormRef = ref(null)
const regFormRef = ref(null)
const loginForm = ref({ username: '', password: '' })
const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}
const regForm = ref({ username: '', password: '', nickname: '' })
const regRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度3-20位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return
    loginLoading.value = true
    try {
      const res = await login(loginForm.value)
      localStorage.setItem('token', res.data.token)
      token.value = res.data.token
      showLogin.value = false
      loginForm.value = { username: '', password: '' }
      try {
        const userRes = await getUserInfo()
        nickname.value = userRes.data.nickname
      } catch (e) {}
      ElMessage.success('登录成功')
    } catch (e) {}
    loginLoading.value = false
  })
}

const handleRegister = async () => {
  if (!regFormRef.value) return
  await regFormRef.value.validate(async (valid) => {
    if (!valid) return
    regLoading.value = true
    try {
      await register(regForm.value)
      ElMessage.success('注册成功，请登录')
      showReg.value = false
      regForm.value = { username: '', password: '', nickname: '' }
    } catch (e) {}
    regLoading.value = false
  })
}

const handleCommand = (cmd) => {
  if (cmd === 'user') router.push('/user')
  if (cmd === 'logout') {
    localStorage.removeItem('token')
    token.value = ''
    nickname.value = ''
    router.push('/')
    ElMessage.success('已退出登录')
  }
}

onMounted(async () => {
  if (token.value) {
    try {
      const res = await getUserInfo()
      nickname.value = res.data.nickname
    } catch (e) { localStorage.removeItem('token'); token.value = '' }
  }
})
</script>

<style scoped>
.nav-header { background: #fff; box-shadow: 0 2px 8px rgba(0,0,0,0.06); position: sticky; top: 0; z-index: 100; height: 60px; padding: 0; }
.nav-container { max-width: 1200px; margin: 0 auto; display: flex; align-items: center; height: 100%; padding: 0 20px; }
.logo { font-size: 22px; font-weight: bold; color: #409eff; cursor: pointer; margin-right: 40px; white-space: nowrap; }
.nav-menu { flex: 1; border-bottom: none !important; }
.nav-right { display: flex; align-items: center; gap: 10px; }
.user-info { cursor: pointer; color: #409eff; display: flex; align-items: center; gap: 4px; }
</style>
