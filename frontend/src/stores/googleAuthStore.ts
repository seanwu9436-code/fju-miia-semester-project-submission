import { defineStore } from 'pinia';
import { ref } from 'vue';

export const useGoogleAuthStore = defineStore('googleAuth', () => {
    const pendingToken = ref('');
    const firstName = ref('');
    const lastName = ref('');

    function setPending(token: string, first: string, last: string) {
        pendingToken.value = token;
        firstName.value = first;
        lastName.value = last;
    }

    function clear() {
        pendingToken.value = '';
        firstName.value = '';
        lastName.value = '';
    }

    function hasPending() {
        return pendingToken.value !== '';
    }

    return { pendingToken, firstName, lastName, setPending, clear, hasPending };
});
