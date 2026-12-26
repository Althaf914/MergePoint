import { defineStore } from "pinia";
import { ref, computed} from 'vue';
import axios from 'axios';

import { registerUser, loginUser, getCurrentUser } from "../services/authService";

import type { User, RegisterRequest, LoginRequest } from "../types/auth";

export const useAuthStore= defineStore('auth', () => {

    const user= ref<User | null>(null);
    const accessToken= ref(
        sessionStorage.getItem('accessToken') || ''
    );

    const isAuthenticated= computed(() => {
        return Boolean(accessToken.value);
    })

    async function register(data: RegisterRequest){
        await registerUser(data);
    }

    async function login(data: LoginRequest){
        
        const response= await loginUser(data);

        user.value= response.user;
        accessToken.value= response.accessToken;

        sessionStorage.setItem('accessToken', response.accessToken);
    }

    async function loadCurrentUser() {
        
        if(!accessToken.value){
            return
        }

        const token= accessToken.value;

        try{
            const currentUser= await getCurrentUser(token);

            if(accessToken.value === token){
                user.value= currentUser;
            }
        }catch(error){

            if(axios.isAxiosError(error) && error.response?.status===401 && accessToken.value === token){
                logout();
            }
            throw error;
        }
    }

    function logout(){

        user.value= null;
        accessToken.value= '';

        sessionStorage.removeItem('accessToken')
    }

    return {
        user,
        accessToken,
        isAuthenticated,
        register,
        login,
        loadCurrentUser,
        logout
    }
});