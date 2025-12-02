<template>
  <v-dialog v-model="dialog" max-width="500px" persistent>
    <v-card class="rounded-xl">
      <v-card-title class="text-h5 pa-6 d-flex align-center justify-space-between">
        <span>{{ $t('admin.companies.validate_company') }}</span>
        <v-btn icon variant="text" size="small" @click="close">
          <v-icon>mdi-close</v-icon>
        </v-btn>
      </v-card-title>

      <v-divider />

      <v-card-text class="pa-6">
        <v-alert type="warning" variant="tonal" class="mb-4" :icon="false">
          <div class="d-flex align-center" style="gap: 8px">
            <v-icon class="align-center" color="warning">mdi-alert</v-icon>
            <div>{{ $t('admin.companies.validate_company_confirmation') }}</div>
          </div>
        </v-alert>
      </v-card-text>

      <v-divider />

      <v-card-actions class="pa-4">
        <v-spacer />
        <v-btn color="grey" variant="text" @click="close" :disabled="isValidating">
          <v-icon start>mdi-close</v-icon>
          {{ $t('back') }}
        </v-btn>
        <v-btn color="success" variant="elevated" @click="confirmValidate" :loading="isValidating">
          <v-icon start>mdi-check</v-icon>
          {{ $t('admin.companies.validate') }}
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';

interface Props {
  modelValue: boolean;
  companyId?: number;
}

const props = defineProps<Props>();

interface Emits {
  (e: 'update:modelValue', value: boolean): void;
  (e: 'confirm', companyId: number): void;
}

const emit = defineEmits<Emits>();

const dialog = ref(props.modelValue);
const isValidating = ref(false);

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
  if (!isValidating.value) {
    dialog.value = false;
  }
};

const confirmValidate = async () => {
  if (!props.companyId) return;
  isValidating.value = true;
  emit('confirm', props.companyId);
  // El padre debe cerrar el dialog después de validar
};

watch(dialog, (newValue) => {
  if (!newValue) {
    isValidating.value = false;
  }
});
</script>

<style scoped>
.text-medium-emphasis {
  color: rgba(var(--v-theme-on-surface), 0.6) !important;
}
</style>
