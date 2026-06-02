import { defineStore } from 'pinia';
import { ref } from 'vue';

export const useThemeStore = defineStore('theme', () => {
    const isDark = ref(false);

    const initTheme = (): void => {
        const savedTheme = localStorage.getItem('theme');
        const systemDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
        const shouldBeDark = savedTheme === 'dark' || (savedTheme !== 'light' && systemDark);
        setTheme(shouldBeDark);
    };

    const setTheme = (dark: boolean): void => {
        isDark.value = dark;
        // html.dark class 觸發 CSS 變數切換（style.css 與 PrimeVue Aura 均以此為準）
        document.documentElement.classList.toggle('dark', dark);
        localStorage.setItem('theme', dark ? 'dark' : 'light');
    };

    const toggleTheme = (): void => {
        setTheme(!isDark.value);
    };

    return { isDark, initTheme, setTheme, toggleTheme };
});
