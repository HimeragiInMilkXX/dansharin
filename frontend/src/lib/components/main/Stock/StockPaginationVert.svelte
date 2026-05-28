<script lang="ts" generics="T">

    import type { Stock } from "$lib/types/types";
    import axios from "axios";
    import { onMount } from "svelte";
    import StockCard from "./StockCard.svelte";
    import * as Pagination from "$lib/components/ui/pagination/index.js";
    import StockCardHort from "./StockCardHort.svelte";

    let viewingStocks: Stock[];
    let viewingStocksAvgRating: number[];
    let availablePages: number;
    let totalStocks: number;

    export let noPage: boolean = false;

    export let itemPerPage: number = 4;
    export let navigateTo: string;

    export let url: string;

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

                console.log( viewingStocks)
                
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

    <div class="w-full flex flex-col items-center gap-2 h-full">

        <div class="gap-4 flex flex-col w-full grow">
            {#each viewingStocks as stock, index (stock.id)}
                <StockCardHort {stock} avgRating={viewingStocksAvgRating[index]} url={`${navigateTo}/${stock.id}`} extraClass="w-full bg-white"/>
            {/each}
        </div>

        {#if availablePages > 1 && !noPage}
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