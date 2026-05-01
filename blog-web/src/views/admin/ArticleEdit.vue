<template>
  <div class="admin-article-edit">
    <div class="edit-header">
      <h2 class="edit-title">{{ isEdit ? '编辑文章' : '新建文章' }}</h2>
      <div class="edit-actions">
        <el-button @click="goBack">取消</el-button>
        <el-button @click="handleSave('draft')" :loading="saving">
          保存草稿
        </el-button>
        <el-button type="primary" @click="handleSave('published')" :loading="saving">
          {{ isEdit ? '更新发布' : '发布文章' }}
        </el-button>
      </div>
    </div>

    <el-form :model="form" label-position="top" class="edit-form">
      <el-form-item label="标题">
        <el-input
          v-model="form.title"
          placeholder="请输入文章标题"
          size="large"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>

      <div class="form-row">
        <el-form-item label="分类" class="form-item-half">
          <el-select
            v-model="form.category"
            placeholder="选择分类"
            filterable
            allow-create
            style="width: 100%"
          >
            <el-option
              v-for="cat in categories"
              :key="cat"
              :label="cat"
              :value="cat"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="标签" class="form-item-half">
          <el-select
            v-model="form.tags"
            placeholder="选择标签"
            multiple
            filterable
            allow-create
            style="width: 100%"
          >
            <el-option
              v-for="tag in tags"
              :key="tag"
              :label="tag"
              :value="tag"
            />
          </el-select>
        </el-form-item>
      </div>

      <el-form-item label="摘要">
        <el-input
          v-model="form.summary"
          type="textarea"
          :rows="3"
          placeholder="请输入文章摘要（可选）"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="内容">
        <div ref="vditorRef" class="vditor-container"></div>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getArticleById, createArticle, updateArticle, getCategories, getTags } from '../../api/article'
import Vditor from 'vditor'
import 'vditor/dist/index.css'

const route = useRoute()
const router = useRouter()

const isEdit = ref(false)
const saving = ref(false)
const vditorRef = ref(null)
let vditorInstance = null

const categories = ref([])
const tags = ref([])

const form = reactive({
  title: '',
  category: '',
  tags: [],
  summary: '',
  content: ''
})

async function fetchArticle() {
  if (!route.params.id) return
  isEdit.value = true
  try {
    const res = await getArticleById(route.params.id)
    const data = res.data
    form.title = data.title || ''
    form.category = data.category || ''
    form.tags = data.tags || []
    form.summary = data.summary || ''
    form.content = data.content || ''
    if (vditorInstance) {
      vditorInstance.setValue(form.content)
    }
  } catch (e) {
    console.error('Failed to fetch article:', e)
    ElMessage.error('加载文章失败')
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

function initVditor() {
  vditorInstance = new Vditor(vditorRef.value, {
    height: 500,
    mode: 'ir',
    placeholder: '开始写作...',
    theme: 'classic',
    toolbar: [
      'emoji', 'headings', 'bold', 'italic', 'strike', '|',
      'line', 'quote', 'list', 'ordered-list', 'check', '|',
      'code', 'inline-code', 'table', '|',
      'link', 'upload', '|',
      'undo', 'redo', '|',
      'edit-mode', 'fullscreen', 'preview', 'outline', '|',
      {
        name: 'more',
        toolbar: [
          'insert-before', 'insert-after', 'code-theme', 'content-theme',
          'export', 'devtools'
        ]
      }
    ],
    preview: {
      math: {
        engine: 'KaTeX'
      },
      markdown: {
        toc: true,
        mark: true
      }
    },
    after: () => {
      if (form.content) {
        vditorInstance.setValue(form.content)
      }
    }
  })
}

async function handleSave(status) {
  if (!form.title.trim()) {
    ElMessage.warning('请输入文章标题')
    return
  }

  saving.value = true
  try {
    const content = vditorInstance ? vditorInstance.getValue() : ''
    const data = {
      title: form.title,
      category: form.category,
      tags: form.tags,
      summary: form.summary,
      content,
      status
    }

    if (isEdit.value) {
      await updateArticle(route.params.id, data)
      ElMessage.success('文章更新成功')
    } else {
      await createArticle(data)
      ElMessage.success('文章创建成功')
    }
    router.push('/admin/articles')
  } catch (e) {
    console.error('Failed to save article:', e)
  } finally {
    saving.value = false
  }
}

function goBack() {
  router.push('/admin/articles')
}

onMounted(async () => {
  await nextTick()
  initVditor()
  fetchArticle()
  fetchCategories()
  fetchTags()
})

onBeforeUnmount(() => {
  if (vditorInstance) {
    vditorInstance.destroy()
    vditorInstance = null
  }
})
</script>

<style scoped>
.admin-article-edit {
  background: var(--bg-white);
  border-radius: var(--radius-lg);
  padding: 24px;
  border: 1px solid var(--border-color);
}

.edit-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 12px;
}

.edit-title {
  font-size: 1.25rem;
  font-weight: 600;
}

.edit-actions {
  display: flex;
  gap: 8px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.vditor-container {
  width: 100%;
  border-radius: var(--radius-md);
  overflow: hidden;
}

@media (max-width: 768px) {
  .form-row {
    grid-template-columns: 1fr;
  }

  .edit-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .edit-actions {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>
