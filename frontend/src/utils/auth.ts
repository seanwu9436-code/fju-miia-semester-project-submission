/**
 * Authentication and Session Utility using Cookies
 * Encapsulates session token and user roles to avoid direct localStorage calls.
 */

// Helper to set a cookie with a specific path
const setSessionCookie = (name: string, value: string): void => {
    document.cookie = `${name}=${encodeURIComponent(value)}; path=/; SameSite=Strict`;
};

// Helper to get a cookie value
const getCookie = (name: string): string | null => {
    const nameEQ = name + '=';
    const ca = document.cookie.split(';');
    for (let i = 0; i < ca.length; i++) {
        let c = ca[i];
        while (c.charAt(0) === ' ') {
            c = c.substring(1, c.length);
        }
        if (c.indexOf(nameEQ) === 0) {
            return decodeURIComponent(c.substring(nameEQ.length, c.length));
        }
    }
    return null;
};

// Helper to delete a cookie
const eraseCookie = (name: string): void => {
    document.cookie = `${name}=; Path=/; Expires=Thu, 01 Jan 1970 00:00:01 GMT; SameSite=Strict`;
};

export const authService = {
    setToken(token: string): void {
        setSessionCookie('token', token);
    },
    getToken(): string | null {
        return getCookie('token');
    },
    removeToken(): void {
        eraseCookie('token');
    },
    setUsername(username: string): void {
        setSessionCookie('username', username);
    },
    getUsername(): string | null {
        return getCookie('username');
    },
    removeUsername(): void {
        eraseCookie('username');
    },
    setRoleId(roleId: string): void {
        setSessionCookie('roleId', roleId);
    },
    getRoleId(): string | null {
        return getCookie('roleId');
    },
    removeRoleId(): void {
        eraseCookie('roleId');
    },
    setFirstName(firstName: string): void {
        setSessionCookie('firstName', firstName);
    },
    getFirstName(): string | null {
        return getCookie('firstName');
    },
    removeFirstName(): void {
        eraseCookie('firstName');
    },
    setCaseId(caseId: string): void {
        setSessionCookie('caseId', caseId);
    },
    getCaseId(): string | null {
        return getCookie('caseId');
    },
    removeCaseId(): void {
        eraseCookie('caseId');
    },
    setLastName(lastName: string): void {
        setSessionCookie('lastName', lastName);
    },
    getLastName(): string | null {
        return getCookie('lastName');
    },
    removeLastName(): void {
        eraseCookie('lastName');
    },
    isAuthenticated(): boolean {
        return !!this.getToken();
    },
    clearSession(): void {
        this.removeToken();
        this.removeUsername();
        this.removeRoleId();
        this.removeFirstName();
        this.removeLastName();
        this.removeCaseId();
    },
};
