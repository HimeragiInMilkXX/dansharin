<script lang="ts">

    import type { Order, Stock } from "$lib/types/types";
    import * as Card from "$lib/components/ui/card/index.js";
    import { Star } from "lucide-svelte";

    export let stock: Stock;
    export let avgRating: number;
    export let url: string | null;
    export let extraClass: string = "";

    const date = stock.createdAt.toString().split("T")[0];

    
</script>

<a href={ url ?? `/stock/view/${stock.id}` }  class="flex items-stretch gap-2 relative rounded-2xl {extraClass} p-0 w-full">
    <div class="bg-cover bg-center aspect-square h-full rounded-tl-2xl rounded-bl-2xl" style="background-image: url({stock.images[0]})"></div>
    <Card.Root class="p-0 w-full shadow-none border-none" >
        <Card.Content class="p-0 w-full shadow-none box-border border-none">

            <!-- <img src={stock.images[0]} alt="" class="object-cover"> -->
            <section class="flex flex-col grow text-[#293241] gap-0.5 p-4">

                <div class="flex justify-between w-full">
                    <h2 class="text-2xl flex items-center gap-3"> {stock.name} <span class="flex gap-1 items-center relative"><Star fill="rgba(255, 229, 0, 1)" strokeWidth={1} size={20} class="relative top-[0.05rem]"/> <span class="relative text-xl" style="top: 0rem">{avgRating.toFixed(1)}</span></span> </h2>
                    <p class="text-2xl font-bold text-[#EE6C4D]"> ${stock.price} </p>
                </div>
                <div class="flex justify-between w-full">
                    <p class="flex gap-1"> <a href="/stock/search/{stock.category === "MISC" ? "MISCELLANEOUS" : stock.category}" class="underline text-accent-600!">{stock.category === "MISC" ? "MISCELLANEOUS" : stock.category}</a>・<a href="/user/{stock.user.id}" class="underline text-accent-600!"> {stock.user.username} </a> </p>
                </div>

            </section>

        </Card.Content>
    </Card.Root>
</a>