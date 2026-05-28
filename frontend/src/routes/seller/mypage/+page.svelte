<script lang="ts">

    import { goto } from "$app/navigation";
    import OrderItem from "$lib/components/main/Seller/OrderItem.svelte";
    import type { Order, Seller, Stock, User } from "$lib/types/types";
    import axios from "axios";
    import { onMount } from "svelte";
    import StockPagination from "$lib/components/main/Stock/StockPagination.svelte";
    import Grid from "$lib/components/layout/Grid.svelte";
    import { splitDate } from "$lib/utils";
    import { Button } from "$lib/components/ui/button";
    import { sellerStore } from "$lib/stores/seller";

    let orders: Order[];
    let loginUrl: string;

    function getOwnedOrders() {

        axios.get( "http://localhost:8080/api/orders/seller/getAll", { headers: { satoken: localStorage.getItem('saToken') } } )
            .then( res => {

                orders = res.data.data.orders;

                console.log( orders )

            })
            .catch( ( err ) => {

                console.log( err.response.message );
                goto('/auth/login');

            } )

    }

    let sellerData: Seller;
    let userData: User;

    onMount( () => {

        sellerStore.checkIsSeller()

        getOwnedOrders();

        axios.get( "http://localhost:8080/api/payments/dashboard/getLink", { headers: { satoken: localStorage.getItem('saToken') } } )
            .then( res => loginUrl = res.data.data.link )
            .catch( err => console.log( err ) );


        axios.get( "http://localhost:8080/api/auth/me", { headers: { satoken: localStorage.getItem('saToken') } } )
            .then( res => {

                userData = res.data.data;

                axios.get( `http://localhost:8080/api/payments/sellers/get/${userData.userId}`, { headers: { satoken: localStorage.getItem('saToken') } } )
                    .then( res => sellerData = res.data.data.seller )
                    .catch( err => console.log( err ) );

            })
            .catch( ( err ) => {

                console.log( err.response.message );
                goto('/auth/login');

            } )

    })


</script>

<main class="grid w-full pt-24 pb-8 gridContainer gap-4 box-border" style="width: calc( 100% - var(--spacing) * 15 );">

    <Grid extraClass="bg-background-300 py-6 px-6 flex flex-col gap-3 shadow" style="grid-area: userInfo">

        <div class="flex text-1xl items-center gap-2 w-full justify-between">

            <div class="flex gap-2 items-center">
                <p> Seller Id: {sellerData?.id}</p>
                <div class="w-7 h-0.5 bg-text-900 inline-block"></div>
                <p> Connected Account Id: {sellerData?.stripeAccountId }</p>
                <div class="w-7 h-0.5 bg-text-900 inline-block"></div>
                <p> Member since { splitDate(sellerData?.user.createdAt)[0] } </p>
            </div>

            <Button variant="secondary" class="px-5 bg-background-50"><a href={loginUrl} target="_blank" class=""> DASHBOARD </a></Button>

        </div>

    </Grid>

    {#if sellerData}
        <Grid extraClass="bg-background-300 py-6 px-6 pb-12 flex flex-col gap-3 shadow" style="grid-area: products">

            <div class="flex flex-col w-full gap-4">

                <h2 class="text-3xl font-bold pl-1.5"> Manage Your Products </h2>
                <StockPagination url={`http://localhost:8080/api/stock/get/${sellerData?.user.id}`} navigateTo="/stock/edit" />

            </div>

        </Grid>
    {/if}

    <Grid extraClass="bg-container-400 py-6 px-6 flex flex-col gap-4 shadow min-h-120 max-h-190" style="grid-area: ongoing">
        
        <h2 class="text-3xl font-bold"> Ongoing Orders </h2>
        
        <div class="flex flex-col gap-5 overflow-scroll bg-container-300 box-border p-4 rounded-2xl shadow-inner grow">
            {#each orders as order }
                {#if !order.completed}
                    <OrderItem {order} on:rerender={() => getOwnedOrders()} extraClass="bg-white shadow-inner"/>
                {/if}
            {/each}
        </div>
        
    </Grid>
    
    <Grid extraClass="bg-secondary-200 py-6 px-6 flex flex-col gap-4 shadow min-h-120 max-h-190" style="grid-area: completed">
        
        <h2 class="text-3xl font-bold"> Completed Orders </h2>
        
        <div class="flex flex-col gap-5 overflow-scroll bg-secondary-100 box-border p-4 rounded-2xl shadow-inner grow">
            {#each orders as order }
                {#if order.completed}
                    <OrderItem {order} on:rerender={() => getOwnedOrders()} extraClass="bg-white shadow-inner"/>
                {/if}
            {/each}
        </div>
        
    </Grid>

</main>


<!-- <section class="bg-pink-200 p-10 rounded-3xl" style="width: calc( 100% - var(--spacing) * 15 );">



</section> -->

<style scoped>

    .gridContainer {

        grid-template-columns: 3fr 1fr 4fr;
        grid-template-rows: 0.1fr 1fr 1fr;

        grid-template-areas:
            "userInfo userInfo userInfo"
            "ongoing ongoing completed"
            "products products products"


    }

</style>