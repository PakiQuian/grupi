<script setup>
import logo from '@/assets/logo.png'
import { ref } from 'vue'

const email = ref('')
const password = ref('')

function login() {
  // your login logic here
  console.log('Logging in with', email.value, password.value)
}
</script>

<template>
  <v-container class="fill-height" fluid>
    <v-row align="center" justify="center">
      <v-col cols="12" sm="8" md="4">
        <v-card elevation="4" color="grey-lighten-3" class="pa-4">
          <!-- Logo at the top, centered -->
          <v-card-text class="d-flex justify-center mb-4">
            <v-img
              :src="logo"
              alt="logo"
              max-width="150"
              max-height="150"
              contain
            />
          </v-card-text>

          <v-card-title class="justify-center">Login</v-card-title>

          <v-card-text>
            <v-form @submit.prevent="login">
              <v-text-field
                v-model="email"
                label="Email"
                type="email"
                required
              ></v-text-field>
              <v-text-field
                v-model="password"
                label="Password"
                type="password"
                required
              ></v-text-field>
              <v-btn type="submit" color="primary" block>Login</v-btn>
            </v-form>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>
