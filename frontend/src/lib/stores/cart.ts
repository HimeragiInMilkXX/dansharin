import type { CartItem } from "$lib/types/types";
import axios from "axios";
import { writable, get } from "svelte/store";

interface CartState {

    items: CartItem[];
    isOpen: boolean;
    isInitialized: boolean;

}

function createCartStore() {

    const { subscribe, set, update } = writable<CartState>({

        items: [],
        isOpen: false,
        isInitialized: false,

    });

    return {

        subscribe,

        loadCart: () => {

            axios.get("http://localhost:8080/api/user/cart/get", { headers: { satoken: localStorage.getItem("saToken") } } )
                .then( res => {
                    
                    const cartItems = res.data.data.cartItems;
                    set( { items: cartItems, isOpen: true, isInitialized: true} );

                } )
                .catch( err => console.log(err))

        },

        clearCart: () => {

            update( currentCart => { currentCart.items = []; return currentCart })

        },

        updateItem: ( stockId: number, quantity: number ) => {

            axios.post( `http://localhost:8080/api/user/cart/update/${stockId}/${quantity}`, {}, { headers: { satoken: localStorage.getItem('saToken') } } )
                .then( res => {

                    const cartItems = res.data.data.cartItems;
                    set( { items: cartItems, isOpen: true, isInitialized: true} );

                } )
                .catch( err => console.log( err ) );

        },

        removeItem: ( stockId: number ) => {

            axios.delete( `http://localhost:8080/api/user/cart/delete/${stockId}`, { headers: { satoken: localStorage.getItem('saToken') } } )
                .then( res => {

                    const cartItems = res.data.data.cartItems;
                    set( { items: cartItems, isOpen: true, isInitialized: true} );

                } )
                .catch( err => console.log( err ) );

        },

        openCart: () => {

            update( currentCart => {

                if( currentCart.isInitialized )
                    currentCart.isOpen = true;

                return currentCart

            })

        },

        closeCart: () => {

            update( currentCart => {

                if( currentCart.isInitialized )
                    currentCart.isOpen = false;

                return currentCart

            })

        }

    }

}

export const cartStore = createCartStore();