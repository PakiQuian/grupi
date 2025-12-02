<template>
  <div>
    <v-progress-linear v-if="loading" indeterminate color="primary" />

    <div v-else-if="requests && requests.length > 0">
      <v-table class="requests-table">
        <thead>
          <tr>
            <th class="text-left">#</th>
            <th class="text-left">{{ t('pool_detail.email') }}</th>
            <th class="text-left">{{ t('pool_detail.name') }}</th>
            <th class="text-left">{{ t('pool_detail.block_status') }}</th>
            <th class="text-left">{{ t('pool_detail.quantity_label') }}</th>
            <th class="text-left">{{ t('pool_detail.price') }}</th>
            <th v-if="poolDownPayment > 0" class="text-left">{{ t('pool_detail.down_payment') }}</th>
            <th v-if="poolDownPayment > 0" class="text-left">{{ t('pool_detail.receipt') }}</th>
            <th v-if="showFinalPaymentColumn" class="text-left">{{ t('pool_detail.final_payment') }}</th>
            <th v-if="showFinalPaymentColumn" class="text-left">{{ t('pool_detail.receipt') }}</th>
            <th class="text-right">{{ t('pool_detail.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(request, index) in requests" :key="request.id">
            <td class="align-middle">{{ index + 1 }}</td>
            <td class="align-middle">
              <div v-if="getUser(request.user)" class="text-body-2">
                {{ getUser(request.user)?.email }}
              </div>
              <span v-else class="text-caption text-medium-emphasis">-</span>
            </td>
            <td class="align-middle">
              <div v-if="getUser(request.user)" class="text-body-2">
                {{ getUserDisplayName(request.user) }}
              </div>
              <span v-else class="text-caption text-medium-emphasis">-</span>
            </td>
            <td class="align-middle">
              <div v-if="getUser(request.user)">
                <block-status :user="getUser(request.user)!" />
              </div>
              <span v-else class="text-caption text-medium-emphasis">-</span>
            </td>
            <td class="align-middle">{{ request.quantity }}</td>
            <td class="align-middle">{{ formatCurrency(request.quantity * poolPrice) }}</td>

            <!-- Down Payment Column -->
            <template v-if="poolDownPayment > 0">
              <td class="align-middle">
                {{ formatCurrency((request.quantity * poolPrice) * (poolDownPayment / 100)) }}
              </td>
              <td class="align-middle">
                <v-btn
                  v-if="request.downPaymentDocumentId"
                  variant="text"
                  size="small"
                  color="primary"
                  @click="viewDocument(request.downPaymentDocumentId)"
                  :loading="viewingDocumentId === request.downPaymentDocumentId"
                  :disabled="viewingDocumentId !== null"
                >
                  {{ t('pool_detail.show') }}
                </v-btn>
                <span v-else class="text-medium-emphasis">{{ t('pool_detail.not_uploaded') }}</span>
              </td>
            </template>

            <!-- Final Payment Column -->
            <template v-if="showFinalPaymentColumn">
              <td class="align-middle">
                {{ formatCurrency((request.quantity * poolPrice) * (1 - (poolDownPayment / 100))) }}
              </td>
              <td class="align-middle">
                <v-btn
                  v-if="request.finalPaymentDocumentId"
                  variant="text"
                  size="small"
                  color="primary"
                  @click="viewDocument(request.finalPaymentDocumentId)"
                  :loading="viewingDocumentId === request.finalPaymentDocumentId"
                  :disabled="viewingDocumentId !== null"
                >
                  {{ t('pool_detail.show') }}
                </v-btn>
                <span v-else class="text-medium-emphasis">{{ t('pool_detail.not_uploaded') }}</span>
              </td>
            </template>

            <!-- Actions Column -->
            <td class="align-middle">
              <div class="d-flex gap-2 justify-end align-center">
                <!-- Pending Requests Actions -->
                <template v-if="status === 'pending'">
                  <!-- Accept Button -->
                  <v-btn
                    v-if="canAcceptRequest(request)"
                    icon="mdi-check"
                    size="small"
                    color="success"
                    :title="t('pool_detail.accept')"
                    @click="handleAccept(request.id)"
                    :loading="actionLoading === request.id"
                  />
                  <v-btn
                    v-else
                    icon="mdi-check"
                    size="small"
                    disabled
                    :title="getAcceptDisabledReason(request)"
                  />

                  <!-- Reject Button -->
                  <v-btn
                    icon="mdi-close"
                    size="small"
                    color="error"
                    :title="t('pool_detail.reject')"
                    @click="rejectingRequestId = request.id; showRejectDialog = true"
                    :loading="actionLoading === request.id"
                  />
                </template>

                <!-- Accepted Requests Actions -->
                <template v-if="status === 'accepted'">
                  <!-- Unaccept Button (if pool is AVAILABLE/PAUSED) -->
                  <v-btn
                    v-if="poolStatus === PoolStatus.AVAILABLE || poolStatus === PoolStatus.PAUSED"
                    icon="mdi-undo"
                    size="small"
                    color="error"
                    :title="t('pool_detail.unaccept')"
                    @click="unacceptingRequestId = request.id; showUnacceptDialog = true"
                    :loading="actionLoading === request.id"
                  />

                  <!-- Deliver Button (if pool is DELIVERING) -->
                  <template v-else-if="poolStatus === PoolStatus.DELIVERING">
                    <v-btn
                      v-if="request.finalPaymentDocumentId"
                      icon="mdi-truck-delivery"
                      size="small"
                      color="success"
                      :title="t('pool_detail.deliver')"
                      @click="handleDeliver(request.id)"
                      :loading="actionLoading === request.id"
                    />
                    <v-btn
                      v-else
                      icon="mdi-truck-delivery"
                      size="small"
                      disabled
                      :title="t('pool_detail.needs_final_payment')"
                    />
                  </template>
                </template>

                <!-- Delivered Requests Actions -->
                <template v-if="status === 'delivered'">
                  <!-- Undeliver Button (if pool is DELIVERING) -->
                  <v-btn
                    v-if="poolStatus === PoolStatus.DELIVERING"
                    icon="mdi-undo"
                    size="small"
                    color="error"
                    :title="t('pool_detail.undo_deliver')"
                    @click="undeliveringRequestId = request.id; showUndeliverDialog = true"
                    :loading="actionLoading === request.id"
                  />
                  <!-- Checkmark (if pool is FINISHED) -->
                  <v-icon v-else color="success" size="small">mdi-check</v-icon>
                </template>

                <!-- Rejected Requests Actions -->
                <template v-if="status === 'rejected'">
                  <v-icon color="error" size="small">mdi-close</v-icon>
                </template>

                <!-- Report User Button (always visible) -->
                <v-btn
                  icon="mdi-account-remove"
                  size="small"
                  color="dark"
                  :title="t('pool_detail.report_user')"
                  @click="goToReportUser(request.user)"
                />
              </div>
            </td>
          </tr>
        </tbody>
      </v-table>
    </div>

    <v-alert v-else type="info" variant="tonal" class="ma-4">
      <div class="text-center">
        <div>{{ t('pool_detail.no_requests') }}</div>
      </div>
    </v-alert>

    <!-- Reject Request Dialog -->
    <v-dialog v-model="showRejectDialog" max-width="550" persistent>
      <v-card class="join-dialog-card elevation-12 rounded-xl overflow-hidden">
        <v-card-title class="join-dialog-header pa-6 text-center">
          <div class="header-section">
            <v-icon size="56" color="white" class="mb-2">mdi-close-circle</v-icon>
            <h2 class="text-h5 font-weight-bold text-white mb-1">
              {{ t('pool_detail.reject_request') }}
            </h2>
          </div>
        </v-card-title>
        <v-card-text class="pa-6">
          <v-alert type="warning" variant="tonal" density="comfortable" icon="mdi-alert" class="mb-4">
            {{ t('pool_detail.reject_request_confirmation') }}
          </v-alert>
        </v-card-text>
        <v-card-actions class="px-6 pb-4">
          <v-spacer />
          <v-btn
            variant="outlined"
            color="grey"
            size="large"
            @click="showRejectDialog = false"
            :disabled="actionLoading === rejectingRequestId"
            class="mr-2"
          >
            <template #prepend>
              <v-icon>mdi-arrow-left</v-icon>
            </template>
            {{ t('pool_detail.back') }}
          </v-btn>
          <v-btn
            color="error"
            variant="flat"
            size="large"
            @click="handleReject(rejectingRequestId!)"
            :loading="actionLoading === rejectingRequestId"
            class="dialog-action-btn"
          >
            <template #prepend v-if="actionLoading !== rejectingRequestId">
              <v-icon>mdi-close-circle</v-icon>
            </template>
            {{ t('pool_detail.reject') }}
          </v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- Unaccept Request Dialog -->
    <v-dialog v-model="showUnacceptDialog" max-width="550" persistent>
      <v-card class="join-dialog-card elevation-12 rounded-xl overflow-hidden">
        <v-card-title class="join-dialog-header pa-6 text-center">
          <div class="header-section">
            <v-icon size="56" color="white" class="mb-2">mdi-undo</v-icon>
            <h2 class="text-h5 font-weight-bold text-white mb-1">
              {{ t('pool_detail.unaccept_request') }}
            </h2>
          </div>
        </v-card-title>
        <v-card-text class="pa-6">
          <v-alert type="warning" variant="tonal" density="comfortable" icon="mdi-alert" class="mb-4">
            {{ t('pool_detail.unaccept_request_confirmation') }}
          </v-alert>
        </v-card-text>
        <v-card-actions class="px-6 pb-4">
          <v-spacer />
          <v-btn
            variant="outlined"
            color="grey"
            size="large"
            @click="showUnacceptDialog = false"
            :disabled="actionLoading === unacceptingRequestId"
            class="mr-2"
          >
            <template #prepend>
              <v-icon>mdi-arrow-left</v-icon>
            </template>
            {{ t('pool_detail.back') }}
          </v-btn>
          <v-btn
            color="error"
            variant="flat"
            size="large"
            @click="handleUnaccept(unacceptingRequestId!)"
            :loading="actionLoading === unacceptingRequestId"
            class="dialog-action-btn"
          >
            <template #prepend v-if="actionLoading !== unacceptingRequestId">
              <v-icon>mdi-undo-variant</v-icon>
            </template>
            {{ t('pool_detail.unaccept') }}
          </v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>

    <!-- Undeliver Request Dialog -->
    <v-dialog v-model="showUndeliverDialog" max-width="550" persistent>
      <v-card class="join-dialog-card elevation-12 rounded-xl overflow-hidden">
        <v-card-title class="join-dialog-header pa-6 text-center">
          <div class="header-section">
            <v-icon size="56" color="white" class="mb-2">mdi-undo</v-icon>
            <h2 class="text-h5 font-weight-bold text-white mb-1">
              {{ t('pool_detail.undeliver_request') }}
            </h2>
          </div>
        </v-card-title>
        <v-card-text class="pa-6">
          <v-alert type="warning" variant="tonal" density="comfortable" icon="mdi-alert" class="mb-4">
            {{ t('pool_detail.undeliver_request_confirmation') }}
          </v-alert>
        </v-card-text>
        <v-card-actions class="px-6 pb-4">
          <v-spacer />
          <v-btn
            variant="outlined"
            color="grey"
            size="large"
            @click="showUndeliverDialog = false"
            :disabled="actionLoading === undeliveringRequestId"
            class="mr-2"
          >
            <template #prepend>
              <v-icon>mdi-arrow-left</v-icon>
            </template>
            {{ t('pool_detail.back') }}
          </v-btn>
          <v-btn
            color="error"
            variant="flat"
            size="large"
            @click="handleUndeliver(undeliveringRequestId!)"
            :loading="actionLoading === undeliveringRequestId"
            class="dialog-action-btn"
          >
            <template #prepend v-if="actionLoading !== undeliveringRequestId">
              <v-icon>mdi-truck-remove</v-icon>
            </template>
            {{ t('pool_detail.undo_deliver') }}
          </v-btn>
        </v-card-actions>
      </v-card>
    </v-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, computed } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRouter, useRoute } from 'vue-router';
import type { Request, User } from '@/models';
import { RequestStatus } from '@/models/Request';
import { PoolStatus } from '@/models/Pool';
import { useUsersStore } from '@/stores/users';
import { requestService, documentService } from '@/services';
import { useNotifications } from '@/composables/useNotifications';
import BlockStatus from './BlockStatus.vue';

interface Props {
  requests: Request[];
  loading: boolean;
  status: 'pending' | 'accepted' | 'undelivered' | 'delivered' | 'rejected';
  poolStatus?: PoolStatus;
  poolDownPayment?: number;
  poolPrice?: number;
}

const props = withDefaults(defineProps<Props>(), {
  poolDownPayment: 0,
  poolPrice: 0,
});

const emit = defineEmits<{
  reload: []
}>();

const { t } = useI18n();
const router = useRouter();
const route = useRoute();
const usersStore = useUsersStore();
const { showSuccess, handleApiError } = useNotifications();

const actionLoading = ref<number | null>(null);
const showRejectDialog = ref(false);
const showUnacceptDialog = ref(false);
const showUndeliverDialog = ref(false);
const rejectingRequestId = ref<number | null>(null);
const unacceptingRequestId = ref<number | null>(null);
const undeliveringRequestId = ref<number | null>(null);
const viewingDocumentId = ref<number | null>(null);

const showFinalPaymentColumn = computed(() => {
  return props.poolStatus === PoolStatus.DELIVERING || props.poolStatus === PoolStatus.FINISHED;
});

// Fetch all users for the requests
const fetchUsers = async (requests: Request[]) => {
  const userUris = new Set<string>();
  requests.forEach(request => {
    if (request.user) {
      userUris.add(request.user);
    }
  });

  // Only fetch users that aren't already cached
  const usersToFetch = Array.from(userUris).filter(uri => !usersStore.getEntry(uri));

  if (usersToFetch.length > 0) {
    await Promise.all(
      usersToFetch.map(uri => usersStore.fetch(uri).catch(err => {
        console.error(`Failed to fetch user ${uri}:`, err);
        return null;
      }))
    );
  }
};

onMounted(async () => {
  await fetchUsers(props.requests);
});

watch(() => props.requests, async (newRequests) => {
  if (newRequests && newRequests.length > 0) {
    await fetchUsers(newRequests);
  }
}, { deep: true });

const getUser = (userUri: string): User | undefined => {
  return usersStore.getEntry(userUri);
};

const getUserDisplayName = (userUri: string): string => {
  const user = getUser(userUri);
  if (!user) return t('pool_detail.user_loading');
  return `${user.firstName} ${user.lastName}`.trim() || user.email || t('pool_detail.unknown_user');
};

const formatCurrency = (price: number): string => {
  return new Intl.NumberFormat("en-US", {
    style: "currency",
    currency: "USD",
  }).format(price);
};

const canAcceptRequest = (request: Request): boolean => {
  const user = getUser(request.user);
  if (!user) return false;

  // Cannot accept if user is blocked
  if (user.isBlocked) return false;

  // Can accept if no down payment needed OR down payment is uploaded
  if (props.poolDownPayment === 0) return true;
  return request.downPaymentDocumentId != null;
};

const getAcceptDisabledReason = (request: Request): string => {
  const user = getUser(request.user);
  if (user?.isBlocked) {
    return t('pool_detail.user_blocked');
  }
  if (props.poolDownPayment > 0 && !request.downPaymentDocumentId) {
    return t('pool_detail.needs_down_payment');
  }
  return '';
};

const viewDocument = async (documentId: number) => {
  try {
    viewingDocumentId.value = documentId;
    const blob = await documentService.getById(documentId);
    const blobUrl = URL.createObjectURL(blob);
    const newWindow = window.open(blobUrl, '_blank');
    if (!newWindow) URL.revokeObjectURL(blobUrl);
  } catch (error) {
    handleApiError(error);
  } finally {
    viewingDocumentId.value = null;
  }
};

const handleAccept = async (requestId: number) => {
  try {
    actionLoading.value = requestId;
    await requestService.accept(requestId);
    showSuccess(t('pool_detail.request_accepted'));
    emit('reload');
  } catch (error) {
    handleApiError(error);
  } finally {
    actionLoading.value = null;
  }
};

const handleReject = async (requestId: number) => {
  try {
    actionLoading.value = requestId;
    await requestService.reject(requestId);
    showSuccess(t('pool_detail.request_rejected'));
    showRejectDialog.value = false;
    rejectingRequestId.value = null;
    emit('reload');
  } catch (error) {
    handleApiError(error);
  } finally {
    actionLoading.value = null;
  }
};

const handleUnaccept = async (requestId: number) => {
  try {
    actionLoading.value = requestId;
    await requestService.await(requestId);
    showSuccess(t('pool_detail.request_unaccepted'));
    showUnacceptDialog.value = false;
    unacceptingRequestId.value = null;
    emit('reload');
  } catch (error) {
    handleApiError(error);
  } finally {
    actionLoading.value = null;
  }
};

const handleDeliver = async (requestId: number) => {
  try {
    actionLoading.value = requestId;
    await requestService.deliver(requestId);
    showSuccess(t('pool_detail.request_delivered'));
    emit('reload');
  } catch (error) {
    handleApiError(error);
  } finally {
    actionLoading.value = null;
  }
};

const handleUndeliver = async (requestId: number) => {
  try {
    actionLoading.value = requestId;
    // Undeliver means setting status back to ACCEPTED
    await requestService.accept(requestId);
    showSuccess(t('pool_detail.request_undelivered'));
    showUndeliverDialog.value = false;
    undeliveringRequestId.value = null;
    emit('reload');
  } catch (error) {
    handleApiError(error);
  } finally {
    actionLoading.value = null;
  }
};

const goToReportUser = (userUri: string) => {
  const user = getUser(userUri);
  if (user?.id) {
    router.push(`/report/${user.id}?nexturl=pools/${route.params.id}`);
  }
};
</script>

<style scoped>
.requests-table {
  background: transparent;
}

.requests-table :deep(thead) {
  background: rgba(var(--v-theme-primary), 0.05);
}

.requests-table :deep(th) {
  font-weight: 600 !important;
  text-transform: uppercase;
  font-size: 0.75rem;
  letter-spacing: 0.05em;
}

.gap-2 {
  gap: 8px;
}

/* Dialog Styles (matching join dialog) */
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

/* Dark theme adjustments */
.v-theme--dark .join-dialog-card {
  background: #1e1e1e !important;
  border: 1px solid rgba(255, 255, 255, 0.12) !important;
}

/* Dialog Action Buttons */
.dialog-action-btn {
  font-weight: 600;
  text-transform: none;
  letter-spacing: 0.5px;
  border-radius: 12px;
  transition: all 0.3s ease;
  min-width: 140px;
}

.dialog-action-btn:hover:not(.v-btn--disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(var(--v-theme-error), 0.3) !important;
}
</style>
