<template>
  <main class="login">
    <header class="login-header">
      <img class="brand-logo" src="@/assets/logo/logo.png" alt="" width="40" height="40" />
      <span>{{ title }}</span>
    </header>

    <div class="login-layout">
      <figure class="care-panel">
        <!-- 摄影来源：https://www.pexels.com/photo/3768114/ -->
        <img
          class="care-photo"
          src="@/assets/images/login-care.jpg"
          width="1440"
          height="988"
          alt="两位长者在户外交谈"
        />
        <figcaption class="care-caption">
          <p class="care-title">养老护理服务管理</p>
          <p class="care-detail">护理项目、护理计划与护理等级</p>
        </figcaption>
      </figure>

      <section class="form-panel" aria-labelledby="login-title">
        <h1 id="login-title">账号登录</h1>
        <p class="form-description">请使用机构分配的工作账号。</p>

        <el-form
          ref="loginRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
          label-position="top"
          size="large"
          @submit.prevent="handleLogin"
        >
          <el-form-item label="账号" prop="username" for="login-username">
            <el-input
              id="login-username"
              v-model="loginForm.username"
              name="username"
              autocomplete="username"
              placeholder="请输入账号"
            />
          </el-form-item>

          <el-form-item label="密码" prop="password" for="login-password">
            <el-input
              id="login-password"
              v-model="loginForm.password"
              name="password"
              type="password"
              autocomplete="current-password"
              placeholder="请输入密码"
              show-password
            />
          </el-form-item>

          <el-form-item v-if="captchaEnabled" label="验证码" prop="code" for="login-code">
            <div class="captcha-row">
              <el-input
                id="login-code"
                v-model="loginForm.code"
                name="captcha"
                autocomplete="off"
                placeholder="请输入验证码"
              />
              <button
                class="captcha-button"
                type="button"
                aria-label="刷新验证码"
                title="点击刷新验证码"
                :disabled="captchaLoading || loading"
                @click="getCode"
              >
                <span class="captcha-image">
                  <img v-if="codeUrl" :src="codeUrl" alt="图形验证码" />
                  <span v-else class="captcha-placeholder">{{ captchaLoading ? '获取中…' : '点击刷新' }}</span>
                </span>
              </button>
            </div>
          </el-form-item>

          <div class="form-options">
            <el-checkbox v-model="rememberAccount">记住账号</el-checkbox>
            <router-link v-if="register" class="register-link" to="/register">立即注册</router-link>
          </div>

          <el-button
            class="login-button"
            type="primary"
            native-type="submit"
            :loading="loading"
            :disabled="captchaLoading || (captchaEnabled && !codeUrl)"
          >
            {{ loading ? '登录中…' : '登录' }}
          </el-button>
        </el-form>

        <p class="form-help">登录遇到问题？请联系系统管理员。</p>
      </section>
    </div>

    <footer v-if="footerContent" class="login-footer">{{ footerContent }}</footer>
  </main>
</template>

<script setup>
import { getCodeImg } from '@/api/login'
import Cookies from 'js-cookie'
import useUserStore from '@/store/modules/user'
import defaultSettings from '@/settings'

const { title, footerContent } = defaultSettings
const userStore = useUserStore()
const route = useRoute()
const router = useRouter()
const loginRef = ref()

const rememberedUsername = Cookies.get('username') || ''
const rememberAccount = ref(Boolean(rememberedUsername))
const loginForm = ref({
  username: rememberedUsername,
  password: '',
  code: '',
  uuid: ''
})

const loginRules = {
  username: [{ required: true, whitespace: true, trigger: 'blur', message: '请输入账号' }],
  password: [{ required: true, trigger: 'blur', message: '请输入密码' }],
  code: [{ required: true, trigger: 'blur', message: '请输入验证码' }]
}

const codeUrl = ref('')
const loading = ref(false)
const captchaLoading = ref(false)
const captchaEnabled = ref(true)
const register = ref(false)

async function handleLogin() {
  if (loading.value || captchaLoading.value || (captchaEnabled.value && !codeUrl.value)) {
    return
  }

  loading.value = true
  try {
    const valid = await loginRef.value.validate().catch(() => false)
    if (!valid) {
      return
    }

    try {
      await userStore.login(loginForm.value)
    } catch {
      if (captchaEnabled.value) {
        await getCode()
      }
      return
    }

    if (rememberAccount.value) {
      Cookies.set('username', loginForm.value.username.trim(), { expires: 30, sameSite: 'Lax' })
    } else {
      Cookies.remove('username')
    }

    const { redirect, ...query } = route.query
    const path = typeof redirect === 'string' && redirect.startsWith('/') && !redirect.startsWith('//')
      ? redirect
      : '/'
    const target = router.resolve(path)
    await router.push({ path: target.path, query: { ...query, ...target.query }, hash: target.hash })
  } finally {
    loading.value = false
  }
}

async function getCode() {
  captchaLoading.value = true
  codeUrl.value = ''
  loginForm.value.code = ''
  loginForm.value.uuid = ''
  loginRef.value?.clearValidate('code')

  try {
    const res = await getCodeImg()
    captchaEnabled.value = res.captchaEnabled ?? true
    if (captchaEnabled.value && res.img && res.uuid) {
      codeUrl.value = 'data:image/gif;base64,' + res.img
      loginForm.value.uuid = res.uuid
    }
  } catch {
    // 请求层会提示错误，保留重新获取入口。
  } finally {
    captchaLoading.value = false
  }
}

// 清除旧版“记住密码”留下的 Cookie。
Cookies.remove('password')
Cookies.remove('rememberMe')
getCode()
</script>

<style lang="scss" scoped>
.login {
  --login-page: #f6f7f3;
  --login-text: #1c3029;
  --login-muted: #52645c;
  --login-outline: #d9e0d7;
  --login-control: #fff;
  --login-control-outline: #becbc3;
  --login-placeholder: #62746b;
  --login-accent: #176d58;
  --login-accent-hover: #145b49;
  --login-accent-active: #104b3c;

  display: flex;
  flex-direction: column;
  min-height: 100%;
  padding-inline: clamp(24px, 6vw, 96px);
  color: var(--login-text);
  background: var(--login-page);
}

:global(html.dark) .login {
  --login-page: #151e1a;
  --login-text: #e9f0ec;
  --login-muted: #aabdb2;
  --login-outline: #34453c;
  --login-control: #1c2a23;
  --login-control-outline: #53685c;
  --login-placeholder: #a1b2a8;
  --login-accent: #7ac5ac;
  --login-accent-hover: #9ad4c0;
  --login-accent-active: #6eb79f;
  --login-button-text: #102a21;
}

.login-header,
.login-layout,
.login-footer {
  width: 100%;
  max-width: 1200px;
  margin-inline: auto;
}

.login-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-block: 27px;
  border-bottom: 1px solid var(--login-outline);
  font-size: 17px;
  font-weight: 700;
  line-height: 1.4;
}

.brand-logo {
  display: block;
  flex: none;
  object-fit: contain;
}

.login-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.27fr) minmax(0, 1fr);
  align-items: center;
  flex: 1;
  gap: clamp(36px, 6.4vw, 96px);
  padding-block: clamp(36px, 6vh, 68px);
}

.care-panel {
  overflow: hidden;
  margin: 0;
  border-radius: 12px;
  background: #123c31;
}

.care-photo {
  display: block;
  width: 100%;
  height: auto;
  aspect-ratio: 1.45;
  object-fit: cover;
  object-position: center 45%;
  background: #d8d9cb;
}

.care-caption {
  padding: 24px 28px 27px;
  color: #fff;
}

.care-title {
  margin: 0 0 8px;
  font-size: clamp(19px, 2vw, 26px);
  font-weight: 650;
  line-height: 1.3;
}

.care-detail {
  margin: 0;
  color: #ccded4;
  font-size: 14px;
  line-height: 1.5;
}

.form-panel {
  width: 100%;
  max-width: 370px;
  justify-self: center;
}

.form-panel h1 {
  margin: 0;
  font-size: clamp(28px, 3vw, 36px);
  font-weight: 700;
  line-height: 1.25;
}

.form-description {
  margin: 10px 0 29px;
  color: var(--login-muted);
  font-size: 14px;
  line-height: 1.5;
}

.login-form {
  --el-color-primary: var(--login-accent);

  :deep(.el-form-item) {
    margin-bottom: 23px;
  }

  :deep(.el-form-item__label) {
    margin-bottom: 7px;
    padding: 0;
    color: var(--login-text);
    font-size: 14px;
    font-weight: 600;
  }

  :deep(.el-input) {
    --el-input-height: 46px;
    --el-input-bg-color: var(--login-control);
    --el-input-border-color: var(--login-control-outline);
    --el-input-hover-border-color: var(--login-accent);
    --el-input-focus-border-color: var(--login-accent);
    --el-input-placeholder-color: var(--login-placeholder);
    --el-input-text-color: var(--login-text);
    --el-input-border-radius: 6px;
  }

  :deep(.el-input__inner) {
    font-size: 16px;
  }

  :deep(.el-checkbox) {
    --el-checkbox-text-color: var(--login-muted);
    --el-checkbox-input-border: 1px solid var(--login-control-outline);
  }
}

.captcha-row {
  display: flex;
  gap: 10px;
  width: 100%;

  .el-input {
    flex: 1;
    min-width: 0;
  }
}

.captcha-button {
  display: inline-flex;
  flex: none;
  align-items: center;
  box-sizing: border-box;
  height: 46px;
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--login-accent);
  cursor: pointer;
  font: inherit;
  font-size: 13px;

  &:disabled {
    cursor: default;
    opacity: 0.6;
  }
}

.captcha-image {
  display: flex;
  flex: none;
  align-items: center;
  justify-content: center;
  width: 123px;
  max-width: 40vw;
  height: 46px;
  overflow: hidden;
  border-radius: 5px;

  img {
    display: block;
    width: 100%;
    height: 100%;
    object-fit: contain;
  }
}

.captcha-placeholder {
  color: var(--login-muted);
  font-size: 12px;
  white-space: nowrap;
}

.captcha-button:hover:not(:disabled) .captcha-image {
  opacity: 0.88;
}

.captcha-button:focus-visible,
.register-link:focus-visible,
.login-button:focus-visible {
  outline: 2px solid var(--login-accent);
  outline-offset: 3px;
}

.form-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: -7px 0 17px;
  font-size: 14px;
}

.register-link {
  color: var(--login-accent);
  text-decoration: underline;
  text-underline-offset: 3px;
}

.login-button {
  --el-button-text-color: var(--login-button-text, #fff);
  --el-button-hover-text-color: var(--el-button-text-color);
  --el-button-active-text-color: var(--el-button-text-color);
  --el-button-bg-color: var(--login-accent);
  --el-button-border-color: var(--login-accent);
  --el-button-hover-bg-color: var(--login-accent-hover);
  --el-button-hover-border-color: var(--login-accent-hover);
  --el-button-active-bg-color: var(--login-accent-active);
  --el-button-active-border-color: var(--login-accent-active);

  width: 100%;
  height: 46px;
  border-radius: 6px;
  font-size: 15px;
  font-weight: 600;
}

.form-help {
  margin: 23px 0 0;
  color: var(--login-muted);
  font-size: 13px;
  line-height: 1.6;
}

.login-footer {
  padding-block: 19px 21px;
  border-top: 1px solid var(--login-outline);
  color: var(--login-muted);
  font-size: 12px;
  line-height: 1.5;
}

@media (max-width: 760px) {
  .login {
    padding-inline: 20px;
  }

  .login-header {
    padding-block: 16px;
  }

  .login-layout {
    grid-template-columns: minmax(0, 1fr);
    padding-block: 34px;
  }

  .care-panel {
    display: none;
  }
}
</style>
