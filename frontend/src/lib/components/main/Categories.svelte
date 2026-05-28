<script lang="ts">

    import { Hamburger, Shirt, BookOpen, Cog, CircleEllipsis } from "lucide-svelte";

</script>

<a href="/stock/search/FOOD" class="flex gap-3 flex-col items-center justify-center flex-[1_1_auto] not-last:border-r-2 border-secondary-100 hover:bg-secondary-100 rounded-tl-2xl rounded-bl-2xl transition-all">

    <Hamburger size={112} class="stroke-text-600!"/>
    <h2 class="font-medium text-3xl text-text-600!"> Food </h2>

</a>

<a href="/stock/search/CLOTHING" class="flex gap-3 flex-col items-center justify-center flex-[1_1_auto] not-last:border-r-2 border-secondary-100 hover:bg-secondary-100 transition-all">

    <Shirt size={112} class="stroke-text-600!"/>
    <h2 class="font-medium text-3xl text-text-600!"> Clothing </h2>

</a>

<a href="/stock/search/BOOKS" class="flex gap-3 flex-col items-center justify-center flex-[1_1_auto] not-last:border-r-2 border-secondary-100 hover:bg-secondary-100 transition-all">

    <BookOpen size={112} class="stroke-text-600!"/>
    <h2 class="font-medium text-3xl text-text-600!"> Books </h2>

</a>

<a href="/stock/search/ELECTRONICS" class="flex gap-3 flex-col items-center justify-center flex-[1_1_auto] not-last:border-r-2 border-secondary-100 hover:bg-secondary-100 transition-all">

    <Cog size={112} class="stroke-text-600!"/>
    <h2 class="font-medium text-3xl text-text-600!"> Electronics </h2>

</a>

<a href="/stock/search/MISCELLANEOUS" class="flex gap-3 flex-col items-center justify-center flex-[1_1_auto] not-last:border-r-2 border-secondary-100 hover:bg-secondary-100 rounded-tr-2xl rounded-br-2xl transition-all">

    <CircleEllipsis size={112} class="stroke-text-600!"/>
    <h2 class="font-medium text-3xl text-text-600!"> Miscellaneous </h2>

</a>