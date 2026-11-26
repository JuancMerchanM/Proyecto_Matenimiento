<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(
  defineProps<{
    type?: string
    size?: number
    stroke?: number
  }>(),
  { type: 'plug', size: 96, stroke: 1.7 },
)

const etiquetas: Record<string, string> = {
  fridge: 'Refrigerador',
  washer: 'Lavadora',
  microwave: 'Microondas',
  ac: 'Aire acondicionado',
  tv: 'Televisor',
  laptop: 'Computadora portátil',
  plug: 'Dispositivo electrónico',
}

const etiqueta = computed(() => etiquetas[props.type ?? 'plug'] ?? etiquetas.plug)
</script>

<template>
  <svg
    :width="size"
    :height="size"
    viewBox="0 0 120 120"
    fill="none"
    stroke="currentColor"
    :stroke-width="stroke"
    stroke-linecap="round"
    stroke-linejoin="round"
    role="img"
    :aria-label="etiqueta"
  >
    <g v-if="type === 'fridge'">
      <rect x="34" y="12" width="52" height="96" rx="4" />
      <path d="M34 48h52" />
      <path d="M76 25v12M76 59v17" />
      <path d="M43 92h9M43 98h9" />
      <path d="M34 108v4M86 108v4" />
    </g>

    <g v-else-if="type === 'washer'">
      <rect x="26" y="16" width="68" height="88" rx="4" />
      <path d="M26 42h68" />
      <circle cx="60" cy="72" r="22" />
      <circle cx="60" cy="72" r="14" />
      <circle cx="38" cy="29" r="3" />
      <circle cx="52" cy="29" r="3" />
      <path d="M68 29h14" />
      <path d="M26 104v4M94 104v4" />
    </g>

    <g v-else-if="type === 'microwave'">
      <rect x="16" y="30" width="88" height="56" rx="3" />
      <path d="M58 30v56" />
      <rect x="66" y="38" width="28" height="40" rx="1" />
      <path d="M23 41h24M23 50h24M23 59h18" />
      <path d="M23 72h24" />
      <path d="M34 86v6M86 86v6" />
    </g>

    <g v-else-if="type === 'ac'">
      <rect x="12" y="34" width="96" height="38" rx="6" />
      <path d="M18 56h84" />
      <path d="M32 60v8M46 60v8M60 60v8M74 60v8M88 60v8" />
      <path d="M38 80c0 8-7 8-7 15M60 80c0 8-7 8-7 15M82 80c0 8-7 8-7 15" />
      <circle cx="100" cy="45" r="2" />
    </g>

    <g v-else-if="type === 'tv'">
      <rect x="16" y="22" width="88" height="58" rx="3" />
      <path d="M60 80v10" />
      <path d="M42 96h36" />
      <path d="M28 32h26" />
    </g>

    <g v-else-if="type === 'laptop'">
      <rect x="30" y="26" width="60" height="42" rx="2" />
      <path d="M18 80h84l-7 12H25z" />
      <path d="M44 86h32" />
      <path d="M38 34h20" />
    </g>

    <g v-else>
      <path d="M46 18v18M74 18v18" />
      <rect x="34" y="36" width="52" height="40" rx="10" />
      <path d="M60 76v12c0 8 6 14 14 14h14" />
      <path d="M45 50h10M65 50h10" />
    </g>
  </svg>
</template>
