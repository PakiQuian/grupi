<template>
  <div v-if="user">
    {{ user }}
  </div>
  <div v-else-if="isLoading" class="text-center py-8">
    <v-progress-circular indeterminate color="primary" size="64" />
    <p class="mt-4 text-body-1">Loading user...</p>
  </div>
  <div v-else class="text-center py-8">
    <p class="text-body-1 text-error">User not found</p>
  </div>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router'
import { ref, onMounted } from 'vue'
import { userService } from '@/services'
import { useNotifications } from '@/composables/useNotifications'
import type { User } from '@/models'

const route = useRoute()
const { showError } = useNotifications()
const user = ref<User | null>(null)
const isLoading = ref(false)

onMounted(async () => {
  const id = parseInt(route.params.id as string)
  if (isNaN(id)) {
    showError('Invalid user ID')
    return
  }

  isLoading.value = true
  try {
    user.value = await userService.getById(id)
  } catch (error) {
    console.error('Error loading user:', error)
    showError('Failed to load user')
  } finally {
    isLoading.value = false
  }
})
</script>
