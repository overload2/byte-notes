<template>
  <div class="article-detail">
    <div class="detail-container" v-if="article">
      <div class="detail-header">
        <h1 class="detail-title">{{ article.title }}</h1>
        <div class="detail-meta">
          <span class="category" v-if="article.category">{{ article.category }}</span>
          <span class="date">{{ formatDate(article.createdAt) }}</span>
          <span class="views">
            <el-icon><view /></el-icon>
            {{ article.viewCount || 0 }} 次阅读
          </span>
        </div>
        <div class="detail-tags" v-if="article.tags && article.tags.length">
          <el-tag
            v-for="tag in article.tags"
            :key="tag"
            size="small"
            type="info"
            effect="plain"
          >
            {{ tag }}
          </el-tag>
        </div>
      </div>
      <el-divider />
      <div class="detail-content">
        <div ref="contentRef" class="vditor-reset" v-html="renderedContent"></div>
      </div>
      <div class="detail-footer">
        <el-button @click="goBack">
          <el-icon><arrow-left /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <div class="loading-state" v-else-if="loading">
      <el-skeleton :rows="8" animated />
    </div>

    <div class="error-state" v-else>
      <el-empty description="文章不存在或已被删除">
        <el-button type="primary" @click="goBack">返回首页</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { View, ArrowLeft } from '@element-plus/icons-vue'
import { getArticleById } from '../api/article'
import Vditor from 'vditor'
import 'vditor/dist/index.css'

const route = useRoute()
const router = useRouter()

const article = ref(null)
const renderedContent = ref('')
const contentRef = ref(null)
const loading = ref(true)

async function fetchArticle() {
  loading.value = true
  try {
    const res = await getArticleById(route.params.id)
    article.value = res.data
    if (article.value?.content) {
      renderedContent.value = Vditor.md2html(article.value.content)
    }
  } catch (e) {
    console.error('Failed to fetch article:', e)
    article.value = null
  } finally {
    loading.value = false
  }
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

function goBack() {
  router.push('/')
}

onMounted(() => {
  fetchArticle()
})
</script>

<style scoped>
.article-detail {
  max-width: 800px;
  margin: 0 auto;
}

.detail-container {
  background: var(--bg-white);
  border-radius: var(--radius-lg);
  padding: 40px;
  border: 1px solid var(--border-color);
}

.detail-header {
  text-align: center;
  margin-bottom: 8px;
}

.detail-title {
  font-size: 2rem;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 16px;
  line-height: 1.4;
}

.detail-meta {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  font-size: 0.9rem;
  color: var(--text-muted);
  margin-bottom: 12px;
}

.category {
  background: var(--primary-light);
  color: var(--primary-color);
  padding: 2px 12px;
  border-radius: 20px;
  font-weight: 500;
  font-size: 0.85rem;
}

.views {
  display: flex;
  align-items: center;
  gap: 4px;
}

.detail-tags {
  display: flex;
  justify-content: center;
  gap: 8px;
}

.detail-content {
  padding: 20px 0;
  line-height: 1.8;
  font-size: 1rem;
}

.detail-content :deep(h1),
.detail-content :deep(h2),
.detail-content :deep(h3) {
  margin-top: 1.5em;
  margin-bottom: 0.5em;
  color: var(--text-primary);
}

.detail-content :deep(h2) {
  padding-bottom: 8px;
  border-bottom: 1px solid var(--border-color);
}

.detail-content :deep(p) {
  margin-bottom: 1em;
  color: var(--text-primary);
}

.detail-content :deep(code) {
  background: #f1f5f9;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 0.9em;
  color: #e11d48;
  font-family: 'JetBrains Mono', 'Fira Code', monospace;
}

.detail-content :deep(pre) {
  background: #1e293b;
  color: #e2e8f0;
  padding: 16px 20px;
  border-radius: var(--radius-md);
  overflow-x: auto;
  margin-bottom: 1em;
  font-family: 'JetBrains Mono', 'Fira Code', monospace;
  font-size: 0.9em;
  line-height: 1.6;
}

.detail-content :deep(pre code) {
  background: none;
  color: inherit;
  padding: 0;
}

.detail-content :deep(blockquote) {
  border-left: 4px solid var(--primary-color);
  padding: 12px 16px;
  margin: 1em 0;
  background: var(--primary-light);
  border-radius: 0 var(--radius-sm) var(--radius-sm) 0;
  color: var(--text-secondary);
}

.detail-content :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 1em 0;
}

.detail-content :deep(th),
.detail-content :deep(td) {
  border: 1px solid var(--border-color);
  padding: 10px 14px;
  text-align: left;
}

.detail-content :deep(th) {
  background: var(--bg-light);
  font-weight: 600;
}

.detail-content :deep(img) {
  max-width: 100%;
  border-radius: var(--radius-md);
  margin: 1em 0;
}

.detail-content :deep(ul),
.detail-content :deep(ol) {
  padding-left: 1.5em;
  margin-bottom: 1em;
}

.detail-content :deep(li) {
  margin-bottom: 0.25em;
}

.detail-content :deep(a) {
  color: var(--primary-color);
  text-decoration: underline;
}

.detail-footer {
  margin-top: 32px;
  padding-top: 20px;
  border-top: 1px solid var(--border-color);
}

.loading-state,
.error-state {
  background: var(--bg-white);
  border-radius: var(--radius-lg);
  padding: 60px 40px;
  border: 1px solid var(--border-color);
}

@media (max-width: 768px) {
  .detail-container {
    padding: 24px 16px;
  }

  .detail-title {
    font-size: 1.5rem;
  }

  .detail-meta {
    flex-wrap: wrap;
    gap: 8px;
  }
}
</style>
