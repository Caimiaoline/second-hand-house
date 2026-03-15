<template>
    <NavBar />
    <div class="container">
        <div class="main-content">
            <!-- 地图和搜索结果表格 -->
            <div class="map-and-table-container">
                <div class="map-container">
                    <button v-if="currentLevel !== 'china'" @click="handleBack" class="back-button">返回全国地图</button>
                    <v-chart :option="mapOption" class="map-chart" @click="handleMapClick" />
                </div>
                <!-- 搜索结果表格 -->
                <div v-if="searchResults.length > 0" class="table-container">
                    <el-card shadow="hover" class="mb-4">
                        <div class="text-center text-lg mb-4 font-semibold">搜索结果</div>
                        <el-table :data="getCurrentPageData()" style="width: 100%">
                            <el-table-column prop="position" label="具体位置" width="180"></el-table-column>
                            <el-table-column prop="price" label="价格/万" width="180"></el-table-column>
                            <el-table-column prop="region" label="区域"></el-table-column>
                        </el-table>
                    </el-card>
                    <!-- 分页组件 -->
                    <div class="pagination-container">
                        <el-pagination
                            v-model:currentPage="currentPage"
                            v-model:pageSize="pageSize"
                            :page-sizes="pageSizes"
                            :total="total"
                            layout="total, sizes, prev, pager, next, jumper"
                            @size-change="handleSizeChange"
                            @current-change="handleCurrentChange"
                        ></el-pagination>
                    </div>
                </div>
            </div>

            <!-- 右侧内容（筛选区域和图表） -->
            <div class="right-container">
                <el-card shadow="hover" class="mb-4">
                    <div class="text-center text-lg mb-4 font-semibold">房产数据图表</div>
                    <div>
                        <!-- 城市选择区域 -->
                        <el-form-item label="选择城市">
                            <el-select
                                v-model="selectedPdid"
                                placeholder="请选择城市"
                                @change="fetchData"
                                suffix-icon="el-icon-info"
                                class="select-short"
                            >
                                <el-option
                                    v-for="item in pdidOptions"
                                    :key="item.value"
                                    :label="item.label"
                                    :value="item.value"
                                ></el-option>
                            </el-select>
                        </el-form-item>
                    </div>
                    <!-- 搜索框 -->
                    <el-input
                        v-model="searchQuery"
                        placeholder="搜索城市不同区域"
                        class="search-input"
                    ></el-input>
                    <button @click="handleSearch" class="search-button">搜索</button> <!-- 搜索按钮 -->
                    <button @click="exportData" class="export-button">导出数据</button>
                </el-card>

                <!-- 图表容器 -->
                <div class="chart-container">
                    <div id="chart-pie" class="chart-item">不同区域占比</div>
                    <div id="chart-line" class="chart-item">不同区域数量折线图</div>
                    <div id="chart-bar-price" class="chart-item">不同区域均价格柱状图</div>
                </div>
            </div>
        </div>
    </div>
</template>
<script setup>
import {ref, computed, onMounted, nextTick} from "vue";
import * as echarts from "echarts";
import VChart from "vue-echarts";
import ChinaGeoJson from "@/assets/china.json";
import axios from "axios";
import NavBar from "@/components/NavBar.vue";
import { ElMessageBox, ElMessage } from "element-plus";

const exportData = () => {
    ElMessageBox.confirm("确定要导出当前搜索结果吗？", "导出数据", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
    }).then(() => {
        // 示例：导出为 CSV
        const csvContent = "data:text/csv;charset=utf-8," +
            searchResults.value.map(row => Object.values(row).join(",")).join("\n");
        const encodedUri = encodeURI(csvContent);
        const link = document.createElement("a");
        link.setAttribute("href", encodedUri);
        link.setAttribute("download", "searchResults.csv");
        document.body.appendChild(link);
        link.click();
        ElMessage.success("数据导出成功！");
    }).catch(() => {
        ElMessage.info("已取消导出操作");
    });
};
const searchResults = ref([]); // 存储搜索结果
const isSearchResultVisible = ref(false); // 控制搜索结果是否显示

const mapOption = ref();
const currentLevel = ref("china");
const geoJson = {
    china: ChinaGeoJson,
    province: null,
};
const houses = ref([]); // 存储从后端获取的房产数据
const pdidOptions = ref([]);
const selectedPdid = ref(1); // 默认 pdid 为 1
const searchQuery = ref(""); // 搜索关键词
const isDataVisible = ref(false); // 控制数据是否显示
// 处理每页显示条数变化
const handleSizeChange = (newSize) => {
    pageSize.value = newSize;
};

// 处理页码变化
const handleCurrentChange = (newPage) => {
    currentPage.value = newPage;
};
const currentPage = ref(1); // 当前页码
const pageSize = ref(10); // 每页显示条数
const total = ref(0); // 总数据条数
const pageSizes = [10, 20, 50, 100]; // 可选的每页显示条数

// 计算当前页的数据
const getCurrentPageData = () => {
    const start = (currentPage.value - 1) * pageSize.value;
    const end = start + pageSize.value;
    return searchResults.value.slice(start, end);
};

// 更新总数据条数
const updateTotal = () => {
    total.value = searchResults.value.length;
};

// 搜索按钮的点击事件
// 搜索结果数据（通过计算属性实现模糊搜索）
const filteredHouses = computed(() => {
    if (!searchQuery.value) return houses.value.map(house => ({
        ...house,
        region: house.position.split('-')[1] || '' // 提取“-”后面的内容
    }));
    return houses.value
        .filter(house => house.position.toLowerCase().includes(searchQuery.value.toLowerCase()))
        .map(house => ({
            ...house,
            region: house.position.split('-')[1] || '' // 提取“-”后面的内容
        }));
});
// 搜索逻辑函数
const filterHouses = () => {
    if (!searchQuery.value) {
        return houses.value.map(house => ({
            ...house,
            region: house.position.split('-')[1] || '' // 提取“-”后面的内容
        }));
    }
    return houses.value
        .filter(house => house.position.toLowerCase().includes(searchQuery.value.toLowerCase()))
        .map(house => ({
            ...house,
            region: house.position.split('-')[1] || '' // 提取“-”后面的内容
        }));
};

// 搜索按钮的点击事件
const handleSearch = () => {
    searchResults.value = filterHouses();
    isSearchResultVisible.value = true;// 点击搜索按钮后显示搜索结果// 更新搜索结果
    currentPage.value = 1; // 搜索后重置到第一页
    updateTotal(); // 更新总数据条数
};

// 手动搜索
const searchData = () => {
    debounceSearch(); // 手动触发搜索
};

const debounceSearch = () => {
    clearTimeout(window.debounceTimeout);
    window.debounceTimeout = setTimeout(() => {
        searchQuery.value = searchQuery.value; // 触发计算属性重新计算
    }, 300); // 300ms 内无输入则执行搜索[^8^]
};

const levelConfig = {
    china: {
        nextLevel: "province",
        jsonPath: "province", // 省份地图数据存放路径
    },
    province: {
        nextLevel: "city",
        jsonPath: "city", // 城市地图数据存放路径（可扩展）
    },
};
// 设置地图配置
const setMapOption = (mapData, mapName = "china") => {
    mapOption.value = {
        series: [
            {
                type: "map",
                map: mapName,
                roam: false, // 禁用缩放和平移
                label: {
                    show: false, // 地图上不显示文字
                },
                tooltip: {
                    trigger: "item", // 鼠标悬停时触发
                    formatter: function (params) {
                        // 自定义提示框内容
                        return `<div style="text-align: center;">
                        <strong>${params.name}</strong>
                    </div>`;
                    },
                },
                data: mapData,
            },
        ],
    };
};

// 动态加载地图数据
const loadMapData = async (mapName, fileName) => {
    try {
        const response = await axios.get(`/province/${fileName}.json`);
        const newGeoJson = response.data;
        geoJson[mapName] = newGeoJson;
        echarts.registerMap(mapName, newGeoJson);
        setMapOption([], mapName);
        handleSearch();// 更新地图数据
    } catch (error) {
        console.error(`地图数据加载失败：${fileName}.json`, error);
    }
};

// 地图点击事件处理
const handleMapClick = (event) => {
    const currentConfig = levelConfig[currentLevel.value];
    if (currentConfig) {
        let clickedName = event.name;

        if (currentLevel.value === "china") {
            // 点击省份
            const provinceMap = {
                "北京": "beijing",
                "天津": "tianjin",
                "上海": "shanghai",
                "重庆": "chongqing",
                "河北": "hebei",
                "山西": "shanxi",
                "辽宁": "liaoning",
                "吉林": "jilin",
                "黑龙江": "heilongjiang",
                "江苏": "jiangsu",
                "浙江": "zhejiang",
                "安徽": "anhui",
                "福建": "fujian",
                "江西": "jiangxi",
                "山东": "shandong",
                "河南": "henan",
                "湖北": "hubei",
                "湖南": "hunan",
                "广东": "guangdong",
                "海南": "hainan",
                "四川": "sichuan",
                "贵州": "guizhou",
                "云南": "yunnan",
                "陕西": "shanxi1",
                "甘肃": "gansu",
                "青海": "qinghai",
                "台湾": "taiwan",
                "内蒙古": "neimenggu",
                "广西": "guangxi",
                "宁夏": "ningxia",
                "新疆": "xinjiang",
                "西藏": "xizang",
                "香港": "xianggang",
                "澳门": "aomen"
            };

            const isMunicipality = ["北京", "天津", "上海", "重庆"].includes(clickedName);
            handleSearch();
            if (isMunicipality) {
                updateSelectedPdid(clickedName);
            } else {
                currentLevel.value = currentConfig.nextLevel;
                const fileName = provinceMap[clickedName] || clickedName.toLowerCase().replace(/[^a-z0-9]/g, "");
                loadMapData(clickedName, fileName);
            }
        } else if (currentLevel.value === "province") {
            // 点击城市
            clickedName = clickedName.replace("市", "");
            handleSearch();
            updateSelectedPdid(clickedName);
        }
    }
};

const updateSelectedPdid = (name) => {
    const pdidItem = pdidOptions.value.find(item => item.label.includes(name));
    if (pdidItem) {
        selectedPdid.value = pdidItem.value;
        fetchData();
        showSuccessMessage(name);
    } else {
        console.warn(`未找到对应 pdid 的名称：${name}`);
        showNoDataMessage(name);
    }
};

const showNoDataMessage = (name) => {
    ElMessage({
        message: `该城市目前没有数据`,
        type: "warning",
        duration: 2000,
    });
};

const handleBack = () => {
    currentLevel.value = "china";
    echarts.registerMap("china", geoJson.china);
    setMapOption([], "china");
};

const showSuccessMessage = (name) => {
    ElMessage({
        message: `数据更新成功：${name}`,
        type: "success",
        duration: 2000,
    });
};

// 初始化全国地图
onMounted(async () => {
    nextTick(() => {
        echarts.registerMap("china", geoJson.china);
        setMapOption([], "china");
    });
    await fetchPdidOptions();
    await fetchData();
    handleSearch(); // 页面加载时自动触发搜索
});

// 加载可供选择的 pdid 数据
const fetchPdidOptions = async () => {
    try {
        const response = await axios.get("http://localhost:9998/pd/options");
        pdidOptions.value = response.data.map(item => ({
            value: item.pdid,
            label: `${item.province} - ${item.district}`,
        }));
        if (!selectedPdid.value && pdidOptions.value.length > 0) {
            selectedPdid.value = pdidOptions.value[0].value;
            fetchData();
        }
    } catch (error) {
        console.error("加载 pdid 选项失败:", error);
    }
};

// 根据选择的 pdid 加载房产数据
const fetchData = async () => {
    try {
        const response = await axios.get("http://localhost:9998/houses/bypdid", {
            params: { pdid: selectedPdid.value },
        });
        houses.value = response.data;
        initCharts(); // 初始化所有图表
        handleSearch(); // 页面加载时自动触发搜索
    } catch (error) {
        console.error("获取数据失败:", error);
    }
};

// 初始化图表
const initCharts = () => {
    const chartPie = echarts.init(document.getElementById("chart-pie"));
    const chartLine = echarts.init(document.getElementById("chart-line"));
    const chartBarPrice = echarts.init(document.getElementById("chart-bar-price"));

    // 不同 position 的占比圆圈图（饼图）
    const positions = Array.from(new Set(filteredHouses.value.map(house => house.region))); // 使用 region
    const positionCounts = positions.map(pos => filteredHouses.value.filter(house => house.region === pos).length);

    const pieOption = {
        title: {
            text: "不同区域的占比",
            left: "center",
            textStyle: {
                fontSize: 18,
                fontWeight: "bold",
                color: "#333"
            }
        },
        tooltip: {
            trigger: "item",
            formatter: "{a} <br/>{b}: {c} ({d}%)"
        },
        series: [
            {
                name: "position",
                type: "pie",
                radius: "50%",
                data: positions.map((pos, index) => ({
                    name: pos,
                    value: positionCounts[index],
                    itemStyle: {
                        normal: {
                            color: {
                                type: "linear",
                                x: 0,
                                y: 0,
                                x2: 1,
                                y2: 1,
                                colorStops: [
                                    { offset: 0, color: "#ff7f50" },
                                    { offset: 1, color: "#ff4500" }
                                ]
                            }
                        }
                    }
                })),
                emphasis: {
                    itemStyle: {
                        shadowBlur: 10,
                        shadowOffsetX: 0,
                        shadowColor: "rgba(0, 0, 0, 0.5)"
                    }
                },
                animation: true,
                animationDuration: 1500
            }
        ]
    };

    chartPie.setOption(pieOption);

    // 不同 position 的房屋数量折线图
    const lineOption = {
        title: {
            text: "不同区域的房屋数量",
            left: "center",
            textStyle: {
                fontSize: 18,
                fontWeight: "bold",
                color: "#333"
            }
        },
        tooltip: {
            trigger: "axis"
        },
        xAxis: {
            type: "category",
            data: positions,
            axisLine: {
                lineStyle: {
                    color: "#666"
                }
            }
        },
        yAxis: {
            type: "value",
            axisLine: {
                lineStyle: {
                    color: "#666"
                }
            }
        },
        series: [
            {
                name: "房屋数量",
                type: "line",
                data: positionCounts,
                itemStyle: {
                    color: {
                        type: "linear",
                        x: 0,
                        y: 0,
                        x2: 0,
                        y2: 1,
                        colorStops: [
                            { offset: 0, color: "#00bfff" },
                            { offset: 1, color: "#0077be" }
                        ]
                    }
                },
                lineStyle: {
                    width: 2
                },
                animation: true,
                animationDuration: 1500
            }
        ]
    };

    chartLine.setOption(lineOption);

    // 不同 position 的平均价格柱状图
    const avgPrices = positions.map(pos => {
        const housesByPos = filteredHouses.value.filter(house => house.region === pos);
        const totalPrice = housesByPos.reduce((acc, house) => acc + parseFloat(house.price), 0);
        const averagePrice = totalPrice / housesByPos.length || 0;
        return Math.round(averagePrice); // 取整
    });

    const barPriceOption = {
        title: {
            text: "不同区域的平均价格",
            left: "center",
            textStyle: {
                fontSize: 18,
                fontWeight: "bold",
                color: "#333"
            }
        },
        tooltip: {
            trigger: "axis"
        },
        xAxis: {
            type: "category",
            data: positions,
            axisLine: {
                lineStyle: {
                    color: "#666"
                }
            }
        },
        yAxis: {
            type: "value",
            axisLine: {
                lineStyle: {
                    color: "#666"
                }
            }
        },
        series: [
            {
                name: "平均价格",
                type: "bar",
                data: avgPrices,
                itemStyle: {
                    color: {
                        type: "linear",
                        x: 0,
                        y: 0,
                        x2: 0,
                        y2: 1,
                        colorStops: [
                            { offset: 0, color: "#ffcc00" },
                            { offset: 1, color: "#cc9900" }
                        ]
                    }
                },
                barWidth: "40%",
                animation: true,
                animationDuration: 1500
            }
        ]
    };

    chartBarPrice.setOption(barPriceOption);
};
</script>
<style scoped>
.container {
    display: flex;
    flex-direction: column;
    align-items: center;
    width: 100%;
    background: linear-gradient(135deg, #f0f8ff, #e0ffff); /* 渐变背景 */
    min-height: 100vh;
    padding: 20px;
    font-family: "Arial", sans-serif; /* 使用现代字体 */
}

.main-content {
    display: flex;
    width: 100%;
    justify-content: space-between;
    max-width: 1200px; /* 最大宽度 */
    margin: 20px auto; /* 水平居中 */
    background: white;
    border-radius: 15px;
    box-shadow: 0 8px 15px rgba(0, 0, 0, 0.1);
    overflow: hidden;
}

.map-and-table-container {
    display: flex;
    flex-direction: column;
    width: 65%; /* 地图和表格占据左侧 65% 的宽度 */
    padding: 20px;
}

.map-container {
    width: 100%;
    height: 900px;
    margin-bottom: 20px;
    background: #f9f9f9;
    border: 1px solid #ddd;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.map-chart {
    width: 100%;
    height: 100%;
}

.table-container {
    width: 100%;
}

.right-container {
    width: 35%; /* 右侧内容占据 35% 的宽度 */
    padding: 20px;
}

.chart-container {
    display: flex;
    flex-wrap: wrap;
    gap: 20px;
}

.chart-item {
    width: 100%;
    height: 400px;
    background-color: #f9f9f9;
    border: 1px solid #ddd;
    border-radius: 8px;
    padding: 10px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
    position: relative;
    overflow: hidden;
}

.chart-item::before {
    content: "";
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: linear-gradient(135deg, rgba(255, 255, 255, 0.1), rgba(255, 255, 255, 0.3));
    pointer-events: none;
}

.search-area {
    margin-top: 20px;
}

.search-input {
    width: 100%;
    margin-bottom: 10px;
    padding: 10px;
    border: 1px solid #ccc;
    border-radius: 5px;
    font-size: 1rem;
}

.search-input:focus {
    border-color: #4CAF50;
    outline: none;
}

.search-button {
    width: 100%; /* 按钮宽度占满容器 */
    background-color: #4CAF50;
    color: white; /* 文字颜色为白色 */
    border: none; /* 无边框 */
    padding: 12px; /* 增加内边距 */
    border-radius: 8px; /* 圆角边框 */
    font-size: 1rem; /* 字体大小 */
    font-weight: bold; /* 字体加粗 */
    cursor: pointer; /* 鼠标悬停时显示手型 */
    transition: background-color 0.3s ease, transform 0.2s ease; /* 添加过渡效果 */
    margin-top: 10px; /* 与上一个元素的间距 */
}

.search-button:hover {
    background-color: #60a35b; /* 鼠标悬停时背景颜色加深 */
    transform: scale(1.05); /* 鼠标悬停时稍微放大 */
}
.search-button:active {
    background-color: #749766; /* 按下时背景颜色更深 */
    transform: scale(0.95); /* 按下时稍微缩小 */
}
.pagination-container {
    margin-top: 20px;
    text-align: center;
}

.back-button {
    background-color: #ff6347; /* 红色背景 */
    color: white;
    border: none;
    padding: 5px 10px;
    border-radius: 5px;
    cursor: pointer;
    margin-bottom: 10px;
    transition: background-color 0.3s;
}

.back-button:hover {
    background-color: #e05e4a;
}
.export-button {
    width: 100%; /* 按钮宽度占满容器 */
    background-color: #007bff; /* 使用 Bootstrap 的蓝色主题 */
    color: white; /* 文字颜色为白色 */
    border: none; /* 无边框 */
    padding: 12px; /* 增加内边距 */
    border-radius: 8px; /* 圆角边框 */
    font-size: 1rem; /* 字体大小 */
    font-weight: bold; /* 字体加粗 */
    cursor: pointer; /* 鼠标悬停时显示手型 */
    transition: background-color 0.3s ease, transform 0.2s ease; /* 添加过渡效果 */
    margin-top: 10px; /* 与上一个元素的间距 */
}

.export-button:hover {
    background-color: #0056b3; /* 鼠标悬停时背景颜色加深 */
    transform: scale(1.05); /* 鼠标悬停时稍微放大 */
}

.export-button:active {
    background-color: #004085; /* 按下时背景颜色更深 */
    transform: scale(0.95); /* 按下时稍微缩小 */
}
.el-select .el-input__suffix {
    display: flex;
    align-items: center;
    justify-content: center;
}
.select-short {
    width: 116px; /* 设置为固定宽度，可以根据需要调整 */
}
</style>
