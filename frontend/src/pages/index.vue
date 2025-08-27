<template>
  <v-container fluid class="pa-6 grey lighten-4">
    <!-- Search -->
    <SearchBar v-model="searchQuery" @search="search" />

    <!-- Categories -->
    <CategoryList
      :categories="categories"
      v-model:selected="selectedCategory"
    />

    <!-- Hottest Pools -->
    <div class="mb-4">
      <h2 class="text-h4 font-weight-bold indigo--text mb-6">
        Hottest pools <v-icon color="primary" class="ml-2">mdi-chevron-right</v-icon>
      </h2>
    </div>

    <!-- Products -->
    <v-row>
      <v-col
        v-for="product in products"
        :key="product.id"
        cols="12" sm="6" md="4"
      >
        <ProductCard :product="product" />
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import SearchBar from '@/components/SearchBar.vue'
import CategoryList from '@/components/CategoryList.vue'
import ProductCard from '@/components/ProductCard.vue'

// State
const searchQuery = ref('')
const selectedCategory = ref('')

// Demo data
const categories = ref([
  { name: 'Food', icon: 'mdi-hamburger' },
  { name: 'Hygiene', icon: 'mdi-spray-bottle' },
  { name: 'Pet', icon: 'mdi-paw' },
  { name: 'Electro', icon: 'mdi-monitor' },
  { name: 'Alcohol', icon: 'mdi-glass-wine' },
  { name: 'Beverages', icon: 'mdi-cup' }
])

const products = ref([
  {
    id: 1,
    name: 'Sprite 2L',
    company: 'The Coca-Cola Company',
    category: 'Beverages',
    location: 'Quilmes',
    price: 2750.0,
    image: 'https://placeholder.svg?height=80&width=80&query=sprite+bottle',
    current: 0,
    target: 10032,
    max: 3000,
    rating: null,
    reviewCount: 0
  },
  {
    id: 2,
    name: 'KitKat',
    company: 'Nestlé',
    category: 'Food',
    location: 'Núñez, Belgrano, Colegiales',
    price: 846.0,
    image: 'https://placeholder.svg?height=80&width=80&query=kitkat+chocolate',
    current: 0,
    target: 10000,
    max: 10000,
    rating: null,
    reviewCount: 0
  },
  {
    id: 3,
    name: 'Coca-Cola Light 2.25L',
    company: 'The Coca-Cola Company',
    category: 'Beverages',
    location: 'Caballito',
    price: 1580.0,
    image: 'https://placeholder.svg?height=80&width=80&query=coca+cola+light+bottle',
    current: 5000,
    target: 6000,
    max: 5000,
    rating: 1,
    reviewCount: 1
  },
  {
    id: 4,
    name: 'Dog Chow Adult 15kg',
    company: 'Purina',
    category: 'Pet',
    location: 'Palermo',
    price: 21500.0,
    image: 'https://placeholder.svg?height=80&width=80&query=dog+chow+bag',
    current: 7500,
    target: 10000,
    max: 15000,
    rating: 4,
    reviewCount: 58
  },
  {
    id: 5,
    name: 'Shampoo Herbal Essences 400ml',
    company: 'Procter & Gamble',
    category: 'Hygiene',
    location: 'Recoleta',
    price: 1890.0,
    image: 'https://placeholder.svg?height=80&width=80&query=shampoo+bottle',
    current: 300,
    target: 5000,
    max: 5000,
    rating: 5,
    reviewCount: 12
  }
])
// Methods
const search = () => console.log('Searching:', searchQuery.value)
</script>
