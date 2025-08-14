<template>
  <div>
    <div v-for="product in products" :key="product.id">
      {{ product.name }}
    </div>
  </div>
</template>

<script setup>
let products;
async function loadProducts() {
  const response = await fetch(`${import.meta.env.VITE_API_BASE_URL}/products`);
  products = await response.json();
  console.log(products);
}
loadProducts();
</script>
