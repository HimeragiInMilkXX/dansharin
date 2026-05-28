<script lang="ts">

    import CenterLayout from "$lib/components/layout/CenterLayout.svelte";
    import PaymentForm from "$lib/components/main/Forms/PaymentForm.svelte";
    import OrderSummary from "$lib/components/main/OrderSummary.svelte";


</script>

<CenterLayout extraClass="gap-4">

    <OrderSummary extraClass="w-1/4 h-3/5"/>
    <PaymentForm extraClass="w-1/4 h-3/5"/>

</CenterLayout>

