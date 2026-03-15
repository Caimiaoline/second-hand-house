<template>
    <NavBar />
    <div class="user-center-container">
        <div class="header">
            <h2 class="title">用户中心</h2>
        </div>

        <!-- 用户信息展示 -->
        <div class="profile-section">
            <div class="user-info">
                <p>用户名：{{ userInfo.username }}</p>
                <p>账号：{{userInfo.sn}}</p>
            </div>
        </div>

        <!-- 功能标签页 -->
        <el-tabs v-model="activeTab" class="tabs-container">
            <!-- 修改资料 -->
            <el-tab-pane label="修改资料" name="profile">
                <el-form
                    :model="profileForm"
                    :rules="profileRules"
                    ref="profileFormRef"
                    label-width="80px"
                >
                    <el-form-item label="用户名" prop="username">
                        <el-input v-model="profileForm.username" />
                    </el-form-item>
                    <el-form-item>
                        <el-button
                            type="primary"
                            @click="updateProfile"
                            :loading="profileLoading"
                        >
                            保存修改
                        </el-button>
                    </el-form-item>
                </el-form>
            </el-tab-pane>

            <!-- 修改密码 -->
            <el-tab-pane label="安全设置" name="security">
                <el-form
                    :model="pwdForm"
                    :rules="pwdRules"
                    ref="pwdFormRef"
                    label-width="120px"
                >
                    <el-form-item label="原密码" prop="oldPassword">
                        <el-input v-model="pwdForm.oldPassword" show-password />
                    </el-form-item>
                    <el-form-item label="新密码" prop="newPassword">
                        <el-input v-model="pwdForm.newPassword" show-password />
                    </el-form-item>
                    <el-form-item label="确认密码" prop="confirmPassword">
                        <el-input v-model="pwdForm.confirmPassword" show-password />
                    </el-form-item>
                    <el-form-item>
                        <el-button
                            type="danger"
                            @click="updatePassword"
                            :loading="pwdLoading"
                        >
                            修改密码
                        </el-button>
                    </el-form-item>
                </el-form>
            </el-tab-pane>
        </el-tabs>

        <div class="logout-section">
            <el-button type="info" @click="handleLogout">退出登录</el-button>
        </div>
    </div>
</template>

<script>
import {globalConfig} from "@/config/config";
import axios from 'axios';
import { ElMessage } from 'element-plus';
import NavBar from "@/components/NavBar.vue";
import axiosInstance from "@/utils/request";

export default {
    components: {NavBar},
    data() {
        const validatePass = (rule, value, callback) => {
            if (value !== this.pwdForm.newPassword) {
                callback(new Error('两次输入密码不一致!'));
            } else {
                callback();
            }
        };

        return {
            activeTab: 'profile',
            userInfo: {
                avatar: '',
                username: globalConfig.user.name,
                sn:globalConfig.user.sn,
                createTime: Date.now()
            },
            profileForm: {
                username: '',
                id:''
            },
            pwdForm: {
                oldPassword: '',
                newPassword: '',
                confirmPassword: ''
            },
            profileLoading: false,
            pwdLoading: false,
            profileRules: {
                username: [
                    { required: true, message: '请输入用户名', trigger: 'blur' },
                    { min: 2, max: 16, message: '长度在2到16个字符', trigger: 'blur' }
                ],
                email: [
                    { required: true, message: '请输入邮箱', trigger: 'blur' },
                    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
                ]
            },
            pwdRules: {
                oldPassword: [
                    { required: true, message: '请输入原密码', trigger: 'blur' }
                ],
                newPassword: [
                    { required: true, message: '请输入新密码', trigger: 'blur' },
                    { min: 6, max: 20, message: '长度在6到20个字符', trigger: 'blur' }
                ],
                confirmPassword: [
                    { required: true, message: '请再次输入密码', trigger: 'blur' },
                    { validator: validatePass, trigger: 'blur' }
                ]
            }
        };
    },
    mounted() {
    },
    methods: {
        async getAllUsers() {
            const response = await axiosInstance.get("/users/list");
            console.log(response.data)
            console.log(this.userInfo.username)
        },
        async updateProfile() {
            this.$refs.profileFormRef.validate(async valid => {
                if (!valid) return;
                this.profileLoading = true;
                try {
                    // this.getAllUsers()
                    this.profileForm.id = globalConfig.user.id;
                    const response = await axiosInstance.post('/users/updateUsername', {
                        id: this.profileForm.id,
                        name: this.profileForm.username
                    });
                    // const response = await axiosInstance.post('/users/updateUsername', this.profileForm);
                    console.log(response);
                    ElMessage.success('资料更新成功');
                    globalConfig.user.name = this.profileForm.username;
                    this.userInfo.username = globalConfig.user.name;
                    this.profileForm.username = '';
                } catch (error) {
                    ElMessage.error('更新失败');
                } finally {
                    this.profileLoading = false;
                }
            });
        },
        async updatePassword() {
            this.$refs.pwdFormRef.validate(async valid => {
                if (!valid) return;
                this.pwdLoading = true;
                try {
                    if(this.pwdForm.oldPassword == globalConfig.user.password){
                        await axiosInstance.post('/users/updatePassword', {
                            id: globalConfig.user.id,
                            newPassword: String(this.pwdForm.newPassword)
                        });
                        ElMessage.success('密码修改成功');
                        this.pwdForm = { oldPassword: '', newPassword: '', confirmPassword: '' };
                    }else {
                        ElMessage.error("密码错误");
                    }
                } catch (error) {
                    ElMessage.error(error.response?.data?.message || '修改失败');
                } finally {
                    this.pwdLoading = false;
                }
            });
        },
        handleAvatarSuccess(res) {
            this.userInfo.avatar = res.data.url;
            ElMessage.success('头像更新成功');
        },
        handleLogout() {
            localStorage.removeItem('token');
            this.$router.push('/login');
            ElMessage.success('已退出登录');
        },
        formatDate(timestamp) {
            return new Date(timestamp).toLocaleString();
        }
    }
};
</script>

<style lang="scss" scoped>
.user-center-container {
    user-select: none;
    max-width: 800px;
    margin: 20px auto;
    padding: 30px;
    background: rgba(255, 255, 255, 0.95);
    border-radius: 16px;
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
    backdrop-filter: blur(10px);
    position: relative;
    overflow: hidden;
    body {
        font-family: 'Segoe UI', system-ui, -apple-system, sans-serif;
        line-height: 1.6;
    }

    /* Element Plus 组件样式覆盖 */
    :root {
        --el-color-primary: #6a8eff;
        --el-color-success: #67c23a;
        --el-color-warning: #e6a23c;
        --el-color-danger: #ff6b6b;
        --el-border-radius-base: 8px;
    }
    &::before {
        content: '';
        position: absolute;
        top: -50%;
        left: -50%;
        width: 200%;
        height: 200%;
        background: linear-gradient(45deg, #f3f9ff 0%, #f8f5ff 100%);
        z-index: -1;
    }

    .header {
        text-align: center;
        margin-bottom: 40px;
        position: relative;

        .title {
            font-size: 2.2rem;
            color: #2c3e50;
            font-weight: 600;
            letter-spacing: 1px;
            position: relative;
            display: inline-block;

            &::after {
                content: '';
                position: absolute;
                bottom: -10px;
                left: 50%;
                transform: translateX(-50%);
                width: 60px;
                height: 3px;
                background: linear-gradient(90deg, #6a8eff, #8d6aff);
                border-radius: 2px;
            }
        }
    }

    .profile-section {
        margin-bottom: 30px;
        padding: 25px;
        background: rgba(255, 255, 255, 0.9);
        border-radius: 12px;
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
        border: 1px solid rgba(255, 255, 255, 0.3);

        .user-info {
            p {
                margin: 12px 0;
                font-size: 1rem;
                color: #5e6d82;
                display: flex;
                align-items: center;

                &::before {
                    content: '•';
                    color: #6a8eff;
                    margin-right: 10px;
                    font-size: 1.2em;
                }
            }
        }
    }

    :deep(.el-tabs) {
        .el-tabs__header {
            margin: 0 0 25px;

            .el-tabs__nav-wrap::after {
                background-color: rgba(220, 223, 230, 0.3);
            }

            .el-tabs__item {
                font-size: 1rem;
                padding: 0 25px;
                height: 50px;
                transition: all 0.3s ease;

                &:hover {
                    color: #6a8eff;
                }

                &.is-active {
                    color: #6a8eff;
                    font-weight: 500;
                }
            }

            .el-tabs__active-bar {
                background-color: #6a8eff;
                height: 3px;
                border-radius: 2px;
            }
        }
    }

    .el-form {
        padding: 20px;

        :deep(.el-form-item) {
            margin-bottom: 25px;

            .el-form-item__label {
                color: #5e6d82;
                font-weight: 500;
                letter-spacing: 0.5px;
            }

            .el-input {
                .el-input__wrapper {
                    border-radius: 8px;
                    transition: all 0.3s ease;
                    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);

                    &:hover {
                        box-shadow: 0 2px 10px rgba(106, 142, 255, 0.2);
                    }
                }
            }
        }

        .el-button {
            width: 200px;
            border-radius: 8px;
            font-weight: 500;
            transition: all 0.3s ease;
            letter-spacing: 0.5px;

            &:hover {
                transform: translateY(-2px);
                box-shadow: 0 4px 12px rgba(106, 142, 255, 0.3);
            }
        }
    }

    .logout-section {
        margin-top: 40px;
        text-align: center;

        .el-button {
            width: 180px;
            border-radius: 8px;
            transition: all 0.3s ease;

            &:hover {
                transform: translateY(-2px);
                box-shadow: 0 4px 12px rgba(255, 90, 90, 0.3);
            }
        }
    }
}
/* 全局字体优化 */

</style>
