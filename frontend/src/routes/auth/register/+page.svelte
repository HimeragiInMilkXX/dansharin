<script lang="ts">

    import CenterLayout from "$lib/components/layout/CenterLayout.svelte";
    import RegisterForm from "$lib/components/main/Forms/RegisterForm.svelte";
    import axios from "axios";
    import { onMount } from "svelte";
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

    <RegisterForm/>

</CenterLayout>