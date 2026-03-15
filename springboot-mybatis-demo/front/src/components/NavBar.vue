<template>
    <div>
        <nav class="navbar">
            <div class="navbar-choice">
                <ul class="navbar-nav">
                    <li class="navbar-item">
                        <router-link to="/">首页</router-link>
                    </li>
                    <li class="navbar-item dropdown" v-if="isLogin">
                        <router-link to="/profile">智能房价预测与分析</router-link>
                    </li>
                    <li class="navbar-item dropdown" v-if="isLogin">
                        <router-link to="/zzy">局部区域分析</router-link>
                    </li>
                    <li class="navbar-item dropdown">
                        <a href="javascript:void(0)" class="dropdown-btn" @click="redirectToExternalPage">跳转到房源数据分布图</a>
                    </li>
                    <li class="navbar-item dropdown" v-if="isLogin">
                        <router-link to="/user">用户中心与个性化服务</router-link>
                    </li>
                    <li class="navbar-item dropdown">
                        <a href="javascript:void(0)" class="dropdown-btn" @click="userLogout">{{ dropdownLabel }}</a>
                    </li>
                    <li class="navbar-item dropdown">
                        <a href="javascript:void(0)" class="dropdown-btn">关于</a>
                        <ul class="dropdown-menu">
                            <li class="dropdown-item">
                                <router-link to="/contact">联系我们</router-link>
                            </li>
                        </ul>
                    </li>
                </ul>
            </div>
        </nav>
    </div>
</template>

<script>
import { mapGetters } from 'vuex';

export default {
    data() {
        return {
            url1: 'html/offline_china_coordinates_map_optimized.html', // Updated path
        }
    },
    name: 'NavBar',
    computed: {
        ...mapGetters([
            'userRole',
            'isAuthenticated'
        ]),
        dropdownLabel() {
            return this.isAuthenticated ? '登出' : '登录';
        },
        isAdmin() {
            console.log(`userRole = ${this.userRole}`);
            return this.userRole == 0 || this.userRole == 1;
        },
        isLogin(){
            return this.userRole == 0 || this.userRole == 1 || this.userRole == 2;
        }
    },
    methods: {
        userLogout() {
            this.$confirm('确定要登出吗？', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                this.$store.dispatch('logout');
                this.$message({
                    message: "已登出",
                    type: "info",
                });
                this.$router.push('/login');
            }).catch(() => {
                this.$message({
                    type: 'info',
                    message: '已取消登出'
                });
            });
        },
        redirectToExternalPage() {
            window.open(this.url1, '_blank'); // Opens the URL in a new tab
        }
    }
}
</script>

<style>
.navbar-choice {

}
.navbar {
  background-color: #fff; /* 背景为白色 */
  color: #333; /* 文字颜色为深色，保证可读性 */
  padding: 30px;
  display: flex;
  justify-content: center;
  align-items: center;

  /* 添加浅蓝色边框 */
  border: 3px solid rgba(173, 216, 230, 0.01); /* 调整透明度 */
  border-radius: 15px; /* 圆角边框 */

  /* 添加阴影效果 */
  box-shadow: 0 8px 15px rgba(173, 216, 230, 0.2); /* 为浅蓝色的阴影，透明度使其柔和 */
  transition: box-shadow 0.3s ease;

  /* 鼠标悬停效果 */
  &:hover {
    box-shadow: 0 12px 20px rgba(173, 216, 230, 0.7); /* 悬停时加深阴影效果 */
  }
}

.navbar-nav {
  display: flex;
  justify-content: center; /* 将导航选项居中对齐 */
  gap: 100px; /* 设置选项之间的间距 */
  list-style: none; /* 移除列表的默认样式 */
}

.navbar-item a {
  color: black;
  text-decoration: none;
  padding: 10px 15px; /* 设置内边距，增加文字区域点击效果 */
  transition: color 0.3s;
  font-size: 15px;
}

.navbar-item a:hover {
  color: #ccc;
}

.dropdown {
  position: relative; /* 保证子菜单能够在其内部绝对定位 */
}

/* 默认隐藏下拉菜单 */
.dropdown-menu {
  display: none; /* 初始隐藏 */
  position: absolute; /* 绝对定位，不占父元素高度 */
  top: calc(100% + 10px); /* 按钮底部向下偏移10px */
  left: 0;
  background-color: white;
  padding: 10px 0;
  list-style: none;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.2); /* 添加阴影效果 */
  border-radius: 4px;
  z-index: 1000; /* 保证下拉菜单显示在上方 */
  width: 120px; /* 设置菜单宽度 */
  margin-left: 15px;
}

/* 鼠标悬浮时显示下拉菜单 */
.dropdown:hover .dropdown-menu {
  display: block; /* 显示下拉菜单 */
}

/* 下拉选项样式 */
.dropdown-item a {
  color: black;
  text-decoration: none;
  display: block;
  padding: 8px 20px;
  transition: background-color 0.3s, color 0.3s;
  white-space: nowrap; /* 防止文字换行 */
}

.dropdown-item a:hover {
  background-color: #333;
  color: whitesmoke;
}

/* 修复导航栏高度不会受下拉菜单干扰 */
.navbar-nav {
  overflow: visible; /* 避免被隐藏 */
}
</style>
