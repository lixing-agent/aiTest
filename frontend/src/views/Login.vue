<template>
  <div class="login-page">
    <!-- 左侧品牌区域 -->
    <div class="brand-panel">
      <div class="brand-content">
        <div class="logo-icon">
          <svg viewBox="0 0 80 80" fill="none">
            <path d="M40 8C40 8 18 42 18 52a22 22 0 0044 0C62 42 40 8 40 8z" fill="url(#flame-grad)"/>
            <path d="M40 16C40 16 24 44 24 52a16 16 0 0032 0C56 44 40 16 40 16z" fill="#FFD666"/>
            <path d="M40 28C40 28 30 46 30 52a10 10 0 0020 0C50 46 40 28 40 28z" fill="#FFF1B8"/>
            <defs>
              <linearGradient id="flame-grad" x1="40" y1="8" x2="40" y2="74" gradientUnits="userSpaceOnUse">
                <stop stop-color="#FF7A45"/>
                <stop offset="0.5" stop-color="#FA541C"/>
                <stop offset="1" stop-color="#AD2102"/>
              </linearGradient>
            </defs>
          </svg>
        </div>
        <h1 class="system-name">星星之火</h1>
        <p class="system-desc">聚微光以成炬，汇星火可燎原</p>
      </div>
      <div class="floating-stars">
        <span v-for="n in 20" :key="n" class="star" :style="starStyle(n)"></span>
      </div>
    </div>

    <!-- 右侧登录表单 -->
    <div class="form-panel">
      <div class="form-card">
        <div class="form-header">
          <h2>欢迎回来</h2>
          <p>登录您的账号以继续</p>
        </div>

        <form @submit.prevent="handleLogin">
          <div class="input-group">
            <div class="input-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
                <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/>
                <circle cx="12" cy="7" r="4"/>
              </svg>
            </div>
            <input
              id="username"
              v-model="username"
              type="text"
              placeholder="用户名"
              autocomplete="username"
              required
            />
          </div>

          <div class="input-group">
            <div class="input-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
                <rect x="3" y="11" width="18" height="11" rx="2"/>
                <path d="M7 11V7a5 5 0 0110 0v4"/>
              </svg>
            </div>
            <input
              id="password"
              v-model="password"
              :type="showPwd ? 'text' : 'password'"
              placeholder="密码"
              autocomplete="current-password"
              required
            />
            <div class="input-suffix" @click="showPwd = !showPwd" title="切换密码可见性">
              <svg v-if="!showPwd" viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                <circle cx="12" cy="12" r="3"/>
              </svg>
              <svg v-else viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
                <path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a21.1 21.1 0 015.06-5.94"/>
                <path d="M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a21.1 21.1 0 01-2.88 4.06"/>
                <line x1="1" y1="1" x2="23" y2="23"/>
              </svg>
            </div>
          </div>

          <div class="form-options">
            <label class="remember-me">
              <input type="checkbox" v-model="remember" />
              <span class="checkmark"></span>
              记住账号
            </label>
            <a class="forgot-link" href="javascript:void(0)" @click="onForgot">忘记密码？</a>
          </div>

          <transition name="fade">
            <p v-if="errorMsg" class="error-msg">
              <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
                <circle cx="12" cy="12" r="10"/><line x1="15" y1="9" x2="9" y2="15"/><line x1="9" y1="9" x2="15" y2="15"/>
              </svg>
              {{ errorMsg }}
            </p>
          </transition>

          <button type="submit" :disabled="loading" class="login-btn">
            <template v-if="!loading">登 录</template>
            <template v-else>
              <span class="spinner"></span>登录中...
            </template>
          </button>
        </form>

        <p class="form-footer">
          测试账号 admin / 123456
        </p>
      </div>
    </div>
  </div>
</template>

<script>
import { login } from '../api/auth'

export default {
  data() {
    return {
      username: '',
      password: '',
      showPwd: false,
      remember: false,
      errorMsg: '',
      loading: false
    }
  },
  created() {
    const saved = localStorage.getItem('rememberedUser')
    if (saved) {
      this.username = saved
      this.remember = true
    }
  },
  mounted() {
    this.username = 'admin'
    this.password = '123456'
    this.$nextTick(() => {
      this.handleLogin()
    })
  },
  methods: {
    starStyle(n) {
      const left = ((n * 37 + 13) % 100)
      const delay = ((n * 0.7) % 4).toFixed(1)
      const size = ((n % 3) + 2)
      const dur = (2 + (n % 3)).toFixed(1)
      return {
        left: left + '%',
        animationDelay: delay + 's',
        animationDuration: dur + 's',
        width: size + 'px',
        height: size + 'px'
      }
    },
    onForgot() {
      this.errorMsg = '请联系管理员重置密码'
    },
    async handleLogin() {
      this.errorMsg = ''
      this.loading = true
      try {
        const res = await login(this.username, this.password)
        if (res.data.success) {
          if (this.remember) {
            localStorage.setItem('rememberedUser', this.username)
          } else {
            localStorage.removeItem('rememberedUser')
          }
          localStorage.setItem('username', res.data.username)
          this.$router.push('/dashboard')
        } else {
          this.errorMsg = res.data.message
        }
      } catch {
        this.errorMsg = '网络异常，请稍后重试'
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.login-page {
  display: flex;
  min-height: 100vh;
}

/* ===== 左侧品牌面板 ===== */
.brand-panel {
  flex: 1;
  position: relative;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.brand-content {
  position: relative;
  z-index: 2;
  text-align: center;
}

.logo-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto 24px;
  animation: flicker 3s ease-in-out infinite;
}

.system-name {
  font-size: 42px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 8px;
  margin-bottom: 12px;
  text-shadow: 0 0 40px rgba(250, 84, 28, 0.5);
}

.system-desc {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.55);
  letter-spacing: 4px;
}

.floating-stars {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.star {
  position: absolute;
  bottom: -4px;
  background: #FFD666;
  border-radius: 50%;
  box-shadow: 0 0 6px #FA541C, 0 0 12px #FF7A45;
  animation: rise linear infinite;
}

@keyframes rise {
  0%   { transform: translateY(0) scale(1); opacity: 0; }
  10%  { opacity: 1; }
  90%  { opacity: 1; }
  100% { transform: translateY(-100vh) scale(0.2); opacity: 0; }
}

@keyframes flicker {
  0%, 100% { filter: brightness(1); }
  50%      { filter: brightness(1.3); }
}

/* ===== 右侧表单面板 ===== */
.form-panel {
  width: 520px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fafbfc;
  padding: 60px;
}

.form-card {
  width: 100%;
  max-width: 380px;
}

/* 表单头部 */
.form-header {
  margin-bottom: 40px;
}

.form-header h2 {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 8px;
  letter-spacing: 1px;
}

.form-header p {
  font-size: 14px;
  color: #8c8c8c;
  line-height: 1.5;
}

/* 输入框组 */
.input-group {
  position: relative;
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  background: #fff;
  border: 1px solid #e8e8e8;
  border-radius: 10px;
  transition: all 0.25s;
}

.input-group:focus-within {
  border-color: #FA541C;
  box-shadow: 0 0 0 4px rgba(250, 84, 28, 0.06);
}

.input-icon {
  display: flex;
  align-items: center;
  padding-left: 16px;
  color: #bfbfbf;
  flex-shrink: 0;
  transition: color 0.25s;
}

.input-group:focus-within .input-icon {
  color: #FA541C;
}

.input-group input {
  flex: 1;
  height: 48px;
  padding: 0 14px;
  border: none;
  background: transparent;
  font-size: 14px;
  color: #333;
  outline: none;
}

.input-group input::placeholder {
  color: #bfbfbf;
}

.input-suffix {
  display: flex;
  align-items: center;
  padding-right: 14px;
  color: #bfbfbf;
  cursor: pointer;
  flex-shrink: 0;
  transition: color 0.2s;
}

.input-suffix:hover {
  color: #666;
}

/* 记住账号 & 忘记密码 */
.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.remember-me {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #8c8c8c;
  cursor: pointer;
  user-select: none;
}

.remember-me input {
  display: none;
}

.remember-me .checkmark {
  width: 16px;
  height: 16px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  background: #fff;
  transition: all 0.2s;
  position: relative;
  flex-shrink: 0;
}

.remember-me .checkmark::after {
  content: '';
  position: absolute;
  left: 4px;
  top: 1px;
  width: 5px;
  height: 8px;
  border: 2px solid #fff;
  border-top: none;
  border-left: none;
  transform: rotate(45deg) scale(0);
  transition: transform 0.15s;
}

.remember-me input:checked + .checkmark {
  background: #FA541C;
  border-color: #FA541C;
}

.remember-me input:checked + .checkmark::after {
  transform: rotate(45deg) scale(1);
}

.forgot-link {
  font-size: 13px;
  color: #FA541C;
  text-decoration: none;
  transition: opacity 0.2s;
}

.forgot-link:hover {
  opacity: 0.8;
}

/* 错误提示 */
.error-msg {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #ff4d4f;
  font-size: 13px;
  padding: 12px 14px;
  background: #fff2f0;
  border-radius: 8px;
  margin-bottom: 20px;
  border: 1px solid #ffccc7;
}

.fade-enter-active,
.fade-leave-active {
  transition: all 0.25s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(-6px);
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  height: 48px;
  background: linear-gradient(135deg, #FA541C 0%, #D4380D 100%);
  color: #fff;
  border: none;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  letter-spacing: 6px;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.login-btn::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #FF7A45 0%, #FA541C 100%);
  opacity: 0;
  transition: opacity 0.3s;
}

.login-btn:hover:not(:disabled)::before {
  opacity: 1;
}

.login-btn:hover:not(:disabled) {
  box-shadow: 0 6px 20px rgba(250, 84, 28, 0.4);
  transform: translateY(-2px);
}

.login-btn:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: 0 3px 10px rgba(250, 84, 28, 0.35);
}

.login-btn:disabled {
  background: linear-gradient(135deg, #ffbb96, #ff9c6e);
  cursor: not-allowed;
  letter-spacing: 3px;
}

.login-btn span,
.login-btn template {
  position: relative;
  z-index: 1;
}

.spinner {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255,255,255,0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 底部提示 */
.form-footer {
  text-align: center;
  margin-top: 32px;
  font-size: 12px;
  color: #bfbfbf;
  letter-spacing: 0.5px;
}

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .brand-panel {
    display: none;
  }
  .form-panel {
    width: 100%;
    padding: 40px 24px;
  }
}
</style>
