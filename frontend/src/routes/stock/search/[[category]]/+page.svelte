<script lang="ts">

    import SearchPanel from "$lib/components/main/Stock/SearchPanel.svelte";
    import axios from "axios";
    import * as Pagination from "$lib/components/ui/pagination/index.js";
    import type { Stock } from "$lib/types/types";
    import StockCard from "$lib/components/main/Stock/StockCard.svelte";
    import { page } from "$app/stores";

    let currentFilter: {
        category: string | undefined;
        minPrice: number | undefined;
        maxPrice: number | undefined;
        searchString: string | undefined;
        createdFrom: string;
        createdTo: string;
        sortBy: "name" | "createdAt" | "price";
        sortDir: "desc" | "asc";
    }

    let viewingStocks: Stock[];
    let viewingStocksAvgRating: number[];
    let availablePages: number;
    let totalStocks: number;

    let currentPage: number = 1;

    let pageSize: number = 6;

    $: search( currentFilter, currentPage, pageSize );
    
    function search( filter: {
        category: string | undefined;
        minPrice: number | undefined;
        maxPrice: number | undefined;
        searchString: string | undefined;
        createdFrom: string;
        createdTo: string;
        sortBy: "name" | "createdAt" | "price";
        sortDir: "desc" | "asc";
    }, page: number, size: number ) {

        currentFilter = filter;
        const requestBody = { ...currentFilter, page: page, size: size }

        axios.post('http://localhost:8080/api/stock/search', requestBody)
            .then( res => {

                const data = res.data.data;

                totalStocks = data.availableStocks;
                availablePages = data.totalPages;
                viewingStocks = data.requestedStocks;
                viewingStocksAvgRating = data.avgRatings;

            } )

    }

</script>

<main class="grid w-full pt-24 pb-8 gridContainer gap-4 h-full box-border" style="width: calc( 100% - var(--spacing) * 15 ); grid-template-columns: 5fr 1fr">

    <div class="flex flex-col gap-3">
        {#if totalStocks > 0}
            <div class="flex flex-col w-full gap-4">
        
                <div class="w-full flex flex-col items-center gap-4">
                    <div class="w-full grid gap-4" style="grid-template-columns: repeat( 3, 1fr ); grid-template-rows: repeat( {pageSize/3}, 1fr )">
                        {#each viewingStocks as stock, index (stock.id)}
                            <StockCard {stock} avgRating={viewingStocksAvgRating[index]}/>
                        {/each}
                    </div>
                </div>
            </div>
        {:else}
            <p class="text-2xl"> No result </p>
        {/if}
        {#if availablePages > 1 }
            <Pagination.Root count={totalStocks} perPage={pageSize} bind:page={currentPage}>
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

    <SearchPanel {search} classes="bg-container-300 shadow" size={pageSize} style="" startCategory={$page.data.category} startSearchString={$page.data.searchString}/>

</main>



