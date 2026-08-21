<template>
  <div class="page-header">
    <h1 class="page-title">{{ title }}</h1>
    <Button
      label="🏠 Главная"
      icon="pi pi-home"
      class="p-button-primary"
      @click="$router.push('/')"
    />
  </div>
</template>

<script setup>
defineProps({
  title: {
    type: String,
    required: true
  }
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.page-title {
  margin: 0;
  font-size: 1.8rem;
  font-weight: 600;
}
</style>