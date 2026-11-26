import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  scrollBehavior(to, _from, saved) {
    if (saved) return saved
    if (to.hash) return { el: to.hash, behavior: 'smooth' }
    return { top: 0 }
  },
  routes: [
    {
      path: '/',
      component: () => import('@/layouts/PublicLayout.vue'),
      children: [
        { path: '', name: 'landing', component: () => import('@/views/LandingView.vue') },
        { path: 'login', name: 'login', component: () => import('@/views/LoginView.vue') },
        { path: 'registro', name: 'registro', component: () => import('@/views/RegisterView.vue') },
      ],
    },
    {
      path: '/app',
      component: () => import('@/layouts/AppLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        { path: '', name: 'home', component: () => import('@/views/HomeView.vue') },
        { path: 'ordenes', name: 'ordenes', component: () => import('@/views/OrdenesView.vue') },
        {
          path: 'ordenes/:id',
          name: 'orden-detalle',
          component: () => import('@/views/OrdenDetailView.vue'),
          props: true,
        },
        {
          path: 'equipos',
          name: 'equipos',
          component: () => import('@/views/EquiposView.vue'),
          meta: { roles: ['CLIENTE', 'ADMIN'] },
        },
        {
          path: 'solicitudes/nueva',
          name: 'nueva-solicitud',
          component: () => import('@/views/NuevaSolicitudView.vue'),
          meta: { roles: ['CLIENTE'] },
        },
        {
          path: 'agenda',
          name: 'agenda',
          component: () => import('@/views/AgendaView.vue'),
          meta: { roles: ['TECNICO', 'ADMIN'] },
        },
        {
          path: 'usuarios',
          name: 'usuarios',
          component: () => import('@/views/AdminUsuariosView.vue'),
          meta: { roles: ['ADMIN'] },
        },
        {
          path: 'catalogo',
          name: 'catalogo',
          component: () => import('@/views/AdminCatalogoView.vue'),
          meta: { roles: ['ADMIN'] },
        },
      ],
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      component: () => import('@/views/NotFoundView.vue'),
    },
  ],
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (!auth.ready) {
    await auth.init()
  }
  if (to.meta.requiresAuth && !auth.isAuthenticated) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  const roles = to.meta.roles as string[] | undefined
  if (roles && auth.user && !roles.includes(auth.user.rol)) {
    return { name: 'home' }
  }
  if ((to.name === 'login' || to.name === 'registro') && auth.isAuthenticated) {
    return { name: 'home' }
  }
  return true
})

export default router
