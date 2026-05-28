<script lang="ts">

    import Label from "$lib/components/ui/label/label.svelte";
    import Input from "$lib/components/ui/input/input.svelte";
    import Button from "$lib/components/ui/button/button.svelte";
    import axios from "axios";
    import { goto } from "$app/navigation";
  import CenterLayout from "$lib/components/layout/CenterLayout.svelte";
  import OnBoardForm from "$lib/components/main/Forms/OnBoardForm.svelte";

    let email: String;
    let country: String;

    let url: string;

    function submit() {

        axios.post( 'http://localhost:8080/api/payments/sellers/onboard', { email: email, country: country }, { headers: { satoken: localStorage.getItem("saToken") } } )
            .then( res => url = res.data.data.onboardingUrl )
            .catch( err => console.log( err ) )

    }

</script>

<CenterLayout>

    <OnBoardForm/>

</CenterLayout>