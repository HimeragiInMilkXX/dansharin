<script lang="ts">

    import axios from "axios";
    import { onMount } from "svelte";
    import LatestProducts from "$lib/components/main/Stock/LatestProducts.svelte";
  import Grid from "$lib/components/layout/Grid.svelte";
  import StockPaginationVert from "$lib/components/main/Stock/StockPaginationVert.svelte";
  import { Search } from "lucide-svelte";
  import SearchBar from "$lib/components/main/SearchBar.svelte";
  import Categories from "$lib/components/main/Categories.svelte";
  import Appeal from "$lib/components/main/Appeal.svelte";

    let userData: { email: string, userId: number, username: string };

    onMount( () => {

        axios.get( 'http://localhost:8080/api/auth/me', { headers: { satoken: localStorage.getItem('saToken') } } )
            .then( ( res ) => userData = res.data.data )
            .catch( ( err ) => console.log( err ) )


        // axios.get( 'http://localhost:8080/api/stock/get/1' )
        //     .then( ( res ) => console.log( res.data ) );

    })

</script>

<main class="grid w-full pt-24 pb-8 gridContainer gap-4 h-full box-border" style="width: calc( 100% - var(--spacing) * 15 );">

    <Grid extraClass="box-border w-full flex gap-1 shadow-none!" style="grid-area: search">
        <SearchBar/>
    </Grid>

    <Grid extraClass="p-6 box-border w-full bg-accent-200 rounded-2xl flex flex-col gap-3" style="grid-area: latest">
        <h2 class="text-3xl font-bold"> Check out the latest products </h2>
        <LatestProducts/>
    </Grid>

    <Grid extraClass="p-6 box-border w-full bg-secondary-50 rounded-2xl flex justify-around" style="grid-area: category">

        <Categories/>

    </Grid>

    <Grid extraClass="bg-container-300 py-6 px-6 flex flex-col gap-4 shadow min-h-120 max-h-190" style="grid-area: rated">
        
        <h2 class="text-3xl font-bold "> These are rated well... </h2>
        
        <div class="flex flex-col gap-5 overflow-scroll bg-container-200 box-border p-4 rounded-2xl shadow-inner grow">
            <StockPaginationVert url={`http://localhost:8080/api/stock/get/toprated`} navigateTo="/stock/view" itemPerPage={5} noPage={true}/>
        </div>
        
    </Grid>

    <Grid extraClass="bg-background-200 py-6 px-6 flex flex-col gap-4 shadow min-h-120 max-h-190" style="grid-area: ordered">
        
        <h2 class="text-3xl font-bold "> These are rated well... </h2>
        
        <div class="flex flex-col gap-5 overflow-scroll bg-background-100 box-border p-4 rounded-2xl shadow-inner grow">
            <StockPaginationVert url={`http://localhost:8080/api/stock/get/toprated`} navigateTo="/stock/view" itemPerPage={5} noPage={true}/>
        </div>
        
    </Grid>

    <Grid extraClass="p-6 box-border w-full bg-secondary-50 rounded-2xl flex flex-col gap-3" style="grid-area: why">

        <Appeal/>

    </Grid>

</main>

<style scoped>

    .gridContainer {

        grid-template-columns: 1fr 1fr;
        grid-template-rows: 0.05fr 1fr 0.4fr 1fr 0.5fr;

        grid-template-areas:
            "search search"
            "latest latest"
            "category category"
            "rated ordered"
            "why why"

    }

</style>