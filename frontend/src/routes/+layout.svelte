<script lang="ts">
	import './layout.css';
	import favicon from '$lib/assets/favicon.svg';
	import Cart from '$lib/components/main/Cart.svelte';

	let { children } = $props();
</script>

<svelte:head>
	<link rel="icon" href={favicon} />
</svelte:head>

<Cart/>

{@render children()}


