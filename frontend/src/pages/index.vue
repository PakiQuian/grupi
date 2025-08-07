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
  const response = await fetch("/api/products");
  products = await response.json();
  console.log(products);
}
loadProducts();
</script>
