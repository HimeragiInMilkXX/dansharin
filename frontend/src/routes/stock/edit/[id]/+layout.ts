import type { Stock } from "$lib/types/types";
import type { LayoutLoad } from "./$types";
import axios from 'axios';

export const load: LayoutLoad = async ( { params } ) => {

    const id = params.id;
    const res = await axios.get(`http://localhost:8080/api/stock/get/${id}`);
    const stock: Stock = res.data.data.stock;

    return { image: stock.images[0] }

}