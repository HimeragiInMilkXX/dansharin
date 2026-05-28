import axios from "axios";
import { writable } from "svelte/store";

function createAuthStore() {

    const { subscribe, set } = writable<boolean>(false);

    return {

        subscribe,

        checkLoggedIn: () => {

            axios.get( 'http://localhost:8080/api/auth/me', { headers: { satoken: localStorage.getItem('saToken') } } )
                .then( ( res ) => set(true) )
                .catch( ( err ) => console.log( err ) )

        },
        
        login: () => { set(true) },
        logout: () => { set(false) },

    }

}

export const authStore = createAuthStore();