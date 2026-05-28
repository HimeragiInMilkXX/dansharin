<script lang="ts">
    
    import Footer from "$lib/components/main/Footer.svelte";
    import NavBar from "$lib/components/main/NavBar.svelte";
    import { sellerStore } from "$lib/stores/seller";
    import { goto } from "$app/navigation";

    $: if( !$sellerStore.isSeller ) goto( "/" )

</script>

<div class="flex w-full flex-col hero items-center gap-8 h-dvh bg-white">

    <NavBar/>

    <slot/>

</div>

<style scoped>

    .hero {

        background-position: center center;
        background-size: cover;
        background-repeat: no-repeat;
        background-blend-mode: overlay;

    }

</style>