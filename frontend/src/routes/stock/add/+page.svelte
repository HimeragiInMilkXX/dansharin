<script lang="ts">

    import { goto } from "$app/navigation";
    import CenterLayout from "$lib/components/layout/CenterLayout.svelte";
    import AddStockForm from "$lib/components/main/Forms/AddStockForm.svelte";
    import axios from "axios";
    import { onMount } from "svelte";

    onMount( () => {

        axios.get( "http://localhost:8080/api/auth/me", { headers: { satoken: localStorage.getItem('saToken') } } )
            .catch( ( err ) => {

                console.log( err.response.message );
                goto('/auth/login');

            } )

    })

</script>

<CenterLayout>

    <AddStockForm/>

</CenterLayout>