<script lang="ts">
    
    import Footer from "$lib/components/main/Footer.svelte";
    import NavBar from "$lib/components/main/NavBar.svelte";

</script>

<div class="flex w-full flex-col hero items-center gap-8 bg-white h-dvh">

    <NavBar/>

    <slot/>

    <Footer/>

</div>

<style scoped>

    .hero {

        background-position: center center;
        background-size: cover;
        background-repeat: no-repeat;
        background-blend-mode: overlay;

    }

</style>