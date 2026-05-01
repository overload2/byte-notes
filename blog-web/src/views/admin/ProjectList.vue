<template>
  <div class="admin-projects">
    <div class="admin-header">
      <h2 class="admin-title">项目管理</h2>
      <el-button type="primary" @click="showDialog()">
        <el-icon><plus /></el-icon>
        新建项目
      </el-button>
    </div>

    <el-table
      :data="projects"
      v-loading="loading"
      border
      stripe
      style="width: 100%"
    >
      <el-table-column prop="name" label="项目名称" min-width="150" show-overflow-tooltip />
      <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
      <el-table-column label="技术栈" min-width="180">
        <template #default="{ row }">
          <el-tag
            v-for="tech in (row.techStack || [])"
            :key="tech"
            size="small"
            class="tech-tag"
            effect="plain"
          >
            {{ tech }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="链接" width="160" align="center">
        <template #default="{ row }">
          <a v-if="row.githubUrl" :href="row.githubUrl" target="_blank" class="table-link">GitHub</a>
          <span v-if="row.githubUrl && row.demoUrl"> | </span>
          <a v-if="row.demoUrl" :href="row.demoUrl" target="_blank" class="table-link">Demo</a>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right" align="center">
        <template #default="{ row }">
          <el-button size="small" type="primary" link @click="showDialog(row)">
            编辑
          </el-button>
          <el-button size="small" type="danger" link @click="handleDelete(row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination" v-if="total > pageSize">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="fetchProjects"
      />
    </div>

    <!-- Create/Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="editingProject ? '编辑项目' : '新建项目'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" label-position="top">
        <el-form-item label="项目名称" required>
          <el-input v-model="form.name" placeholder="请输入项目名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入项目描述"
          />
        </el-form-item>
        <el-form-item label="封面图片 URL">
          <el-input v-model="form.cover" placeholder="https://example.com/cover.png" />
        </el-form-item>
        <el-form-item label="技术栈（逗号分隔）">
          <el-input v-model="techStackInput" placeholder="Vue, Node.js, MySQL" />
        </el-form-item>
        <div class="form-row">
          <el-form-item label="GitHub 地址" class="form-item-half">
            <el-input v-model="form.githubUrl" placeholder="https://github.com/..." />
          </el-form-item>
          <el-form-item label="Demo 地址" class="form-item-half">
            <el-input v-model="form.demoUrl" placeholder="https://demo.example.com" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">
          {{ editingProject ? '保存' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getProjects, createProject, updateProject, deleteProject } from '../../api/project'

const projects = ref([])
const currentPage = ref(1)
const pageSize = ref(15)
const total = ref(0)
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editingProject = ref(null)
const techStackInput = ref('')

const form = reactive({
  name: '',
  description: '',
  cover: '',
  techStack: [],
  githubUrl: '',
  demoUrl: ''
})

async function fetchProjects() {
  loading.value = true
  try {
    const res = await getProjects({
      page: currentPage.value,
      size: pageSize.value
    })
    projects.value = res.data?.list || res.data || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error('Failed to fetch projects:', e)
  } finally {
    loading.value = false
  }
}

function showDialog(project = null) {
  editingProject.value = project
  if (project) {
    form.name = project.name || ''
    form.description = project.description || ''
    form.cover = project.cover || ''
    form.githubUrl = project.githubUrl || ''
    form.demoUrl = project.demoUrl || ''
    techStackInput.value = (project.techStack || []).join(', ')
  } else {
    form.name = ''
    form.description = ''
    form.cover = ''
    form.githubUrl = ''
    form.demoUrl = ''
    techStackInput.value = ''
  }
  dialogVisible.value = true
}

async function handleSave() {
  if (!form.name.trim()) {
    ElMessage.warning('请输入项目名称')
    return
  }

  saving.value = true
  try {
    const data = {
      ...form,
      techStack: techStackInput.value
        .split(',')
        .map(s => s.trim())
        .filter(Boolean)
    }

    if (editingProject.value) {
      await updateProject(editingProject.value.id, data)
      ElMessage.success('项目更新成功')
    } else {
      await createProject(data)
      ElMessage.success('项目创建成功')
    }
    dialogVisible.value = false
    fetchProjects()
  } catch (e) {
    console.error('Failed to save project:', e)
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定要删除项目「${row.name}」吗？此操作不可撤销。`,
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    await deleteProject(row.id)
    ElMessage.success('删除成功')
    fetchProjects()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('Failed to delete project:', e)
    }
  }
}

onMounted(() => {
  fetchProjects()
})
</script>

<style scoped>
.admin-projects {
  background: var(--bg-white);
  border-radius: var(--radius-lg);
  padding: 24px;
  border: 1px solid var(--border-color);
}

.admin-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.admin-title {
  font-size: 1.25rem;
  font-weight: 600;
}

.tech-tag {
  margin-right: 4px;
  margin-bottom: 4px;
}

.table-link {
  color: var(--primary-color);
  text-decoration: none;
  font-size: 0.85rem;
}

.table-link:hover {
  text-decoration: underline;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

@media (max-width: 768px) {
  .form-row {
    grid-template-columns: 1fr;
  }
}
</style>
