<template>
  <v-container class="fill-height" fluid>
    <v-row align="center" justify="center">
      <v-col cols="12" sm="8" md="4">
        <v-card elevation="4" color="grey-lighten-3" class="pa-4">
          <v-card-text class="d-flex justify-center mb-4">
            <v-img
              :src="logo"
              alt="logo"
              max-width="150"
              max-height="150"
              contain
              class="logo-wiggle"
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

<style scoped>
@keyframes wiggle {
  0%,
  100% {
    transform: rotate(0deg);
  }
  15% {
    transform: rotate(-5deg);
  }
  30% {
    transform: rotate(5deg);
  }
  45% {
    transform: rotate(-5deg);
  }
  60% {
    transform: rotate(5deg);
  }
  75% {
    transform: rotate(-3deg);
  }
}

.logo-wiggle:hover {
  animation: wiggle 0.5s ease-in-out;
}
</style>

<script setup>
import logo from "@/assets/logo.png";
import { ref } from "vue";
import { useUserStore } from "@/stores/user";
import router from "@/router";

const userStore = useUserStore();

const email = ref("");
const password = ref("");

const login = () => {
  const userType = Math.random() > 0.5 ? "company" : "user";
  userStore.login(userType);
  router.push("/");
};

</script>