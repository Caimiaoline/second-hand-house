<template>
  <div>
    <router-view />
  </div>
</template>

<style>

</style>

<script>
import axiosInstance from "@/utils/request";
import NavBar from "@/components/NavBar.vue";
export default {
  name: "Layout",
  components: {
    NavBar,
  },
  methods: {
    async fetchData() {
      try {
        const response = await axiosInstance.get("/endpoint"); // 直接写路径, 因为 baseURL 已配置
        this.responseData = response.data;
        console.log(this.responseData);
      } catch (error) {
        console.error("Error fetching data:", error);
      }
    },
  },
}
const debounce = (fn, delay) => {
    let timer
    return (...args) => {
        if (timer) {
            clearTimeout(timer)
        }
        timer = setTimeout(() => {
            fn(...args)
        }, delay)
    }
}

const _ResizeObserver = window.ResizeObserver;
window.ResizeObserver = class ResizeObserver extends _ResizeObserver {
    constructor(callback) {
        callback = debounce(callback, 200);
        super(callback);
    }
}
</script>
