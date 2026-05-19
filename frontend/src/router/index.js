import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Dashboard from '../views/Dashboard.vue'
import CategoryConfig from '../views/production/CategoryConfig.vue'
import OrderList from '../views/production/OrderList.vue'
import OrderForm from '../views/production/OrderForm.vue'
import OrderDetail from '../views/production/OrderDetail.vue'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: Login },
  {
    path: '/',
    component: Dashboard,
    children: [
      { path: 'dashboard', component: { template: '<div style="padding:80px 24px;text-align:center"><h2 style="color:#52c41a">登录成功</h2><p style="color:#999">欢迎使用星星之火 · 退供管理系统</p></div>' } },
      { path: 'category-config', component: CategoryConfig },
      { path: 'production-order/list', component: OrderList },
      { path: 'production-order/create', component: OrderForm },
      { path: 'production-order/edit/:id', component: OrderForm, props: true },
      { path: 'production-order/detail/:id', component: OrderDetail, props: true }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
