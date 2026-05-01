<template>
  <div class="project-card">
    <div class="card-cover" v-if="project.cover">
      <img :src="project.cover" :alt="project.name" />
    </div>
    <div class="card-cover placeholder" v-else>
      <span class="placeholder-icon">📦</span>
    </div>
    <div class="card-body">
      <h3 class="card-name">{{ project.name }}</h3>
      <p class="card-desc">{{ project.description }}</p>
      <div class="card-tech" v-if="project.techStack && project.techStack.length">
        <el-tag
          v-for="tech in project.techStack"
          :key="tech"
          size="small"
          effect="plain"
          class="tech-tag"
        >
          {{ tech }}
        </el-tag>
      </div>
      <div class="card-links">
        <a
          v-if="project.githubUrl"
          :href="project.githubUrl"
          target="_blank"
          rel="noopener"
          class="link-btn"
          @click.stop
        >
          <span>GitHub</span>
        </a>
        <a
          v-if="project.demoUrl"
          :href="project.demoUrl"
          target="_blank"
          rel="noopener"
          class="link-btn demo"
          @click.stop
        >
          <span>Demo</span>
        </a>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  project: {
    type: Object,
    required: true
  }
})
</script>

<style scoped>
.project-card {
  background: var(--bg-white);
  border-radius: var(--radius-lg);
  overflow: hidden;
  border: 1px solid var(--border-color);
  transition: all 0.3s ease;
}

.project-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
  border-color: transparent;
}

.card-cover {
  width: 100%;
  height: 180px;
  overflow: hidden;
}

.card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.project-card:hover .card-cover img {
  transform: scale(1.05);
}

.card-cover.placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--primary-light), #dbeafe);
}

.placeholder-icon {
  font-size: 3rem;
}

.card-body {
  padding: 20px;
}

.card-name {
  font-size: 1.15rem;
  font-weight: 600;
  margin-bottom: 8px;
  color: var(--text-primary);
}

.card-desc {
  color: var(--text-secondary);
  font-size: 0.9rem;
  line-height: 1.6;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-tech {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 16px;
}

.tech-tag {
  background: var(--primary-light);
  color: var(--primary-color);
  border: none;
  border-radius: 4px;
  font-size: 0.75rem;
}

.card-links {
  display: flex;
  gap: 8px;
}

.link-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 14px;
  border-radius: var(--radius-sm);
  font-size: 0.85rem;
  font-weight: 500;
  transition: all 0.2s ease;
  background: var(--bg-light);
  color: var(--text-primary);
  text-decoration: none;
  border: 1px solid var(--border-color);
}

.link-btn:hover {
  background: var(--primary-color);
  color: #ffffff;
  border-color: var(--primary-color);
}

.link-btn.demo {
  background: var(--primary-color);
  color: #ffffff;
  border-color: var(--primary-color);
}

.link-btn.demo:hover {
  background: var(--primary-hover);
  border-color: var(--primary-hover);
}
</style>
