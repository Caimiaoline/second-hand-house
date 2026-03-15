<template>
    <NavBar />
    <el-main show-overflow-tooltip>
        <!-- 搜索框 -->
        <div class="search-container">
            <el-select
                v-model="selectedProvince"
                placeholder="请选择省份"
                clearable
                @change="getDistrict"
            >
                <el-option
                    v-for="province in provinceOptions"
                    :key="province.value"
                    :label="province.label"
                    :value="province.label"
                ></el-option>
            </el-select>

            <el-select
                v-model="selectedDistrict"
                placeholder="请选择市"
                clearable
            >
                <el-option
                    v-for="district in districtOptions"
                    :key="district.value"
                    :label="district.label"
                    :value="district.label"
                ></el-option>
            </el-select>

            <el-select
                v-model="selectedHux"
                placeholder="请选择户型"
                clearable
            >
                <el-option
                    v-for="hux in huxOptions"
                    :key="hux.value"
                    :label="hux.label"
                    :value="hux.label"
                ></el-option>
            </el-select>

            <el-select
                v-model="selectedFitment"
                placeholder="请选择装修"
                clearable
            >
                <el-option
                    v-for="fitment in fitmentOptions"
                    :key="fitment.value"
                    :label="fitment.label"
                    :value="fitment.label"
                ></el-option>
            </el-select>

            <el-select
                v-model="selectedType1"
                placeholder="请选择类型"
                clearable
            >
                <el-option
                    v-for="type1 in type1Options"
                    :key="type1.value"
                    :label="type1.label"
                    :value="type1.label"
                ></el-option>
            </el-select>

            <el-select
                v-model="selectedYear"
                placeholder="请选择年份"
                clearable
            >
                <el-option
                    v-for="year in yearOptions"
                    :key="year.value"
                    :label="year.label"
                    :value="year.label"
                ></el-option>
            </el-select>

            <el-input
                v-model="minPrice"
                placeholder="价格最小值（万元）"
                clearable
            ></el-input>

            <el-input
                v-model="maxPrice"
                placeholder="价格最大值（万元）"
                clearable
            ></el-input>

            <el-input
                v-model="minArea"
                placeholder="面积最小值（平米）"
                clearable
            ></el-input>

            <el-input
                v-model="maxArea"
                placeholder="面积最大值（平米）"
                clearable
            ></el-input>

            <!-- 查询按钮 -->
            <el-button type="primary" @click="handleSearch">查询</el-button>
        </div>
        <el-input
            v-model="searchPosition"
            placeholder="搜索具体地址"
            clearable
        ></el-input>
        <!-- 加载图片的弹出窗口 -->
        <div v-if="isLoading" class="loading-container">
            <img src="@/assets/images/loading.gif" alt="Loading..." />
        </div>

        <!-- 搜索结果列表 -->
        <el-table
            :data="paginatedFilteredData"
            style="width: 100%"
            v-if="filteredData.length > 0 && !isLoading"
            @sort-change="handleSortChange"
        >
            <el-table-column
                prop="province"
                label="省份"
                width="120"
                sortable
            ></el-table-column>
            <el-table-column
                prop="district"
                label="市"
                width="120"
                sortable
            ></el-table-column>
            <el-table-column
                prop="position"
                label="具体地址"
                sortable
            ></el-table-column>
            <el-table-column
                prop="year"
                label="建造年份"
                width="120"
                sortable
            ></el-table-column>
            <el-table-column
                prop="area"
                label="面积（平米）"
                width="140"
                sortable
            ></el-table-column>
            <el-table-column
                prop="price"
                label="价格（万元）"
                width="140"
                sortable
            ></el-table-column>
            <el-table-column
                prop="hux"
                label="户型"
                width="120"
                sortable
            ></el-table-column>
            <el-table-column
                prop="fitment"
                label="装修"
                width="120"
                sortable
            ></el-table-column>
            <el-table-column
                prop="type1"
                label="楼房类型"
                width="120"
                sortable
            ></el-table-column>
            <el-table-column
                prop="time"
                label="上传时间"
                width="120"
                sortable
            ></el-table-column>
        </el-table>
        <!-- 分页 -->
        <el-pagination
            v-if="filteredByPosition.length > 0 && !isLoading"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            :current-page="currentPage"
            :page-sizes="[8, 16, 24, 32]"
            :page-size="pageSize"
            layout="total, sizes, prev, pager, next, jumper"
            :total="filteredByPosition.length"
        ></el-pagination>
        <!-- 无搜索结果时的提示 -->
        <el-empty description="暂无数据" v-else-if="!isLoading"></el-empty>
    </el-main>
</template>

<script>
import NavBar from "@/components/NavBar.vue";
import axiosInstance from "@/utils/request";

export default {
    name: "HomeView",
    components: { NavBar },
    data() {
        return {
            isLoading: false,
            selectedProvince: '陕西',
            selectedDistrict: '西安',
            selectedHux: null,
            selectedFitment: null,
            selectedType1: null,
            selectedYear: null,
            minPrice: '',
            maxPrice: '',
            minArea: '',
            maxArea: '',
            searchPosition: '', // 新增模糊搜索框的绑定
            provinceOptions: [],
            districtOptions: [],
            huxOptions: [],
            fitmentOptions: [],
            type1Options: [],
            yearOptions: [],
            filteredData: [],
            currentPage: 1,
            pageSize: 8,
            sortProp: null,
            sortOrder: null,
        };
    },
    computed: {
        filteredByPosition() {
            if (!this.searchPosition) {
                return this.filteredData;
            }
            return this.filteredData.filter(item =>
                item.position.toLowerCase().includes(this.searchPosition.toLowerCase())
            );
        },
        paginatedFilteredData() {
            const start = (this.currentPage - 1) * this.pageSize;
            const end = start + this.pageSize;
            return this.filteredByPosition.slice(start, end);
        }
    },
    methods: {
        handleSearch() {
            const searchParams = {
                province: this.selectedProvince,
                district: this.selectedDistrict,
                hux: this.selectedHux,
                fitment: this.selectedFitment,
                type1: this.selectedType1,
                year: this.selectedYear,
                minPrice: this.minPrice,
                maxPrice: this.maxPrice,
                minArea: this.minArea,
                maxArea: this.maxArea
            };

            this.isLoading = true;

            axiosInstance.post("/home/search", searchParams)
                .then(res => {
                    this.filteredData = res.data;
                })
                .catch(error => {
                    console.error("Error fetching search results:", error);
                })
                .finally(() => {
                    this.isLoading = false;
                });
        },
        getProvince() {
            axiosInstance.post("/home/getProvince")
                .then(res => {
                    this.provinceOptions = res.data.map((item, index) => ({
                        value: (index + 1).toString(),
                        label: item
                    }));
                })
                .catch(error => {
                    console.error("Error fetching provinces:", error);
                });
        },
        getDistrict() {
            this.districtOptions = [];
            this.selectedDistrict = null;
            if (this.selectedProvince != null) {
                axiosInstance.post("/home/getDistrict", {
                    province: this.selectedProvince
                })
                    .then(res => {
                        this.districtOptions = res.data.map((item, index) => ({
                            value: (index + 1).toString(),
                            label: item
                        }));
                    })
                    .catch(error => {
                        console.error("Error fetching districts:", error);
                    });
            }
        },
        getHux() {
            axiosInstance.post("/home/getHux")
                .then(res => {
                    this.huxOptions = res.data.map((item, index) => ({
                        value: (index + 1).toString(),
                        label: item
                    }));
                })
                .catch(error => {
                    console.error("Error fetching hux:", error);
                });
        },
        getFitment() {
            axiosInstance.post("/home/getFitment")
                .then(res => {
                    this.fitmentOptions = res.data.map((item, index) => ({
                        value: (index + 1).toString(),
                        label: item
                    }));
                })
                .catch(error => {
                    console.error("Error fetching fitment:", error);
                });
        },
        getType1() {
            axiosInstance.post("/home/getType1")
                .then(res => {
                    this.type1Options = res.data.map((item, index) => ({
                        value: (index + 1).toString(),
                        label: item
                    }));
                })
                .catch(error => {
                    console.error("Error fetching type1:", error);
                });
        },
        getYear() {
            axiosInstance.post("/home/getYear")
                .then(res => {
                    this.yearOptions = res.data.map((item, index) => ({
                        value: (index + 1).toString(),
                        label: item
                    }));
                })
                .catch(error => {
                    console.error("Error fetching years:", error);
                });
        },
        handleSizeChange(newSize) {
            this.pageSize = newSize;
            this.currentPage = 1;
        },
        handleCurrentChange(newPage) {
            this.currentPage = newPage;
        },
        handleSortChange({ prop, order }) {
            this.sortProp = prop;
            this.sortOrder = order;
            // Sort the entire filteredData array
            if (prop && order) {
                if(prop === 'price' || prop === 'area'){
                    this.filteredData.sort((a, b) => {
                        const valueA = parseFloat(a[prop]);
                        const valueB = parseFloat(b[prop]);
                        if (order === 'ascending') {
                            return valueA > valueB ? 1 : -1;
                        } else {
                            return valueA < valueB ? 1 : -1;
                        }
                    });
                }
                else {
                    this.filteredData.sort((a, b) => {
                        if (order === 'ascending') {
                            return a[prop] > b[prop] ? 1 : -1;
                        } else {
                            return a[prop] < b[prop] ? 1 : -1;
                        }
                    });
                }
            }
        }
    },
    mounted() {
        this.filteredData = [];
    },
    created() {
        this.getProvince();
        this.getHux();
        this.getFitment();
        this.getType1();
        this.getYear();
        this.handleSearch();
        this.getDistrict();
        this.selectedDistrict='西安';
    }
}
</script>

<style scoped>
.search-container {
    display: flex;
    gap: 10px;
    margin-bottom: 20px;
}
.loading-container {
    display: flex;
    justify-content: center;
    align-items: center;
}

.loading-container img {
    position: relative;
    top: 100px;
    width: 500px; /* Adjust size as needed */
    height: 300px; /* Adjust size as needed */
}
</style>
