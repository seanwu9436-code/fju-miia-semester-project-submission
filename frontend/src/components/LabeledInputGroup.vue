<script setup lang="ts">
import InputGroup from 'primevue/inputgroup';
import InputGroupAddon from 'primevue/inputgroupaddon';

interface Props {
    label: string;
    addonPosition?: 'left' | 'right';
    minWidth?: string;
    size?: 'xs' | 'sm' | 'base';
}

withDefaults(defineProps<Props>(), {
    addonPosition: 'left',
    size: 'sm',
});
</script>

<template>
    <InputGroup>
        <InputGroupAddon
            v-if="addonPosition === 'left'"
            class="labeled-addon"
            :class="`labeled-addon--${size}`"
            :style="minWidth ? { minWidth } : {}"
        >
            {{ label }}
        </InputGroupAddon>
        <slot />
        <InputGroupAddon v-if="addonPosition === 'right'" class="labeled-addon labeled-addon--unit">
            {{ label }}
        </InputGroupAddon>
    </InputGroup>
</template>

<style scoped>
/* Material preset 會提供基礎的 InputGroupAddon 樣式，
   此處只做尺寸與字型微調 */
.labeled-addon {
    font-weight: 600;
}

.labeled-addon--xs {
    font-size: 0.75rem;
}
.labeled-addon--sm {
    font-size: 0.875rem;
}
.labeled-addon--base {
    font-size: 1rem;
}

/* 單位標籤（右側）字型略小 */
.labeled-addon--unit {
    font-size: 0.8125rem;
}
</style>
