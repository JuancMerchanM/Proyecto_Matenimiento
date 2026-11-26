<script setup lang="ts">
defineProps<{ name: string; size?: number }>()

const trazos: Record<string, string[]> = {
  home: ['M4 11l8-7 8 7', 'M6 10v10h12V10', 'M10 20v-6h4v6'],
  tag: ['M3 4h9l9 9-8 8-9-9z', 'M8 8h.01'],
  fridge: ['M7 3h10v18H7z', 'M7 10h10', 'M14 6v2', 'M14 13v3'],
  plus: ['M12 5v14M5 12h14'],
  calendar: ['M4 6h16v14H4z', 'M8 3v4M16 3v4M4 10h16', 'M8 14h2M14 14h2'],
  users: [
    'M9 11a4 4 0 100-8 4 4 0 000 8z',
    'M2 21c0-4 3-6 7-6s7 2 7 6',
    'M16 4a3.5 3.5 0 010 7',
    'M17 15c3 .5 5 2.5 5 6',
  ],
  box: ['M3 7l9-4 9 4-9 4z', 'M3 7v10l9 4 9-4V7', 'M12 11v10'],
  logout: ['M10 4H5v16h5', 'M14 8l4 4-4 4', 'M18 12H9'],
  menu: ['M4 7h16M4 12h16M4 17h16'],
  close: ['M6 6l12 12M18 6L6 18'],
  wrench: ['M14 6a4 4 0 015 5l-8 8-4 1 1-4z', 'M5 19l3-3'],
  chart: ['M4 20V10M10 20V4M16 20v-7M22 20H2'],
  clock: ['M12 21a9 9 0 100-18 9 9 0 000 18z', 'M12 7v5l3 2'],
}
</script>

<template>
  <svg
    :width="size ?? 20"
    :height="size ?? 20"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    stroke-width="1.7"
    stroke-linecap="round"
    stroke-linejoin="round"
    aria-hidden="true"
  >
    <path v-for="(trazo, i) in trazos[name] ?? trazos.tag" :key="i" :d="trazo" />
  </svg>
</template>
