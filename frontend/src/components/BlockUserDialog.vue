<template>
  <v-dialog v-model="dialog" max-width="550">
    <v-card class="join-dialog-card elevation-12 rounded-xl">
      <v-card-title class="join-dialog-header pa-6 text-center">
        <div class="header-section">
          <v-icon size="56" color="white" class="mb-2">mdi-account-cancel</v-icon>
          <h2 class="text-h5 font-weight-bold text-white mb-1">
            {{ $t('admin.block_user') }}
          </h2>
        </div>
      </v-card-title>

      <v-card-text class="pa-6">
        <v-alert type="warning" variant="tonal" density="comfortable" icon="mdi-alert" class="mb-4">
          {{ $t('admin.block_user_confirmation') }}
        </v-alert>

        <div v-if="user" class="user-info pa-4 bg-grey-lighten-4 rounded">
          <div class="text-subtitle-2 text-medium-emphasis mb-2">{{ $t('user') }}</div>
          <div class="text-body-1 font-weight-medium">{{ user.user.email }}</div>
          <div v-if="user.user.firstName && user.user.lastName" class="text-body-2 text-medium-emphasis">{{ user.user.firstName }} {{ user.user.lastName }}</div>
        </div>
      </v-card-text>

      <v-card-actions class="px-6 pb-4">
        <v-spacer />
        <v-btn
          variant="outlined"
          color="grey"
          size="large"
          @click="close"
          :disabled="isBlocking"
          class="mr-2"
        >
          <template #prepend>
            <v-icon>mdi-arrow-left</v-icon>
          </template>
          {{ $t('back') }}
        </v-btn>
        <v-btn
          color="error"
          variant="flat"
          size="large"
          @click="confirmBlock"
          :loading="isBlocking"
          class="dialog-action-btn"
        >
          <template #prepend v-if="!isBlocking">
            <v-icon>mdi-account-cancel</v-icon>
          </template>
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
/* Join Dialog Styles */
.join-dialog-card {
  background: #ffffff;
  border: 1px solid rgba(0, 0, 0, 0.08);
}

.join-dialog-header {
  background: linear-gradient(135deg, rgb(var(--v-theme-primary)) 0%, rgb(var(--v-theme-secondary)) 100%);
  position: relative;
  overflow: hidden;
}

.join-dialog-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at 30% 70%, rgba(255, 255, 255, 0.1) 0%, transparent 50%),
              radial-gradient(circle at 70% 30%, rgba(255, 255, 255, 0.1) 0%, transparent 50%);
}

.header-section {
  position: relative;
  z-index: 2;
}

.user-info {
  border-left: 4px solid rgb(var(--v-theme-primary));
}

.text-medium-emphasis {
  color: rgba(var(--v-theme-on-surface), 0.6) !important;
}

/* Dialog Action Buttons */
.dialog-action-btn {
  font-weight: 600;
  text-transform: none;
  letter-spacing: 0.5px;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.dialog-action-btn:hover:not(.v-btn--disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(var(--v-theme-error), 0.3) !important;
}

/* Dark theme adjustments */
.v-theme--dark .join-dialog-card {
  background: #1e1e1e !important;
  border: 1px solid rgba(255, 255, 255, 0.12) !important;
}
</style>
