<script lang="ts">

    import { goto } from "$app/navigation";
    import axios from "axios";
    import Label from "$lib/components/ui/label/label.svelte";
    import Input from "$lib/components/ui/input/input.svelte";
    import Textarea from "$lib/components/ui/textarea/textarea.svelte";
    import Button, { buttonVariants } from "$lib/components/ui/button/button.svelte";
    import * as Select from "$lib/components/ui/select/index.js";
    import * as AlertDialog from "$lib/components/ui/alert-dialog/index.js";

    import { Settings, Trash } from "lucide-svelte";
    import { page } from "$app/stores";
    import type { Stock } from "$lib/types/types";
    import { onMount } from "svelte";

    export let stock: Stock;

    // Form Data
    let name = "";
    let category: string | undefined = undefined;
    let description = "";
    let price = 1;

    function matchFieldWithDefault( stock: Stock ) {

        name = stock.name;
        category = stock.category;
        description = stock.description;
        price = stock.price;

    }

    $: matchFieldWithDefault(stock)

    let images: FileList;

    function submit() {

        const formData = new FormData();

        formData.append('data', new Blob([JSON.stringify({

            name: name,
            category: category ? ( category === "Miscellaneous" ? "MISC" : category?.toUpperCase() ): "MISC",
            description: description,
            price: price

        } ) ], { type: "application/json" } ) )

        if( images )
            for( const image of images )
                formData.append( "files", image );

        axios.post( `http://localhost:8080/api/stock/edit/${stock.id}`, formData, {

            headers: {

                "Content-Type": "multipart/form-data",
                satoken: localStorage.getItem( 'saToken' )

            }

        })
        .then( ( res ) => { goto( `/stock/view/${stock.id}` ) } )
        .catch( err => {
            console.log( err );
            alert(`Failed: ${err}`);
            goto("/seller/mypage")
        } );

    }

    function removeStock() {

        axios.post( `http://localhost:8080/api/stock/remove/${stock.id}`, {}, {

            headers: {

                satoken: localStorage.getItem( 'saToken' )

            }

        })
        .then( ( res ) => { console.log("Stock removed!"); goto( '/seller/mypage' ) } )
        .catch( err => {
            console.log( err );
            alert(`Failed: ${err}`);
            goto("/seller/mypage")
        } );

    }

    // IMAGES CHECK
    $: if( images?.length > 5 ) {

        alert("You can't upload more than 5 images");
        images = new DataTransfer().files;

    }

</script>

<form class="flex flex-col gap-3 box-border w-2/5 bg-container-300 px-10 py-12 rounded-2xl items-center" on:submit|preventDefault={submit}>

    <div class="mb-3 flex flex-col gap-2 items-center w-full">
        <Settings size="96"/>
        <h1 class="text-3xl font-bold text-center"> Edit Stock </h1>
        <p class="text-center"> Update only relevant fields and press save, changes will be reflected soon </p>
    </div>

    <div class="flex flex-col gap-2 w-full">

        <Label for="name"> Product Name </Label>
        <Input id="name" type="text" placeholder="Enter name of the product" bind:value={name} class="bg-secondary-50 border-none"></Input>

    </div>

    <div class="flex flex-col gap-2 w-full">

        <Label> Category </Label>
        <Select.Root type="single" bind:value={category}>
            <Select.Trigger class="w-full bg-secondary-50 border-none">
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

        <Label for="description"> Description </Label>
        <Textarea id="description" placeholder="Enter description of the product" bind:value={description} class="resize-none bg-secondary-50 border-none h-18" style="max-height: 6rem !important; scrollbar-width: thin"></Textarea>

    </div>

    <div class="flex flex-col gap-2 w-full">

        <Label for="price"> Price </Label>
        <Input id="price" type="number" placeholder="Enter name of the product" bind:value={price} min={1} inputmode="decimal" step=".01" class="bg-secondary-50 border-none"
            onblur={ (e) => {

                if( !price || price <= 0 ) {

                    alert( "Price must be equal to or more than 0, why don't you consider voluntary work?")
                    price = 1;

                }

            }}
        ></Input>

    </div>

    <div class="flex flex-col gap-2 w-full">

        <Label for="images"> Product Images(Upload at least 1 and not more than 5) </Label>
        <Input id="images" type="file" class="bg-secondary-50 border-none" style="line-height: 1.7" multiple bind:files={images} accept="image/*"></Input>

    </div>

    <div class="flex gap-1.5 items-center mt-4 w-full box-border">

        <AlertDialog.Root>
            <AlertDialog.Trigger type="button" class="{buttonVariants({ variant: "outline" })} bg-red-200 border-none p-0! aspect-square hover:bg-red-300">
                <Trash size={20} class="stroke-text-700"/>
            </AlertDialog.Trigger>
            <AlertDialog.Content>
                <AlertDialog.Header>
                <AlertDialog.Title>Are you sure?</AlertDialog.Title>
                <AlertDialog.Description>
                    Please be reminded that you are responsible to handle all orders before removing, and changes cannot be reverted once done
                </AlertDialog.Description>
                </AlertDialog.Header>
                <AlertDialog.Footer>
                    <AlertDialog.Cancel type="button"> Cancel </AlertDialog.Cancel>
                    <Button type="button" variant="outline" onclick={() => removeStock()} class="bg-red-200 border-none aspect-square hover:bg-red-300"> Remove </Button>
                </AlertDialog.Footer>
            </AlertDialog.Content>
        </AlertDialog.Root>
        
        <Button type="submit" class="bg-accent-600 hover:bg-accent-700 text-text-100! grow"> Save Changes </Button>

    </div>

</form>