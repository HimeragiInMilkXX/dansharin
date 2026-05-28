<script lang="ts">

    import type { Order } from "$lib/types/types";
    import { Button, buttonVariants } from "$lib/components/ui/button/index.js";
    import * as Dialog from "$lib/components/ui/dialog/index.js";
    import * as AlertDialog from "$lib/components/ui/alert-dialog/index.js";
    import { splitDate } from "$lib/utils";

    export let order: Order;
    export let extraClass: string;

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
                    <Dialog.Root>
                        <Dialog.Trigger class="{buttonVariants({ variant: "outline" })} w-30 border-container-300">Check</Dialog.Trigger>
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
                                We are notifying seller about your request, once it is accepted, please then negotiate for the sake of your own.
                            </AlertDialog.Description>
                            </AlertDialog.Header>
                            <AlertDialog.Footer>
                            <AlertDialog.Cancel>Cancel</AlertDialog.Cancel>
                            <AlertDialog.Action class="bg-red-200! border-none shadow-2xl">Continue</AlertDialog.Action>
                            </AlertDialog.Footer>
                        </AlertDialog.Content>
                    </AlertDialog.Root>
                {:else}
                    <AlertDialog.Root>
                        <AlertDialog.Trigger class="{buttonVariants({ variant: "outline" })} w-30 bg-red-200! border-none shadow-2xl">
                            Refund
                        </AlertDialog.Trigger>
                        <AlertDialog.Content>
                            <AlertDialog.Header>
                            <AlertDialog.Title>You are requesting a refund</AlertDialog.Title>
                            <AlertDialog.Description>
                                We are notifying seller about your request, once it is accepted, please then negotiate for the sake of your own.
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