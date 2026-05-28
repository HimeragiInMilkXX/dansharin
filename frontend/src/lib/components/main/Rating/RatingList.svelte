<script lang="ts">

    import axios from "axios";
    
    import StarsHover from "./StarsHover.svelte";
    import type { Rating, Stock } from "$lib/types/types";
    import { goto } from "$app/navigation";
    import { Textarea } from "$lib/components/ui/textarea";
    import { Button } from "$lib/components/ui/button";
    import RatingRow from "./RatingRow.svelte";
    import * as Pagination from "$lib/components/ui/pagination/index.js";

    let viewingRatings: Rating[];
    let availablePages: number;
    let totalRatings: number;

    export let stock: Stock;

    let currentPage: number = 1;

    let pageSize: number = 10;
    
    function getRatings( page: number ) {

        axios.get( `http://localhost:8080/api/stock/get/rating/${stock?.id}/${page}/${pageSize}`)
            .then( res => {

                const data = res.data.data;
                viewingRatings = data.requestedRatings;
                availablePages = data.totalPages;
                totalRatings = data.availableRatings;

            } )
            .catch( err => console.log( err ) );

    }

    $: if( stock ) getRatings( currentPage );

    let ratingStar: StarsHover
    let comment: string;

    function submitNewRating() {

        if( ratingStar.getRating() < 1 ) {

            alert( "Please give a rating!" );
            return;

        }

        axios.post(`http://localhost:8080/api/stock/add/rating/${stock.id}`, {

            rating: ratingStar.getRating(),
            comment: comment

        }, { headers: { satoken: localStorage.getItem('saToken') } } )
        .then( res => {

            getRatings(1)
            ratingStar.reset();
            comment = '';

        } )
        .catch( res => {

            const status = res.response.status;
            if( status == 500 ) {

                alert( "You have already reviewed this item!" );
                return;

            }
            goto('/auth/login');

        })

    }

</script>

<section class="flex flex-col gap-3 h-4/12 p-6 bg-background-100 rounded-2xl shadow">
    <h2 class="text-3xl font-bold"> Write a Review! </h2>
    <div class="flex flex-col gap-3 grow">
        <StarsHover size={24} strokeWidth={0.5} bind:this={ratingStar}/>
        <Textarea class="bg-white max-h-32 resize-none grow" bind:value={comment}/>

        <Button class="bg-secondary-200 text-xl p-3 hover:opacity-80 hover:bg-secondary-300 shadow" onclick={submitNewRating}> Post </Button>
    </div>
</section>

<section class="flex flex-col p-6 bg-container-300 rounded-2xl grow overflow-hidden max-h-8/12 h-8/12 shadow">
    <h2 class="text-3xl font-bold mb-3"> Ratings </h2>
    <div class="flex flex-col gap-3 box-border rounded-2xl p-6 bg-white shadow-inner overflow-scroll grow">
        {#each viewingRatings as rating (rating.id)}
            <RatingRow {rating}/>
        {/each}

    </div>
    <div class="">
        {#if availablePages > 1 }
            <Pagination.Root count={totalRatings} perPage={pageSize} bind:page={currentPage}>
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
</section>