<script lang="ts">

    export let extraClass: string;
    export let style: string = "";

</script>

<section class="rounded-2xl {extraClass} shadow" style={style}>
    
    <slot/>

</section>
