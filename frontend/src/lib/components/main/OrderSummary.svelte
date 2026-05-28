<script lang="ts">

    import { cartStore } from "$lib/stores/cart";
    import * as Table from "$lib/components/ui/table/index.js";

    export let extraClass: string;

</script>

<div class="flex flex-col gap-3 box-border {extraClass} bg-background-100 p-6 rounded-2xl items-center">

    <h2 class="text-3xl font-bold self-start pl-1.5"> Items Summary </h2>

    <div class="box-border w-full p-3 bg-white shadow-inner rounded-2xl grow overflow-scroll">
        <Table.Root class="h-full">
            <Table.Caption> List of items you are about to checkout</Table.Caption>
            <Table.Header>
                <Table.Row>
                    <Table.Head class="max-w-[100px] w-[100px]">Item Name</Table.Head>
                    <Table.Head class="w-[100px] text-center">Quantity</Table.Head>
                    <Table.Head class="text-end">Amount</Table.Head>
                </Table.Row>
            </Table.Header>
            <Table.Body class="grow h-11/12">
                {#each $cartStore.items as item, index}
                    <Table.Row>
                        <Table.Cell class="font-medium truncate line-clamp-1 max-w-[100px] w-[100px]">{item.stock.name}</Table.Cell>
                        <Table.Cell class="text-center">{item.quantity}</Table.Cell>
                        <Table.Cell class="text-end">${item.stock.price * item.quantity}</Table.Cell>
                    </Table.Row>
                {/each}
            </Table.Body>
            <Table.Footer>
                <Table.Row>
                    <Table.Cell colspan={2}>Total</Table.Cell>
                    <Table.Cell class="text-end">$2,500.00</Table.Cell>
                </Table.Row>
            </Table.Footer>
        </Table.Root>
    </div>

</div>