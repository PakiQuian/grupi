<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { requestService } from '@/services';
import type { Request } from '@/models/Request';

const route = useRoute();
const router = useRouter();
const { t } = useI18n();

const requestId = Number((route.params as any).id);
const request = ref<Request | null>(null);
const quantity = ref<number>(0);
const loading = ref(false);
const saving = ref(false);
const error = ref<string | null>(null);

const fetchRequest = async () => {
  loading.value = true;
  error.value = null;
  try {
    const data = await requestService.getById(requestId);
    request.value = data;
    quantity.value = data.quantity;
  } catch (e) {
    console.error(e);
    error.value = t('join_error'); // Fallback error message
  } finally {
    loading.value = false;
  }
};

const handleSave = async () => {
  if (!request.value) return;
  
  saving.value = true;
  error.value = null;
  try {
    await requestService.edit(requestId, { quantity: Number(quantity.value) });
    router.back();
  } catch (e) {
    console.error(e);
    error.value = t('join_error'); // Fallback error message
  } finally {
    saving.value = false;
  }
};

const handleCancel = () => {
  router.back();
};

onMounted(() => {
  fetchRequest();
});
</script>

<template>
  <v-container class="fill-height d-flex align-center justify-center">
    <v-card width="100%" max-width="500" :loading="loading">
      <v-card-title class="text-h5">
        {{ t('edit_request') }}
      </v-card-title>
      
      <v-card-text>
        <v-alert
          v-if="error"
          type="error"
          class="mb-4"
          closable
          @click:close="error = null"
        >
          {{ error }}
        </v-alert>

        <v-form @submit.prevent="handleSave">
          <v-text-field
            v-model="quantity"
            :label="t('units')"
            type="number"
            min="1"
            required
            :disabled="saving || loading"
          ></v-text-field>
        </v-form>
      </v-card-text>

      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn
          variant="text"
          @click="handleCancel"
          :disabled="saving"
        >
          {{ t('cancel') }}
        </v-btn>
        <v-btn
          color="primary"
          @click="handleSave"
          :loading="saving"
          :disabled="loading"
        >
          {{ t('update') }}
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-container>
</template>
