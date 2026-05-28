import axios from "axios";
import { writable } from "svelte/store";

interface SellerStore {

    isSeller: boolean;
    email: string;
    country: string;

}

function createSellerStore() {

    const { subscribe, set, update } = writable<SellerStore>({

        isSeller: false,
        email: "",
        country: ""

    });

    return {

        subscribe,

        checkIsSeller: () => {

            axios.get( 'http://localhost:8080/api/payments/sellers/status', { headers: { satoken: localStorage.getItem('saToken') } } )
                .then( ( res ) => {

                    const data = res.data.data;

                    if( data.canAcceptPayments && data.onboardingComplete ) update( currentData => { currentData.isSeller = true; return currentData;})

                } )
                .catch( ( err ) => {
                    console.log( err )
                } )

        }
    }

}

export const sellerStore = createSellerStore();