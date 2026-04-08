import Vue from 'vue'
import Vuex from 'vuex'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    currentFolderId: null,
    folders: [],
    bookmarks: []
  },
  mutations: {
    SET_CURRENT_FOLDER(state, folderId) {
      state.currentFolderId = folderId
    },
    SET_FOLDERS(state, folders) {
      state.folders = folders
    },
    SET_BOOKMARKS(state, bookmarks) {
      state.bookmarks = bookmarks
    }
  },
  actions: {
    setCurrentFolder({ commit }, folderId) {
      commit('SET_CURRENT_FOLDER', folderId)
    },
    setFolders({ commit }, folders) {
      commit('SET_FOLDERS', folders)
    },
    setBookmarks({ commit }, bookmarks) {
      commit('SET_BOOKMARKS', bookmarks)
    }
  },
  modules: {}
})
