export interface Stock {

    category: Category;
    createdAt: Date;
    description: string;
    id: number;
    images: string[];
    name: string;
    price: number;
    updatedAt: Date;
    user: User;

}

export interface Rating {

    id: number;
    user: User;
    rating: number;
    comment: string;
    createdAt: string;

}

export interface CartItem {

    id: number;
    quantity: number;
    stock: Stock;

}

export interface User {

    email: string;
    userId: number;
    username: string;
    createdAt: string;

}

export interface Seller {

    id: number;
    onBoardingComplete: boolean;
    createdAt: number;
    stripeAccountId: string;
    user: User;

}

export type Category = "BOOKS" | "MISC" | "CLOTHING" | "ELECTRONICS" | "FOOD";

export interface Order {

    delivered: boolean;
    id: number;
    lastUpdateAt: string;
    messageFromSeller: string;
    orderedAt: string;
    quantity: number;
    seller: Seller;
    user: User;
    stock: Stock;
    completed: boolean;

}