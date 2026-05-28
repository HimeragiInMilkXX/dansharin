<script lang="ts">

    import Label from "$lib/components/ui/label/label.svelte";
    import Button from "$lib/components/ui/button/button.svelte";
    import Input from "$lib/components/ui/input/input.svelte";
    import { ShoppingBag } from "lucide-svelte";
    import axios from "axios";
    import { authStore } from "$lib/stores/auth";
    import { sellerStore } from "$lib/stores/seller";
    import { goto } from "$app/navigation";

    let identifier = ''
    let password = '';
    
    function submit() {

        axios.post( 'http://localhost:8080/api/auth/login', {

            identifier: identifier,
            password: password

        })
        .then( ( res ) => {
            
            const data = res.data;
            if( data.success ) {

                localStorage.setItem('saToken', data.data.token )
                authStore.login();
                sellerStore.checkIsSeller();
                goto('/');

            }

        } )
        .catch( ( err ) => console.log( err ) );

    }

</script>

<form class="flex flex-col gap-3 box-border w-1/4 bg-container-300 px-10 py-12 rounded-2xl items-center" on:submit|preventDefault={submit}>

    <div class="mb-3 flex flex-col gap-2 items-center w-3/4">
        <ShoppingBag size="96"/>
        <h1 class="text-3xl font-bold text-center"> Start shopping! </h1>
        <p class="text-center"> Login to continue your adventure around the world! Click <a href="/auth/register" class="underline text-accent-600!">here to register</a> if you dont already have an account! </p>
    </div>

    <div class="flex flex-col gap-2 w-full">

        <Label> Email / Username </Label>
        <Input type="text" placeholder="Enter your Email / Username" required bind:value={identifier} class="bg-secondary-50 border-none"></Input>

    </div>

    <div class="flex flex-col gap-2 w-full">

        <Label> Password </Label>
        <Input type="password" placeholder="Enter a password" required bind:value={password} minlength={8} class="bg-secondary-50 border-none"></Input>

    </div>
    
    <Button type="submit" class="mt-4 bg-accent-600 hover:bg-accent-700 text-text-100! w-full"> Login </Button>

</form>