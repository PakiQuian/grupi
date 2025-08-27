<template>
  <v-row justify="center" class="mb-8">
    <v-col
      v-for="category in categories"
      :key="category.name"
      cols="6"
      sm="4"
      md="2"
      class="d-flex justify-center"
    >
      <v-card
        @click="toggleCategory(category.name)"
        class="category-card text-center pa-4 elevation-3"
        :class="{ selected: model === category.name }"
        width="120"
        height="120"
      >
        <v-icon size="40" class="mb-2">{{ category.icon }}</v-icon>
        <div class="text-body-2 font-weight-medium">{{ category.name }}</div>
      </v-card>
    </v-col>
  </v-row>
</template>

<script setup lang="ts">
import { ref, watch } from "vue";

interface Category {
  name: string;
  icon: string;
}

const props = defineProps<{
  categories: Category[];
  selected?: string;
}>();

const emit = defineEmits<{
  (e: "update:selected", value: string): void;
}>();

const model = ref(props.selected ?? "");

watch(
  () => props.selected,
  (val) => (model.value = val ?? "")
);
watch(model, (val) => emit("update:selected", val));

const toggleCategory = (category: string) => {
  model.value = model.value === category ? "" : category;
};
</script>

<style scoped>
.category-card {
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: white;
  border-radius: 16px !important;
}

.category-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15) !important;
}

.category-card.selected {
  background-color: #e8eaf6;
  border: 2px solid #3f51b5;
}
</style>
