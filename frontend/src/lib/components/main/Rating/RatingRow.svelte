<script lang="ts">

    import type { Rating } from "$lib/types/types";
    import { Star } from "lucide-svelte";
    import Stars from "./Stars.svelte";

    export let rating: Rating;

</script>

<div class="pb-3 border-b">
    
    <div class="flex items-center justify-between w-full">
        <a href="/user/{rating.user.id}" class="text-xl relative bottom-[0.15rem]"> {rating.user.username} </a>
        <Stars classes="box-border pl-2 grow" rating={rating.rating} starSize={24}/>
        <p>{rating.createdAt.split("T")[0]}</p>
    </div>

    <p class="">{rating.comment}</p>

</div>