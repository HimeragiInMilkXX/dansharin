<script lang="ts">

    import type { Stock } from "$lib/types/types";
    import * as Card from "$lib/components/ui/card/index.js";
    import { Star } from "lucide-svelte";

    export let stock: Stock;
    export let avgRating: number;
    export let url: string | null;

    const date = stock.createdAt.toString().split("T")[0];

</script>

<a href={ url ?? `/stock/view/${stock.id}` }>
    <Card.Root class="p-0 shadow-secondary-300">
        <Card.Content class="flex h-full w-full flex-col p-6 gap-2">

            <!-- <img src={stock.images[0]} alt="" class="object-cover"> -->
            <div class="bg-cover bg-center bg-no-repeat w-full aspect-square" style="background-image: url({stock.images[0]})"></div>
            <section class="flex flex-col w-full text-[#293241] pb-4 gap-0.5">

                <h2 class="text-3xl overflow-hidden line-clamp-1 font-medium" style="line-height: 1.8"> {stock.name}</h2>
                <div class="flex flex-col gap-2 relative">
                    <p style="line-height: 1;" class="flex gap-1"> By <a href="/user/{stock.user.id}" class="underline text-[#3D5A80]">{stock.user.username}</a>・<Star fill="rgba(255, 229, 0, 1)" strokeWidth={1} size={20}/> <span class="relative" style="top: 0.05rem">{avgRating.toFixed(1)}</span> </p>
                    <p style="line-height: 1;"> <a href="/stock/search/{stock.category === "MISC" ? "MISCELLANEOUS" : stock.category}" class="underline text-[#3D5A80]">{stock.category === "MISC" ? "MISCELLANEOUS" : stock.category}</a>・{date} </p>
                    <p style="line-height: 1;" class="absolute right-0 bottom-0 text-4xl font-bold text-[#EE6C4D]"> ${stock.price}</p>
                </div>

            </section>

        </Card.Content>
    </Card.Root>
</a>