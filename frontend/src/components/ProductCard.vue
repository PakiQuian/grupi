<template>
  <v-card class="product-card elevation-3" height="100%">
    <div class="pa-4">
      <!-- Header -->
      <div class="d-flex justify-space-between align-start mb-3">
        <div class="flex-grow-1">
          <h3 class="text-h6 font-weight-bold indigo--text mb-1">
            {{ product.name }}
          </h3>
          <div class="d-flex align-center mb-1">
            <v-icon small class="mr-1">mdi-domain</v-icon>
            <span class="text-body-2 grey--text text--darken-1">{{
              product.company
            }}</span>
          </div>
          <div class="d-flex align-center mb-1">
            <v-icon small class="mr-1">mdi-tag</v-icon>
            <span class="text-body-2 grey--text text--darken-1">{{
              product.category
            }}</span>
          </div>
          <div class="d-flex align-center">
            <v-icon small class="mr-1">mdi-map-marker</v-icon>
            <span class="text-body-2 grey--text text--darken-1">{{
              product.location
            }}</span>
          </div>
        </div>
        <v-img
          :src="product.image"
          :alt="product.name"
          width="80"
          height="80"
          contain
        />
      </div>

      <!-- Price -->
      <div class="mb-3">
        <span class="text-h5 font-weight-bold"
          >${{ product.price.toLocaleString() }}</span
        >
      </div>

      <!-- Rating -->
      <div v-if="product.rating" class="mb-3">
        <v-rating
          :value="product.rating"
          color="amber"
          dense
          half-increments
          readonly
          size="16"
        />
        <span class="text-caption grey--text ml-1"
          >({{ product.reviewCount }})</span
        >
      </div>
      <div v-else class="mb-3">
        <span class="text-caption grey--text">No reviews yet</span>
      </div>

      <!-- Progress -->
      <div class="mb-2">
        <v-progress-linear
          :value="progressPercent"
          :color="progressColor"
          height="8"
          rounded
        />
      </div>
      <div class="text-center text-caption grey--text">
        {{ product.current }} / {{ product.target.toLocaleString() }} /
        {{ product.max.toLocaleString() }}
      </div>
    </div>
  </v-card>
</template>

<script setup lang="ts">
import { computed } from "vue";

interface Product {
  id: number;
  name: string;
  company: string;
  category: string;
  location: string;
  price: number;
  image: string;
  current: number;
  target: number;
  max: number;
  rating: number | null;
  reviewCount: number;
}

const props = defineProps<{ product: Product }>();

const progressPercent = computed(
  () => (props.product.current / props.product.target) * 100
);

const progressColor = computed(() => {
  if (progressPercent.value >= 80) return "success";
  if (progressPercent.value >= 50) return "warning";
  return "info";
});
</script>

<style scoped>
.product-card {
  transition: all 0.3s ease;
  border-radius: 12px !important;
  background-color: white;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.15) !important;
}
</style>
