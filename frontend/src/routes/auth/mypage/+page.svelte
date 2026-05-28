<script lang="ts">

    import { goto } from "$app/navigation";
    import Grid from "$lib/components/layout/Grid.svelte";
    import OrderItem from "$lib/components/main/User/OrderItem.svelte";
    import type { Order, User } from "$lib/types/types";
    import { splitDate } from "$lib/utils";
    import axios from "axios";
    import { onMount } from "svelte";
    import { Button } from "$lib/components/ui/button";
    import { sellerStore } from "$lib/stores/seller";
    import { Label } from "$lib/components/ui/label";
    import Input from "$lib/components/ui/input/input.svelte";
    import DisplayInput from "$lib/components/main/DisplayInput.svelte";

    let orders: Order[];
    let userData: User

    let username;
    let email;

    onMount( () => {

        axios.get( "http://localhost:8080/api/orders/user/getAll", { headers: { satoken: localStorage.getItem('saToken') } } )
            .then( res => {

                orders = res.data.data.orders;

                console.log( orders )

            })
            .catch( ( err ) => {

                console.log( err.response.message );
                goto('/auth/login');

            } )

        axios.get( "http://localhost:8080/api/auth/me", { headers: { satoken: localStorage.getItem('saToken') } } )
            .then( res => {

                userData = res.data.data;

            })
            .catch( ( err ) => {

                console.log( err.response.message );
                goto('/auth/login');

            } )

    })

</script>

<!-- <section class="bg-pink-200 p-10 rounded-3xl" style="width: calc( 100% - var(--spacing) * 15 );">

    <div class="flex gap-5 justify-between">
        <div class="flex flex-col gap-5">
            {#each orders as order }
                {#if !order.completed}
                    <OrderItem {order}/>
                {/if}
            {/each}
        </div>
        <div class="flex flex-col gap-5">
            {#each orders as order }
                {#if order.completed}
                    <OrderItem {order}/>
                {/if}
            {/each}
        </div>
    </div>

</section> -->

<main class="grid w-full pt-24 pb-8 gridContainer gap-4 h-full box-border" style="width: calc( 100% - var(--spacing) * 15 );">

    
    <Grid extraClass="bg-container-400 py-6 px-6 flex flex-col gap-4 overflow-hidden shadow" style="grid-area: ongoing">
        
        <h2 class="text-3xl font-bold"> Ongoing Orders </h2>
        
        <div class="flex flex-col gap-5 overflow-scroll bg-container-300 box-border p-4 rounded-2xl shadow-inner grow">
            {#each orders as order }
            {#if !order.completed}
            <OrderItem {order} extraClass="bg-white shadow-inner"/>
            {/if}
            {/each}
        </div>
        
    </Grid>
    
    <Grid extraClass="bg-secondary-200 py-6 px-6 flex flex-col gap-4 overflow-hidden shadow" style="grid-area: completed">
        
        <h2 class="text-3xl font-bold"> Completed Orders </h2>
        
        <div class="flex flex-col gap-5 overflow-scroll bg-secondary-100 box-border p-4 rounded-2xl shadow-inner grow">
            {#each orders as order }
            {#if order.completed}
            <OrderItem {order} extraClass="bg-white shadow-inner"/>
            {/if}
            {/each}
        </div>
        
    </Grid>
    
    <Grid extraClass="bg-background-300 py-6 px-6 pb-12 flex flex-col gap-3 shadow" style="grid-area: userInfo">

        <div class="flex text-1xl items-center gap-2">

            <p> Member Id: {userData?.userId}</p>
            <div class="w-7 h-0.5 bg-text-900 inline-block"></div>
            <p> Member since { splitDate(userData?.createdAt)[0] } </p>
            {#if $sellerStore.isSeller}
                <div class="w-7 h-0.5 bg-text-900 inline-block"></div>
                <a href="/seller/mypage" class="underline text-accent-600!"> Verified Seller </a>
            {/if}

        </div>

        <div class="flex justify-between gap-2">

            <Button variant="secondary" class="grow bg-background-50"> Reset Account </Button>
            <Button variant="secondary" class="grow bg-background-50"> Unregister as seller</Button>
            <Button variant="secondary" class="grow bg-background-50"> Request Data </Button>
            <Button variant="secondary" class="grow bg-background-50"> Delete Account </Button>

        </div>

    </Grid>

    <Grid extraClass="bg-container-300 py-6 px-6 pb-12 flex flex-col gap-3 shadow" style="grid-area: accountInfo">

        <div class="flex gap-4">
            <div class="flex gap-2 w-full">
                <Label> Username </Label>
                <DisplayInput type="text" placeholder="Enter your Username" bind:this={username} defaultValue={userData?.username} disabled={false}></DisplayInput>
            </div>
            <div class="flex gap-2 w-full">
                <Label> Email </Label>
                <DisplayInput type="email" placeholder="Enter your Email" bind:this={email} defaultValue={userData?.email} disabled={false}></DisplayInput>
            </div>
        </div>

        <div class="flex gap-4 justify-between items-center">

            <p class="text-accent-500! font-medium"> ＊ You will have to wait 7 days before you can edit your information again </p>

            <div class="flex justify-between gap-4">

                <Button variant="secondary" class="grow p-0 h-fit bg-transparent shadow-none"> Change Password </Button>
                <Button variant="secondary" class="grow p-0 h-fit bg-transparent shadow-none" onclick={ () => {

                    console.log( username.getValue(), email.getValue() )

                }}> Save Information </Button>

            </div>

        </div>

    </Grid>
    

</main>

<style scoped>

    .gridContainer {

        grid-template-columns: 3fr 1fr 4fr;
        grid-template-rows: 1fr 0.10fr;

        grid-template-areas:
            "ongoing ongoing completed"
            "userInfo accountInfo accountInfo"

    }

</style>


