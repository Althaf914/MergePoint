import { reactive } from 'vue';

export function useAuthForm(){

    const form= reactive({
        name: '',
        email: '',
        password: ''
    });

    const errors= reactive({
        name: '',
        email: '',
        password: ''
    });

    function resetForm(){
        form.name= '';
        form.email= '';
        form.password= '';

        errors.name= '';
        errors.email= '';
        errors.password= '';
    }

    function validateForm(isRegister: boolean): boolean{

    errors.name= ''
    errors.email= ''
    errors.password= ''

    if(isRegister && !form.name.trim()){
        errors.name = 'Name is required'
    }

    if(!form.email.trim()){
        errors.email= 'Email is required'
    }else if(!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)){
        errors.email= 'Enter a valid email'
    }

    if(!form.password.trim()){
        errors.password= 'Password is required'
    }

    return !errors.name
        && !errors.email
        && !errors.password
}

    return {
        form,
        errors,
        resetForm,
        validateForm
    }
}