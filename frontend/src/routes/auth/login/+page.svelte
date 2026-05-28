<script lang="ts">

    import axios from "axios";
    import { onMount } from "svelte";
    import CenterLayout from "$lib/components/layout/CenterLayout.svelte";
    import LoginForm from "$lib/components/main/Forms/LoginForm.svelte";
    import { authStore } from "$lib/stores/auth";

    onMount( () => {

        axios.post( 'http://localhost:8080/api/auth/logout', {}, { headers: { satoken: localStorage.getItem( "saToken" ) }})
            .then( res => {

                if( res.data.success ) {

                    localStorage.removeItem('saToken');
                    authStore.logout();

                }

            })

    } )

    

</script>

<CenterLayout>

    <LoginForm/>

</CenterLayout>