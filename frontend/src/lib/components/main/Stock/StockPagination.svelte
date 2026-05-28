<script lang="ts" generics="T">

    import type { Stock } from "$lib/types/types";
    import axios from "axios";
    import { onMount } from "svelte";
    import StockCard from "./StockCard.svelte";
    import * as Pagination from "$lib/components/ui/pagination/index.js";
    import { Button } from "$lib/components/ui/button";
    import { ChevronLeft } from "lucide-svelte";
    import ChevronRight from "@lucide/svelte/icons/chevron-right";
    import { clampLoop } from "$lib/utils";

    let viewingStocks: Stock[];
    let viewingStocksAvgRating: number[];
    let availablePages: number;
    let totalStocks: number;

    export let itemPerPage: number = 4;
    export let navigateTo: string;

    export let url: string;
    export let useArrows: boolean = false;

    let currentPage: number = 1;

    $: updatePageItems( currentPage );

    async function getPage( page: number ): Promise<T> {
        
        return await axios.get( `${url}/${page}/${itemPerPage}` );

    }

    onMount( () => {

        getPage( currentPage )
            .then( res => {
                
                const data = res.data.data.stocks;
                viewingStocks = data.requestedStocks;
                availablePages = data.totalPages;
                totalStocks = data.totalStocks;
                viewingStocksAvgRating = res.data.data.avgRatings;

            } );

    })

    function updatePageItems( page: number ) {

        getPage( page )
            .then( res => {

                const data = res.data.data.stocks;
                viewingStocks = data.requestedStocks;
                viewingStocksAvgRating = res.data.data.avgRatings;

            })

    }

</script>

{#if totalStocks > 0}

    <div class="w-full flex flex-col items-center gap-4 relative">

        <div class="w-full grid gap-4" style="grid-template-columns: repeat( 4, 1fr );">
            {#each viewingStocks as stock, index (stock.id)}
                <StockCard {stock} avgRating={viewingStocksAvgRating[index]} url={`${navigateTo}/${stock.id}`}/>
            {/each}
        </div>

        <div class="absolute w-full top-1/2 -translate-Y-1/2 flex justify-between">
        
            <Button onclick={ () => currentPage = clampLoop( currentPage - 1, 1, availablePages ) } class="relative -left-2 p-0 rounded-full aspect-square bg-secondary-500 hover:bg-secondary-600" variant="secondary"> <ChevronLeft size={24} class="stroke-text-50! relative right-[0.05rem]" strokeWidth={3}/> </Button>
            <Button onclick={ () => currentPage = clampLoop( currentPage + 1, 1, availablePages ) } class="relative -right-2 p-0 rounded-full aspect-square bg-secondary-500 hover:bg-secondary-600" variant="secondary"> <ChevronRight size={24} class="stroke-text-50! left-[0.05rem]" strokeWidth={3}/> </Button>

        </div>

        {#if availablePages > 1 && !useArrows }
            <Pagination.Root count={totalStocks} perPage={4} bind:page={currentPage}>
            {#snippet children({ pages, currentPage })}
            <Pagination.Content>
            <Pagination.Item>
                <Pagination.PrevButton />
            </Pagination.Item>
            {#each pages as page (page.key)}
                {#if page.type === "ellipsis"}
                <Pagination.Item>
                <Pagination.Ellipsis />
                </Pagination.Item>
                {:else}
                <Pagination.Item>
                <Pagination.Link {page} isActive={currentPage === page.value}>
                {page.value}
                </Pagination.Link>
                </Pagination.Item>
                {/if}
            {/each}
            <Pagination.Item>
                <Pagination.NextButton />
            </Pagination.Item>
            </Pagination.Content>
            {/snippet}
            </Pagination.Root>
        {/if}

    </div>

{:else}
    <p class="text-2xl"> You aren't selling anything </p>
{/if}