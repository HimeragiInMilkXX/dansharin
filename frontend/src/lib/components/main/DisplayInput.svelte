<script lang="ts">

    import { onMount } from "svelte";

    import Input from "../ui/input/input.svelte";

    export let defaultValue: string;
    export let type: string;
    export let placeholder: string;
    export let disabled: boolean;

    export function getValue(): string { return value; }

    let value: string;

    $: value = defaultValue

</script>

<Input type={type} placeholder={placeholder} bind:value={value} class="bg-secondary-50 border-none" disabled={disabled}></Input>