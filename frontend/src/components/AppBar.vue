<script setup>
import { ref } from 'vue'
import logo from '@/assets/logo.png'

const drawer = ref(false)

const currentUser = ref(null)
</script>

<template>
  <v-app-bar color="primary" dark fixed elevate-on-scroll>
    <!-- Brand/logo -->
    <v-app-bar-nav-icon @click="drawer = !drawer" />

    <v-btn text to="/">
      <v-img
              :src="logo"
              alt="logo"
              max-width="100"
              max-height="100"
              contain
            />
      <span class="fw-bold align-middle">Grupi</span>
    </v-btn>

    <!-- Spacer pushes nav links right -->
    <v-spacer />

    <!-- Nav links - primary -->
    <v-btn
      text
      to="/pools"
      class="mx-2"
    >
      <v-icon left>gavel</v-icon>
      Pools
    </v-btn>
    <v-btn
      text
      to="/products"
      class="mx-2"
    >
      <v-icon left>inventory_2</v-icon>
      Products
    </v-btn>

    <!-- Conditionally rendered links depending on user -->
    <template v-if="currentUser">
      <template v-if="currentUser.validated && currentUser.company?.validated">
        <v-btn text to="/my_pools" class="mx-2" prepend-icon="fas fa-gavel">
  Company Pools
</v-btn>
        <v-btn icon text to="/my_products" class="mx-2">
          <v-icon left>fa-solid fa-box</v-icon>
          Company Products
        </v-btn>
      </template>

      <template v-else-if="currentUser.validated && !currentUser.company && !currentUser.admin">
        <v-btn text to="/my_requests" class="mx-2">
          <v-icon left>mdi-handshake</v-icon>
          My Requests
        </v-btn>
      </template>

      <template v-else-if="currentUser.validated && currentUser.admin">
        <v-btn text to="/admin/users" class="mx-2">
          <v-icon left>mdi-group</v-icon>
          Users
        </v-btn>
        <v-btn text to="/admin/companies" class="mx-2">
          <v-icon left>mdi-apartment</v-icon>
          Companies
        </v-btn>
      </template>

      <!-- User dropdown -->
      <v-menu offset-y>
        <template #activator="{ props }">
          <v-btn text v-bind="props" class="mx-2">
            <v-icon left>mdi-person</v-icon>
            {{ currentUser.displayName }}
            <v-badge
              v-if="!currentUser.validated || (currentUser.company && !currentUser.company.validated)"
              color="error"
              content="!"
              class="ms-2"
            />
          </v-btn>
        </template>

        <v-list>
          <v-list-item to="/profile">
            <v-list-item-icon><v-icon>mdi-settings</v-icon></v-list-item-icon>
            <v-list-item-title>Profile</v-list-item-title>
          </v-list-item>
          <v-divider></v-divider>
          <v-list-item to="/logout">
            <v-list-item-icon><v-icon>mdi-power-settings-new</v-icon></v-list-item-icon>
            <v-list-item-title>Logout</v-list-item-title>
          </v-list-item>
        </v-list>
      </v-menu>
    </template>

    <template v-else>
      <!-- Not logged in -->
      <v-btn text to="/login" class="mx-2 px-3">
        <v-icon class="me-3">mdi-login</v-icon>
        Login
      </v-btn>
    </template>
  </v-app-bar>
</template>

<style scoped>
.fw-bold {
  font-weight: 700;
}
.mx-2 {
  margin-left: 8px;
  margin-right: 8px;
}
.ms-2 {
  margin-left: 8px;
}
</style>
