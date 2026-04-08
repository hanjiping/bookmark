的<template>
  <div class="bookmark-manager">
    <!-- 顶部工具栏 -->
    <el-header class="header">
      <div class="header-left">
        <div class="title-group">
          <h2>📑 书签管理器</h2>
          <el-tag v-if="userRole === 'ADMIN'" type="danger" size="small" style="margin-left: 10px">
            超级管理员
          </el-tag>
        </div>
      </div>
      <div class="header-right">
        <div class="action-buttons">
          <el-dropdown @command="handleExportCommand">
            <el-button icon="el-icon-download" size="small">
              导出书签<i class="el-icon-arrow-down el-icon--right"></i>
            </el-button>
            <el-dropdown-menu slot="dropdown" class="export-dropdown">
              <el-dropdown-item command="json">导出为 JSON 格式</el-dropdown-item>
              <el-dropdown-item command="html">导出为 HTML 格式</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
          <el-upload
            action=""
            :auto-upload="false"
            :on-change="handleImport"
            :show-file-list="false"
            accept=".json,.html,.htm"
          >
            <el-button icon="el-icon-upload2" size="small">导入Chrome书签</el-button>
          </el-upload>
        </div>
        <span class="user-info">
          <i class="el-icon-user"></i>
          {{ nickname || username }}
        </span>
        <el-button 
          v-if="userRole === 'ADMIN'" 
          type="text" 
          @click="$router.push('/users')" 
          style="color: white; margin-left: 15px"
        >
          <i class="el-icon-user-solid"></i> 用户管理
        </el-button>
        <el-button type="text" @click="handleLogout" style="color: white; margin-left: 15px">
          <i class="el-icon-switch-button"></i> 退出
        </el-button>
      </div>
    </el-header>

    <el-container class="main-container">
      <!-- 左侧文件夹列表 -->
      <el-aside width="250px" class="sidebar">
        <div class="folder-header">
          <span>文件夹</span>
          <el-button
            type="text"
            icon="el-icon-plus"
            size="small"
            @click="showAddFolderDialog(null)"
          >新建</el-button>
        </div>
        <el-scrollbar class="folder-list">
          <el-tree
            ref="tree"
            :data="folders"
            :props="treeProps"
            node-key="id"
            highlight-current
            default-expand-all
            @node-click="handleTreeNodeClick"
          >
            <template slot-scope="{ node, data }">
              <span class="custom-tree-node">
                <span>
                  <i :class="data.isBookmark ? 'el-icon-link' : 'el-icon-folder'"></i>
                  {{ node.label }}
                </span>
                <span class="folder-actions" v-if="!data.isBookmark && data.id !== 'all' && !data.isUncategorized">
                  <el-button
                    type="text"
                    size="mini"
                    icon="el-icon-plus"
                    @click.stop="showAddFolderDialog(data.id)"
                  ></el-button>
                  <el-button
                    type="text"
                    size="mini"
                    icon="el-icon-edit"
                    @click.stop="showEditFolderDialog(data)"
                  ></el-button>
                  <el-button
                    type="text"
                    size="mini"
                    icon="el-icon-delete"
                    style="color: #f56c6c"
                    @click.stop="handleDeleteFolder(data.id)"
                  ></el-button>
                </span>
              </span>
            </template>
          </el-tree>
        </el-scrollbar>
      </el-aside>

      <!-- 右侧书签列表 -->
      <el-main class="content">
        <div class="bookmark-header">
          <h3>{{ currentFolderName || '所有书签' }}</h3>
          <div class="header-actions">
            <el-input
              v-model="titleKeyword"
              placeholder="搜索标题..."
              prefix-icon="el-icon-search"
              style="width: 200px; margin-right: 10px"
              clearable
              @clear="handleTitleClear"
              @keyup.enter.native="handleSearch"
            />
            <el-input
              v-model="urlKeyword"
              placeholder="搜索URL..."
              prefix-icon="el-icon-link"
              style="width: 250px; margin-right: 15px"
              clearable
              @clear="handleUrlClear"
              @keyup.enter.native="handleSearch"
            />
            <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
            <el-button type="primary" icon="el-icon-plus" @click="showAddBookmarkDialog" style="margin-left: 15px">
              添加书签
            </el-button>
          </div>
        </div>

        <div class="table-wrapper">
          <el-table
            :data="paginatedBookmarks"
            style="width: 100%"
            v-loading="loading"
            stripe
          >
          <el-table-column label="标题" min-width="200">
            <template slot-scope="scope">
              <div class="bookmark-title">
                <img 
                  v-if="scope.row.iconUrl" 
                  :src="scope.row.iconUrl" 
                  class="bookmark-icon"
                  @error="$event.target.style.display='none'"
                />
                <i v-else class="el-icon-link"></i>
                <a
                  :href="scope.row.url"
                  target="_blank"
                  @click="handleVisitBookmark(scope.row)"
                >
                  {{ scope.row.title }}
                </a>
              </div>
            </template>
          </el-table-column>
          
          <el-table-column label="URL" min-width="300">
            <template slot-scope="scope">
              <a
                :href="scope.row.url"
                target="_blank"
                class="bookmark-url-link"
                @click="handleVisitBookmark(scope.row)"
              >
                {{ scope.row.url }}
              </a>
            </template>
          </el-table-column>
          
          <el-table-column label="访问次数" width="100" align="center">
            <template slot-scope="scope">
              <el-tag size="small">{{ scope.row.visitCount || 0 }}</el-tag>
            </template>
          </el-table-column>
          
          <el-table-column label="创建时间" width="180">
            <template slot-scope="scope">
              {{ formatDateTime(scope.row.createdTime) }}
            </template>
          </el-table-column>
          
          <el-table-column label="操作" width="150" fixed="right">
            <template slot-scope="scope">
              <el-button
                type="text"
                size="small"
                icon="el-icon-edit"
                @click="showEditBookmarkDialog(scope.row)"
              >编辑</el-button>
              <el-button
                type="text"
                size="small"
                icon="el-icon-delete"
                style="color: #f56c6c"
                @click="handleDeleteBookmark(scope.row.id)"
              >删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-empty
          v-if="!loading && bookmarks.length === 0"
          description="暂无书签"
        ></el-empty>
      </div>

      <div class="pagination-container" v-if="bookmarks.length > 0">
        <el-pagination
          @current-change="handlePageChange"
          :current-page="currentPage"
          :page-size="pageSize"
          layout="total, prev, pager, next, jumper"
          :total="bookmarks.length"
        ></el-pagination>
      </div>
    </el-main>
    </el-container>

    <!-- 添加/编辑书签对话框 -->
    <el-dialog
      :title="bookmarkForm.id ? '编辑书签' : '添加书签'"
      :visible.sync="bookmarkDialogVisible"
      width="600px"
    >
      <el-form :model="bookmarkForm" :rules="bookmarkRules" ref="bookmarkForm" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="bookmarkForm.title" placeholder="请输入书签标题" />
        </el-form-item>
        <el-form-item label="URL" prop="url">
          <el-input v-model="bookmarkForm.url" placeholder="请输入URL地址" />
        </el-form-item>
        <el-form-item label="图标URL">
          <el-input v-model="bookmarkForm.iconUrl" placeholder="请输入图标URL（可选）" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="bookmarkForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述（可选）"
          />
        </el-form-item>
        <el-form-item label="所属文件夹">
          <el-select v-model="bookmarkForm.folderId" placeholder="请选择文件夹" style="width: 100%">
            <el-option
              v-for="folder in allFolders"
              :key="folder.id"
              :label="folder.name"
              :value="folder.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="bookmarkDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveBookmark" :loading="saving">确定</el-button>
      </span>
    </el-dialog>

    <!-- 添加/编辑文件夹对话框 -->
    <el-dialog
      :title="folderForm.id ? '编辑文件夹' : '添加文件夹'"
      :visible.sync="folderDialogVisible"
      width="500px"
    >
      <el-form :model="folderForm" :rules="folderRules" ref="folderForm" label-width="100px">
        <el-form-item label="文件夹名称" prop="name">
          <el-input v-model="folderForm.name" placeholder="请输入文件夹名称" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="folderDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveFolder" :loading="saving">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { bookmarkApi, folderApi } from '@/api'

export default {
  name: 'BookmarkManager',
  data() {
    return {
      loading: false,
      saving: false,
      titleKeyword: '',
      urlKeyword: '',
      currentFolderId: null,
      currentFolderName: '',
      username: localStorage.getItem('username') || '',
      nickname: localStorage.getItem('nickname') || '',
      userRole: localStorage.getItem('role') || '',
      userId: localStorage.getItem('userId') || '',
      folders: [],
      allFolders: [],
      bookmarks: [],
      currentPage: 1,
      pageSize: 20,
      treeProps: {
        children: 'subFolders',
        label: 'name'
      },
      bookmarkDialogVisible: false,
      folderDialogVisible: false,
      bookmarkForm: {
        id: null,
        title: '',
        url: '',
        description: '',
        iconUrl: '',
        folderId: null
      },
      folderForm: {
        id: null,
        name: '',
        parentId: null
      },
      bookmarkRules: {
        title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
        url: [
          { required: true, message: '请输入URL', trigger: 'blur' },
          { pattern: /^https?:\/\/.+/, message: '请输入有效的URL', trigger: 'blur' }
        ]
      },
      folderRules: {
        name: [{ required: true, message: '请输入文件夹名称', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.loadFolders()
    this.loadAllFolders()
    this.loadBookmarks()
    // 默认选中"所有书签"
    this.$nextTick(() => {
      if (this.$refs.tree) {
        this.$refs.tree.setCurrentKey('all')
      }
    })
  },
  computed: {
    // 分页后的书签数据
    paginatedBookmarks() {
      const start = (this.currentPage - 1) * this.pageSize
      const end = start + this.pageSize
      return this.bookmarks.slice(start, end)
    }
  },
  methods: {
    // 加载文件夹
    async loadFolders() {
      try {
        const response = await folderApi.getRootFolders()
        // 为每个文件夹加载其书签
        const folders = await Promise.all(response.data.map(async folder => {
          return await this.loadFolderBookmarks(folder)
        }))
        
        // 添加"未分类书签"虚拟节点
        const uncategorizedFolder = {
          id: 'uncategorized',
          name: '未分类书签',
          isUncategorized: true,
          children: []
        }
        
        // 加载未分类书签
        try {
          const uncategorizedResponse = await bookmarkApi.getAllBookmarks()
          const uncategorizedBookmarks = uncategorizedResponse.data
            .filter(bm => !bm.folderId)
            .map(bm => ({
              ...bm,
              name: bm.title,
              isBookmark: true
            }))
          uncategorizedFolder.children = uncategorizedBookmarks
        } catch (error) {
          console.error('加载未分类书签失败', error)
        }
        
        // 将未分类书签节点放在最前面
        this.folders = [uncategorizedFolder, ...folders]
      } catch (error) {
        this.$message.error('加载文件夹失败')
      }
    },
    
    // 递归加载文件夹及其书签
    async loadFolderBookmarks(folder) {
      try {
        // 加载该文件夹下的书签
        const response = await bookmarkApi.getBookmarksByFolder(folder.id)
        const bookmarks = response.data.map(bm => ({
          id: bm.id,
          name: bm.title,
          url: bm.url,
          isBookmark: true
        }))
        
        // 先递归处理子文件夹
        if (folder.subFolders && folder.subFolders.length > 0) {
          folder.subFolders = await Promise.all(
            folder.subFolders.map(sf => this.loadFolderBookmarks(sf))
          )
        }
        
        // 设置 children 属性，包含书签和已处理好的子文件夹
        folder.children = [
          ...bookmarks,
          ...folder.subFolders || []
        ]
        
        return folder
      } catch (error) {
        console.error('加载文件夹书签失败', error)
        return folder
      }
    },

    // 加载所有文件夹（用于下拉选择）
    async loadAllFolders() {
      try {
        const response = await folderApi.getAllFolders()
        this.allFolders = response.data
      } catch (error) {
        console.error('加载所有文件夹失败', error)
      }
    },

    // 加载书签
    async loadBookmarks(folderId = null) {
      // 重置到第一页
      this.currentPage = 1
      
      // 如果有搜索关键词，执行搜索而不是加载所有书签
      if (this.titleKeyword.trim() || this.urlKeyword.trim()) {
        await this.handleSearch()
        return
      }
      
      this.loading = true
      try {
        let response
        if (folderId === 'uncategorized') {
          // 未分类书签，获取所有后过滤
          response = await bookmarkApi.getAllBookmarks()
          this.bookmarks = response.data.filter(bm => !bm.folderId)
        } else if (folderId) {
          response = await bookmarkApi.getBookmarksByFolder(folderId)
          this.bookmarks = response.data
        } else {
          response = await bookmarkApi.getAllBookmarks()
          this.bookmarks = response.data
        }
      } catch (error) {
        this.$message.error('加载书签失败')
      } finally {
        this.loading = false
      }
    },

    // 点击文件夹或书签
    handleTreeNodeClick(data, node) {
      if (data.isBookmark) {
        // 如果是书签，直接打开链接
        window.open(data.url, '_blank')
        // 书签点击后清除选中状态
        this.$refs.tree.setCurrentKey(null)
      } else if (data.isUncategorized) {
        // 如果是未分类书签虚拟节点
        if (this.currentFolderId === 'uncategorized') {
          // 如果点击的是当前已选中的未分类，则取消选中，显示所有书签
          this.currentFolderId = null
          this.currentFolderName = ''
          this.loadBookmarks(null)
          // 清除树的选中状态
          this.$refs.tree.setCurrentKey(null)
        } else {
          // 否则显示未分类书签
          this.currentFolderId = 'uncategorized'
          this.currentFolderName = data.name
          this.bookmarks = data.children || []
        }
      } else {
        // 如果点击的是当前已选中的文件夹，则取消选中，显示所有书签
        if (this.currentFolderId === data.id) {
          this.currentFolderId = null
          this.currentFolderName = ''
          this.loadBookmarks(null)
          // 清除树的选中状态
          this.$refs.tree.setCurrentKey(null)
        } else {
          // 否则加载该文件夹的书签
          this.currentFolderId = data.id
          this.currentFolderName = data.name
          this.loadBookmarks(data.id)
        }
      }
    },

    // 保留旧的方法名以兼容
    handleTreeClick(node) {
      // 不再使用
    },

    handleFolderClick(node) {
      // 不再使用
    },

    // 搜索书签
    async handleSearch() {
      // 重置到第一页
      this.currentPage = 1
      
      if (!this.titleKeyword.trim() && !this.urlKeyword.trim()) {
        this.loadBookmarks(this.currentFolderId)
        return
      }
      
      this.loading = true
      try {
        // 搜索时传入当前文件夹ID、标题关键词和URL关键词
        const response = await bookmarkApi.searchBookmarks(
          this.currentFolderId,
          this.titleKeyword.trim() || null,
          this.urlKeyword.trim() || null
        )
        this.bookmarks = response.data
      } catch (error) {
        this.$message.error('搜索失败')
      } finally {
        this.loading = false
      }
    },

    handleTitleClear() {
      this.titleKeyword = ''
      // 如果URL也有值，继续搜索
      if (this.urlKeyword.trim()) {
        this.handleSearch()
      } else {
        this.currentPage = 1
        this.loadBookmarks(this.currentFolderId)
      }
    },

    handleUrlClear() {
      this.urlKeyword = ''
      // 如果标题也有值，继续搜索
      if (this.titleKeyword.trim()) {
        this.handleSearch()
      } else {
        this.currentPage = 1
        this.loadBookmarks(this.currentFolderId)
      }
    },

    // 分页大小变化
    handleSizeChange(val) {
      this.pageSize = val
      this.currentPage = 1
    },

    // 当前页变化
    handlePageChange(val) {
      this.currentPage = val
    },

    // 显示添加书签对话框
    showAddBookmarkDialog() {
      this.bookmarkForm = {
        id: null,
        title: '',
        url: '',
        description: '',
        folderId: this.currentFolderId || (this.allFolders.length > 0 ? this.allFolders[0].id : null)
      }
      this.bookmarkDialogVisible = true
    },

    // 显示编辑书签对话框
    showEditBookmarkDialog(bookmark) {
      this.bookmarkForm = { ...bookmark }
      this.bookmarkDialogVisible = true
    },

    // 保存书签
    async saveBookmark() {
      this.$refs.bookmarkForm.validate(async (valid) => {
        if (!valid) return

        this.saving = true
        try {
          if (this.bookmarkForm.id) {
            await bookmarkApi.updateBookmark(this.bookmarkForm.id, this.bookmarkForm)
            this.$message.success('更新成功')
          } else {
            await bookmarkApi.createBookmark(this.bookmarkForm)
            this.$message.success('添加成功')
          }
          this.bookmarkDialogVisible = false
          this.loadBookmarks(this.currentFolderId)
        } catch (error) {
          this.$message.error('保存失败')
        } finally {
          this.saving = false
        }
      })
    },

    // 删除书签
    handleDeleteBookmark(id) {
      this.$confirm('确定要删除这个书签吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await bookmarkApi.deleteBookmark(id)
          this.$message.success('删除成功')
          // 刷新文件夹树（更新未分类子节点）和当前列表
          this.loadFolders()
          this.loadBookmarks(this.currentFolderId)
        } catch (error) {
          this.$message.error('删除失败')
        }
      })
    },

    // 访问书签
    handleVisitBookmark(bookmark) {
      bookmarkApi.recordVisit(bookmark.id)
    },

    // 显示添加文件夹对话框
    showAddFolderDialog(parentId) {
      this.folderForm = {
        id: null,
        name: '',
        parentId: parentId
      }
      this.folderDialogVisible = true
    },

    // 显示编辑文件夹对话框
    showEditFolderDialog(folder) {
      this.folderForm = {
        id: folder.id,
        name: folder.name,
        parentId: folder.parentId
      }
      this.folderDialogVisible = true
    },

    // 保存文件夹
    async saveFolder() {
      this.$refs.folderForm.validate(async (valid) => {
        if (!valid) return

        this.saving = true
        try {
          if (this.folderForm.id) {
            await folderApi.updateFolder(this.folderForm.id, this.folderForm)
            this.$message.success('更新成功')
          } else {
            await folderApi.createFolder(this.folderForm)
            this.$message.success('添加成功')
          }
          this.folderDialogVisible = false
          this.loadFolders()
          this.loadAllFolders()
        } catch (error) {
          this.$message.error('保存失败')
        } finally {
          this.saving = false
        }
      })
    },

    // 删除文件夹
    handleDeleteFolder(id) {
      this.$confirm('确定要删除这个文件夹吗？文件夹内的书签也会被删除！', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await folderApi.deleteFolder(id)
          this.$message.success('删除成功')
          
          // 如果删除的是当前选中的文件夹，清空当前文件夹ID和名称
          if (this.currentFolderId === id) {
            this.currentFolderId = null
            this.currentFolderName = ''
          }
          
          this.loadFolders()
          this.loadAllFolders()
          this.loadBookmarks(this.currentFolderId)
        } catch (error) {
          this.$message.error('删除失败')
        }
      })
    },

    // 导出书签命令处理
    handleExportCommand(command) {
      if (command === 'json') {
        this.handleExportJSON()
      } else if (command === 'html') {
        this.handleExportHTML()
      }
    },

    // 导出为JSON格式
    async handleExportJSON() {
      try {
        const response = await bookmarkApi.exportChromeBookmarks()
        const blob = new Blob([response.data], { type: 'application/json' })
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = `bookmarks_${new Date().getTime()}.json`
        link.click()
        window.URL.revokeObjectURL(url)
        this.$message.success('导出成功')
      } catch (error) {
        this.$message.error('导出失败')
      }
    },

    // 导出为HTML格式
    async handleExportHTML() {
      try {
        const response = await bookmarkApi.exportChromeBookmarksHTML()
        const blob = new Blob([response.data], { type: 'text/html' })
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = `bookmarks_${new Date().getTime()}.html`
        link.click()
        window.URL.revokeObjectURL(url)
        this.$message.success('导出成功')
      } catch (error) {
        this.$message.error('导出失败')
      }
    },

    // 导入Chrome书签
    async handleImport(file) {
      try {
        await bookmarkApi.importChromeBookmarks(file.raw)
        this.$message.success('导入成功')
        this.loadFolders()
        this.loadAllFolders()
        this.loadBookmarks(this.currentFolderId)
      } catch (error) {
        this.$message.error('导入失败: ' + (error.response?.data || error.message))
      }
    },

    // 格式化日期时间
    formatDateTime(dateTime) {
      if (!dateTime) return '-'
      const date = new Date(dateTime)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    },

    // 退出登录
    handleLogout() {
      this.$confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        localStorage.removeItem('token')
        localStorage.removeItem('username')
        localStorage.removeItem('nickname')
        localStorage.removeItem('role')
        localStorage.removeItem('userId')
        this.$router.push('/login')
      })
    }
  }
}
</script>

<style scoped>
.bookmark-manager {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f0f2f5;
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  height: 64px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.title-group {
  display: flex;
  align-items: center;
}

.action-buttons {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-left h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
  letter-spacing: 1px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  color: rgba(255, 255, 255, 0.95);
  font-size: 14px;
}

.main-container {
  flex: 1;
  overflow: hidden;
  display: flex;
  background: white;
  margin: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.sidebar {
  background: #fafbfc;
  border-right: 1px solid #e8e8e8;
  display: flex;
  flex-direction: column;
  width: 280px;
}

.folder-header {
  padding: 16px 20px;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  font-size: 15px;
  color: #1f1f1f;
  background: white;
}

.folder-list {
  flex: 1;
  padding: 12px;
  overflow-y: auto;
}

.custom-tree-node {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 14px;
  padding-right: 8px;
  padding: 4px 8px;
  border-radius: 4px;
  transition: all 0.3s;
}

.custom-tree-node:hover {
  background: #f5f7fa;
}

.folder-actions {
  display: none;
  opacity: 0;
  transition: opacity 0.2s;
}

.el-tree-node__content:hover .folder-actions {
  display: inline-block;
  opacity: 1;
}

.content {
  flex: 1;
  padding: 24px;
  overflow: hidden;
  background: white;
  display: flex;
  flex-direction: column;
}

.bookmark-header {
  flex-shrink: 0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f0f0f0;
}

.table-wrapper {
  flex: 1;
  overflow-y: auto;
  margin-bottom: 16px;
}

.pagination-container {
  flex-shrink: 0;
  background: white;
  padding-top: 16px;
  border-top: 2px solid #f0f0f0;
  display: flex;
  justify-content: flex-end;
}

.bookmark-header h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #1f1f1f;
}

.bookmark-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.bookmark-icon {
  width: 18px;
  height: 18px;
  object-fit: contain;
  border-radius: 2px;
}

.bookmark-title a {
  color: #1890ff;
  text-decoration: none;
  transition: color 0.3s;
}

.bookmark-title a:hover {
  color: #40a9ff;
  text-decoration: none;
}

.bookmark-url {
  color: #8c8c8c;
  font-size: 12px;
  font-family: 'Monaco', 'Menlo', monospace;
}

.bookmark-url-link {
  color: #8c8c8c;
  font-size: 12px;
  font-family: 'Monaco', 'Menlo', monospace;
  text-decoration: none;
  transition: color 0.3s;
  word-break: break-all;
}

.bookmark-url-link:hover {
  color: #1890ff;
  text-decoration: underline;
}

/* 优化表格样式 */
.content ::v-deep .el-table {
  border-radius: 8px;
  overflow: hidden;
}

.content ::v-deep .el-table th {
  background: #fafafa;
  color: #595959;
  font-weight: 600;
  padding: 16px 0;
}

.content ::v-deep .el-table td {
  padding: 14px 0;
}

.content ::v-deep .el-table--striped .el-table__body tr.el-table__row--striped td {
  background: #fafafa;
}

.content ::v-deep .el-table--enable-row-hover .el-table__body tr:hover > td {
  background: #f5f7fa;
}

/* 优化按钮样式 */
.content ::v-deep .el-button--primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 6px;
  font-weight: 500;
}

.content ::v-deep .el-button--primary:hover {
  opacity: 0.9;
}

/* 优化树形菜单 */
.folder-list ::v-deep .el-tree {
  background: transparent;
}

.folder-list ::v-deep .el-tree-node__content {
  height: 36px;
  border-radius: 4px;
  margin-bottom: 4px;
}

.folder-list ::v-deep .el-tree-node__content:hover {
  background: #f0f5ff;
}

.folder-list ::v-deep .el-tree-node.is-current > .el-tree-node__content {
  background: #e6f7ff;
  color: #1890ff;
  font-weight: 500;
}

/* 滚动条优化 */
.folder-list ::v-deep .el-scrollbar__wrap {
  overflow-x: hidden;
}

.content ::v-deep .el-scrollbar__wrap {
  overflow-x: hidden;
}

/* 隐藏el-scrollbar的内阴影 */
.folder-list ::v-deep .el-scrollbar__view {
  padding-bottom: 0;
}

::v-deep .el-scrollbar__wrap {
  overflow-x: hidden;
}

/* 隐藏Element UI默认的滚动条，使用webkit自定义滚动条 */
::v-deep .el-scrollbar__bar {
  display: none !important;
  opacity: 0 !important;
}

::v-deep .el-scrollbar__thumb {
  display: none !important;
}

/* 去除el-scrollbar的内阴影 */
::v-deep .el-scrollbar__view {
  padding-bottom: 0 !important;
  margin-bottom: 0 !important;
}

::v-deep .el-scrollbar.is-vertical {
  box-shadow: none !important;
}

::v-deep .el-table--scrollable-y .el-table__body-wrapper {
  box-shadow: none !important;
}

/* 去除表格滚动区域的内阴影 */
::v-deep .el-table__body-wrapper {
  box-shadow: none !important;
}

::v-deep .el-table__body-wrapper.is-scrolling-none {
  box-shadow: none !important;
}

::v-deep .el-table__body-wrapper::before,
::v-deep .el-table__body-wrapper::after {
  display: none !important;
}

/* 去除el-table的固定列阴影 */
::v-deep .el-table__fixed,
::v-deep .el-table__fixed-right {
  box-shadow: none !important;
}

/* 确保table-wrapper不产生阴影 */
.table-wrapper {
  box-shadow: none !important;
}

::v-deep .el-table {
  box-shadow: none !important;
}

/* 彻底去除表格滚动时的内阴影 */
::v-deep .el-table--scrollable-y .el-table__body-wrapper::before {
  display: none !important;
}

::v-deep .el-table--scrollable-y .el-table__body-wrapper::after {
  display: none !important;
}

/* 去除表格右侧固定列的内阴影 */
::v-deep .el-table__fixed-right {
  box-shadow: none !important;
}

::v-deep .el-table__fixed-right::before {
  background: transparent !important;
  box-shadow: none !important;
}

/* 减小导出下拉菜单的尺寸 */
.export-dropdown ::v-deep .el-dropdown-menu__item {
  padding: 6px 12px !important;
  font-size: 12px !important;
  line-height: 1.4 !important;
}

.export-dropdown ::v-deep .el-dropdown-menu {
  min-width: 140px !important;
  padding: 4px 0 !important;
}

::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>
