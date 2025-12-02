<template>
  <v-dialog v-model="dialog" max-width="500px" persistent>
    <v-card class="rounded-xl">
      <v-card-title class="text-h5 pa-6 d-flex align-center justify-space-between">
        <span>{{ $t('admin.block_user') }}</span>
        <v-btn icon variant="text" size="small" @click="close">
          <v-icon>mdi-close</v-icon>
        </v-btn>
      </v-card-title>

      <v-divider />

      <v-card-text class="pa-6">
        <v-alert type="warning" variant="tonal" class="mb-4" :icon="false">
          <div class="d-flex align-center" style="gap: 8px">
            <v-icon class="align-center" color="warning">mdi-alert</v-icon>
            <div>{{ $t('admin.block_user_confirmation') }}</div>
          </div>
        </v-alert>

        <div v-if="user" class="user-info pa-4 bg-grey-lighten-4 rounded">
          <div class="text-subtitle-2 text-medium-emphasis mb-2">{{ $t('user') }}</div>
          <div class="text-body-1 font-weight-medium">{{ user.user.email }}</div>
          <div v-if="user.user.firstName && user.user.lastName" class="text-body-2 text-medium-emphasis">{{ user.user.firstName }} {{ user.user.lastName }}</div>
        </div>
      </v-card-text>

      <v-divider />

      <v-card-actions class="pa-4">
        <v-spacer />
        <v-btn color="grey" variant="text" @click="close" :disabled="isBlocking">
          <v-icon start>mdi-close</v-icon>
          {{ $t('back') }}
        </v-btn>
        <v-btn color="error" variant="elevated" @click="confirmBlock" :loading="isBlocking">
          <v-icon start>mdi-cancel</v-icon>
          {{ $t('admin.block') }}
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import type { EnrichedUser } from '@/models';

interface Props {
  modelValue: boolean;
  user: EnrichedUser | null;
}

interface Emits {
  (e: 'update:modelValue', value: boolean): void;
  (e: 'confirm', userId: number): void;
}

const props = defineProps<Props>();
const emit = defineEmits<Emits>();

const dialog = ref(props.modelValue);
const isBlocking = ref(false);

watch(
  () => props.modelValue,
  (newValue) => {
    dialog.value = newValue;
  }
);

watch(dialog, (newValue) => {
  emit('update:modelValue', newValue);
});

const close = () => {
  if (!isBlocking.value) {
    dialog.value = false;
  }
};

const confirmBlock = async () => {
  if (!props.user) return;

  isBlocking.value = true;
  emit('confirm', props.user.user.id);
  // The parent will handle closing the dialog after the block operation completes
};

// Reset isBlocking when dialog closes
watch(dialog, (newValue) => {
  if (!newValue) {
    isBlocking.value = false;
  }
});
</script>

<style scoped>
.user-info {
  border-left: 4px solid rgb(var(--v-theme-primary));
}

.text-medium-emphasis {
  color: rgba(var(--v-theme-on-surface), 0.6) !important;
}
</style>
