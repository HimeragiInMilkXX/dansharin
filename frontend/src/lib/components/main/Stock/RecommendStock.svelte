<script lang="ts">
  import { goto } from "$app/navigation";

    
    import type { Stock } from "$lib/types/types";

    export let extraClass: string;
    export let stock: Stock;

    function handleClick(event: MouseEvent) {
        // Prevent navigation if clicking on the category link
        const target = event.target as HTMLElement;
        if (target.tagName === 'A' || target.closest('a')) {
            return;
        }
        
        // Navigate to the stock detail page
        goto(`/stock/view/${stock.id}`); // Adjust the URL as needed
    }
</script>

<section 
    class="flex items-stretch gap-2 relative rounded-2xl cursor-pointer hover:opacity-90 transition-opacity {extraClass}"
    onclick={handleClick}
    role="button"
    tabindex="0"
    onkeydown={(e) => e.key === 'Enter' && handleClick(e)}
>

    <div class="bg-cover bg-center aspect-square h-full rounded-tl-2xl rounded-bl-2xl" style="background-image: url({stock.images[0]});"></div>

    <div class="flex flex-col justify-center relative box-border p-4 w-full">

        <div class="flex justify-between w-full">
            <h2 class="text-2xl line-clamp-1 truncate text-ellipsis w-10/12"> {stock.name} </h2>
            <p class="text-2xl font-bold relative top-0.5"> ${stock.price} </p>
        </div>

        <div class="flex gap-2 w-full">
            From <a href="/stock/search/{stock.category === "MISC" ? "MISCELLANEOUS" : stock.category}" class="underline text-accent-600!">{stock.category === "MISC" ? "MISCELLANEOUS" : stock.category}</a>
        </div>

    </div>

</section>