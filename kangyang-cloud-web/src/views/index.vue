<template>
  <div class="app-container home">
    <!-- 顶部问候 -->
    <div class="welcome-card">
      <div class="welcome-main">
        <el-avatar :size="52" :src="userStore.avatar" class="welcome-avatar" />
        <div class="welcome-text">
          <h3>{{ greeting }}，{{ userStore.nickName || userStore.name }}</h3>
          <p>欢迎使用康养云管理系统</p>
        </div>
      </div>
      <div class="welcome-date">
        <el-icon><Calendar /></el-icon>
        <span>{{ todayText }}</span>
      </div>
    </div>

    <!-- 数据概览 -->
    <div class="stat-grid">
      <div
        v-for="s in stats"
        :key="s.key"
        class="stat-card"
        :class="{ clickable: s.visible }"
        @click="s.visible && go(s.path)"
      >
        <div class="stat-icon">
          <el-icon :size="22"><component :is="s.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-label">{{ s.label }}</div>
          <div class="stat-value">{{ s.visible ? (s.loading ? '—' : s.value ?? '—') : '—' }}</div>
          <div class="stat-desc">{{ s.visible ? '点击查看' : '暂无查看权限' }}</div>
        </div>
      </div>
    </div>

    <el-row :gutter="16">
      <!-- 快捷入口 -->
      <el-col :xs="24" :lg="16">
        <el-card shadow="never" class="panel">
          <template #header>
            <div class="panel-head">
              <span>快捷入口</span>
            </div>
          </template>
          <div v-if="shortcuts.length" class="shortcut-grid">
            <div
              v-for="s in shortcuts"
              :key="s.path"
              class="shortcut-item"
              @click="go(s.path)"
            >
              <div class="shortcut-icon">
                <el-icon :size="18"><component :is="s.icon" /></el-icon>
              </div>
              <span>{{ s.label }}</span>
            </div>
          </div>
          <el-empty v-else description="暂无可用功能入口" :image-size="80" />
        </el-card>
      </el-col>

      <!-- 系统信息 -->
      <el-col :xs="24" :lg="8">
        <el-card shadow="never" class="panel">
          <template #header>
            <div class="panel-head">
              <span>系统信息</span>
            </div>
          </template>
          <ul class="info-list">
            <li><span class="k">系统版本</span><span class="v">v{{ version }}</span></li>
            <li><span class="k">后端框架</span><span class="v">Spring Boot 4.1.2</span></li>
            <li><span class="k">前端框架</span><span class="v">Vue 3 + Element Plus</span></li>
            <li><span class="k">数据存储</span><span class="v">MySQL 8 · Redis</span></li>
            <li><span class="k">接口文档</span><span class="v">/swagger-ui.html</span></li>
          </ul>
        </el-card>
      </el-col>
    </el-row>

    <!-- 使用提示 -->
    <el-card shadow="never" class="panel tips-panel">
      <template #header>
        <div class="panel-head">
          <span>使用提示</span>
        </div>
      </template>
      <ol class="tips">
        <li>首次登录后，请进入右上角「个人中心」及时修改初始密码。</li>
        <li>在「服务管理」中维护护理项目、护理计划与护理等级，配置护理服务内容。</li>
        <li>在「系统管理」中管理用户、角色、部门、菜单与字典参数等基础数据。</li>
        <li>接口文档地址为 <code>/swagger-ui.html</code>（后端 8080 端口），便于接口联调。</li>
      </ol>
    </el-card>
  </div>
</template>

<script setup name="Index">
import {
  Calendar,
  FirstAidKit,
  List,
  Star,
  User,
  UserFilled,
  Menu,
  AlarmClock,
  MagicStick
} from '@element-plus/icons-vue'
import useUserStore from '@/store/modules/user'
import { checkPermi } from '@/utils/permission'
import { listNursingProject } from '@/api/nursing/nursingProject'
import { listNursingPlan } from '@/api/nursing/nursingPlan'
import { listNursingLevel } from '@/api/nursing/nursingLevel'
import { listUser } from '@/api/system/user'

const userStore = useUserStore()
const router = useRouter()
const version = '1.0.0'

const now = new Date()
const week = ['日', '一', '二', '三', '四', '五', '六']
const todayText = `${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日 星期${week[now.getDay()]}`
const hour = now.getHours()
const greeting = hour < 6 ? '凌晨好' : hour < 12 ? '上午好' : hour < 14 ? '中午好' : hour < 18 ? '下午好' : '晚上好'

const stats = reactive([
  {
    key: 'project',
    label: '护理项目',
    icon: FirstAidKit,
    path: '/nursing/nursingProject',
    perm: 'nursing:nursingProject:list',
    loader: () => listNursingProject({ pageNum: 1, pageSize: 1 })
  },
  {
    key: 'plan',
    label: '护理计划',
    icon: List,
    path: '/serve/nursingPlan',
    perm: 'nursing:nursingPlan:list',
    loader: () => listNursingPlan({ pageNum: 1, pageSize: 1 })
  },
  {
    key: 'level',
    label: '护理等级',
    icon: Star,
    path: '/serve/nursingLevel',
    perm: 'nursing:nursingLevel:list',
    loader: () => listNursingLevel({ pageNum: 1, pageSize: 1 })
  },
  {
    key: 'user',
    label: '系统用户',
    icon: User,
    path: '/system/user',
    perm: 'system:user:list',
    loader: () => listUser({ pageNum: 1, pageSize: 1 })
  }
].map(s => ({ ...s, value: null, loading: false, visible: false })))

stats.forEach(s => {
  s.visible = checkPermi([s.perm])
  if (!s.visible) return
  s.loading = true
  s.loader()
    .then(res => {
      s.value = res && res.total !== undefined ? res.total : (res && res.rows ? res.rows.length : 0)
    })
    .catch(() => {})
    .finally(() => {
      s.loading = false
    })
})

const allShortcuts = [
  { label: '护理项目', path: '/nursing/nursingProject', icon: FirstAidKit, perm: 'nursing:nursingProject:list' },
  { label: '护理计划', path: '/serve/nursingPlan', icon: List, perm: 'nursing:nursingPlan:list' },
  { label: '护理等级', path: '/serve/nursingLevel', icon: Star, perm: 'nursing:nursingLevel:list' },
  { label: '用户管理', path: '/system/user', icon: User, perm: 'system:user:list' },
  { label: '角色管理', path: '/system/role', icon: UserFilled, perm: 'system:role:list' },
  { label: '菜单管理', path: '/system/menu', icon: Menu, perm: 'system:menu:list' },
  { label: '定时任务', path: '/monitor/job', icon: AlarmClock, perm: 'monitor:job:list' },
  { label: '代码生成', path: '/tool/gen', icon: MagicStick, perm: 'tool:gen:list' }
]

const shortcuts = computed(() => allShortcuts.filter(s => checkPermi([s.perm])))

function go(path) {
  router.push(path)
}
</script>

<style scoped lang="scss">
.home {
  color: var(--el-text-color-primary);

  .welcome-card {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
    padding: 18px 22px;
    margin-bottom: 16px;
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 10px;

    .welcome-main {
      display: flex;
      align-items: center;
      gap: 14px;
      min-width: 0;

      .welcome-avatar {
        flex-shrink: 0;
        background: var(--el-color-primary-light-9);
      }

      .welcome-text {
        min-width: 0;

        h3 {
          margin: 0;
          font-size: 17px;
          font-weight: 600;
          color: var(--el-text-color-primary);
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        p {
          margin: 6px 0 0;
          font-size: 13px;
          color: var(--el-text-color-secondary);
        }
      }
    }

    .welcome-date {
      display: flex;
      align-items: center;
      gap: 6px;
      flex-shrink: 0;
      font-size: 13px;
      color: var(--el-text-color-secondary);
    }
  }

  .stat-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 16px;
    margin-bottom: 16px;
  }

  .stat-card {
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 18px 20px;
    background: var(--el-bg-color);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 10px;
    transition: box-shadow 0.2s, border-color 0.2s, transform 0.2s;

    &.clickable {
      cursor: pointer;

      &:hover {
        border-color: var(--el-color-primary-light-5);
        box-shadow: 0 4px 16px rgba(31, 45, 61, 0.08);
      }
    }

    .stat-icon {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 44px;
      height: 44px;
      flex-shrink: 0;
      border-radius: 10px;
      color: var(--el-color-primary);
      background: var(--el-color-primary-light-9);
    }

    .stat-info {
      min-width: 0;
    }

    .stat-label {
      font-size: 13px;
      color: var(--el-text-color-secondary);
    }

    .stat-value {
      margin: 2px 0;
      font-size: 24px;
      font-weight: 600;
      line-height: 1.3;
      font-variant-numeric: tabular-nums;
      color: var(--el-text-color-primary);
    }

    .stat-desc {
      font-size: 12px;
      color: var(--el-text-color-placeholder);
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
  }

  .panel {
    margin-bottom: 16px;
    border-radius: 10px;
    border-color: var(--el-border-color-lighter);

    :deep(.el-card__header) {
      padding: 14px 18px;
      border-bottom-color: var(--el-border-color-lighter);
    }

    :deep(.el-card__body) {
      padding: 18px;
    }

    .panel-head {
      display: flex;
      align-items: center;
      justify-content: space-between;
      font-size: 15px;
      font-weight: 600;
      color: var(--el-text-color-primary);
    }
  }

  .shortcut-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 12px;
  }

  .shortcut-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 12px 14px;
    font-size: 13px;
    color: var(--el-text-color-regular);
    background: var(--el-fill-color-lighter);
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 8px;
    cursor: pointer;
    transition: border-color 0.2s, background-color 0.2s, color 0.2s;

    &:hover {
      color: var(--el-color-primary);
      border-color: var(--el-color-primary-light-5);
      background: var(--el-color-primary-light-9);
    }

    .shortcut-icon {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 32px;
      height: 32px;
      flex-shrink: 0;
      border-radius: 8px;
      color: var(--el-color-primary);
      background: var(--el-bg-color);
      border: 1px solid var(--el-border-color-lighter);
    }
  }

  .info-list {
    margin: 0;
    padding: 0;
    list-style: none;

    li {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      padding: 10px 0;
      font-size: 13px;
      border-bottom: 1px dashed var(--el-border-color-lighter);

      &:last-child {
        border-bottom: none;
        padding-bottom: 0;
      }

      &:first-child {
        padding-top: 0;
      }

      .k {
        color: var(--el-text-color-secondary);
        flex-shrink: 0;
      }

      .v {
        color: var(--el-text-color-primary);
        text-align: right;
        word-break: break-all;
      }
    }
  }

  .tips {
    margin: 0;
    padding-left: 18px;
    font-size: 13px;
    line-height: 2;
    color: var(--el-text-color-secondary);

    code {
      padding: 1px 6px;
      border-radius: 4px;
      font-size: 12px;
      background: var(--el-fill-color-light);
      color: var(--el-color-primary);
    }
  }
}

@media (max-width: 992px) {
  .home {
    .stat-grid {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .shortcut-grid {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }
  }
}

@media (max-width: 640px) {
  .home {
    .welcome-card {
      .welcome-date {
        display: none;
      }
    }

    .stat-grid {
      gap: 12px;
    }

    .stat-card {
      padding: 14px 16px;
    }
  }
}
</style>
