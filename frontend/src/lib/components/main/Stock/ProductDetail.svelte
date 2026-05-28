<script lang="ts">

    import type { Stock } from "$lib/types/types";
    import * as Carousel from "$lib/components/ui/carousel/index.js";
    import type { CarouselAPI } from "$lib/components/ui/carousel/context";
    import Stars from "../Rating/Stars.svelte";
    import Autoplay from "embla-carousel-autoplay";
    import { splitDate } from "$lib/utils";
    import BuyCard from "./BuyCard.svelte";
    import * as Dialog from "$lib/components/ui/dialog/index.js";

    export let stock: Stock;
    export let rating: number;

    let carouselAPI: CarouselAPI | undefined;

    let allowDrag: boolean;

    $: if( stock ) allowDrag = stock.images.length > 1;

</script>

{#key allowDrag}
<Carousel.Root class="w-full rounded-tl-2xl rounded-tr-2xl overflow-hidden" setApi={ (emblaApi) => carouselAPI = emblaApi } opts={{loop: true, watchDrag: allowDrag }} plugins={[Autoplay({delay: 5000})]}>
    <Carousel.Content>
        {#each stock?.images as image}
        <Carousel.Item class="ps-0!">
            <!-- <div class="h-84 w-full bg-center bg-cover bg-no-repeat" style="background-image: url({image})" >
            </div> -->
            <Dialog.Root>
                <Dialog.Trigger class="h-84 w-full bg-center bg-cover bg-no-repeat" style="background-image: url({image})"></Dialog.Trigger>
                <Dialog.Content class="">
                    <img src={image} alt="">
                </Dialog.Content>
            </Dialog.Root>
        </Carousel.Item>
        {/each}
    </Carousel.Content>
</Carousel.Root>
{/key}

<div class="flex gap-6 p-6 ">
    <div class="flex flex-col gap-3 text-text-200! grow">
    
        <h2 class="text-3xl font-bold text-text-50!"> {stock?.name} </h2>
    
        <div class="flex items-center gap-12 relative text-text-50! pb-3">
            <p class="text-2xl text-text-50!"> ${stock?.price} </p>
            <p class="flex items-center relative top-0.5 gap-1 text-text-200!"><span class="relative flex items-center gap-12 text-text-50! text-xl" style="bottom: 0.05rem">
    
                {#if rating <= 0 } <span class="text-text-200!">This stock hasn't been rated yet</span>
                {:else} {rating}
                {/if}
    
            </span> <Stars {rating} starSize={30} strokeWidth={1} classes="relative bottom-[1.5px]"/></p>
        </div>
    
        <div class="flex flex-col py-5 border-t-1 border-b-1 border-secondary-400 gap-3">
    
            <h2 class="text-2xl text-text-50! font-medium"> Details </h2>
            <div class="grid grid-cols-2 grid-rows-2 w-full gap-2">
    
                <div class="flex flex-col gap-0">
    
                    <h3 class="text-text-300!"> Seller </h3>
                    <a href="/user/{stock?.user.id}" class="text-text-200!"> {stock?.user.username} </a>
    
                </div>
    
                <div class="flex flex-col gap-0">
    
                    <h3 class="text-text-300!"> Category </h3>
                    <a href="/stock/search/{stock?.category === "MISC" ? "MISCELLANEOUS" : stock?.category}" class="underline text-text-200!">{stock?.category === "MISC" ? "MISCELLANEOUS" : stock?.category}</a>
    
                </div>
    
                <div class="flex flex-col gap-0">
    
                    <h3 class="text-text-300!"> Posted </h3>
                    <p class="text-text-200!" > {splitDate(stock?.createdAt)[0]} at {splitDate(stock?.createdAt)[1]} </p>
    
                </div>
    
                <div class="flex flex-col gap-0">
    
                    <h3 class="text-text-300!"> Updated </h3>
                    {#if stock?.createdAt != stock?.updatedAt }
                        <p class="text-text-200!" > {splitDate(stock?.updatedAt)[0]} at {splitDate(stock?.updatedAt)[1]} </p>
                        {:else}
                        <p class="text-text-200!" > - </p>
                    {/if}
    
                </div>
    
            </div>
    
        </div>
    
        <div class="flex flex-col gap-3">
    
            <h2 class="text-2xl text-text-50! font-medium"> Description </h2>
            <p class="text-text-100!"> {stock?.description} </p>
    
        </div>
    
    </div>

    <BuyCard extraClass="bg-secondary-50" {stock}/>

</div>
