<template>
    <div>
        <NavBar />
        <el-container >
            <el-main>
                <el-card shadow="hover" class="mt-4">
                    <div class="flex justify-between items-center">
                        <h2 class="text-xl font-bold">房价预测</h2>
                    </div>
                </el-card>

                <el-card shadow="hover" class="mb-4" style="max-width: 600px; margin: 0 auto;">
                    <el-form :model="formData" label-width="80px">
                        <el-row gutter={20}>
                            <el-col :span="12">
                                <el-form-item label="省份">
                                    <el-select v-model="formData.province" placeholder="请选择省份" class="select-box" @change="fetchCities">
                                        <el-option v-for="province in provinces" :key="province" :label="province" :value="province" />
                                    </el-select>
                                </el-form-item>
                            </el-col>
                            <el-col :span="12">
                                <el-form-item label="地区">
                                    <el-select v-model="formData.city" placeholder="请选择地区" class="select-box">
                                        <el-option v-for="city in cities" :key="city" :label="city" :value="city" />
                                    </el-select>
                                </el-form-item>
                            </el-col>
                        </el-row>

                        <!-- 具体地址输入框 -->
                        <el-form-item label="具体地址">
                            <el-input v-model="formData.specificAddress" placeholder="请输入具体地址" class="input-box" />
                        </el-form-item>

                        <el-form-item label="面积">
                            <el-input v-model="formData.area" placeholder="请输入面积" class="input-box" />
                        </el-form-item>

                        <!-- 总楼层 -->
                        <el-form-item label="总楼层">
                            <el-select v-model="formData.floor" placeholder="请选择总楼层" class="select-box">
                                <el-option v-for="floor in Array.from({ length: 100 }, (_, i) => i + 1)" :key="floor" :label="floor.toString()" :value="floor.toString()" />
                            </el-select>
                        </el-form-item>

                        <!-- 所在楼层 -->
                        <el-form-item label="所在楼层">
                            <el-select v-model="formData.floorType" placeholder="请选择所在楼层" class="select-box">
                                <el-option v-for="type in floorTypes" :key="type.value" :label="type.label" :value="type.value" />
                            </el-select>
                        </el-form-item>

                        <el-form-item label="朝向">
                            <el-select v-model="formData.towards" placeholder="请选择朝向" class="select-box">
                                <el-option v-for="orientation in orientations" :key="orientation" :label="orientation" :value="orientation" />
                            </el-select>
                        </el-form-item>

                        <el-form-item label="建筑结构">
                            <el-select v-model="formData.type1" placeholder="请选择建筑结构" class="select-box">
                                <el-option v-for="structure in structures" :key="structure" :label="structure" :value="structure" />
                            </el-select>
                        </el-form-item>

                        <el-form-item label="别墅结构">
                            <el-select v-model="formData.type2" placeholder="请选择别墅结构" class="select-box">
                                <el-option v-for="villaType in villaTypes" :key="villaType" :label="villaType" :value="villaType" />
                            </el-select>
                        </el-form-item>

                        <el-form-item label="装修">
                            <el-select v-model="formData.fitment" placeholder="请选择装修" class="select-box">
                                <el-option v-for="decoration in decorations" :key="decoration" :label="decoration" :value="decoration" />
                            </el-select>
                        </el-form-item>

                        <el-form-item label="厅数/室数">
                            <el-row gutter={20}>
                                <el-col :span="12">
                                    <el-input v-model="formData.hall" placeholder="厅数" />
                                </el-col>
                                <el-col :span="12">
                                    <el-input v-model="formData.room" placeholder="室数" />
                                </el-col>
                            </el-row>
                        </el-form-item>

                        <el-form-item>
                            <el-button type="primary" @click="predictPrice">预测房价</el-button>
                        </el-form-item>
                    </el-form>
                </el-card>
            </el-main>
        </el-container>
        <!-- Prediction Dialog -->
        <el-dialog class="el-dialog"
                   title="预测结果"
                   v-model="predictionDialogVisible"
                   top="32vh"
                   width="30%"
                   height="400px">
            <div class="prediction-content">
                <div class="text-center prediction-item">
                    <span>机械学习预测结果:</span>
                    <span v-if="!predictLoading1">{{ predictedPrice1 }} 万元</span>
                    <div v-if="predictLoading1" class="loading-container">
                        <img src="@/assets/images/loading.gif" alt="Loading..." />
                    </div>
                </div>
                <div class="text-center prediction-item">
                    <span>深度学习预测结果:</span>
                    <span v-if="!predictLoading5">{{ predictedPrice2 }} 万元</span>
                    <div v-if="predictLoading5" class="loading-container">
                        <img src="@/assets/images/loading.gif" alt="Loading..." />
                    </div>
                </div>
                <div class="text-center prediction-item">
                    <span>gemini-2.0预测结果:</span>
                    <span v-if="!predictLoading2">{{ ai_predict1 }} 万元</span>
                    <div v-if="predictLoading2" class="loading-container">
                        <img src="@/assets/images/loading.gif" alt="Loading..." />
                    </div>
                </div>
                <div class="text-center prediction-item">
                    <span>deepseek-v3预测结果:</span>
                    <span v-if="!predictLoading3">{{ ai_predict2 }} 万元</span>
                    <div v-if="predictLoading3" class="loading-container">
                        <img src="@/assets/images/loading.gif" alt="Loading..." />
                    </div>
                </div>
                <div class="text-center prediction-item">
                    <span>gpt-4o预测结果:</span>
                    <span v-if="!predictLoading4">{{ ai_predict3 }} 万元</span>
                    <div v-if="predictLoading4" class="loading-container">
                        <img src="@/assets/images/loading.gif" alt="Loading..." />
                    </div>
                </div>
            </div>
            <span slot="footer" class="dialog-footer">
                <el-button type="primary" @click="predictionDialogVisible = false">关闭</el-button>
            </span>
        </el-dialog>
    </div>
</template>

<script>
import NavBar from "@/components/NavBar.vue";
import axios from "axios";

export default {
    name: "PricePrediction",
    components: { NavBar },
    data() {
        return {
            predictLoading1: false,
            predictLoading2: false,
            predictLoading3: false,
            predictLoading4: false,
            predictLoading5: false,
            formData: {
                province: '',
                city: '',
                specificAddress: '', // 具体地址
                area: '',
                floor: '10', // 总楼层
                floorType: '低层', // 所在楼层类型（低、中、高）
                towards: '东',
                type1: '其他',
                type2: '无', // 别墅结构
                fitment: '其他',
                hall: '2',
                room: '3'
            },
            ai_typelist:[
                'gemini-2.0-flash-exp','deepseek-v3','gpt-4o'
            ],
            provinces: [],
            cities: [],
            floorTypes: [
                { value: '低层', label: '低' },
                { value: '中层', label: '中' },
                { value: '高层', label: '高' },
                { value: '下叠', label: '下叠' },
                { value: '上叠', label: '上叠' },
                { value: '顶层', label: '顶层' },
                { value: '地下室', label: '地下室' }
            ], // 所在楼层选项
            orientations: ["东", "西", "南", "北", "东南", "西南", "南北", "其他"],
            structures: ["塔楼", "板楼", "平房", "板塔结合", "其他"],
            villaTypes: ["联排别墅", "双拼别墅", "叠拼别墅", "独栋别墅", "无"],
            decorations: ["精装", "毛坯", "简装", "其他"],
            predictedPrice1: null,
            predictedPrice2: null,
            ai_predict1: null,
            ai_predict2: null,
            ai_predict3: null,
            predictionDialogVisible: false,
            closeable:false
        };
    },
    mounted() {
        this.fetchProvinces();
    },
    methods: {
        // 获取所有省份
        fetchProvinces() {
            axios.get("http://localhost:9998/api/regions").then(response => {
                this.provinces = [...new Set(response.data.map(region => region.province))];
            }).catch(error => {
                console.error("获取省份失败:", error);
            });
        },

        // 根据选中的省份获取对应地区
        fetchCities() {
            axios.get("http://localhost:9998/api/regions").then(response => {
                const regions = response.data;
                this.cities = regions.filter(region => region.province === this.formData.province)
                    .map(region => region.district);
            }).catch(error => {
                console.error("获取地区失败:", error);
            });
        },
        // 预测房价的方法
        predictPrice() {
            // 检查所有字段是否已填写
            const requiredFields = ['province', 'city', 'specificAddress', 'area', 'floor', 'floorType', 'towards', 'type1', 'type2', 'fitment', 'hall', 'room'];
            const missingFields = requiredFields.filter(field => !this.formData[field]);

            if (missingFields.length > 0) {
                this.$message.error('请填写所有选项');
                return;
            }

            // 构造楼层信息字符串
            const floor_type = `${this.formData.floorType}（共${this.formData.floor}层）`;
            const payload = {
                ...this.formData,
                floor_type // 将楼层信息传递给后端
            };
            const ai1 = {
                ...this.formData,
                ai_type: this.ai_typelist[0]
            };
            const ai2 = {
                ...this.formData,
                ai_type: this.ai_typelist[1]
            };
            const ai3 = {
                ...this.formData,
                ai_type: this.ai_typelist[2]
            };
            const moudle1 = {
                moudle:"machine",
                area:this.formData.area
            };
            const moudle2 = {
                moudle:"deep",
                area:this.formData.area
            };
            this.predictLoading1 = true;
            this.predictLoading2 = true;
            this.predictLoading3 = true;
            this.predictLoading4 = true;
            this.predictLoading5 = true;
            this.closeable = false;

            // 定义多个请求
            const request1 = axios.post("http://localhost:9998/api/predict-price", payload);
            const request2 = axios.post("http://localhost:9998/api/ai_predict", ai1);
            const request3 = axios.post("http://localhost:9998/api/ai_predict", ai2);
            const request4 = axios.post("http://localhost:9998/api/ai_predict", ai3);

            let num = 0;
            this.predictedPrice1 = 0;
            this.predictedPrice2 = 0;
            this.ai_predict1 = 0;
            this.ai_predict2 = 0;
            this.ai_predict3 = 0;
            this.predictionDialogVisible = true; // 显示预测结果对话框

            request1
                .then(response => {
                    const request5 = axios.post("http://localhost:9998/api/predict", moudle1);
                    request5
                        .then(response => {
                            this.predictedPrice1 = response.data; // 假设第二个请求是AI预测
                        })
                        .catch(error => {
                            console.error("第二个请求失败:", error);
                        })
                        .finally(() => {
                            this.predictLoading1 = false;
                        });
                    setTimeout(()=>{
                        const request6 = axios.post("http://localhost:9998/api/predict", moudle2);
                        request6
                            .then(response => {
                                this.predictedPrice2 = response.data; // 假设第二个请求是AI预测
                            })
                            .catch(error => {
                                console.error("第二个请求失败:", error);
                            })
                            .finally(() => {
                                this.predictLoading5 = false;
                            });
                    },500)
                })
                .catch(error => {
                    console.error("第一个请求失败:", error);
                })
                .finally(() => {
                    num++;
                    if (num === 4) {
                        this.closeable = true;
                    }
                });
            setTimeout(()=>{
                request2
                    .then(response => {
                        this.ai_predict1 = response.data; // 假设第二个请求是AI预测
                    })
                    .catch(error => {
                        console.error("第二个请求失败:", error);
                    })
                    .finally(() => {
                        this.predictLoading2 = false;
                        num++;
                        if (num === 4) {
                            this.closeable = true;
                        }
                    });
            },500)
            setTimeout(()=>{
                request3
                    .then(response => {
                        this.ai_predict2 = response.data; // 假设第三个请求是AI预测
                    })
                    .catch(error => {
                        console.error("第三个请求失败:", error);
                    })
                    .finally(() => {
                        this.predictLoading3 = false;
                        num++;
                        if (num === 4) {
                            this.closeable = true;
                        }
                    });
            },1000)
            setTimeout(()=>{
                request4
                    .then(response => {
                        this.ai_predict3 = response.data; // 假设第四个请求是AI预测
                    })
                    .catch(error => {
                        console.error("第四个请求失败:", error);
                    })
                    .finally(() => {
                        this.predictLoading4 = false;
                        num++;
                        if (num === 4) {
                            this.closeable = true;
                        }
                    });
            },1500)
        }
    }
};
</script>

<style scoped>
.select-box { width: 100%; }
.el-card { margin-top: 20px; border-radius: 8px; padding: 20px; }
.el-form-item { margin-bottom: 20px; }
.prediction-item {
    display: flex;
    align-items: center;
    justify-content: center;
}

.loading-container {
    margin-left: 10px; /* 调整图片与文字之间的间距 */
}

.loading-container img {
    position: relative;
    width: 50px; /* Adjust size as needed */
    height: 30px; /* Adjust size as needed */
}

.prediction-content {
    text-align: center;
}
.text-center{
    font-family: Arial,serif;
    font-size: 17px
}
</style>
