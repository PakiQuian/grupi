<template>
  <HelloWorld />
</template>

<script lang="ts" setup>
async function loadProducts() {
  const response = await fetch('http://127.0.0.1:8080/webapp/products');
  const products = await response.json();
  console.log(products);
}
loadProducts();
</script>
