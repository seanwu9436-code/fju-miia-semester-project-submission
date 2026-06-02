<script setup lang="ts">
import Card from 'primevue/card';

interface Props {
    icon: string;
    title: string;
    variant?: 'indigo' | 'blue' | 'teal' | 'green' | 'orange' | 'red' | 'pink' | 'rose' | 'cyan';
}

withDefaults(defineProps<Props>(), { variant: 'indigo' });
</script>

<template>
    <Card shadow="none" class="section-card border-round-xl shadow-sm mb-4">
        <template #title>
            <div
                class="section-header flex align-items-center justify-content-between border-bottom-1 surface-border pb-2 gap-2"
            >
                <div
                    class="flex align-items-center gap-2 text-lg font-bold flex-shrink-0"
                    :class="`section-title--${variant}`"
                >
                    <i :class="[icon, 'text-xl flex-shrink-0']"></i>
                    <span class="white-space-nowrap">{{ title }}</span>
                </div>
                <slot name="actions" />
            </div>
        </template>
        <template #content>
            <slot />
        </template>
    </Card>
</template>

<style scoped>
.section-card {
    border: 1px solid var(--p-content-border-color, var(--color-border));
}

/* 使用 PrimeVue Material preset 的 CSS 變數調色板，light 用 -700 shade，dark 用 -300 */
.section-title--indigo {
    color: var(--p-indigo-700);
}
.section-title--blue {
    color: var(--p-blue-700);
}
.section-title--teal {
    color: var(--p-teal-700);
}
.section-title--green {
    color: var(--p-green-700);
}
.section-title--orange {
    color: var(--p-orange-700);
}
.section-title--red {
    color: var(--p-red-700);
}
.section-title--pink {
    color: var(--p-pink-700);
}
.section-title--rose {
    color: var(--p-rose-700, var(--p-red-600));
}
.section-title--cyan {
    color: var(--p-cyan-700);
}

html.dark .section-title--indigo {
    color: var(--p-indigo-300);
}
html.dark .section-title--blue {
    color: var(--p-blue-300);
}
html.dark .section-title--teal {
    color: var(--p-teal-300);
}
html.dark .section-title--green {
    color: var(--p-green-300);
}
html.dark .section-title--orange {
    color: var(--p-orange-300);
}
html.dark .section-title--red {
    color: var(--p-red-300);
}
html.dark .section-title--pink {
    color: var(--p-pink-300);
}
html.dark .section-title--rose {
    color: var(--p-rose-300, var(--p-red-300));
}
html.dark .section-title--cyan {
    color: var(--p-cyan-300);
}
</style>
