<script lang="ts">

    import type { Stock } from '$lib/types/types.js';
    import axios from 'axios';
    import { page } from '$app/stores';
    import Grid from '$lib/components/layout/Grid.svelte';
    import ProductDetail from '$lib/components/main/Stock/ProductDetail.svelte';
    import RatingList from '$lib/components/main/Rating/RatingList.svelte';
  import UserRecommend from '$lib/components/main/Stock/UserRecommend.svelte';
  import CategoryRecommend from '$lib/components/main/Stock/CategoryRecommend.svelte';
  import { Button } from '$lib/components/ui/button';

    let stock: Stock;
    let rating: number;

    $: getStockData( $page.data.id );
    
    function getStockData( id: number ) {

        console.log("sadsad")

        axios.get( `http://localhost:8080/api/stock/get/${id}` )
            .then( ( res ) => {

                stock = res.data.data.stock;
                rating = res.data.data.avgRating.toFixed(1);

            } )
        .catch( ( res ) => console.log( res ) )

    }


</script>

<main class="grid w-full pt-24 pb-8 gridContainer gap-6 h-full box-border" style="width: calc( 100% - var(--spacing) * 15 );">
    
    {#if stock}

    <Grid extraClass="bg-accent-600 flex flex-col gap-0 shadow" style="grid-area: product">

        <ProductDetail {stock} {rating}/>

    </Grid>

    <Grid extraClass="flex flex-col gap-6" style="grid-area: rating">

        <RatingList {stock}/>

    </Grid>
    
    <div class="grid w-full subgrid gap-6 h-full box-border" style="grid-area: extra">

        <Grid extraClass="flex flex-col gap-6">

            <div class="bg-accent-200 rounded-2xl p-6 flex flex-col gap-3 h-full shadow">

                <h2 class="text-2xl font-bold"> Actions </h2>

                <div class="flex flex-col gap-3 bg-accent-100 p-6 box-border rounded-2xl shadow-inner grow">

                    <div class="w-full flex flex-col gap-1.5">
                        <Button variant="secondary" class="w-full"> Report Scam </Button>
                        <p class=" text-text-300!" style="line-height: 1; font-size: 1rem;"> *If you find this product already multiple times on this website, or the product you received is completely not matching description and not allowed to have a reasonable refund, please report this product as a scam.  </p>
                    </div>

                    <div class="w-full flex flex-col gap-1.5">
                        <Button variant="secondary" class="w-full"> Report Inappropiate </Button>
                        <p class=" text-text-300!" style="line-height: 1; font-size: 1rem;"> *Inappropiate includes sexual, racist, inhumane, drugs, substances and relevant illegal consumables, etc, if you find any, please let us known as soon as possible </p>
                    </div>

                    <div class="w-full flex flex-col gap-1.5">
                        <Button variant="secondary" class="w-full"> Blacklist </Button>
                        <p class=" text-text-300!" style="line-height: 1; font-size: 1rem;"> *If you blacklist, not only this product, no product from the same user will be recommended/shown anymore </p>
                    </div>

                </div>

            </div>
        </Grid>

        <Grid extraClass="flex flex-col gap-6">
            <UserRecommend {stock}/>
        </Grid>

        <Grid extraClass="flex flex-col gap-6">
            <CategoryRecommend {stock}/>
        </Grid>
        
    </div>

    {/if}

</main>

<style scoped>

    .gridContainer {

        grid-template-columns: 1fr 1fr 1fr;
        grid-template-rows: 1fr 0.5fr;

        grid-template-areas:
            "product product rating"
            "extra extra extra"

    }

    .subgrid {

        grid-template-columns: 0.4fr 1fr 1fr;

    }

</style>



