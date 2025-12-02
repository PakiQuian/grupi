<template>
	<div class="admin-companies-page py-6">
		<v-container>
			<v-card class="pa-4 mb-6 elevation-2 rounded-xl">
				<div class="d-flex flex-column flex-md-row justify-space-between gap-4 mb-4">
					<div>
						<h2 class="text-h5 mb-1">{{ $t('admin_companies.title') }}</h2>
						<p class="text-body-2 text-medium-emphasis mb-0">
							{{ $t('admin_companies.subtitle') }}
						</p>
					</div>
					<div class="d-flex align-center gap-2 flex-wrap">
						<v-btn
							color="primary"
							variant="flat"
							class="text-none"
							:loading="isSearching"
							@click="handleSearch"
						>
							<v-icon start>mdi-magnify</v-icon>
							{{ $t('search') }}
						</v-btn>
						<v-btn
							v-if="hasActiveFilters"
							color="error"
							variant="tonal"
							class="text-none"
							@click="clearFilters"
						>
							<v-icon start>mdi-filter-remove</v-icon>
							{{ $t('clear_filters') }}
						</v-btn>
					</div>
				</div>

				<v-row class="align-center" dense>
					<v-col cols="12" md="3">
						<v-select
							v-model="filters.validated"
							:items="validationOptions"
							item-title="label"
							item-value="value"
							density="comfortable"
							variant="solo"
							bg-color="surface"
							class="rounded-xl elevation-2"
							prepend-inner-icon="mdi-check-circle"
							@update:model-value="handleValidatedChange"
						/>
					</v-col>
					<v-col cols="12" md="6">
						<v-text-field
							v-model="filters.search"
							:placeholder="$t('admin_companies.search_placeholder')"
							density="comfortable"
							variant="solo"
							prepend-inner-icon="mdi-magnify"
							class="rounded-xl elevation-2"
							bg-color="surface"
							@keyup.enter="handleSearch"
							clearable
						/>
					</v-col>
					<v-col cols="12" md="3" class="text-md-right text-center">
						<div class="text-body-2 text-medium-emphasis">
							{{ $t('admin_companies.total_results', { count: pagination.totalItems }) }}
						</div>
					</v-col>
				</v-row>
			</v-card>

			<v-card class="elevation-1 rounded-xl">
				<v-card-text>
					<div v-if="isLoading" class="text-center py-10">
						<v-progress-circular indeterminate color="primary" size="48" />
					</div>

					<div v-else-if="companies.length === 0" class="text-center py-10">
						<v-img src="@/assets/empty.svg" max-width="320" class="mx-auto mb-4" alt="Empty" />
						<p class="text-body-1 text-medium-emphasis mb-0">
							{{ $t('admin_companies.empty_state') }}
						</p>
					</div>

					<div v-else class="table-wrapper">
						<v-table class="elevation-1 rounded-xl" density="comfortable">
							<thead>
								<tr>
									<th class="text-subtitle-2">#</th>
									<th class="text-subtitle-2">{{ $t('name') }}</th>
									<th class="text-subtitle-2">{{ $t('email') }}</th>
									<th class="text-subtitle-2">CBU</th>
									<th class="text-subtitle-2">{{ $t('phone') }}</th>
									<th class="text-subtitle-2">{{ $t('address') }}</th>
									<th class="text-subtitle-2">{{ $t('admin_companies.owner') }}</th>
									<th class="text-subtitle-2">{{ $t('status') }}</th>
									<th class="text-subtitle-2 text-center">{{ $t('actions') }}</th>
								</tr>
							</thead>
							<tbody>
								<tr v-for="(row, index) in companies" :key="row.company.id">
									<td class="text-no-wrap">{{ rowNumber(index) }}</td>
									<td>{{ row.company.name }}</td>
									<td>{{ row.company.email }}</td>
									<td>
										<span v-if="!row.company.cbu" class="text-error text-body-2">
											{{ $t('admin_companies.not_set') }}
										</span>
										<span v-else>{{ row.company.cbu }}</span>
									</td>
									<td>{{ row.company.phone }}</td>
									<td>{{ row.company.address }}</td>
									<td>
										<div>{{ ownerDisplayName(row) }}</div>
										<div class="text-caption text-medium-emphasis">{{ row.owner?.email || '—' }}</div>
									</td>
									<td>
										<v-chip
											:color="row.company.validated ? 'success' : 'warning'"
											variant="tonal"
											size="small"
											class="text-uppercase"
										>
											{{ row.company.validated ? $t('admin_companies.validated') : $t('admin_companies.pending') }}
										</v-chip>
									</td>
									<td class="text-center">
										<v-tooltip v-if="!row.company.validated" location="top">
											<template #activator="{ props }">
												<v-btn
													v-bind="props"
													color="success"
													variant="flat"
													icon
													@click="openValidationDialog(row)"
												>
													<v-icon>mdi-check-circle</v-icon>
												</v-btn>
											</template>
											<span>{{ $t('admin_companies.validate') }}</span>
										</v-tooltip>
										<v-icon v-else color="success">mdi-check-bold</v-icon>
									</td>
								</tr>
							</tbody>
						</v-table>
					</div>
				</v-card-text>

				<v-divider v-if="pagination.totalPages > 1" />

				<v-card-actions v-if="pagination.totalPages > 1" class="justify-center">
					<v-pagination
						v-model="pagination.currentPage"
						:length="pagination.totalPages"
						:total-visible="7"
						color="primary"
						@update:model-value="handlePageChange"
					/>
				</v-card-actions>
			</v-card>
		</v-container>

		<v-dialog v-model="validationDialogVisible" max-width="480">
			<v-card>
				<v-card-title class="text-h6">
					<v-icon start color="warning">mdi-alert</v-icon>
					{{ $t('admin_companies.validate_company_title') }}
				</v-card-title>
				<v-card-text>
					<p class="mb-4">
						{{ $t('admin_companies.validate_company_message', { name: selectedCompany?.company.name || '' }) }}
					</p>
					<v-alert type="warning" variant="tonal" density="comfortable">
						<v-icon start color="warning">mdi-shield-check</v-icon>
						{{ $t('admin_companies.validate_company_warning') }}
					</v-alert>
				</v-card-text>
				<v-card-actions class="justify-end">
					<v-btn variant="text" color="secondary" @click="closeValidationDialog" :disabled="isValidating">
						{{ $t('cancel') }}
					</v-btn>
					<v-btn color="success" variant="flat" :loading="isValidating" @click="confirmValidation">
						<v-icon start>mdi-check</v-icon>
						{{ $t('admin_companies.validate') }}
					</v-btn>
				</v-card-actions>
			</v-card>
		</v-dialog>
	</div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import type { Company, User } from '@/models';
import { companyService } from '@/services';
import type { CompanyListParams } from '@/services/CompanyService';
import { useUsersStore } from '@/stores/users';
import { useNotifications } from '@/composables/useNotifications';
import { useBaseSearch, type BaseFilters } from '@/composables/useBaseSearch';

type ValidationFilter = 'all' | 'true' | 'false';

interface AdminCompanyFilters extends BaseFilters {
	validated: ValidationFilter;
}

interface AdminCompanyRow {
	company: Company;
	owner?: User;
}

const PAGE_SIZE = 12;

const { t } = useI18n();
const usersStore = useUsersStore();
const { showError, showSuccess } = useNotifications();

const companies = ref<AdminCompanyRow[]>([]);
const isLoading = ref(true);
const validationDialogVisible = ref(false);
const selectedCompany = ref<AdminCompanyRow | null>(null);
const isValidating = ref(false);

const initialFilters: AdminCompanyFilters = {
	search: '',
	companyId: null,
	categoryId: null,
	priceMin: null,
	priceMax: null,
	orderBy: 'name',
	desc: false,
	status: null,
	validated: 'all',
};

let baseSearch: ReturnType<typeof useBaseSearch<AdminCompanyFilters>>;

async function loadCompanies() {
	if (!baseSearch) {
		return;
	}

	isLoading.value = true;

	try {
		const params: CompanyListParams = {
			page: baseSearch.pagination.currentPage - 1,
		};

		if (baseSearch.filters.search) {
			params.search = baseSearch.filters.search;
		}

		if (baseSearch.filters.validated === 'true') {
			params.validated = true;
		} else if (baseSearch.filters.validated === 'false') {
			params.validated = false;
		}

		const response = await companyService.list(params);

		if (response.notModified) {
			isLoading.value = false;
			return;
		}

		const rows: AdminCompanyRow[] = await Promise.all(
			response.data.map(async (company) => {
				try {
					const owner = company.owner ? await usersStore.fetch(company.owner) : undefined;
					return { company, owner };
				} catch (error) {
					console.error('Failed to load owner data', error);
					return { company };
				}
			})
		);

		companies.value = rows;
		baseSearch.pagination.totalItems = response.totalCount;
		const totalPages = Math.ceil(response.totalCount / PAGE_SIZE) || 1;
		baseSearch.pagination.totalPages = totalPages;
		if (baseSearch.pagination.currentPage > totalPages) {
			baseSearch.pagination.currentPage = totalPages;
		}
	} catch (error) {
		showError(t('admin_companies.load_error'));
		console.error(error);
	} finally {
		isLoading.value = false;
	}
}

baseSearch = useBaseSearch<AdminCompanyFilters>(initialFilters, loadCompanies, {
	customURLBuilder: (filters, initial, query) => {
		if (filters.validated !== initial.validated) {
			query.validated = filters.validated;
		}
	},
	customURLParser: (filters, query) => {
		const value = query.validated as string;
		if (value === 'true' || value === 'false') {
			filters.validated = value;
		} else {
			filters.validated = 'all';
		}
	},
});

const {
	filters,
	pagination,
	handleSearch,
	clearFilters,
	applyFilters,
	handlePageChange,
	hasActiveFilters,
	isSearching,
} = baseSearch;

const validationOptions = computed(() => [
	{ label: t('all_status'), value: 'all' },
	{ label: t('admin_companies.validated'), value: 'true' },
	{ label: t('admin_companies.pending'), value: 'false' },
]);

function rowNumber(index: number) {
	return (pagination.currentPage - 1) * PAGE_SIZE + index + 1;
}

function ownerDisplayName(row: AdminCompanyRow) {
	if (!row.owner) {
		return '—';
	}
	const name = `${row.owner.firstName || ''} ${row.owner.lastName || ''}`.trim();
	return name || row.owner.email || '—';
}

function handleValidatedChange() {
	applyFilters();
}

function openValidationDialog(row: AdminCompanyRow) {
	selectedCompany.value = row;
	validationDialogVisible.value = true;
}

function closeValidationDialog() {
	validationDialogVisible.value = false;
	selectedCompany.value = null;
}

async function confirmValidation() {
	if (!selectedCompany.value) {
		return;
	}

	isValidating.value = true;

	try {
		await companyService.validate(selectedCompany.value.company.id);
		showSuccess(t('admin_companies.validation_success'));
		validationDialogVisible.value = false;
		selectedCompany.value = null;
		await loadCompanies();
	} catch (error) {
		showError(t('admin_companies.validation_failed'));
		console.error(error);
	} finally {
		isValidating.value = false;
	}
}

onMounted(async () => {
	baseSearch.initializeFromURL();
	await loadCompanies();
});
</script>

<style scoped>
.admin-companies-page {
	min-height: 100vh;
	background-color: rgb(var(--v-theme-background));
}

.table-wrapper {
	overflow-x: auto;
}

thead th {
	white-space: nowrap;
}

tbody td {
	vertical-align: middle;
}

.gap-2 {
	gap: 0.5rem;
}

.gap-4 {
	gap: 1rem;
}

.text-no-wrap {
	white-space: nowrap;
}
</style>
