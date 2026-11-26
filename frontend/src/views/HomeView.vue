<script setup lang="ts">
import { computed } from 'vue'
import { useAuthStore } from '@/stores/auth'
import ClienteDashboardView from '@/views/ClienteDashboardView.vue'
import TecnicoColaView from '@/views/TecnicoColaView.vue'
import AdminDashboardView from '@/views/AdminDashboardView.vue'

const auth = useAuthStore()
const rol = computed(() => auth.user?.rol)
</script>

<template>
  <ClienteDashboardView v-if="rol === 'CLIENTE'" />
  <TecnicoColaView v-else-if="rol === 'TECNICO'" />
  <AdminDashboardView v-else-if="rol === 'ADMIN'" />
  <div v-else class="panel panel-pad">Cargando tu panel…</div>
</template>
