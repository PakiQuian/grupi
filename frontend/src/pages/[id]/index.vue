<template>
  <div v-if="user">
    {{ user }}
  </div>
</template>

<script setup>
import { useRoute } from 'vue-router'
import { ref, onMounted } from 'vue'

const route = useRoute()
const user = ref(null)

onMounted(async () => {
  const id = route.params.id
  const response = await fetch(`/api/users/${id}`)
  user.value = await response.json()
})
</script>
