<script lang="ts">

    import { Button } from "$lib/components/ui/button";

    import type { Stock } from "$lib/types/types";
    import axios from "axios";
    import RecommendStock from "./RecommendStock.svelte";

    export let stock: Stock;
    let recommendedUserStocks: Stock[];

    $: if( stock ) getRecommended();

    const getRecommended = () => axios.get( `http://localhost:8080/api/stock/get/${stock.user.id}/1/4` )
        .then( res => recommendedUserStocks = res.data.data.stocks.requestedStocks )
        .catch( err => console.log( err ) );

</script>

<div class="bg-secondary-300 rounded-2xl p-6 flex flex-col gap-3 h-full shadow">

    <h2 class="text-2xl font-bold"> Other products from <a href="/user/{stock.user.id}" class="underline text-accent-600!">{stock.user.username}</a></h2>

    <div class="w-full grow grid gap-2 bg-secondary-100 p-6 box-border rounded-2xl shadow-inner" style="grid-template-rows: repeat(4, minmax( 50px, 25% ) );">

        {#each recommendedUserStocks as recStock, i }

            <RecommendStock stock={recStock} extraClass="bg-white"/>

        {/each}

    </div>

    <a href="/user/{stock?.user.id}"><Button class="bg-accent-400 w-full text-center text-text-900! hover:bg-accent-500 rounded-md shadow"> More </Button></a>

</div>