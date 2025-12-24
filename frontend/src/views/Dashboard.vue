<template>
  <div class="dashboard-container">
    <el-container>
      <el-header>
        <div class="header-left">
          <h2>GeoAgent - 地理智能助手</h2>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="el-dropdown-link">
              {{ currentUser?.username || "用户" }}
              <el-icon class="el-icon--right">
                <arrow-down />
              </el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-card>
              <template #header>
                <div class="card-header">
                  <span>地理信息查询</span>
                </div>
              </template>

              <div class="query-container">
                <el-input
                    v-model="query"
                    type="textarea"
                    :rows="4"
                    placeholder="请输入您想查询的地理信息..."
                />
                <div class="query-btn-container">
                  <el-button
                      type="primary"
                      :loading="queryLoading"
                      @click="handleQuery"
                  >
                    查询
                  </el-button>
                </div>
              </div>

              <!-- 正式显示：使用marked转换后的数据 -->
              <div v-if="result.length > 0" class="result-container">
                <h3>查询结果</h3>
                <div class="result-content" v-html="markedResult"></div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { marked } from 'marked'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import axios from 'axios'

export default {
  name: 'Dashboard',
  components: {
    ArrowDown
  },
  setup() {
    const store = useStore()
    const router = useRouter()

    const query = ref('')
    const result = ref('')
    const queryLoading = ref(false)

    const currentUser = computed(() => store.getters.currentUser)

    // 计算属性，将Markdown文本转换为HTML
    const markedResult = computed(() => {
      // 使用marked库将Markdown文本转换为HTML，确保正确显示格式
      if (!result.value) return '';
      return marked(result.value);
    })

    // 设置axios的Authorization header
    onMounted(() => {
      const token = store.state.token
      if (token) {
        axios.defaults.headers.common['Authorization'] = `Bearer ${token}`
      }
    })

    const handleCommand = (command) => {
      if (command === 'logout') {
        ElMessageBox.confirm('确认退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          store.dispatch('logout')
              .then(() => {
                ElMessage.success('退出登录成功')
                router.push('/login')
              })
        })
      } else if (command === 'profile') {
        ElMessage.info('个人信息功能待开发')
      }
    }

    const handleQuery = () => {
      if (!query.value.trim()) {
        ElMessage.warning('请输入查询内容')
        return
      }

      queryLoading.value = true
      result.value = '' // 清空之前的结果

      // 修正：先声明token变量，再使用
      const authToken = store.state.token || localStorage.getItem('token')

      if (!authToken) {
        ElMessage.error('请先登录')
        queryLoading.value = false
        return
      }

      // 使用相对路径，通过代理转发到后端服务
      // 注意：EventSource API不支持自定义headers，所以我们将token放在URL参数中
      const eventSourceUrl = `/api/agent/chat/stream?query=${encodeURIComponent(query.value)}&token=${authToken}`;

      console.log("开始请求:", eventSourceUrl);
      // 重置result值
      result.value = '';
      console.log("重置result.value为:", result.value);
      
      // 简化：直接发送非流式请求，看看是否能获取数据
      const nonStreamUrl = `/api/agent/chat?query=${encodeURIComponent(query.value)}`;
      console.log("发送非流式请求到:", nonStreamUrl);
      
      fetch(nonStreamUrl, {
        method: 'POST',
        headers: {
          'Content-Type': 'text/plain',
          'Authorization': `Bearer ${authToken}`
        },
        credentials: 'include',
        body: query.value
      })
        .then(response => {
          if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
          }
          return response.text();
        })
        .then(data => {
          console.log("获取到非流式响应:", JSON.stringify(data));
          result.value = data;
          console.log("设置result.value为:", result.value);
          console.log("result.length:", result.value.length);
          queryLoading.value = false;
        })
        .catch(error => {
          console.error('查询失败:', error);
          queryLoading.value = false;
          
          if (error.message && (error.message.includes('401') || error.message.includes('403'))) {
            ElMessage.error('登录已过期，请重新登录');
            store.dispatch('logout').then(() => {
              router.push('/login');
            });
          } else {
            ElMessage.error('查询失败: ' + (error.message || '未知错误'));
          }
        });
    }

    return {
      query,
      result,
      markedResult,
      queryLoading,
      currentUser,
      handleCommand,
      handleQuery
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  height: 100vh;
}

.el-container {
  height: 100%;
}

.el-header {
  background-color: #fff;
  color: #333;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  padding: 0 20px;
}

.header-left h2 {
  margin: 0;
  color: #409EFF;
}

.header-right {
  display: flex;
  align-items: center;
}

.el-dropdown-link {
  cursor: pointer;
  color: #409EFF;
  display: flex;
  align-items: center;
}

.el-main {
  background-color: #f5f7fa;
  padding: 20px;
}

.card-header {
  font-weight: bold;
  font-size: 16px;
}

.query-container {
  margin-bottom: 20px;
}

.query-btn-container {
  margin-top: 15px;
  text-align: right;
}

.result-container {
  margin-top: 20px;
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 4px;
}

.result-container h3 {
  margin-top: 0;
  margin-bottom: 10px;
  color: #409EFF;
}
</style>