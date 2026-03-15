// config.js
import { reactive } from 'vue'

export const globalConfig = reactive({
    user: {
        id:'',
        name:'',
        password:'',
        role:0,
        sn:''
    }
})
