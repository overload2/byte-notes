<template>
  <div class="projects-page">
    <div class="page-header">
      <h1 class="page-title">项目</h1>
      <p class="page-desc">一些有趣的开源项目和个人作品</p>
    </div>

    <div class="project-grid" v-if="projects.length">
      <ProjectCard
        v-for="project in projects"
        :key="project.id"
        :project="project"
      />
    </div>

    <div class="empty-state" v-else-if="!loading">
      <el-empty description="暂无项目" />
    </div>

    <div class="loading-state" v-if="loading">
      <el-row :gutter="24">
        <el-col :xs="24" :sm="12" :md="8" v-for="i in 6" :key="i">
          <el-skeleton :rows="4" animated style="margin-bottom: 24px" />
        </el-col>
      </el-row>
    </div>

    <div class="pagination" v-if="total > pageSize">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="fetchProjects"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getProjects } from '../api/project'
import ProjectCard from '../components/ProjectCard.vue'

const projects = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const loading = ref(false)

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

onMounted(() => {
  fetchProjects()
})
</script>

<style scoped>
.page-header {
  text-align: center;
  margin-bottom: 40px;
}

.page-title {
  font-size: 2rem;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.page-desc {
  color: var(--text-secondary);
  font-size: 1.05rem;
}

.project-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.empty-state {
  padding: 60px 0;
}

.loading-state {
  padding: 20px 0;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}

@media (max-width: 1024px) {
  .project-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .project-grid {
    grid-template-columns: 1fr;
  }

  .page-title {
    font-size: 1.5rem;
  }
}
</style>
