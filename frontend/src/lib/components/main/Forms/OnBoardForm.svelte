<script lang="ts">

    import Label from "$lib/components/ui/label/label.svelte";
    import Input from "$lib/components/ui/input/input.svelte";
    import Button from "$lib/components/ui/button/button.svelte";
    import axios from "axios";
    import { Shell } from "lucide-svelte";

    let email: String;
    let country: String;

    let url: string;

    let generatingOnBoardLink: boolean = false;
    let linkGenerated: boolean = false;

    function submit() {

        generatingOnBoardLink = true;

        axios.post( 'http://localhost:8080/api/payments/sellers/onboard', { email: email, country: country }, { headers: { satoken: localStorage.getItem("saToken") } } )
            .then( res => {
                generatingOnBoardLink = false
                url = res.data.data.onboardingUrl
                linkGenerated = true;
            } )
            .catch( err => {
                
                console.log( err );
                alert( "An Error occured, please contact us!")
                generatingOnBoardLink = false;

            } )

    }

</script>

<form class="flex flex-col gap-3 box-border w-1/4 bg-container-300 px-10 py-12 rounded-2xl items-center" on:submit|preventDefault={submit}>

    <div class="mb-3 flex flex-col gap-2 items-center w-3/4">
        <Shell size="96" />
        <h1 class="text-3xl font-bold text-center"> Start selling! </h1>
        <p class="text-center"> Start selling and manage your income on AnGrocery! </p>
    </div>

    <div class="w-full flex flex-col gap-3 items-center {(generatingOnBoardLink || linkGenerated) && 'pointer-events-none opacity-70'}">
        <div class="flex flex-col gap-2 w-full">
            <Label> Email for payment </Label>
            <Input type="email" placeholder="Enter a valid email" required bind:value={email} class="bg-secondary-50 border-none"></Input>
        </div>
        <div class="flex flex-col gap-2 w-full">
            <Label> Country </Label>
            <Input type="text" placeholder="Enter a country" required bind:value={country} minlength={2} class="bg-secondary-50 border-none"></Input>
        </div>
    </div>
    
    {#if !generatingOnBoardLink && !linkGenerated}
        <Button type="submit" class="mt-4 bg-accent-600 hover:bg-accent-700 text-text-100! w-full"> Proceed </Button>
    {:else if !generatingOnBoardLink && linkGenerated}
        <Button class="mt-4 bg-accent-600 hover:bg-accent-700 text-text-100! w-full"> <a href={url} class="text-text-100!">Complete remaining procedure</a> </Button>
    {:else if generatingOnBoardLink && !linkGenerated}
        <Button class="mt-4 bg-secondary-400 hover:bg-secondary-400 text-text-100! w-full"> Generating Information... </Button>
    {/if}

</form>