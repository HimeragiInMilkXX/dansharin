<script lang="ts">

    import { Button } from "$lib/components/ui/button";
    import Label from "$lib/components/ui/label/label.svelte";
    import Input from "$lib/components/ui/input/input.svelte";
    import * as Select from "$lib/components/ui/select";
    import * as RadioGroup from "$lib/components/ui/radio-group/index.js";
    import { Checkbox } from "$lib/components/ui/checkbox/index.js";
    import { TruckElectric } from "lucide-svelte";
    import { onMount } from "svelte";

    export let search: ( filter: {
        category: string | undefined;
        minPrice: number | undefined;
        maxPrice: number | undefined;
        searchString: string | undefined;
        createdFrom: string;
        createdTo: string;
        sortBy: "name" | "createdAt" | "price";
        sortDir: "desc" | "asc";
    }, page: number, size: number ) => void;

    export let classes: string;
    export let style: string;
    export let size: number;

    export let startCategory: string;
    export let startSearchString: string;

    let categoryEnabled: boolean = true;
    let category: string | undefined;

    let searchString: string | undefined;

    if( startCategory )
        if( ["electronics", "food", "clothing", "books", "miscellaneous"].includes(startCategory.toLowerCase()) )
            category = startCategory;

    if( startSearchString )
        searchString = startSearchString;


    let priceEnabled: boolean = false;
    let minPrice: number = 0;
    let maxPrice: number = 1;

    $: if( minPrice > maxPrice ) minPrice = maxPrice;

    let createdFrom: string;
    let createdTo: string;

    $: if( new Date( createdFrom ) > new Date( createdTo ) ) createdFrom = createdTo;

    let sortBy: "name" | "createdAt" | "price" = "createdAt";
    $: if( sortBy === 'name' ) sortDir = 'asc';
        else sortDir = 'desc';

    let sortDir: "asc" | "desc" = "asc";

    function makeRequestBody() {

        return {

            category: categoryEnabled ? category : undefined,
            minPrice: priceEnabled ? minPrice : undefined,
            maxPrice: priceEnabled ? maxPrice : undefined,
            searchString: searchString,
            createdFrom: createdFrom,
            createdTo: createdTo,

            sortBy: sortBy,
            sortDir: sortDir,

        }

    }

    $: if( startCategory ) {
        category = startCategory;
        categoryEnabled = true;
        search( makeRequestBody(), 1, size );
    }

    $: if ( startSearchString ) {

        searchString = startSearchString;
        search( makeRequestBody(), 1, size );

    }

    onMount( () => {

        if( startCategory ) {
                category = startCategory;
                categoryEnabled = true;
                search( makeRequestBody(), 1, size );
            }

    })

</script>

<form class="{classes} p-6 pt-8 rounded-2xl gap-3 flex flex-col min-h-318" style={style}>

    <div class="flex flex-col gap-2 w-full">

        <Label> Category <Checkbox bind:checked={categoryEnabled} class="border-accent-400 data-[state=checked]:bg-accent-400 data-[state=checked]:border-accent-400"/> </Label>
        <Select.Root type="single" bind:value={category}>
            <Select.Trigger class="w-full bg-white bg-secondary-50 border-none {categoryEnabled ? "" : "pointer-events-none opacity-40"}">
                {category ? category : "-- Select a category --"}
            </Select.Trigger>
            <Select.Content>
                <Select.Item value="Electronics" label="Electronics" />
                <Select.Item value="Food" label="Food" />
                <Select.Item value="Clothing" label="Clothing" />
                <Select.Item value="Books" label="Books" />
                <Select.Item value="Miscellaneous" label="Miscellaneous" />
            </Select.Content>
        </Select.Root>

    </div>

    <div class="flex flex-col gap-2 w-full">

        <Label> Price Range <Checkbox bind:checked={priceEnabled} class="border-accent-400 data-[state=checked]:bg-accent-400 data-[state=checked]:border-accent-400"/></Label>

        <div class="{priceEnabled ? "" : "pointer-events-none opacity-40"} flex items-center gap-2">
            <Input type="number" bind:value={minPrice} max={maxPrice} min="0" inputmode="decimal" step=".01" class="bg-secondary-50 border-none"></Input>
            <span> ~ </span>
            <Input type="number" bind:value={maxPrice} min={minPrice} inputmode="decimal" step=".01" class="bg-secondary-50 border-none"></Input>
        </div>

    </div>

    <div class="flex flex-col gap-2 w-full">

        <Label for="price"> Search </Label>
        <Input type="text" bind:value={searchString} placeholder="Enter keyword" class="bg-secondary-50 border-none"></Input>

    </div>
    
    <div class="flex flex-col gap-2 w-full">

        <Label> Date Range </Label>

        <div class="flex items-center gap-2">
            <Input type="date" bind:value={createdFrom} max={createdTo} class="bg-secondary-50 border-none"></Input>
            <span> ~ </span>
            <Input type="date" bind:value={createdTo} min={createdFrom} class="bg-secondary-50 border-none"></Input>
        </div>

    </div>

    <div class="flex gap-4 justify-between">

        <div class="flex flex-col gap-2.5 w-1/2">

            <Label> Sort By </Label>

            <RadioGroup.Root bind:value={sortBy}>
                <div class="flex items-center space-x-2">
                    <RadioGroup.Item value="name" id="name" class="bg-secondary-50 border-none"/>
                    <Label for="name"> Name </Label>
                </div>
                <div class="flex items-center space-x-2">
                    <RadioGroup.Item value="price" id="price" class="bg-secondary-50 border-none" />
                    <Label for="price"> Price </Label>
                </div>
                <div class="flex items-center space-x-2">
                    <RadioGroup.Item value="createdAt" id="createdAt" class="bg-secondary-50 border-none" />
                    <Label for="createdAt"> Release Date </Label>
                </div>
            </RadioGroup.Root>

        </div>
        <div class="flex flex-col gap-2.5 w-1/2">

            <Label> Order by </Label>

            <RadioGroup.Root bind:value={sortDir}>
                <div class="flex items-center space-x-2">
                    <RadioGroup.Item value="asc" id="asc" class="bg-secondary-50 border-none" />
                    <Label for="asc">
                        {#if sortBy === 'name'}
                            Alphabetic
                        {:else if sortBy === 'price'}
                            From lowest
                        {:else if sortBy === 'createdAt'}
                            From oldest
                        {/if}
                    </Label>
                </div>
                <div class="flex items-center space-x-2">
                    <RadioGroup.Item value="desc" id="desc" class="bg-secondary-50 border-none" />
                    <Label for="desc">
                        {#if sortBy === 'name'}
                            Reverse
                        {:else if sortBy === 'price'}
                            From highest
                        {:else if sortBy === 'createdAt'}
                            From latest
                        {/if}
                    </Label>
                </div>
            </RadioGroup.Root>

        </div>

    </div>

    <Button type="submit" onclick={() => search( makeRequestBody(), 1, size )} class="bg-accent-700 hover:bg-accent-800 hover:opacity-80 mt-2 text-text-50!"> Search </Button>

</form>