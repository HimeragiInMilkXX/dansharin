<script lang="ts">

	import { ShoppingBag } from 'lucide-svelte';
	import Button from '$lib/components/ui/button/button.svelte';
    import { authStore } from '$lib/stores/auth';
    import { sellerStore } from '$lib/stores/seller';
    import { onMount } from 'svelte';

    $: isLoggedIn = $authStore;
    $: isSeller = $sellerStore.isSeller;

    onMount( () => sellerStore.checkIsSeller() )

</script>

<nav class="flex w-full py-5 px-8 justify-between items-center absolute top-0">
	
    <a href="/" class="flex items-center gap-4 text-3xl font-bold text-[#293241]">
        <ShoppingBag size={48} strokeWidth={2.5} class="stroke-accent-600"/>
        <p class="text-container-900! font-extrabold"> <span class="text-background-700!">Dansha</span><span class="text-accent-400!">rin</span> </p>
    </a>

    <div class="flex gap-2 items-center">

        {#if !isLoggedIn}
            <a href="/auth/login"><Button class="bg-transparent hover:opacity-90 hover:bg-accent-400 hover:text-text-50! text-2xl py-6 w-32 shadow-none border-accent-400 border-1 text-accent-700!" style="font-size: 1.2rem"> Login </Button></a>
            <a href="/auth/register"><Button class="bg-transparent hover:opacity-90 hover:bg-accent-400 hover:text-text-50! text-2xl py-6 w-32 shadow-none border-accent-400 border-1 text-accent-700!" style="font-size: 1.2rem"> Register </Button></a>
            {:else}
            <a href="/auth/mypage"><Button class="bg-transparent hover:opacity-90 hover:bg-background-50 text-2xl py-6 w-32 shadow-none text-text-600!" style="font-size: 1.2rem"> My Page </Button></a>
        {/if}

        {#if isLoggedIn && isSeller}
            <a href="/seller/mypage"><Button class="bg-transparent hover:opacity-90 hover:bg-background-50 text-2xl py-6 w-32 shadow-none text-text-600!" style="font-size: 1.2rem"> Seller Page </Button></a>
            <a href="/stock/add"><Button class="ml-2 bg-transparent hover:opacity-90 hover:bg-accent-400 hover:text-text-50! text-2xl py-6 px-6 shadow-none border-accent-400 border-1 text-accent-700!" style="font-size: 1.2rem"> Add New Product </Button></a>
        {:else if isLoggedIn}
            <a href="/seller/onboard"><Button class="ml-2 bg-transparent hover:opacity-90 hover:bg-accent-400 hover:text-text-50! text-2xl py-6 px-6 shadow-none border-accent-400 border-1 text-accent-700!" style="font-size: 1.2rem"> Start Selling </Button></a>
        {/if}
        
    </div>

</nav>