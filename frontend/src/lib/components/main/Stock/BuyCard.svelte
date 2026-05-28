<script lang="ts">

    import { goto } from "$app/navigation";
    import { Button } from "$lib/components/ui/button";
    import { cartStore } from "$lib/stores/cart";
    import type { Stock } from "$lib/types/types";
    import { House, ShoppingCart, Package, CircleDollarSign } from "lucide-svelte";

    export let extraClass: string
    export let stock: Stock;

    import amex from "$lib/assets/amex.svg"
    import diners from "$lib/assets/diners.svg"
    import jcb from "$lib/assets/jcb.svg"
    import mastercard from "$lib/assets/mastercard.svg"
    import visa from "$lib/assets/visa.svg"

</script>

<div class="{extraClass} w-3/12 rounded-2xl shadow-xl p-6 box-border flex flex-col gap-3">

    <div class="flex flex-col gap-3">

        <Button onclick={() => cartStore.updateItem(stock.id, 1)} class="bg-accent-700 text-text-50! hover:bg-accent-800 shadow-xl"> Add to Cart</Button>
        <Button onclick={() => { cartStore.updateItem(stock.id, 1); goto("/checkout") } } class="bg-secondary-500 text-text-50! hover:bg-secondary-600"> Buy now </Button>

    </div>

    <div class="flex flex-col gap-0 pt-3">

        <h2 class="text-text-700!"> Payments Accepted </h2>
        <div class="grid grid-cols-5 gap-1 place-items-center">

            <img src={visa} alt="">
            <img src={jcb} alt="">
            <img src={mastercard} alt="">
            <img src={diners} alt="">
            <img src={amex} alt="">

        </div>

    </div>

    <div class="flex flex-col gap-1">

        <h2 class="text-text-700!"> You are reminded: </h2>

        <ul class="flex gap-1 flex-col">

            <li class="text-text-500! flex gap-2 items-center"> <House size="20" class="stroke-text-500"/> To verify your address </li>
            <li class="text-text-500! flex gap-2 items-center"> <ShoppingCart size="20" class="stroke-text-500"/> Item in cart isnt reserved </li>
            <li class="text-text-500! flex gap-2 items-center"> <Package size="20" class="stroke-text-500"/> Delivery isn't handled by us </li>
            <li class="text-text-500! flex gap-2 items-center"> <CircleDollarSign size="20" class="stroke-text-500"/> Refund isn't negitotated by us </li>

        </ul>

    </div>

</div>