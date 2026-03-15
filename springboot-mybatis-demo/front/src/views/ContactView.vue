<template>
  <div class="form-container">
    <div class="close-button" @click="goBack">
      <el-icon>
        <Close />
      </el-icon>
    </div>
    <h2 class="form-title">提交表单</h2>
    <el-form :model="formData" :rules="rules" ref="formRef" label-width="80px">
      <el-form-item label="姓名" prop="name">
        <el-input
            v-model="formData.name"
            placeholder="请输入您的姓名"
            clearable
        ></el-input>
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input
            v-model="formData.email"
            placeholder="请输入您的邮箱"
            clearable
        ></el-input>
      </el-form-item>
      <el-form-item label="留言" prop="suggestion">
        <el-input
            v-model="formData.suggestion"
            type="textarea"
            placeholder="请输入留言内容"
            rows="4"
            clearable
        ></el-input>
      </el-form-item>
      <el-form-item>
        <el-button
            type="primary"
            :loading="isSubmitting"
            @click="handleSubmit"
            class="form-submit"
        >
          提交
        </el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
import axios from "axios";
import { Close } from "@element-plus/icons-vue";

export default {
  components: {
    Close,
  },
  data() {
    return {
      formData: {
        name: "",
        email: "",
        suggestion: "",
      },
      isSubmitting: false, // 提交状态
      rules: {
        name: [
          { required: true, message: "请输入姓名", trigger: "blur" },
          { min: 2, max: 20, message: "姓名长度在2到20个字符之间", trigger: "blur" },
        ],
        email: [
          { required: true, message: "请输入邮箱", trigger: "blur" },
          { type: "email", message: "请输入正确的邮箱格式", trigger: "blur" },
        ],
        suggestion: [
          { required: true, message: "请输入留言内容", trigger: "blur" },
          { min: 5, message: "留言内容至少需要5个字符", trigger: "blur" },
        ],
      },
    };
  },
  methods: {
    async handleSubmit() {
      this.$refs.formRef.validate(async (valid) => {
        if (!valid) return; // 表单验证不通过
        if (this.isSubmitting) return; // 如果正在提交，则不再执行
        this.isSubmitting = true; // 设置为正在提交状态
        try {
          const response = await axios.post(
              "http://localhost:9998/users/upload",
              this.formData
          );
          if (response.status === 200 && response.data.success) {
            this.$message({
              message: "提交成功",
              type: "success",
            });
            setTimeout(() => {
              this.$router.go(-1);
            }, 2000);
          }
        } catch (error) {
          this.$message({
            message: "提交失败",
            type: "error",
          });
        } finally {
          setTimeout(() => {
            this.isSubmitting = false; // 2秒后恢复提交状态
          }, 2000);
        }
      });
    },
    goBack() {
      // 后退到上一页
      this.$router.go(-1);

      // 禁用浏览器的前进按钮（通过监听前进事件）
      window.history.pushState(null, "", window.location.href);

      // 监听浏览器“前进”行为，阻止跳转
      window.addEventListener("popstate", () => {
        window.history.pushState(null, "", window.location.href);
      });
    },
  },
};
</script>

<style scoped>
.form-container {
  max-width: 500px;
  margin: 10vw auto;
  padding: 32px;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  position: relative;
}

.close-button {
  position: absolute;
  top: 20px;
  left: 20px;
  cursor: pointer;
  color: #888;
}

.close-button:hover {
  color: #555;
}

.form-title {
  text-align: center;
  font-size: 28px;
  color: #333;
  font-weight: bold;
  margin-bottom: 20px;
}

.form-submit {
  width: 100%;
}
</style>
