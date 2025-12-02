<template>
  <v-dialog v-model="dialog" max-width="900px" persistent scrollable>
    <v-card class="rounded-xl">
      <v-card-title class="text-h5 pa-6 d-flex align-center justify-space-between bg-primary text-white">
        <span>{{ $t('admin.user_reports') }}</span>
        <v-btn icon variant="text" size="small" @click="close" color="white">
          <v-icon>mdi-close</v-icon>
        </v-btn>
      </v-card-title>

      <v-divider />

      <v-card-text class="pa-6" style="max-height: 600px">
        <!-- Loading State / Skeleton -->
        <div v-if="isLoading" class="py-6">
          <v-skeleton-loader type="article, table" />
        </div>

        <!-- Empty State -->
        <div v-else-if="enrichedReports.length === 0" class="text-center py-12">
          <v-img src="@/assets/empty.svg" alt="No reports" max-width="250" class="mx-auto mb-4" />
          <h3 class="text-h6 text-medium-emphasis mb-2">
            {{ $t('admin.no_reports_for_user', [enrichedUser?.user.email || '']) }}
          </h3>
        </div>

        <!-- Reports Content -->
        <div v-else>
          <h3 class="text-h6 text-center mb-4 font-weight-bold">
            {{ $t('admin.reports_for_user', [enrichedUser?.user.email || '']) }}
          </h3>

          <!-- Sort Dropdown -->
          <div class="d-flex justify-end mb-4">
            <v-menu>
              <template #activator="{ props: menuProps }">
                <v-btn v-bind="menuProps" variant="outlined" color="primary" size="small" class="text-none" prepend-icon="mdi-filter">
                  {{ $t('admin.order_by') }}: {{ $t(currentSortLabel) }}
                  <v-icon end>mdi-chevron-down</v-icon>
                </v-btn>
              </template>
              <v-list>
                <v-list-item v-for="option in sortOptions" :key="option.value" :class="{ 'bg-primary-lighten-4': currentSort === option.value }" @click="setSortOrder(option.orderBy, option.desc)">
                  <template #prepend>
                    <v-icon :icon="option.icon" size="small" class="mr-2" />
                  </template>
                  <v-list-item-title>{{ $t(option.label) }}</v-list-item-title>
                </v-list-item>
              </v-list>
            </v-menu>
          </div>

          <!-- Reports Table -->
          <v-card class="elevation-2 rounded-lg">
            <v-card-text class="pa-0">
              <div class="table-responsive">
                <v-table>
                  <thead>
                    <tr>
                      <th class="text-left font-weight-bold">#</th>
                      <th class="text-left font-weight-bold">{{ $t('company') }}</th>
                      <th class="text-left font-weight-bold">{{ $t('admin.description') }}</th>
                      <th class="text-left font-weight-bold">{{ $t('admin.created_at') }}</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="(enrichedReport, index) in paginatedReports" :key="enrichedReport.report.id">
                      <td>{{ (currentPage - 1) * pageSize + index + 1 }}</td>
                      <td>
                        <router-link v-if="enrichedReport.company" :to="`/companies/${enrichedReport.company.id}`" class="text-primary text-decoration-none">
                          {{ enrichedReport.company.name }}
                        </router-link>
                        <span v-else class="text-medium-emphasis">---</span>
                      </td>
                      <td>{{ enrichedReport.report.description }}</td>
                      <td>{{ formatDate(enrichedReport.report.createdAt) }}</td>
                    </tr>
                  </tbody>
                </v-table>
              </div>
            </v-card-text>
          </v-card>

          <!-- Pagination -->
          <div v-if="totalPages > 1" class="d-flex justify-center mt-4">
            <v-pagination v-model="currentPage" :length="totalPages" :total-visible="5" color="primary" size="small" />
          </div>
        </div>
      </v-card-text>

      <v-divider />

      <v-card-actions class="pa-4">
        <v-spacer />
        <v-btn color="grey" variant="text" @click="close">
          <v-icon start>mdi-close</v-icon>
          {{ $t('back') }}
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>

<script setup lang="ts">
import { ref, watch, computed } from 'vue';
import type { Report, Company, EnrichedUser } from '@/models';
import { useCompaniesStore } from '@/stores/companies';
import api from '@/services/api';
import { useI18n } from 'vue-i18n';

interface Props {
  modelValue: boolean;
  enrichedUser: EnrichedUser | null;
}

interface Emits {
  (e: 'update:modelValue', value: boolean): void;
}

interface EnrichedReport {
  report: Report;
  company: Company | null;
}

const props = defineProps<Props>();
const emit = defineEmits<Emits>();

const { t } = useI18n();
const companiesStore = useCompaniesStore();

const dialog = ref(props.modelValue);
const isLoading = ref(false);
const rawReports = ref<Report[]>([]);
const enrichedReports = ref<EnrichedReport[]>([]);

// Sorting
const sortBy = ref('createdAt');
const sortDesc = ref(true);

// Pagination
const currentPage = ref(1);
const pageSize = 10;

const sortOptions = [
  {
    value: 'createdAt-asc',
    orderBy: 'createdAt',
    desc: false,
    label: 'admin.creation_date_asc',
    icon: 'mdi-sort-calendar-ascending',
  },
  {
    value: 'createdAt-desc',
    orderBy: 'createdAt',
    desc: true,
    label: 'admin.creation_date_desc',
    icon: 'mdi-sort-calendar-descending',
  },
];

const currentSort = computed(() => `${sortBy.value}-${sortDesc.value ? 'desc' : 'asc'}`);

const currentSortLabel = computed(() => {
  const option = sortOptions.find((opt) => opt.value === currentSort.value);
  return option?.label || sortOptions[1].label;
});

// Watch rawReports and enrich them (pattern similar to useProductsPage)
watch(
  rawReports,
  async (newReports) => {
    if (newReports.length === 0) {
      enrichedReports.value = [];
      isLoading.value = false;
      return;
    }

    try {
      const enriched: EnrichedReport[] = await Promise.all(
        newReports.map(async (report: Report) => {
          let company: Company | null = null;

          if (report.company) {
            try {
              company = await companiesStore.fetch(report.company);
            } catch (e) {
              console.error(`Failed to fetch company for report ${report.id}`, e);
            }
          }

          return {
            report,
            company,
          };
        })
      );

      enrichedReports.value = enriched;
    } catch (e) {
      console.error('Error enriching reports', e);
    } finally {
      isLoading.value = false;
    }
  },
  { deep: true, immediate: true }
);

const sortedReports = computed(() => {
  const reports = [...enrichedReports.value];

  reports.sort((a, b) => {
    const dateA = new Date(a.report.createdAt).getTime();
    const dateB = new Date(b.report.createdAt).getTime();

    return sortDesc.value ? dateB - dateA : dateA - dateB;
  });

  return reports;
});

const totalPages = computed(() => Math.ceil(sortedReports.value.length / pageSize) || 1);

const paginatedReports = computed(() => {
  const start = (currentPage.value - 1) * pageSize;
  const end = start + pageSize;
  return sortedReports.value.slice(start, end);
});

watch(
  () => props.modelValue,
  (newValue) => {
    dialog.value = newValue;
    if (newValue && props.enrichedUser?.user.reports) {
      loadReports();
    }
  }
);

watch(dialog, (newValue) => {
  emit('update:modelValue', newValue);
  if (!newValue) {
    // Reset state when closing
    rawReports.value = [];
    enrichedReports.value = [];
    currentPage.value = 1;
  }
});

const loadReports = async () => {
  if (!props.enrichedUser?.user.reports) return;

  isLoading.value = true;
  try {
    // Fetch reports from the URI in enrichedUser.user.reports
    const response = await api.get(props.enrichedUser.user.reports);
    rawReports.value = response.data;
  } catch (error) {
    console.error('Failed to load reports', error);
    rawReports.value = [];
    isLoading.value = false;
  }
};

const setSortOrder = (orderBy: string, desc: boolean) => {
  sortBy.value = orderBy;
  sortDesc.value = desc;
  currentPage.value = 1;
};

const formatDate = (dateString: string): string => {
  try {
    const date = new Date(dateString);
    return date.toLocaleString();
  } catch (error) {
    return dateString;
  }
};

const close = () => {
  dialog.value = false;
};
</script>

<style scoped>
.table-responsive {
  overflow-x: auto;
}

.v-table {
  background: transparent !important;
}

.v-table thead tr th {
  background: rgba(var(--v-theme-primary), 0.05) !important;
  color: rgb(var(--v-theme-primary)) !important;
  font-weight: 700 !important;
  padding: 12px 16px !important;
  font-size: 0.875rem !important;
}

.v-table tbody tr {
  transition: background-color 0.2s ease;
}

.v-table tbody tr:hover {
  background: rgba(var(--v-theme-primary), 0.03) !important;
}

.v-table tbody tr td {
  padding: 12px 16px !important;
  vertical-align: middle !important;
}

.text-medium-emphasis {
  color: rgba(var(--v-theme-on-surface), 0.6) !important;
}

.bg-primary-lighten-4 {
  background-color: rgba(var(--v-theme-primary), 0.15) !important;
}
</style>
