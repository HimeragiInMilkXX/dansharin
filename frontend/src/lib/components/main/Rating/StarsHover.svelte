<script lang="ts">

    import { Star } from "lucide-svelte";

    export let size: number;
    export let strokeWidth: number;

    const colorString: string = 'rgba(255, 229, 0, 1)';

    let currentFilled = 0;
    let currentFixed = 0;

    export function getRating(): number { return currentFixed; }
    export function reset() { currentFilled = 0; currentFixed = 0; }

</script>

<!-- svelte-ignore a11y_no_static_element_interactions -->
<div class="flex gap-0.5" onmouseleave={ () => currentFilled = currentFixed }>
    {#each { length: 5 } , i }
        <Star {size} {strokeWidth} fill={ currentFilled >= i + 1 ? colorString : "none"}
            onmouseover={ () => {
                if( i + 1 > currentFixed ) currentFilled = currentFixed + (i + 1- currentFixed)
                } }
            onclick={ () => currentFixed = i + 1}
            />
    {/each}
</div>