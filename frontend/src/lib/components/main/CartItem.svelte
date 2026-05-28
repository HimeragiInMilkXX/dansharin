<script lang="ts">

    import type { CartItem } from "$lib/types/types";
    import { Trash, Plus, Minus } from "lucide-svelte";
    import Button from "../ui/button/button.svelte";
    import Input from "../ui/input/input.svelte";
    import { createEventDispatcher, onMount } from "svelte";

    export let cartItem: CartItem;

    let quantity = cartItem.quantity;
    let loaded = false;

    $: if( quantity > 99 || quantity < 0 ) quantity = quantity > 99 ? 99 : quantity < 0 ? 0 : quantity;
    $: if( quantity < 100 && quantity >= 0 ) handleChanges();

    function handleChanges() {

        if( !loaded ) return;

        if( quantity === 0 ) {

            dispatch( "remove", { stockId: cartItem.stock.id } );
            return;

        }

        dispatch( "update", { stockId: cartItem.stock.id, quantity: quantity } );

    }

    type CartItemOperations = {

        update: { stockId: number, quantity: number };
        remove: { stockId: number }

    }

    const dispatch = createEventDispatcher<CartItemOperations>();

    onMount( () => loaded = true )

</script>

<section class="flex items-stretch gap-4 relative">

    <div class="bg-cover bg-center aspect-square h-full" style="background-image: url({cartItem.stock.images[0]});"></div>

    <div class="flex flex-col relative">

        <h2 class="text-2xl line-clamp-1 truncate text-ellipsis w-10/12"> {cartItem.stock.name} </h2>
        <p class="flex gap-1"> <a href="/stock/search/{cartItem.stock.category === "MISC" ? "MISCELLANEOUS" : cartItem.stock.category}" class="underline text-[#3D5A80]">{cartItem.stock.category === "MISC" ? "MISCELLANEOUS" : cartItem.stock.category}</a>・<a href="/user/{cartItem.stock.user.id}" class="underline text-[#3D5A80]"> {cartItem.stock.user.username} </a> </p>
        <p class="text-2xl font-bold text-[#EE6C4D]"> ${cartItem.stock.price} </p>

    </div>

    <div class="flex flex-col absolute right-0 bottom-0 items-center gap-1.5">

        <Trash class="hover:stroke-red-600 self-end" onclick={ () => dispatch( "remove", { stockId: cartItem.stock.id } ) }/>
        <div class="flex w-fit h-6">

            <Button class="w-6 p-0 h-full rounded-r-none bg-secondary-200 hover:bg-secondary-300" style="line-height: 1;" onclick={ () => quantity++ }> <Plus size={12}/> </Button>
            <Input type="number" class="w-6 p-0 h-full text-center rounded-none outline-none focus-visible:ring-0 focus-visible:outline-none focus-visible:border-ring-0" style="line-height: 1;" max={99} min={0} bind:value={quantity}></Input>
            <Button class="w-6 p-0 h-full rounded-l-none bg-secondary-200 hover:bg-secondary-300" style="line-height: 1;" onclick={ () => quantity-- }> <Minus size={12}/> </Button>

        </div>

    </div>

</section>