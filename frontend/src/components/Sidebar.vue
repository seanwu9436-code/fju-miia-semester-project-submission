<script setup lang="ts">
import { ref } from 'vue';

const isExpanded = ref(false);

const toggleSidebar = () => {
    isExpanded.value = !isExpanded.value;
};
</script>

<template>
    <aside id="sidebar" :class="{ expand: isExpanded }">
        <div class="d-flex p-2">
            <button class="toggle-btn" type="button" @click="toggleSidebar">
                <i class="fa-solid fa-bars"></i>
            </button>
        </div>

        <ul class="sidebar-nav">
            <li class="sidebar-item">
                <a href="#" class="sidebar-link">
                    <i class="fa-regular fa-calendar"></i>
                    <span>排程維護</span>
                </a>
            </li>
            <li class="sidebar-item">
                <a href="/patients" class="sidebar-link">
                    <i class="fa-solid fa-user-gear"></i>
                    <span>排程執行狀況</span>
                </a>
            </li>
        </ul>
    </aside>
</template>

<style scoped>
#sidebar {
    width: 70px;
    min-width: 70px;
    height: calc(100vh - 60px);
    background-color: #0e2238;
    transition: all 0.25s ease-in-out;
    display: flex;
    flex-direction: column;
}
#sidebar.expand {
    width: 240px;
    min-width: 240px;
}
.toggle-btn {
    background: transparent;
    border: 0;
    padding: 1rem 1.5rem;
    color: #fff;
    cursor: pointer;
}
.sidebar-link {
    padding: 0.625rem 1.625rem;
    color: #fff;
    display: block;
    text-decoration: none;
    white-space: nowrap;
}
.sidebar-link i {
    font-size: 1.1rem;
    margin-right: 0.75rem;
}
.sidebar-link:hover {
    background: rgba(255, 255, 255, 0.1);
}
#sidebar:not(.expand) span {
    display: none;
}
</style>
