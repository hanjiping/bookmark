import axios from 'axios'

const apiClient = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器 - 添加Token
apiClient.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    console.log('========== API请求 ==========', config.url)
    console.log('Token是否存在:', !!token)
    console.log('Token前50字符:', token ? token.substring(0, 50) : 'null')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
      console.log('已添加Authorization header')
    } else {
      console.warn('警告: 没有Token!')
    }
    console.log('完整headers:', config.headers)
    console.log('================================')
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器 - 处理401错误
apiClient.interceptors.response.use(
  response => response,
  error => {
    if (error.response && error.response.status === 401) {
      // Token过期或无效，跳转到登录页
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      localStorage.removeItem('nickname')
      localStorage.removeItem('role')
      localStorage.removeItem('userId')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

// 书签相关API
export const bookmarkApi = {
  getAllBookmarks() {
    return apiClient.get('/bookmarks')
  },
  
  getBookmarksByFolder(folderId) {
    return apiClient.get(`/bookmarks/folder/${folderId}`)
  },
  
  getBookmarkById(id) {
    return apiClient.get(`/bookmarks/${id}`)
  },
  
  createBookmark(bookmark) {
    return apiClient.post('/bookmarks', bookmark)
  },
  
  updateBookmark(id, bookmark) {
    return apiClient.put(`/bookmarks/${id}`, bookmark)
  },
  
  deleteBookmark(id) {
    return apiClient.delete(`/bookmarks/${id}`)
  },
  
  searchBookmarks(folderId, titleKeyword, urlKeyword) {
    const params = { folderId }
    if (titleKeyword) {
      params.titleKeyword = titleKeyword
    }
    if (urlKeyword) {
      params.urlKeyword = urlKeyword
    }
    return apiClient.get('/bookmarks/search', { params })
  },
  
  recordVisit(id) {
    return apiClient.post(`/bookmarks/${id}/visit`)
  },
  
  exportChromeBookmarks() {
    return apiClient.get('/bookmarks/export/chrome', {
      responseType: 'blob'
    })
  },
  
  exportChromeBookmarksHTML() {
    return apiClient.get('/bookmarks/export/chrome/html', {
      responseType: 'blob'
    })
  },
  
  importChromeBookmarks(file) {
    const formData = new FormData()
    formData.append('file', file)
    return apiClient.post('/bookmarks/import/chrome', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
}

// 用户管理API（仅管理员可用）
export const userApi = {
  getAllUsers() {
    return apiClient.get('/auth/users')
  },
  
  updateUserStatus(id, status) {
    return apiClient.put(`/auth/users/${id}/status`, null, { params: { status } })
  },
  
  deleteUser(id) {
    return apiClient.delete(`/auth/users/${id}`)
  }
}

// 文件夹相关API
export const folderApi = {
  getAllFolders() {
    return apiClient.get('/folders')
  },
  
  getRootFolders() {
    return apiClient.get('/folders/root')
  },
  
  getSubFolders(parentId) {
    return apiClient.get(`/folders/parent/${parentId}`)
  },
  
  getFolderById(id) {
    return apiClient.get(`/folders/${id}`)
  },
  
  createFolder(folder) {
    return apiClient.post('/folders', folder)
  },
  
  updateFolder(id, folder) {
    return apiClient.put(`/folders/${id}`, folder)
  },
  
  deleteFolder(id) {
    return apiClient.delete(`/folders/${id}`)
  }
}

export default apiClient
