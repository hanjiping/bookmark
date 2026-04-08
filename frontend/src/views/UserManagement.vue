<template>
  <div class="user-management">
    <!-- 顶部工具栏 -->
    <el-header class="header">
      <div class="header-left">
        <h2>👥 用户管理</h2>
        <el-tag type="danger" size="small" style="margin-left: 10px">
          超级管理员
        </el-tag>
      </div>
      <div class="header-right">
        <span class="user-info">
          <i class="el-icon-user"></i>
          {{ nickname || username }}
        </span>
        <el-button type="text" @click="handleLogout" style="color: white; margin-left: 15px">
          <i class="el-icon-switch-button"></i> 退出
        </el-button>
        <el-button type="text" @click="$router.push('/')" style="color: white; margin-left: 15px">
          <i class="el-icon-back"></i> 返回书签管理
        </el-button>
      </div>
    </el-header>

    <!-- 用户列表 -->
    <el-main class="main-container">
      <el-card>
        <div slot="header" class="card-header">
          <span>用户列表</span>
        </div>

        <el-table
          :data="users"
          style="width: 100%"
          v-loading="loading"
          stripe
        >
          <el-table-column label="ID" width="80" align="center">
            <template slot-scope="scope">
              {{ scope.row.id }}
            </template>
          </el-table-column>

          <el-table-column label="用户名" width="150">
            <template slot-scope="scope">
              <span>{{ scope.row.username }}</span>
            </template>
          </el-table-column>

          <el-table-column label="昵称" width="150">
            <template slot-scope="scope">
              <span>{{ scope.row.nickname || '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column label="邮箱" width="200">
            <template slot-scope="scope">
              <span>{{ scope.row.email || '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column label="角色" width="120" align="center">
            <template slot-scope="scope">
              <el-tag 
                :type="scope.row.role === 'ADMIN' ? 'warning' : 'info'" 
                size="small"
                effect="light"
              >
                {{ scope.row.role === 'ADMIN' ? '管理员' : '普通用户' }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="状态" width="120" align="center">
            <template slot-scope="scope">
              <el-tag 
                :type="scope.row.status === 1 ? 'success' : 'danger'" 
                size="small"
                effect="light"
              >
                {{ scope.row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="最后登录时间" width="180">
            <template slot-scope="scope">
              {{ scope.row.lastLoginTime ? formatDateTime(scope.row.lastLoginTime) : '-' }}
            </template>
          </el-table-column>

          <el-table-column label="创建时间" width="180">
            <template slot-scope="scope">
              {{ formatDateTime(scope.row.createdTime) }}
            </template>
          </el-table-column>

          <el-table-column label="操作" min-width="180" fixed="right">
            <template slot-scope="scope">
              <el-button
                v-if="scope.row.role !== 'ADMIN'"
                type="text"
                size="small"
                :icon="scope.row.status === 1 ? 'el-icon-circle-close' : 'el-icon-circle-check'"
                @click="handleToggleStatus(scope.row)"
              >
                {{ scope.row.status === 1 ? '禁用' : '启用' }}
              </el-button>
              <el-button
                v-if="scope.row.role !== 'ADMIN'"
                type="text"
                size="small"
                icon="el-icon-delete"
                style="color: #f56c6c"
                @click="handleDeleteUser(scope.row)"
              >删除</el-button>
              <span v-if="scope.row.role === 'ADMIN'" style="color: #909399; font-size: 12px">
                管理员账户
              </span>
            </template>
          </el-table-column>
        </el-table>

        <el-empty
          v-if="!loading && users.length === 0"
          description="暂无用户"
        ></el-empty>
      </el-card>
    </el-main>
  </div>
</template>

<script>
import { userApi } from '../api'

export default {
  name: 'UserManagement',
  data() {
    return {
      users: [],
      loading: false,
      username: '',
      nickname: '',
      userRole: ''
    }
  },
  created() {
    this.username = localStorage.getItem('username')
    this.nickname = localStorage.getItem('nickname')
    this.userRole = localStorage.getItem('role')
    
    console.log('当前用户角色:', this.userRole)
    
    // 检查是否是管理员
    if (this.userRole !== 'ADMIN') {
      this.$message.error('需要管理员权限（当前角色: ' + (this.userRole || '未登录') + '）')
      this.$router.push('/')
      return
    }
    
    this.loadUsers()
  },
  methods: {
    // 加载用户列表
    async loadUsers() {
      this.loading = true
      try {
        const response = await userApi.getAllUsers()
        this.users = response.data
      } catch (error) {
        this.$message.error('加载用户列表失败: ' + (error.response?.data?.message || error.message))
      } finally {
        this.loading = false
      }
    },

    // 切换用户状态（启用/禁用）
    handleToggleStatus(user) {
      const action = user.status === 1 ? '禁用' : '启用'
      this.$confirm(`确定要${action}用户 "${user.username}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const newStatus = user.status === 1 ? 0 : 1
          await userApi.updateUserStatus(user.id, newStatus)
          this.$message.success(`${action}成功`)
          this.loadUsers()
        } catch (error) {
          this.$message.error(`${action}失败: ` + (error.response?.data?.message || error.message))
        }
      }).catch(() => {
        this.$message.info('已取消操作')
      })
    },

    // 删除用户
    handleDeleteUser(user) {
      this.$confirm(`确定要删除用户 "${user.username}" 吗？此操作不可恢复！`, '警告', {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'error'
      }).then(async () => {
        try {
          await userApi.deleteUser(user.id)
          this.$message.success('删除成功')
          this.loadUsers()
        } catch (error) {
          this.$message.error('删除失败: ' + (error.response?.data?.message || error.message))
        }
      }).catch(() => {
        this.$message.info('已取消操作')
      })
    },

    // 格式化日期时间
    formatDateTime(dateTime) {
      if (!dateTime) return '-'
      const date = new Date(dateTime)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      const seconds = String(date.getSeconds()).padStart(2, '0')
      return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
    },

    // 退出登录
    handleLogout() {
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      localStorage.removeItem('nickname')
      localStorage.removeItem('role')
      localStorage.removeItem('userId')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.user-management {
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
  height: 64px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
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
  gap: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.95);
}

.main-container {
  flex: 1;
  padding: 24px;
  background-color: #f0f2f5;
  overflow-y: auto;
  overflow-x: hidden;
}

.main-container ::v-deep .el-card {
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border: none;
}

.main-container ::v-deep .el-card__header {
  padding: 20px 24px;
  border-bottom: 2px solid #f0f0f0;
  background: white;
  border-radius: 8px 8px 0 0;
}

.main-container ::v-deep .el-card__body {
  padding: 0;
  background: white;
  border-radius: 0 0 8px 8px;
}

.main-container ::v-deep .el-table {
  width: 100% !important;
  border-radius: 0 0 8px 8px;
  margin: 0 !important;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  font-size: 16px;
  color: #1f1f1f;
}

/* 优化表格样式 */
.main-container ::v-deep .el-table {
  border-radius: 8px;
  overflow: hidden;
}

.main-container ::v-deep .el-table th {
  background: #fafafa;
  color: #595959;
  font-weight: 600;
  padding: 16px 0;
  font-size: 14px;
}

.main-container ::v-deep .el-table td {
  padding: 14px 0;
  font-size: 14px;
}

.main-container ::v-deep .el-table--striped .el-table__body tr.el-table__row--striped td {
  background: #fafafa;
}

.main-container ::v-deep .el-table--enable-row-hover .el-table__body tr:hover > td {
  background: #f5f7fa;
  transition: background 0.3s;
}

/* 优化按钮样式 */
.main-container ::v-deep .el-button--text {
  padding: 0 8px;
}

.main-container ::v-deep .el-button--text:hover {
  color: #1890ff;
}

/* 优化标签样式 */
.main-container ::v-deep .el-tag {
  border-radius: 16px;
  padding: 5px 16px;
  font-weight: 600;
  font-size: 12px;
  border: none;
  letter-spacing: 0.5px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
  height: auto;
  text-align: center;
}

.main-container ::v-deep .el-tag--success {
  background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
  color: white;
}

.main-container ::v-deep .el-tag--warning {
  background: linear-gradient(135deg, #fa8c16 0%, #ffa940 100%);
  color: white;
}

.main-container ::v-deep .el-tag--danger {
  background: linear-gradient(135deg, #f5222d 0%, #ff4d4f 100%);
  color: white;
}

.main-container ::v-deep .el-tag--info {
  background: linear-gradient(135deg, #8c8c8c 0%, #bfbfbf 100%);
  color: white;
}

/* 滚动条优化 */
.main-container ::v-deep .el-scrollbar__wrap {
  overflow-x: hidden;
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
