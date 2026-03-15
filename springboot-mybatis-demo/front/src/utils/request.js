import axios from "axios";

const URL = "http://localhost:9998"

const instance = axios.create({
    baseURL: URL, // 接口的基础 URL
    timeout: 5000, // 请求超时时间
});

// // 通用的 GET 请求函数
// const getWithParams1 = async (endpoint, params = {}) => {
//     try {
//         // 构建查询字符串
//         // const queryString = new URLSearchParams(params).toString();
//         // const url = `${URL}${endpoint}?${queryString}`; // 组合成完整的 URL
//         const url = `${URL}/image22?param1=0&param2=0`; // 组合成完整的 URL
//         console.log(`请求的 URL: ${url}`); // 打印构建的 URL
//
//         const response = await axios.get(url); // 直接使用 axios 发送请求
//         return response.data; // 返回响应数据
//     } catch (error) {
//         console.error('Error:', error);
//         throw error; // 抛出错误以便调用者处理
//     }
// };

// 添加拦截器（可选）
instance.interceptors.response.use(
    (response) => response,
    (error) => {
        console.error("Error in Axios response:", error);
        return Promise.reject(error);
    }
);

export default instance;
