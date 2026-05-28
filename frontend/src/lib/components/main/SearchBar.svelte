<script lang="ts">

    import { Input } from "../ui/input";
    import { Button } from "../ui/button";
    import { goto } from "$app/navigation";

    let searchString: string = "";

    function quickSearch() {

        goto(`/stock/search?searchString=${searchString}`)

    }

</script>

<Input bind:value={searchString} class="shadow shadow-background-200 bg-background-100 p-6 rounded-tl-full rounded-bl-full text-xl! outline-none focus-visible:ring-0 focus-visible:outline-none focus-visible:border-ring-0" placeholder="Quick search..."/>
<Button onclick={() => quickSearch()} class="shadow bg-background-200 text-text-700! h-full w-1/12 text-2xl font-medium rounded-tr-full rounded-br-full shadow-secondary-200 hover:bg-background-300" style="line-height: 1;"> Search </Button>
