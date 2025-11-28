<template>
  <v-btn
    class="fab-create-product"
    color="primary"
    :to="to"
    size="x-large"
    icon
    elevation="8"
  >
    <v-icon size="x-large">mdi-plus</v-icon>
  </v-btn>
</template>

<script setup lang="ts">
const props = defineProps({
  to: {
    type: String,
    default: "/products/create",
  },
});
</script>

<style scoped>
.fab-create-product {
  position: fixed;
  right: 32px;
  bottom: 32px;
  z-index: 1000;
  box-shadow: 0 8px 24px rgba(86, 90, 198, 0.18);
}
</style>
