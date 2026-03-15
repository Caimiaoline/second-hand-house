import { createStore } from 'vuex';

const store = createStore({
    state() {
        return {
            sharedData: 'This is shared data from Vuex',
        };
    },
    mutations: {
        setSharedData(state, payload) {
            state.sharedData = payload;
        },
    },
    actions: {
        updateSharedData({ commit }, payload) {
            commit('setSharedData', payload);
        },
    },
    getters: {
        sharedData: (state) => state.sharedData,
    },
});

export default store;
