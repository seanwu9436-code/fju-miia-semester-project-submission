<script setup lang="ts">
import Button from 'primevue/button';
import Card from 'primevue/card';
import Dialog from 'primevue/dialog';
import Fluid from 'primevue/fluid';
import InputGroup from 'primevue/inputgroup';
import InputGroupAddon from 'primevue/inputgroupaddon';
import InputText from 'primevue/inputtext';
import Password from 'primevue/password';
import Select from 'primevue/select';
import { computed, onMounted, reactive, ref, watch } from 'vue';
import { useI18n } from 'vue-i18n';
import { taiwanCities, taiwanDistricts } from '../../data/taiwanLocations';
import { authService } from '../../utils/auth';
import request from '../../utils/request';

const { t } = useI18n();

const isPatient = computed(() => authService.getRoleId() === 'patient');

const profile = reactive({
    username: '',
    roleId: '',
    firstName: '',
    lastName: '',
    surname: '',
    city: '',
    district: '',
});

const editForm = reactive({
    firstName: '',
    lastName: '',
    surname: '',
    city: '',
    district: '',
});

const pwdForm = reactive({
    newPwd: '',
    confirmPwd: '',
});

const isEditOpen = ref(false);
const isPwdOpen = ref(false);

const districtOptions = computed(() => {
    if (editForm.city && taiwanDistricts[editForm.city]) {
        return taiwanDistricts[editForm.city];
    }
    return [];
});

watch(
    () => editForm.city,
    (newCity) => {
        if (!newCity || !taiwanDistricts[newCity]?.includes(editForm.district)) {
            editForm.district = '';
        }
    },
);

onMounted(async () => {
    const username = authService.getUsername() || '';
    const role = authService.getRoleId() || '';
    profile.username = username;
    profile.roleId = role;

    try {
        const data = (await request.post('/servlet/api/getCurrentUser', {
            username,
            role,
        })) as Record<string, unknown>;

        profile.firstName = String(data.first_name || '');
        if (isPatient.value) {
            profile.lastName = String(data.last_name || '');
            profile.city = String(data.city || '');
            profile.district = String(data.district || '');
        } else {
            profile.surname = String(data.surname || '');
        }
    } catch (error) {
        console.error('Failed to load profile:', error);
    }
});

const openEditProfile = (): void => {
    editForm.firstName = profile.firstName;
    editForm.lastName = profile.lastName;
    editForm.surname = profile.surname;
    editForm.city = profile.city;
    editForm.district = profile.district;
    isEditOpen.value = true;
};

const saveProfile = async (): Promise<void> => {
    try {
        const payload: Record<string, string> = {
            username: profile.username,
            role: profile.roleId,
            first_name: editForm.firstName,
            last_name: editForm.lastName,
            surname: editForm.surname,
            city: editForm.city,
            district: editForm.district,
            password: '',
        };

        const result = (await request.post('/servlet/api/updateProfile', payload)) as Record<
            string,
            unknown
        >;

        if (result.ISOK === false || result.ISOK === 'false') {
            throw new Error(String(result.message || t('update_failed')));
        }

        profile.firstName = editForm.firstName;
        profile.lastName = editForm.lastName;
        profile.surname = editForm.surname;
        profile.city = editForm.city;
        profile.district = editForm.district;
        isEditOpen.value = false;
        alert(t('profile_saved'));
    } catch (error: unknown) {
        const errMsg = error instanceof Error ? error.message : String(error);
        alert(t('save_failed') + '：' + errMsg);
    }
};

// 密碼強度規則需與後端 isStrongPassword 一致：至少 8 碼且含字母與數字
const isStrongPassword = (pwd: string): boolean => {
    return pwd.length >= 8 && /[A-Za-z]/.test(pwd) && /\d/.test(pwd);
};

const savePassword = async (): Promise<void> => {
    if (!pwdForm.newPwd) {
        alert(t('input_pwd_prompt'));
        return;
    }
    if (pwdForm.newPwd !== pwdForm.confirmPwd) {
        alert(t('pwd_mismatch_err'));
        return;
    }
    if (!isStrongPassword(pwdForm.newPwd)) {
        alert(t('pwd_weak_err'));
        return;
    }

    try {
        const payload: Record<string, string> = {
            username: profile.username,
            role: profile.roleId,
            first_name: '',
            last_name: '',
            surname: '',
            city: '',
            district: '',
            password: pwdForm.newPwd,
        };

        const result = (await request.post('/servlet/api/updateProfile', payload)) as Record<
            string,
            unknown
        >;

        if (result.ISOK === false || result.ISOK === 'false') {
            throw new Error(String(result.message || t('update_failed')));
        }

        pwdForm.newPwd = '';
        pwdForm.confirmPwd = '';
        isPwdOpen.value = false;
        alert(t('profile_saved'));
    } catch (error: unknown) {
        const errMsg = error instanceof Error ? error.message : String(error);
        alert(t('save_failed') + '：' + errMsg);
    }
};
</script>

<template>
    <div class="p-2 md:p-4">
        <Fluid>
            <Card class="border-none shadow-md overflow-hidden">
                <template #content>
                    <h2 class="text-2xl font-bold mb-4 text-green-700 px-2">
                        {{ t('profile_title') }}
                    </h2>

                    <div class="grid p-2">
                        <div class="col-12">
                            <InputGroup>
                                <InputGroupAddon class="bg-gray-100 min-w-8rem font-bold">
                                    {{ t('username_lbl') }}
                                </InputGroupAddon>
                                <InputText :value="profile.username" disabled />
                            </InputGroup>
                        </div>

                        <div class="col-12 md:col-6">
                            <InputGroup>
                                <InputGroupAddon class="bg-gray-100 min-w-8rem font-bold">
                                    {{ t('last_name') }}
                                </InputGroupAddon>
                                <InputText
                                    :value="isPatient ? profile.lastName : profile.surname"
                                    disabled
                                />
                            </InputGroup>
                        </div>

                        <div class="col-12 md:col-6">
                            <InputGroup>
                                <InputGroupAddon class="bg-gray-100 min-w-8rem font-bold">
                                    {{ t('first_name') }}
                                </InputGroupAddon>
                                <InputText :value="profile.firstName" disabled />
                            </InputGroup>
                        </div>

                        <template v-if="isPatient">
                            <div class="col-12 md:col-6">
                                <InputGroup>
                                    <InputGroupAddon class="bg-gray-100 min-w-8rem font-bold">
                                        {{ t('city') }}
                                    </InputGroupAddon>
                                    <InputText :value="profile.city" disabled />
                                </InputGroup>
                            </div>

                            <div class="col-12 md:col-6">
                                <InputGroup>
                                    <InputGroupAddon class="bg-gray-100 min-w-8rem font-bold">
                                        {{ t('district') }}
                                    </InputGroupAddon>
                                    <InputText :value="profile.district" disabled />
                                </InputGroup>
                            </div>
                        </template>
                    </div>
                </template>

                <template #footer>
                    <div
                        class="flex justify-content-end gap-2 p-3 bg-gray-50 border-top-1 border-100"
                    >
                        <Button
                            :label="t('edit_profile')"
                            icon="pi pi-user-edit"
                            severity="info"
                            @click="openEditProfile"
                        />
                        <Button
                            :label="t('change_pwd_title')"
                            icon="pi pi-lock"
                            severity="warning"
                            @click="isPwdOpen = true"
                        />
                    </div>
                </template>
            </Card>

            <Dialog
                v-model:visible="isEditOpen"
                modal
                :header="t('edit_profile')"
                :style="{ width: '90vw', maxWidth: '500px' }"
            >
                <div class="grid p-fluid mt-2">
                    <div class="col-12">
                        <InputGroup>
                            <InputGroupAddon class="bg-gray-100 min-w-8rem font-bold">
                                {{ t('username_lbl') }}
                            </InputGroupAddon>
                            <InputText :value="profile.username" disabled />
                        </InputGroup>
                    </div>

                    <div class="col-12">
                        <hr class="my-2 border-gray-200" />
                    </div>

                    <div class="col-12 md:col-6">
                        <label class="block mb-1 font-bold text-700">{{ t('last_name') }}</label>
                        <InputText
                            v-model="editForm.lastName"
                            v-if="isPatient"
                            :placeholder="t('last_name')"
                            fluid
                        />
                        <InputText
                            v-model="editForm.surname"
                            v-else
                            :placeholder="t('last_name')"
                            fluid
                        />
                    </div>

                    <div class="col-12 md:col-6">
                        <label class="block mb-1 font-bold text-700">{{ t('first_name') }}</label>
                        <InputText
                            v-model="editForm.firstName"
                            :placeholder="t('first_name')"
                            fluid
                        />
                    </div>

                    <template v-if="isPatient">
                        <div class="col-12">
                            <hr class="my-2 border-gray-200" />
                        </div>

                        <div class="col-12 md:col-6">
                            <label class="block mb-1 font-bold text-700">{{ t('city') }}</label>
                            <Select
                                v-model="editForm.city"
                                :options="taiwanCities"
                                :placeholder="t('city')"
                                fluid
                            />
                        </div>

                        <div class="col-12 md:col-6">
                            <label class="block mb-1 font-bold text-700">
                                {{ t('district') }}
                            </label>
                            <Select
                                v-model="editForm.district"
                                :options="districtOptions"
                                :placeholder="t('district')"
                                :disabled="!editForm.city"
                                fluid
                            />
                        </div>
                    </template>
                </div>

                <template #footer>
                    <Button
                        :label="t('close')"
                        icon="pi pi-times"
                        severity="secondary"
                        text
                        @click="isEditOpen = false"
                    />
                    <Button
                        :label="t('save')"
                        icon="pi pi-check"
                        severity="success"
                        @click="saveProfile"
                    />
                </template>
            </Dialog>

            <Dialog
                v-model:visible="isPwdOpen"
                modal
                :header="t('change_pwd_title')"
                :style="{ width: '90vw', maxWidth: '400px' }"
            >
                <div class="grid p-fluid mt-2">
                    <div class="col-12">
                        <label class="block mb-1 font-bold text-700">
                            {{ t('new_password') }}
                        </label>
                        <Password v-model="pwdForm.newPwd" :feedback="false" toggleMask fluid />
                    </div>

                    <div class="col-12">
                        <label class="block mb-1 font-bold text-700">
                            {{ t('confirm_password') }}
                        </label>
                        <Password v-model="pwdForm.confirmPwd" :feedback="false" toggleMask fluid />
                    </div>
                </div>

                <template #footer>
                    <Button
                        :label="t('close')"
                        icon="pi pi-times"
                        severity="secondary"
                        text
                        @click="isPwdOpen = false"
                    />
                    <Button
                        :label="t('save')"
                        icon="pi pi-check"
                        severity="success"
                        @click="savePassword"
                    />
                </template>
            </Dialog>
        </Fluid>
    </div>
</template>

<style scoped>
:deep(.p-inputgroupaddon) {
    font-size: clamp(0.65rem, 2vw, 0.85rem);
    white-space: nowrap;
}
:deep(.p-inputtext) {
    font-size: clamp(0.7rem, 2vw, 0.9rem);
}
:deep(.p-button) {
    font-size: clamp(0.7rem, 2vw, 0.9rem);
}
</style>
