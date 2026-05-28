<script lang="ts">

    import axios from "axios";

    import { page } from "$app/stores";
    import type { Seller, Stock, User } from "$lib/types/types";
    import * as Pagination from "$lib/components/ui/pagination/index.js";
    import StockCard from "$lib/components/main/Stock/StockCard.svelte";
  import Grid from "$lib/components/layout/Grid.svelte";
  import { onMount } from "svelte";
  import { splitDate } from "$lib/utils";
  import { Button } from "$lib/components/ui/button";
  import StockPaginationVert from "$lib/components/main/Stock/StockPaginationVert.svelte";
  import StockPagination from "$lib/components/main/Stock/StockPagination.svelte";

    let userData: User;

    let viewingStocks: Stock[];
    let viewingStocksAvgRating: number[];
    let availablePages: number;
    let totalStocks: number;

    let currentPage: number = 1;

    $: getUser( $page.data.id );

    function getUser( id: number ) {

        axios.get( `http://localhost:8080/api/user/get/${id}`)
            .then( res => {

                userData = res.data.data.user;

                getPage( currentPage )
                    .then( res => {
                        
                        const data = res.data.data.stocks;
                        viewingStocks = data.requestedStocks;
                        availablePages = data.totalPages;
                        totalStocks = data.totalStocks;
                        viewingStocksAvgRating = res.data.data.avgRatings;

                        axios.get( `http://localhost:8080/api/payments/sellers/get/${userData.id}` )
                            .then( res => sellerData = res.data.data.seller )
                            .catch( err => console.log( err ) );

                    } );

            } );

    }

    $: updatePageItems( currentPage );

    async function getPage( page: number ): Promise<{ data: { data: { stocks: { totalStocks: number, totalPages: number, requestedStocks: Stock[] }, avgRatings: number[] } } }> {
        
        return await axios.get( `http://localhost:8080/api/stock/get/${userData.id}/${page}/4`);

    }

    function updatePageItems( page: number ) {

        if( !userData ) return;

        getPage( page )
            .then( res => {

                const data = res.data.data.stocks;
                viewingStocks = data.requestedStocks;
                viewingStocksAvgRating = res.data.data.avgRatings;

            })

    }

    let sellerData: Seller | null;

</script>

<main class="grid w-full pt-24 pb-8 gridContainer gap-4 h-full box-border {sellerData ? 'seller' : 'user'}" style="width: calc( 100% - var(--spacing) * 15 );">

    {#if userData}
    <Grid extraClass="bg-container-400 py-6 px-6 flex flex-col gap-3 shadow" style="grid-area: userInfo">

        <div class="flex text-xl w-full gap-1.5 justify-between">

            <div class="flex flex-col gap-1.5">
                <h2 class="text-3xl font-bold"> {userData?.username} </h2>
                <div class="flex gap-2 items-center">
                    <p class="text-text-700!"> Member since { splitDate(userData?.createdAt)[0] } </p>
                    {#if sellerData}
                        <div class="w-7 h-0.5 bg-text-900 inline-block"></div>
                        <p class="text-text-700!"> Seller since { splitDate(sellerData?.createdAt)[0] } </p>
                    {/if}
                
                </div>
            </div>

            <div class="self-end gap-3">

                <Button variant="secondary" class="w-40"> Blacklist </Button>
                <Button variant="secondary" class="w-40 bg-red-200 hover:bg-red-300 text-text-800!"> Report Spam </Button>

            </div>

        </div>

    </Grid>

        {#if sellerData }

            <Grid extraClass="bg-accent-500 py-6 px-6 flex flex-col gap-4 shadow min-h-120 max-h-190" style="grid-area: stock">
                
                <h2 class="text-3xl font-bold text-text-100!"> Available Products </h2>
                
                <div class="flex flex-col gap-5 overflow-scroll bg-accent-400 box-border p-4 rounded-2xl shadow-inner grow">
                    <StockPaginationVert url={`http://localhost:8080/api/stock/get/${sellerData?.user.id}`} navigateTo="/stock/view" itemPerPage={5}/>
                </div>
                
            </Grid>

            <Grid extraClass="bg-background-200 py-6 px-6 flex flex-col gap-4 shadow min-h-120 max-h-190" style="grid-area: rated">
                
                <h2 class="text-3xl font-bold"> Rated Products </h2>
                
                <div class="flex flex-col gap-5 overflow-scroll bg-background-100 box-border p-4 rounded-2xl shadow-inner grow">
                    <StockPaginationVert url={`http://localhost:8080/api/user/rated/get/${userData?.id}`} navigateTo="/stock/view" itemPerPage={5}/>
                </div>
                
            </Grid>

        {:else}

            <Grid extraClass="bg-background-200 py-6 px-6 flex flex-col gap-4 shadow" style="grid-area: rated">
                
                <h2 class="text-3xl font-bold"> Rated Products </h2>
                
                <div class="flex flex-col gap-5 overflow-scroll bg-background-100 box-border p-4 rounded-2xl shadow-inner grow">
                    <StockPagination url={`http://localhost:8080/api/user/rated/get/${userData?.id}`} navigateTo="/stock/view" itemPerPage={4} useArrows={true}/>
                </div>
                
            </Grid>

        {/if}
    {/if}

</main>

<style scoped>

    .gridContainer {

        grid-template-columns: 1fr 1fr;
        grid-template-rows: 0.1fr 1fr;

        &.seller {

            grid-template-areas:
                "userInfo userInfo"
                "stock rated";

        }

        &.user {

            grid-template-areas:
                "userInfo userInfo"
                "rated rated";

        }

    }

</style>
