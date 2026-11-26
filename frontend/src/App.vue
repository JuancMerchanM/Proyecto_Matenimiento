<script setup lang="ts">
import { onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import ToastHost from '@/components/ToastHost.vue'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'

const auth = useAuthStore()
const toast = useToastStore()
const router = useRouter()

function sesionExpirada() {
  auth.clearSession()
  toast.info('Tu sesión expiró. Inicia sesión nuevamente.')
  router.push({ name: 'login' })
}

onMounted(() => window.addEventListener('taller220:logout', sesionExpirada))
onUnmounted(() => window.removeEventListener('taller220:logout', sesionExpirada))
</script>

<template>
  <RouterView />
  <ToastHost />
</template>
