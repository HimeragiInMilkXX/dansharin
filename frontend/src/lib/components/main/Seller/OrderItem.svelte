<script lang="ts">

    import type { Order } from "$lib/types/types";
    import { Button, buttonVariants } from "$lib/components/ui/button";
    import { Input } from "$lib/components/ui/input";
    import { createEventDispatcher, onMount } from "svelte";
    import axios from "axios";
    import * as Dialog from "$lib/components/ui/dialog/index.js";
    import * as AlertDialog from "$lib/components/ui/alert-dialog/index.js";
    import { splitDate } from "$lib/utils";
    import * as DropdownMenu from "$lib/components/ui/dropdown-menu/index.js";

    export let order: Order;
    export let extraClass: string;

    let message: string;
    let isDelivered: boolean = false;

    const dispatch = createEventDispatcher<{ rerender: {} }>();

    function updateMessage() {

        axios.post( `http://localhost:8080/api/orders/seller/setMessage/${order.id}`,
            { message: message },
            { headers: { satoken: localStorage.getItem('saToken') } } )
            .then( res => {

                dispatch('rerender', {})
                message = ""

            })
            .catch( ( err ) => {

                console.log( err.response.message );

            } )

    }

    function updateDelivered() {

        isDelivered = !isDelivered

        axios.post( `http://localhost:8080/api/orders/seller/setDelivered/${order.id}`,
            { isDelivered: isDelivered },
            { headers: { satoken: localStorage.getItem('saToken') } } )
            .then( res => {

                dispatch('rerender', {})

            })
            .catch( ( err ) => {

                console.log( err.response.message );

            } )

    }

    function updateCompleted() {

        axios.post( `http://localhost:8080/api/orders/seller/setCompleted/${order.id}`, {}, { headers: { satoken: localStorage.getItem('saToken') } } )
            .then( res => {

                dispatch('rerender', {})

            })
            .catch( ( err ) => {

                console.log( err.response.message );

            } )

    }

    onMount( () => isDelivered = order.delivered )

</script>

<section class="flex items-stretch gap-2 relative rounded-2xl {extraClass}">

    <div class="bg-cover bg-center aspect-square h-full rounded-tl-2xl rounded-bl-2xl" style="background-image: url({order.stock.images[0]});"></div>

    <div class="flex flex-col relative box-border p-4 w-full">

        <div class="flex justify-between w-full">
            <h2 class="text-2xl line-clamp-1 truncate text-ellipsis w-10/12"> {order.stock.name} </h2>
            <p class="text-2xl font-bold text-[#EE6C4D]"> ${order.stock.price} </p>
        </div>

        <div class="flex justify-between w-full">
            <p class="flex gap-1"> <a href="/stock/search/{order.stock.category === "MISC" ? "MISCELLANEOUS" : order.stock.category}" class="underline text-accent-600!">{order.stock.category === "MISC" ? "MISCELLANEOUS" : order.stock.category}</a>・<a href="/user/{order.stock.user.id}" class="underline text-accent-600!"> {order.stock.user.username} </a> </p>
            <p class="text-text-400!" style="font-size: 0.8rem"> x{order.quantity} </p>
        </div>

        <div class="w-full flex justify-between items-center">

            <p> Ordered placed: {splitDate( order.orderedAt, "." )[0] } </p>

            <div class="flex self-end gap-2">

                {#if !order.completed}
                    <DropdownMenu.Root>
                        <DropdownMenu.Trigger class="{buttonVariants({ variant: "outline" })} w-30 border-container-300"> Operation </DropdownMenu.Trigger>
                        <DropdownMenu.Content>
                            <DropdownMenu.Item onSelect={(e) => e.preventDefault()}>

                                <Dialog.Root>
                                    <Dialog.Trigger class="w-full text-left"> Details </Dialog.Trigger>
                                    <Dialog.Content class="sm:max-w-[425px]">
                                        <div class="flex flex-col gap-2">

                                            <p> Produce Name: {order.stock.name} </p>
                                            <p> Buyer: {order.user.username} </p>
                                            <p> Seller: {order.stock.user.username} </p>
                                            <p> Order Date: {splitDate( order.orderedAt, "." )[0]} </p>
                                            <p> Total Price: ${order.stock.price * order.quantity} </p>
                                            {#if order.messageFromSeller}
                                                <div class="flex flex-col gap-0.5">

                                                    <p> Message From Seller: </p>
                                                    <p class="bg-secondary-100 px-4 py-2 box-border rounded"> {order.messageFromSeller} </p>

                                                </div>
                                            {/if}
                                            <p> Delivery: {order.delivered ? 'on the way' : 'not yet'}</p>
                                            <p> Last handled: {splitDate( order.lastUpdateAt, "." )[0]} </p>

                                        </div>
                                    <Dialog.Footer>
                                        <Dialog.Description style="font-size: 0.8rem" class="mt-2"> ＊ Click anywhere outside to close</Dialog.Description>
                                    </Dialog.Footer>
                                    </Dialog.Content>
                                </Dialog.Root>

                            </DropdownMenu.Item>
                            <DropdownMenu.Item onclick={ () => updateDelivered() }>

                                {#if order.delivered } Mark Undelivered
                                {:else} Mark Delivered
                                {/if}

                            </DropdownMenu.Item>
                            <DropdownMenu.Item onSelect={(e) => e.preventDefault()}>

                                <Dialog.Root>
                                    <Dialog.Trigger class="w-full text-left">Leave Message</Dialog.Trigger>
                                    <Dialog.Content class="sm:max-w-[425px]">
                                        <Dialog.Header>
                                            <Dialog.Title>Leave a message</Dialog.Title>
                                            <Dialog.Description>
                                                Leave a message for the buyer to get updates!
                                            </Dialog.Description>
                                        </Dialog.Header>
                                        <div>

                                            <Input type="text" bind:value={message} placeholder={order.messageFromSeller}/>

                                        </div>
                                    <Dialog.Footer>
                                        <Dialog.Close class="{buttonVariants({ variant: "outline" })}" onclick={ () => updateMessage() }> Save </Dialog.Close>
                                    </Dialog.Footer>
                                    </Dialog.Content>
                                </Dialog.Root>

                            </DropdownMenu.Item>
                            <DropdownMenu.Item onclick={ () => updateCompleted() }>Mark Done</DropdownMenu.Item>
                        </DropdownMenu.Content>
                    </DropdownMenu.Root>
                {/if}

                {#if !order.completed}
                    <AlertDialog.Root>
                        <AlertDialog.Trigger class="{buttonVariants({ variant: "outline" })} w-30 bg-red-200! border-none shadow-2xl">
                            Cancel
                        </AlertDialog.Trigger>
                        <AlertDialog.Content>
                            <AlertDialog.Header>
                            <AlertDialog.Title>You are requesting a cancellation</AlertDialog.Title>
                            <AlertDialog.Description>
                                We are notifying buyer about your request, once it is accepted, please then negotiate for the sake of your own.
                            </AlertDialog.Description>
                            </AlertDialog.Header>
                            <AlertDialog.Footer>
                            <AlertDialog.Cancel>Cancel</AlertDialog.Cancel>
                            <AlertDialog.Action class="bg-red-200! border-none shadow-2xl">Continue</AlertDialog.Action>
                            </AlertDialog.Footer>
                        </AlertDialog.Content>
                    </AlertDialog.Root>
                {/if}

            </div>

        </div>

    </div>

</section>