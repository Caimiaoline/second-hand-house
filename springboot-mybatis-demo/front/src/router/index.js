import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '@/views/HomeView.vue'
import LoginView from "@/views/LoginView.vue";
import store from "@/store/index"
import ContactView from "@/views/ContactView.vue";
import ProfileView from "@/views/ProfileView.vue";
import UserView from "@/views/UserView.vue";
import zzy from  "@/views/zzy.vue"
const Roles = {
  SUPER_ADMIN: 0,
  ADMIN: 1,
  USER: 2,
};

const routes = [
  {
    path: '/',
    name: 'home',
    component: HomeView,
    meta: { requiresAuth: true, roles: [Roles.SUPER_ADMIN, Roles.ADMIN, Roles.USER] },
  },
  {
    path: '/login',
    name: 'login',
    component: LoginView
  },
  {
    path: '/contact',
    name: 'contact',
    component: ContactView
  },
  {
    path: '/zzy',
    name: 'zzy',
    component: zzy
  },
  {
    path: '/user',
    name: 'user',
    component: UserView
  },
  {
    path: '/profile',
    name: 'profile',
    component: ProfileView,
    meta: { requiresAuth: true, roles: [Roles.SUPER_ADMIN, Roles.ADMIN, Roles.USER] },
  }
]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

router.beforeEach((to, from, next) => {
  const user = store.state.user
  const isAuthenticated = store.getters.isAuthenticated

  console.log(`to = ${to.name}`);
  console.log(`from = ${to.name}`);
  console.log(`next = ${to.name}`);

  if (to.meta.requiresAuth && !isAuthenticated) {
    console.log(`to.meta.requiresAuth = ${to.meta.requiresAuth}`);
    console.log(`!isAuthenticated = ${!isAuthenticated}`);

    // 未登录
    return next({ name: 'login' })
  }

  if (to.meta.roles && !to.meta.roles.includes(user?.role)) {
    console.log(user?.role)
    // 无权限访问
    return next({ name: 'home' })
  }

  // 放行
  next()
})

export default router
