<script lang="ts">

    import type { Rating, Stock } from '$lib/types/types.js';
    import axios from 'axios';
    import { page } from '$app/stores';
    import { onMount } from 'svelte';
    import { goto } from '$app/navigation';
    import CenterLayout from '$lib/components/layout/CenterLayout.svelte';
    import EditStockForm from '$lib/components/main/Forms/EditStockForm.svelte';

    let stock: Stock;
    
    async function getStockData( id: number ) {

        const user = await axios.get( 'http://localhost:8080/api/auth/me', { headers: { satoken: localStorage.getItem('saToken') } } )

        axios.get( `http://localhost:8080/api/stock/get/${id}` )
            .then( ( res ) => {

                stock = res.data.data.stock;

                if( user.data.data.userId != stock.user.id ) goto("/seller/mypage")

            } )
        .catch( ( err ) => goto("/") )

    }

    onMount( () => {

        getStockData( $page.params.id )
            .catch( err => goto( "/" ) )

    } )

</script>

<CenterLayout>

    {#if stock}
        <EditStockForm {stock}/>
    {/if}

</CenterLayout>