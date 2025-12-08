import { computed, reactive, ref } from 'vue';
import { reviewService, type CreateReviewPayload } from '@/services/reviewService';
import { useNotifications } from '@/composables/useNotifications';
import { useI18n } from 'vue-i18n';
import { useReviewersStore } from '@/stores/reviewers';
import type { Reviewer } from '@/models';

export interface ReviewEntry {
  id: number;
  rating: number;
  description: string;
  createdAt?: string;
  reviewer?: Reviewer;
  reviewerUri?: string;
  reviewerId?: number | null;
}

export function useProductReviews(productId: number | null) {
  const items = ref<ReviewEntry[]>([]);
  const isSubmitting = ref(false);
  const isLoading = ref(false);
  const userReviewId = ref<number | null>(null);
  const currentUserId = ref<number | null>(null);
  const activeProductId = ref<number | null>(productId);

  const form = reactive({
    rating: null as number | null,
    description: '',
  });

  const { showError, showSuccess } = useNotifications();
  const { t } = useI18n();
  const reviewersStore = useReviewersStore();

  const hasUserReview = computed(() => userReviewId.value !== null);
  const canSubmit = computed(() => !isSubmitting.value && form.rating !== null && form.description.trim().length > 0);

  const resetForm = () => {
    form.rating = null;
    form.description = '';
  };

  const setCurrentUserId = (id: number | null) => {
    currentUserId.value = id;
    if (id === null) {
      userReviewId.value = null;
      resetForm();
      return;
    }

    const own = items.value.find((entry) => entry.reviewerId === id);
    if (own) {
      userReviewId.value = own.id;
      form.rating = own.rating;
      form.description = own.description || '';
    } else {
      userReviewId.value = null;
      resetForm();
    }
  };

  const parseIdFromUri = (uri?: string): number | null => {
    if (!uri) return null;
    const match = uri.match(/\/(\d+)(?:\/?$)/);
    return match ? Number(match[1]) : null;
  };

  const loadReviews = async (params?: Record<string, any>) => {
    if (!activeProductId.value) return;
    isLoading.value = true;
    try {
      const response = await reviewService.list(activeProductId.value, params);
      const data = response.data || [];
      const enriched = await Promise.all(
        data.map(async (entry: any) => {
          const reviewerUri: string | undefined = entry.reviewer;
          let reviewer: Reviewer | undefined;
          if (reviewerUri) {
            try {
              reviewer = await reviewersStore.fetch(reviewerUri);
            } catch (error) {
              console.error('Failed to fetch reviewer for review', entry.id, error);
            }
          }

          return {
            id: entry.id,
            rating: Number(entry.rating) || 0,
            description: entry.description,
            createdAt: entry.createdAt,
            reviewer,
            reviewerUri,
            reviewerId: parseIdFromUri(reviewerUri),
          } as ReviewEntry;
        })
      );

      items.value = enriched;

      if (currentUserId.value !== null) {
        const own = enriched.find((entry) => entry.reviewerId === currentUserId.value);
        userReviewId.value = own ? own.id : null;
        if (own) {
          form.rating = own.rating;
          form.description = own.description || '';
        } else {
          resetForm();
        }
      }
    } catch (error) {
      showError(t('product_detail.review_feedback.load_failed'));
      console.error('Failed to load reviews', error);
    } finally {
      isLoading.value = false;
    }
  };

  const submitReview = async () => {
    if (!activeProductId.value || !canSubmit.value || form.rating === null) return;
    isSubmitting.value = true;
    const payload: CreateReviewPayload = {
      rating: form.rating,
      description: form.description.trim(),
    };

    try {
      if (userReviewId.value !== null) {
        await reviewService.update(activeProductId.value, userReviewId.value, payload);
        showSuccess(t('product_detail.review_feedback.updated'));
      } else {
        await reviewService.create(activeProductId.value, payload);
        showSuccess(t('product_detail.review_feedback.created'));
      }

      await loadReviews();
      if (!hasUserReview.value) {
        resetForm();
      }
    } catch (error: any) {
      showError(t('product_detail.review_feedback.failed'));
      console.error('Review submission failed', error?.response || error);
    } finally {
      isSubmitting.value = false;
    }
  };

  const deleteReview = async () => {
    if (!activeProductId.value || userReviewId.value === null) return;
    isSubmitting.value = true;

    try {
      await reviewService.remove(activeProductId.value, userReviewId.value);
      showSuccess(t('product_detail.review_feedback.deleted'));
      userReviewId.value = null;
      await loadReviews();
      resetForm();
    } catch (error) {
      showError(t('product_detail.review_feedback.failed'));
      console.error('Failed to delete review', error);
    } finally {
      isSubmitting.value = false;
    }
  };

  const setProductId = (id: number | null) => {
    activeProductId.value = id;
    items.value = [];
    userReviewId.value = null;
    if (id === null) {
      resetForm();
    }
  };

  return {
    form,
    items,
    isLoading,
    isSubmitting,
    hasUserReview,
    canSubmit,
    submitReview,
    loadReviews,
    deleteReview,
    resetForm,
    userReviewId,
    setCurrentUserId,
    setProductId,
  };
}
