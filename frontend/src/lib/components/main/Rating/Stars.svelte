<script lang="ts">

    import { Star } from "lucide-svelte";

    export let rating: number;
    export let starSize: number;
    export let classes: string;
    export let strokeWidth: number = 0;

    if( rating > 5 ) rating = 5;

    function getFillProportion( starCount: number ): string {

        if( rating / starCount >= 1 ) return "100%";
        
        const decimal = parseFloat(rating.toString().split(".")[1]) / 10;

        return `${decimal * 100}%`

    }

</script>

<div class="flex gap-0.5 {classes}">

    {#each { length: 5 }, i }

        {#if Math.ceil(rating) >= i + 1 }
            <svg width="0" height="0">
                <defs>
                    <linearGradient id="myGradient{i+1}" x1="0%" y1="0%" x2="100%" y2="0%">
                        <stop offset="0%" style="stop-color:rgba(255, 229, 0, 1)" />
                        <stop offset={getFillProportion(i+1)} style="stop-color:rgba(255, 229, 0, 1)" />
                        <stop offset={getFillProportion(i+1)} style="stop-color:rgba(255, 255, 255, 0)" />
                        <stop offset="100%" style="stop-color:rgba(255, 255, 255, 0)" />
                    </linearGradient>
                </defs>
            </svg>
            
            <Star class="gradient-icon" size={starSize} style="fill: url(#myGradient{i+1});" strokeWidth={strokeWidth}/>
        {/if}

    {/each}

</div>