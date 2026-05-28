<script lang="ts">
    
    import { Accessibility, Settings, ShieldUser, HandCoins } from "lucide-svelte";

</script>

<div class="w-full flex flex-col gap-12">

    <h2 class="text-3xl font-bold"> Sell and buy anything on Dansharin </h2>

    <div class="w-full grid grid-cols-4 justify-around items-center pb-4">

        <div class="flex gap-6 flex-col items-center justify-center flex-[1_1_auto] border-secondary-100 py-8">

            <Accessibility size={112} class="stroke-text-600!"/>
            <h2 class="font-medium text-3xl text-text-600! w-1/2 text-center"> Simple and Accessible </h2>

        </div>

        <div class="flex gap-6 flex-col items-center justify-center flex-[1_1_auto] border-secondary-100 py-8">

            <Settings size={112} class="stroke-text-600!"/>
            <h2 class="font-medium text-3xl text-text-600! w-1/2 text-center"> Well Organised and Maintained </h2>

        </div>

        <div class="flex gap-6 flex-col items-center justify-center flex-[1_1_auto] border-secondary-100 py-8">

            <ShieldUser size={112} class="stroke-text-600!"/>
            <h2 class="font-medium text-3xl text-text-600! w-1/2 text-center"> 24/7 Real Monitoring </h2>

        </div>

        <div class="flex gap-6 flex-col items-center justify-center flex-[1_1_auto] border-secondary-100 py-8">

            <HandCoins size={112} class="stroke-text-600!"/>
            <h2 class="font-medium text-3xl text-text-600! w-1/2 text-center"> Handle Payments Easily </h2>

        </div>

    </div>

</div>


