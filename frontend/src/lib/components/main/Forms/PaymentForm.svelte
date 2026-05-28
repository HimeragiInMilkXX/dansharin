<script lang="ts">
  import { goto } from '$app/navigation';
    import { cartStore } from '$lib/stores/cart';
    import { loadStripe } from '@stripe/stripe-js';
    import type { Stripe, StripeElements } from '@stripe/stripe-js';
    import { onMount } from 'svelte';

    export let extraClass: string;

    // --- Configuration (Update these values) ---
    // 1. Your Stripe Publishable Key (starts with pk_test_)
    const PUBLIC_STRIPE_KEY = 'pk_test_51SaXzjBnlgCozhtifUphJCoHSHYlBKIh7NtjF6eUYlL28K5Gc4y1SQBtCZdO2pu13CnSGghq4oy0PldlLDAK3muK00C9WoXkl7'; 
    // 2. Your Spring Boot Backend Checkout Endpoint
    const BACKEND_URL = 'http://localhost:8080/api/payments/checkout'; 
    // 3. The page Stripe redirects to after a successful payment or 3D secure process
    const RETURN_URL = 'http://localhost:5173/checkout'; 

    let stripe: Stripe | null;
    let elements: StripeElements | null;
    let clientSecret: string = '';
    
    // UI State
    let message: string = '';
    let isLoading: boolean = true;
    let paymentSuccess: boolean = false;
    
    // Reference to the div where card elements mount
    let elementContainer: HTMLElement; 

    // FIX: Restructuring onMount to use an inner async function and standard arrow function,
    // which reliably prevents parser conflicts in this environment.
    onMount(() => {
        const initPayment = async () => {
            // Load Stripe instance
            stripe = await loadStripe(PUBLIC_STRIPE_KEY);

            // Fetch client secret from your Spring Boot Backend
            try {
                const response = await fetch(BACKEND_URL, {
                    method: 'POST', // Your endpoint is a POST
                    headers: { 
                        'Content-Type': 'application/json',
                        // Pass the authentication header for your backend to identify the user/cart
                        'satoken': localStorage.getItem("saToken")
                    }
                    // The body is empty because your backend reads the cart items from the current user's session (StpUtil).
                });
                const data = await response.json();

                if (response.ok && data.data && data.data.clientSecret) {
                    clientSecret = data.data.clientSecret;
                    
                    // --- Initialize Stripe Elements ---
                    // We initialize Elements using the clientSecret to configure the payment methods.
                    elements = stripe!.elements({ clientSecret });
                    
                    // Create and mount the Payment Element (which handles card, bank redirects, etc.)
                    const paymentElement = elements.create('payment');
                    paymentElement.mount(elementContainer);
                    
                    isLoading = false;
                } else {
                    message = 'Error preparing checkout: ' + (data.message || 'Unknown error. Check console for details.');
                    isLoading = false;
                }
            } catch (e: any) {
                message = `Failed to connect to backend: ${e.message}`;
                isLoading = false;
            }
        };

        initPayment();
    });

    // Function to confirm the payment when the user clicks the button
    function handleSubmit() {
        if (!stripe || !elements || !clientSecret) {
            message = "Payment service not initialized.";
            return;
        }

        isLoading = true;
        message = 'Processing payment... Do not close this window.';

        // Confirm the payment using the Elements UI and clientSecret
        stripe.confirmPayment({
            elements,
            confirmParams: {
                // This is the page the user lands on after a successful confirmation
                return_url: RETURN_URL,
            },
            // Use redirect: 'if_required' to handle 3D Secure or other redirects seamlessly
            redirect: 'if_required'
        }).then( res => {

            console.log( res );

            paymentSuccess = true;
            message = 'Payment Successful! Your order is being processed.';

            cartStore.clearCart();

            goto("/")

        }).catch( err => message = err.message || 'Payment failed.' )
        .finally( () => isLoading = false )
        

    }

</script>

<div class="{extraClass} p-6 bg-container-300 rounded-xl border border-gray-100">

    {#if !paymentSuccess}

        <!-- Stripe Elements Container -->
        <form on:submit|preventDefault={handleSubmit} class="h-full flex flex-col gap-3">
            <h2 class="text-3xl font-bold text-gray-800 pl-1.5">Payment Details</h2>

            <!-- Stripe Payment Element will be mounted here -->
            <div bind:this={elementContainer} class="p-4 border border-gray-300 rounded-lg mb-8 bg-gray-50 grow overflow-scroll">
                <!-- Content mounted by Stripe.js -->
            </div>

            <!-- Message Display -->
            {#if message}
                <div
                    class:bg-red-100={message.includes('Error') || message.includes('failed')} 
                    class:text-red-800={message.includes('Error') || message.includes('failed')}
                    class:bg-blue-100={!message.includes('Error') && !message.includes('failed')}
                    class:text-blue-800={!message.includes('Error') && !message.includes('failed')}
                >
                    {message}
                </div>
            {/if}

            <!-- Loading state -->
            {#if isLoading && !clientSecret}
                <p class="text-gray-600 w-full text-center box-border py-2">Securely connecting to payment provider...</p>
            {/if}

            <button
                type="submit"
                disabled={isLoading || !clientSecret}
                class="w-full py-4 rounded-lg text-text-50! font-bold text-lg transition duration-150 ease-in-out
                       {isLoading || !clientSecret ? 'bg-gray-400 cursor-not-allowed' : 'bg-accent-700 hover:bg-accent-800 focus:outline-none focus:ring-0 focus:ring-0 focus:ring-opacity-50'}"
            >
                {#if isLoading}
                    Completing Payment...
                {:else}
                    Pay and Place Order
                {/if}
            </button>
        </form>

    {/if}

</div>