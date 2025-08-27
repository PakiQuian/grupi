<template>
  <v-row justify="center" class="mb-8">
    <v-col cols="12" md="8" lg="6">
      <v-text-field
        v-model="model"
        placeholder="Search..."
        outlined
        dense
        hide-details
        class="elevation-2"
        style="background-color: white"
        @keyup.enter="emitSearch"
      >
        <template #append>
          <v-btn color="primary" dark icon @click="emitSearch">
            <v-icon>mdi-magnify</v-icon>
          </v-btn>
        </template>
      </v-text-field>
    </v-col>
  </v-row>
</template>

<script setup lang="ts">
import { ref, watch } from "vue";

const props = defineProps<{ modelValue: string }>();
const emit = defineEmits<{
  (e: "update:modelValue", value: string): void;
  (e: "search"): void;
}>();

const model = ref(props.modelValue);

watch(
  () => props.modelValue,
  (val) => (model.value = val)
);
watch(model, (val) => emit("update:modelValue", val));

const emitSearch = () => emit("search");
</script>
