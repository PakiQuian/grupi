<template>
  <v-app-bar color="primary" dark elevation="2" height="64">
    <div class="d-flex align-center">
      <v-avatar size="40" class="mr-3">
        <v-img src="@/assets/logo.png" alt="Grupi Logo" />
      </v-avatar>
      <v-toolbar-title class="text-h5 font-weight-bold">Grupi</v-toolbar-title>
    </div>

    <!-- Navigation -->
    <div class="d-flex align-center">
      <v-btn text class="mx-2"><v-icon left>mdi-pool</v-icon> Pools</v-btn>
      <v-btn text class="mx-2"
        ><v-icon left>mdi-package-variant</v-icon> Products</v-btn
      >
    </div>

    <v-spacer />

    <!-- User Actions -->
    <div class="d-flex align-center">
      <div v-if="!userStore.isLoggedIn">
        <v-btn v-if="!userStore.isLoggedIn" text to="/login">
          <v-icon left>mdi-login</v-icon>
          Login
        </v-btn>
      </div>

      <div v-else class="d-flex align-center">
        <v-btn v-if="userStore.userType === 'company'" text>My Pools</v-btn>
        <v-btn v-if="userStore.userType === 'company'" text>My Products</v-btn>
        <v-btn v-if="userStore.userType === 'user'" text>My Requests</v-btn>

        <v-menu offset-y>
          <!-- <template #activator="{ on, attrs }">
            <v-btn icon v-bind="attrs" v-on="on" class="ml-2">
              <v-avatar size="32">
                <v-img src="https://placeholder.svg?height=32&width=32" alt="Profile" />
              </v-avatar>
            </v-btn>
          </template> -->
          <v-list>
            <v-list-item @click="viewProfile">
              <v-list-item-icon><v-icon>mdi-account</v-icon></v-list-item-icon>
              <v-list-item-title>Profile</v-list-item-title>
            </v-list-item>
            <v-list-item @click="logout">
              <v-list-item-icon><v-icon>mdi-logout</v-icon></v-list-item-icon>
              <v-list-item-title>Logout</v-list-item-title>
            </v-list-item>
          </v-list>
        </v-menu>
      </div>
    </div>
  </v-app-bar>
</template>

<script setup lang="ts">
import { useUserStore } from "@/stores/user";
const userStore = useUserStore();


const logout = () => userStore.logout();
const viewProfile = () => console.log("View profile");
</script>
