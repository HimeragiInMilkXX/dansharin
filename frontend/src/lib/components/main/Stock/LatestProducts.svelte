<script lang="ts">

    import type { Stock } from "$lib/types/types";
    import * as Carousel from "$lib/components/ui/carousel/index.js";
    import Autoplay from "embla-carousel-autoplay";
    import StockCard from "./StockCard.svelte";

    import axios from "axios";

    let latestStocks: Stock[];
    let avgRatings: number[];

    axios.get( 'http://localhost:8080/api/stock/get/latest/10' )
        .then( ( res ) => {
            latestStocks = res.data.data.stocks;
            avgRatings = res.data.data.avgRatings;
        } );

</script>

<Carousel.Root
    opts={{
        align: "start",
        loop: true,
        
    }}
    plugins={[Autoplay({delay: 5000})]}
    class="w-full box-border"
>
    <Carousel.Content>
        {#each latestStocks as stock, index}
            <Carousel.Item class="md:basis-1/2 lg:basis-1/4">
                <div class="p-1">
                    <StockCard {stock} avgRating={avgRatings[index]}/>
                </div>
            </Carousel.Item>
        {/each}
    </Carousel.Content>

    <Carousel.Previous class="-left-3 bg-secondary-500 hover:bg-secondary-600 [&>svg]:stroke-text-50 [&>svg]:stroke-4 hover:opacity-70 border-none" aria-disabled="false"/>
    <Carousel.Next class="-right-3 bg-secondary-500 hover:bg-secondary-600 [&>svg]:stroke-text-50 [&>svg]:stroke-4 hover:opacity-70 border-none" aria-disabled="false"/>

</Carousel.Root>

<style>

</style>