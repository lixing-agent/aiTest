<template>
  <div class="dashboard">
    <header class="header">
      <h3>星星之火 · 退供管理系统</h3>
      <div class="user-info">
        <span>欢迎，{{ username }}</span>
        <button class="logout-btn" @click="handleLogout">退出登录</button>
      </div>
    </header>
    <div class="layout">
      <aside class="sidebar">
        <div class="menu-group">
          <span class="menu-title">退供管理</span>
          <router-link to="/production-order/list" class="menu-item" active-class="active">
            生产过程工单
          </router-link>
          <router-link to="/category-config" class="menu-item" active-class="active">
            采购类目配置
          </router-link>
        </div>
      </aside>
      <main class="main-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return { username: localStorage.getItem('username') || '用户' }
  },
  methods: {
    handleLogout() {
      localStorage.removeItem('username')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.dashboard { min-height: 100vh; background: #f0f2f5; }
.header { display: flex; justify-content: space-between; align-items: center; height: 56px; padding: 0 24px; background: #fff; box-shadow: 0 1px 4px rgba(0,0,0,0.08); }
.header h3 { color: #1a1a2e; font-size: 18px; }
.user-info { display: flex; align-items: center; gap: 16px; font-size: 14px; color: #666; }
.logout-btn { padding: 4px 14px; background: #fff; border: 1px solid #d9d9d9; border-radius: 4px; cursor: pointer; font-size: 13px; color: #666; }
.logout-btn:hover { color: #ff4d4f; border-color: #ff4d4f; }

.layout { display: flex; min-height: calc(100vh - 56px); }
.sidebar { width: 220px; background: #fff; border-right: 1px solid #f0f0f0; padding: 16px 0; flex-shrink: 0; }
.menu-group { padding: 0 12px; }
.menu-title { font-size: 12px; color: #bbb; padding: 10px 12px 8px; display: block; text-transform: uppercase; letter-spacing: 1px; }
.menu-item { display: block; padding: 10px 12px; font-size: 14px; color: #555; text-decoration: none; border-radius: 6px; margin-bottom: 2px; transition: all 0.15s; }
.menu-item:hover { background: #fff7f0; color: #FA541C; }
.menu-item.active { background: #fff2e8; color: #FA541C; font-weight: 500; }

.main-content { flex: 1; overflow-x: auto; }
</style>
