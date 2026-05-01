<template>
  <div class="home">
    <div class="home-layout">
      <!-- Sidebar -->
      <aside class="sidebar">
        <div class="sidebar-section">
          <h3 class="sidebar-title">分类</h3>
          <div class="category-list">
            <div
              class="category-item"
              :class="{ active: !selectedCategory }"
              @click="selectedCategory = ''"
            >
              全部
            </div>
            <div
              v-for="cat in categories"
              :key="cat"
              class="category-item"
              :class="{ active: selectedCategory === cat }"
              @click="selectedCategory = cat"
            >
              {{ cat }}
            </div>
          </div>
        </div>
        <div class="sidebar-section">
          <h3 class="sidebar-title">标签</h3>
          <div class="tag-cloud">
            <el-tag
              v-for="tag in tags"
              :key="tag"
              :type="selectedTags.includes(tag) ? '' : 'info'"
              :effect="selectedTags.includes(tag) ? 'dark' : 'plain'"
              class="tag-item"
              @click="toggleTag(tag)"
            >
              {{ tag }}
            </el-tag>
          </div>
        </div>
      </aside>

      <!-- Main content -->
      <div class="main-list">
        <div class="list-header">
          <h2 class="list-title">
            {{ selectedCategory || '最新文章' }}
            <span class="article-count" v-if="total > 0">({{ total }})</span>
          </h2>
          <div class="active-filters" v-if="selectedTags.length">
            <el-tag
              v-for="tag in selectedTags"
              :key="tag"
              closable
              @close="toggleTag(tag)"
              size="small"
            >
              {{ tag }}
            </el-tag>
          </div>
        </div>

        <div class="article-list" v-if="articles.length">
          <ArticleCard
            v-for="article in articles"
            :key="article.id"
            :article="article"
          />
        </div>

        <div class="empty-state" v-else-if="!loading">
          <el-empty description="暂无文章" />
        </div>

        <div class="loading-state" v-if="loading">
          <el-skeleton :rows="3" animated />
        </div>

        <div class="pagination" v-if="total > pageSize">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="total"
            layout="prev, pager, next"
            @current-change="fetchArticles"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { getArticles, getCategories, getTags } from '../api/article'
import ArticleCard from '../components/ArticleCard.vue'

const articles = ref([])
const categories = ref([])
const tags = ref([])
const selectedCategory = ref('')
const selectedTags = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

async function fetchArticles() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      status: 'published'
    }
    if (selectedCategory.value) {
      params.category = selectedCategory.value
    }
    if (selectedTags.value.length) {
      params.tags = selectedTags.value.join(',')
    }
    const res = await getArticles(params)
    articles.value = res.data?.list || res.data || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error('Failed to fetch articles:', e)
  } finally {
    loading.value = false
  }
}

async function fetchCategories() {
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } catch (e) {
    console.error('Failed to fetch categories:', e)
  }
}

async function fetchTags() {
  try {
    const res = await getTags()
    tags.value = res.data || []
  } catch (e) {
    console.error('Failed to fetch tags:', e)
  }
}

function toggleTag(tag) {
  const idx = selectedTags.value.indexOf(tag)
  if (idx === -1) {
    selectedTags.value.push(tag)
  } else {
    selectedTags.value.splice(idx, 1)
  }
}

watch(selectedCategory, () => {
  currentPage.value = 1
  fetchArticles()
})

watch(selectedTags, () => {
  currentPage.value = 1
  fetchArticles()
}, { deep: true })

onMounted(() => {
  fetchArticles()
  fetchCategories()
  fetchTags()
})
</script>

<style scoped>
.home-layout {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 32px;
  align-items: start;
}

.sidebar {
  position: sticky;
  top: 84px;
}

.sidebar-section {
  background: var(--bg-white);
  border-radius: var(--radius-lg);
  padding: 20px;
  margin-bottom: 16px;
  border: 1px solid var(--border-color);
}

.sidebar-title {
  font-size: 0.95rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 2px solid var(--primary-color);
}

.category-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.category-item {
  padding: 8px 12px;
  border-radius: var(--radius-sm);
  cursor: pointer;
  font-size: 0.9rem;
  color: var(--text-secondary);
  transition: all 0.2s ease;
}

.category-item:hover {
  background: var(--primary-light);
  color: var(--primary-color);
}

.category-item.active {
  background: var(--primary-color);
  color: #ffffff;
  font-weight: 500;
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.tag-item {
  cursor: pointer;
  transition: all 0.2s ease;
}

.tag-item:hover {
  opacity: 0.8;
}

.list-header {
  margin-bottom: 20px;
}

.list-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: var(--text-primary);
}

.article-count {
  font-size: 0.9rem;
  color: var(--text-muted);
  font-weight: 400;
}

.active-filters {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 8px;
}

.article-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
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
  margin-top: 32px;
}

@media (max-width: 768px) {
  .home-layout {
    grid-template-columns: 1fr;
  }

  .sidebar {
    position: static;
  }
}
</style>
