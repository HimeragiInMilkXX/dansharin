<script lang="ts">

    import * as Drawer from "$lib/components/ui/drawer/index.js";
    import Button from "../ui/button/button.svelte";
    import Input from "../ui/input/input.svelte";
    import { ShoppingCart, Trash, Plus, Minus } from "lucide-svelte";
    import { cartStore } from "$lib/stores/cart";
    import { onMount } from "svelte";
    import CartItem from "./CartItem.svelte";
    import axios from "axios";
    import { authStore } from "$lib/stores/auth";

    $: open = $cartStore.isOpen;
    $: items = $cartStore.items;
    $: if( $authStore ) {

        cartStore.loadCart();
        openOnLogin($authStore)

    }

    function openOnLogin( loggedIn: boolean ) { cartStore.openCart() }

    function updateCartItem( event: CustomEvent<{ stockId: number, quantity: number }> ) {

        const stockId = event.detail.stockId;
        const quantity = event.detail.quantity;

        cartStore.updateItem( stockId, quantity );

    }

    function removeCartItem( event: CustomEvent<{ stockId: number }> ) {

        const stockId = event.detail.stockId;

        cartStore.removeItem( stockId );

    }

    onMount( () => authStore.checkLoggedIn() )

</script>

<Drawer.Root direction="right" bind:open>
    <Drawer.Trigger class="{$authStore ? 'fixed' : 'hidden'} right-4 bottom-4 bg-accent-700! p-4.5 rounded-full hover:bg-accent-800! transition-all z-10"> <ShoppingCart size={48} strokeWidth={2} style="stroke: white" class="relative right-0.5"/> </Drawer.Trigger>
    <Drawer.Content>
        <Drawer.Header>
            <Drawer.Title> Your Shopping Cart </Drawer.Title>
            <Drawer.Description> View your purchasing items here</Drawer.Description>
        </Drawer.Header>
        <div class="flex flex-col box-border p-4 gap-8 relative">
            {#each items as cartItem }
                <CartItem {cartItem} on:update={updateCartItem} on:remove={removeCartItem}/>
            {/each}
        </div>
        <Drawer.Footer>
            {#if $cartStore.items.length > 0 }
            <Drawer.Close> <a href="/checkout"><Button class="bg-accent-700 hover:opacity-90 hover:bg-accent-800 text-text-50! w-full"> Checkout </Button></a> </Drawer.Close>
            {/if}
            <Drawer.Close> <Button variant="secondary" class="w-full">Close</Button> </Drawer.Close>
        </Drawer.Footer>
    </Drawer.Content>
</Drawer.Root>