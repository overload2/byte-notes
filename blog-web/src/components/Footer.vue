<template>
  <footer class="footer">
    <div class="footer-inner">
      <div class="footer-content">
        <span class="copyright">© {{ currentYear }} Byte Notes</span>
        <span class="divider">·</span>
        <span class="tech">Powered by Vue 3 & Element Plus</span>
      </div>
    </div>
  </footer>
</template>

<script setup>
const currentYear = new Date().getFullYear()
</script>

<style scoped>
.footer {
  background: var(--bg-dark);
  color: #64748b;
  padding: 20px 0;
  margin-top: auto;
}

.footer-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.footer-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 0.875rem;
}

.divider {
  color: #475569;
}

.tech {
  color: #64748b;
}
</style>
