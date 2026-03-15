<template>
    <div class="loginbody">
        <!-- 星空画布 -->
        <canvas class="starry-background"></canvas>

        <!-- 登录容器 -->
        <div class="login-container">
            <!-- 猫头鹰动画 -->
            <div class="owl" id="owl">
                <div class="hand"></div>
                <div class="hand hand-r"></div>
                <div class="arms">
                    <div class="arm"></div>
                    <div class="arm arm-r"></div>
                </div>
            </div>

            <!-- 登录表单 -->
            <div class="logindata">
                <div class="logintext">
                    <h2 id="h2">连接数据 <br> 洞察每个家的价值</h2>
                </div>
                <div class="formdata">
                    <el-form>
                        <el-form-item>
                            <el-input
                                v-model="form.sn"
                                clearable
                                placeholder="请输入账号"
                            ></el-input>
                        </el-form-item>
                        <el-form-item>
                            <el-input
                                autocomplete="new-password"
                                v-model="passwordBuffer"
                                clearable
                                placeholder="请输入密码"
                                show-password
                                @focus="handlePasswordFocus"
                                @blur="handlePasswordBlur"
                            ></el-input>
                        </el-form-item>
                    </el-form>
                </div>
                <div class="tool">
                    <div>
                        <el-checkbox v-model="remember">记住密码</el-checkbox>
                    </div>
                    <div>
                        <span class="forgot-password" @click="forgetPassword">忘记密码？</span>
                    </div>
                </div>
                <div class="buttons">
                    <el-button type="primary" @click="login">登录</el-button>
                    <el-button class="register" @click="showRegisterModal = true">注册</el-button>
                </div>
            </div>
        </div>

        <!-- 注册框 -->
        <div v-if="showRegisterModal" class="modal">
            <div class="modal-content">
                <h2>注册</h2>
                <form @submit.prevent="register" class="form">
                    <div class="form-group">
                        <label for="name">姓名:</label>
                        <input type="text" v-model="registerForm.name" id="name" required>
                    </div>
                    <div class="form-group">
                        <label for="sn">SN:</label>
                        <input type="text" v-model="registerForm.sn" id="sn" required>
                    </div>
                    <div class="form-group">
                        <label for="password">密码:</label>
                        <input type="password" v-model="registerForm.password" id="password" required>
                    </div>
                    <div class="form-buttons">
                        <button type="submit" class="btn btn-primary">提交</button>
                        <button type="button" class="btn btn-secondary" @click="showRegisterModal = false">取消</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</template>
<script>
import { globalConfig } from "@/config/config";
import axiosInstance from "@/utils/request";
import { mapGetters } from "vuex";

export default {
    name: 'login',
    data() {
        return {
            user: {
                id: '',
                name: '',
                password: '',
                role: 0,
                sn: ''
            },
            form: {
                sn: '',
                password: ''
            },
            registerForm: {
                sn: '',
                name: '',
                password: ''
            },
            showRegisterModal: false,
            remember: false,
            isStorageUser: false,
            passwordBuffer: ''
        };
    },
    mounted() {
        this.init();
        this.setupStarryBackground();
    },
    computed: {
        ...mapGetters(['userStorage'])
    },
    methods: {
        saveConfig() {
            globalConfig.user = this.user;
        },
        async init() {
            await this.$store.dispatch('initializeUser');
            if (this.userStorage != null) {
                this.remember = true;
                this.form.sn = this.userStorage.sn;
                this.passwordBuffer = this.userStorage.password;
                this.form.password = '•'.repeat(this.userStorage.password.length);
                this.isStorageUser = true;
            }
        },
        async login() {
            let num = 0;
            try {
                let tmp = {
                    sn: this.form.sn,
                    password: this.passwordBuffer
                };
                const response = await axiosInstance.post("/users/login", tmp);
                console.log(`response = ${response.data}`);
                if (response.status == 200 && response.data != null && response.data != "null") {
                    num++;
                    console.log(`response.data.role = ${response.data.role}`);
                    console.log(`this.remember = ${this.remember}`);
                    this.$store.dispatch('login', { user: response.data, save: this.remember });
                    this.$message({
                        message: '登录成功',
                        type: 'success'
                    });
                    this.$router.push({ path: '/' });
                }
            } catch (e) {
                this.$message({
                    message: '登录失败',
                    type: 'error'
                });
            }
            if (num != 0) {
                const postData = {
                    sn: this.form.sn,
                    password: this.passwordBuffer
                };
                const response = await axiosInstance.post("/users/getUser", postData);
                this.user.id = response.data.user.id;
                this.user.name = response.data.user.name;
                this.user.password = response.data.user.password;
                this.user.role = response.data.user.role;
                this.user.sn = response.data.user.sn;
                this.saveConfig();
            }
        },
        async register() {
            try {
                const response = await axiosInstance.post("/users/register", this.registerForm);
                if (response.status == 201 && response.data != null && response.data.success) {
                    this.$message({
                        type: 'success',
                        message: '注册成功',
                        showClose: true
                    });
                } else {
                    this.$message({
                        type: 'error',
                        message: '注册失败',
                        showClose: true
                    });
                }
            } catch {
                this.$message({
                    type: 'error',
                    message: '注册失败',
                    showClose: true
                });
            }
            this.showRegisterModal = false;
        },
        forgetPassword() {
            this.$message({
                type: 'info',
                message: '功能尚未开发',
                showClose: true
            });
        },
        handlePasswordFocus() {
            const owl = document.getElementById("owl");
            owl.classList.add("password");
        },
        handlePasswordBlur() {
            const owl = document.getElementById("owl");
            owl.classList.remove("password");
        },
        setupStarryBackground() {
            const canvas = document.querySelector('.starry-background');
            const context = canvas.getContext('2d');
            const STAR_COLOR = '#5FB6FF';
            const STAR_SIZE = 3;
            const STAR_MIN_SCALE = 0.2;
            const OVERFLOW_THRESHOLD = 50;
            const STAR_COUNT = (window.innerWidth + window.innerHeight) / 8;

            let scale = 1;
            let width, height;
            let stars = [];
            let pointerX, pointerY;
            let velocity = { x: 0, y: 0, tx: 0, ty: 0, z: 0.002 };
            let touchInput = false;

            function generateStars() {
                for (let i = 0; i < STAR_COUNT; i++) {
                    stars.push({
                        x: 0,
                        y: 0,
                        z: STAR_MIN_SCALE + Math.random() * (1 - STAR_MIN_SCALE)
                    });
                }
            }

            function placeStar(star) {
                star.x = Math.random() * width;
                star.y = Math.random() * height;
            }

            function recycleStar(star) {
                let direction = 'z';
                let vx = Math.abs(velocity.x);
                let vy = Math.abs(velocity.y);

                if (vx > 1 || vy > 1) {
                    let axis = vx > vy ? (Math.random() < vx / (vx + vy) ? 'h' : 'v') : (Math.random() < vy / (vx + vy) ? 'v' : 'h');
                    if (axis === 'h') direction = velocity.x > 0 ? 'l' : 'r';
                    else direction = velocity.y > 0 ? 't' : 'b';
                }

                star.z = STAR_MIN_SCALE + Math.random() * (1 - STAR_MIN_SCALE);

                if (direction === 'z') {
                    star.z = 0.1;
                    star.x = Math.random() * width;
                    star.y = Math.random() * height;
                } else if (direction === 'l') {
                    star.x = -OVERFLOW_THRESHOLD;
                    star.y = height * Math.random();
                } else if (direction === 'r') {
                    star.x = width + OVERFLOW_THRESHOLD;
                    star.y = height * Math.random();
                } else if (direction === 't') {
                    star.x = width * Math.random();
                    star.y = -OVERFLOW_THRESHOLD;
                } else if (direction === 'b') {
                    star.x = width * Math.random();
                    star.y = height + OVERFLOW_THRESHOLD;
                }
            }

            function resize() {
                scale = 1;
                width = window.innerWidth;
                height = window.innerHeight;
                canvas.style.width = `${width}px`;
                canvas.style.height = `${height}px`;
                canvas.width = width * scale;
                canvas.height = height * scale;
                context.scale(scale, scale);
                stars.forEach(placeStar);
            }

            function step() {
                context.clearRect(0, 0, width, height);
                update();
                render();
                requestAnimationFrame(step);
            }

            function update() {
                velocity.tx *= 0.96;
                velocity.ty *= 0.96;
                velocity.x += (velocity.tx - velocity.x) * 0.8;
                velocity.y += (velocity.ty - velocity.y) * 0.8;

                stars.forEach((star) => {
                    star.x += velocity.x * star.z;
                    star.y += velocity.y * star.z;
                    star.x += (star.x - width / 2) * velocity.z * star.z;
                    star.y += (star.y - height / 2) * velocity.z * star.z;
                    star.z += velocity.z;

                    if (star.x < -OVERFLOW_THRESHOLD || star.x > width + OVERFLOW_THRESHOLD || star.y < -OVERFLOW_THRESHOLD || star.y > height + OVERFLOW_THRESHOLD) {
                        recycleStar(star);
                    }
                });
            }

            function render() {
                stars.forEach((star) => {
                    context.beginPath();
                    context.lineCap = 'round';
                    context.lineWidth = STAR_SIZE * star.z * scale;
                    context.globalAlpha = 0.5 + 0.5 * Math.random();
                    context.strokeStyle = STAR_COLOR;
                    context.moveTo(star.x, star.y);
                    context.lineTo(star.x + velocity.x * 2, star.y + velocity.y * 2);
                    context.stroke();
                });
            }

            function movePointer(x, y) {
                if (typeof pointerX === 'number' && typeof pointerY === 'number') {
                    let ox = x - pointerX;
                    let oy = y - pointerY;
                    velocity.tx = velocity.tx + (ox / 8) * scale * (touchInput ? 1 : -1);
                    velocity.ty = velocity.ty + (oy / 8) * scale * (touchInput ? 1 : -1);
                }
                pointerX = x;
                pointerY = y;
            }

            function onMouseMove(event) {
                touchInput = false;
                movePointer(event.clientX, event.clientY);
            }

            function onTouchMove(event) {
                if (event.target.tagName.toLowerCase() === 'canvas') {
                    event.preventDefault();
                }
                touchInput = true;
                movePointer(event.touches[0].clientX, event.touches[0].clientY);
            }

            function onMouseLeave() {
                pointerX = null;
                pointerY = null;
            }

            generateStars();
            resize();
            step();

            window.onresize = resize;
            document.addEventListener('mousemove', onMouseMove);
            document.addEventListener('touchmove', onTouchMove, { passive: false });
            document.addEventListener('mouseleave', onMouseLeave);
        }
    }
};
</script>
<style lang="less" scoped>
@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;700&display=swap');

body {
    font-family: 'Roboto', sans-serif;
}

.loginbody {
    width: 100%;
    height: 100%;
    min-width: 1000px;
    background-image: url("@/assets/images/img2.png");
    background-size: 100% 100%;
    background-position: center center;
    overflow: auto;
    background-repeat: no-repeat;
    position: fixed;
    line-height: 100%;
    padding-top: 150px;
}

.starry-background {
    position: fixed;
    top: 0;
    left: 0;
    width: 100vw;
    height: 100vh;
    z-index: -1;
    pointer-events: none;
}

.login-container {
    display: flex;
    flex-direction: column;
    align-items: center;
    position: relative;
}

.logintext {
    margin-bottom: 120px;
    line-height: 50px;
    text-align: center;
    font-size: 30px;
    font-weight: bolder;
    color: white;
    text-shadow: 2px 2px 4px #000000;
}

.logindata {
    width: 400px;
    height: 300px;
    margin-top: 20px;
}

.tool {
    display: flex;
    justify-content: space-between;
    color: #606266;
}

.modal {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.5);
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 1000;
}

.modal-content {
    background: white;
    padding: 20px;
    border-radius: 10px;
    width: 300px;
    box-shadow: 0 4px 10px rgba(0, 0, 0, 0.2);
    text-align: center;
    animation: fadeIn 0.3s ease-in-out;
}

.modal-content h2 {
    margin-bottom: 20px;
    color: #333;
    font-weight: 700;
}

.form-group {
    margin-bottom: 15px;
    text-align: left;
}

.form-group label {
    display: block;
    margin-bottom: 5px;
    font-weight: 700;
    color: #666;
}

.form-group input {
    width: 100%;
    padding: 10px;
    border: 1px solid #ccc;
    border-radius: 4px;
    box-sizing: border-box;
}

.form-buttons {
    display: flex;
    justify-content: space-between;
}

.btn {
    padding: 10px 15px;
    border: none;
    border-radius: 4px;
    cursor: pointer;
    font-size: 14px;
    color: white;
    font-weight: 700;
}

.btn-primary {
    background-color: #4CAF50;
}

.btn-secondary {
    background-color: #f44336;
}

.owl {
    width: 211px;
    height: 108px;
    background: url("../assets/images/owllogin.png") no-repeat;
    position: absolute;
    top: 140px;
    left: 50%;
    transform: translateX(-50%);
}

.owl .hand {
    width: 34px;
    height: 34px;
    border-radius: 40px;
    background-color: #472d20;
    position: absolute;
    left: 12px;
    bottom: -8px;
    transform: scaleY(0.6);
    transition: 0.3s ease-out;
}

.owl .hand.hand-r {
    left: 170px;
}

.owl.password .hand {
    transform: translateX(42px) translateY(-15px) scale(0.7);
}

.owl.password .hand.hand-r {
    transform: translateX(-42px) translateY(-15px) scale(0.7);
}

.owl .arms {
    position: absolute;
    top: 58px;
    width: 100%;
    height: 41px;
    overflow: hidden;
}

.owl .arms .arm {
    width: 40px;
    height: 65px;
    position: absolute;
    left: 20px;
    top: 40px;
    background: url("../assets/images/owlloginarm.png") no-repeat;
    transform: rotate(-20deg);
    transition: 0.3s ease-out;
}

.owl .arms .arm.arm-r {
    transform: rotate(20deg) scaleX(-1);
    left: 158px;
}

.owl.password .arms .arm {
    transform: translateY(-40px) translateX(40px);
}

.owl.password .arms .arm.arm-r {
    transform: translateY(-40px) translateX(-40px) scaleX(-1);
}

@keyframes fadeIn {
    from {
        opacity: 0;
        transform: translateY(-20px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}
</style>
