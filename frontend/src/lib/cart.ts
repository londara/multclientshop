"use client";

import { useSyncExternalStore } from "react";

export type CartItem = { variantId: number; quantity: number };

// The limits of Spring Boot
export const MAX_QUANTITY = 99;
const MAX_SIZES = 50;

const KEY = "cart";
const EMPTY: CartItem[] = [];
const listeners = new Set<() => void>();
let savedText: string | null = null;
let savedItems: CartItem[] = EMPTY;

function parse(text: string | null): CartItem[] {
  try {
    const items: unknown = text ? JSON.parse(text) : EMPTY;
    if (!Array.isArray(items)) return EMPTY;
    return items.filter((i) => Number.isInteger(i?.variantId) && Number.isInteger(i?.quantity) && i.quantity > 0);
  } catch {
    return EMPTY;
  }
}

function read(): CartItem[] {
  const text = localStorage.getItem(KEY);
  if (text !== savedText) {
    savedText = text;
    savedItems = parse(text);
  }
  return savedItems;
}

function write(items: CartItem[]) {
  localStorage.setItem(KEY, JSON.stringify(items));
  listeners.forEach((update) => update());
}

function subscribe(update: () => void) {
  listeners.add(update);
  window.addEventListener("storage", update); // another tab changed the cart
  return () => {
    listeners.delete(update);
    window.removeEventListener("storage", update);
  };
}

/** The cart remembers which size and how many. Prices always come from Spring Boot. */
export const useCart = () => useSyncExternalStore(subscribe, read, () => EMPTY);

export function setQuantity(variantId: number, quantity: number) {
  const items = read();
  const next = { variantId, quantity: Math.min(quantity, MAX_QUANTITY) };
  if (quantity < 1) write(items.filter((i) => i.variantId !== variantId));
  else if (items.some((i) => i.variantId === variantId)) write(items.map((i) => (i.variantId === variantId ? next : i)));
  else if (items.length < MAX_SIZES) write([...items, next]);
}

export function addToCart(variantId: number, quantity = 1) {
  const now = read().find((i) => i.variantId === variantId)?.quantity ?? 0;
  setQuantity(variantId, now + quantity);
}

export const clearCart = () => write([]);

// ---------- Is the cart drawer open? ----------
let open = false;
const drawerListeners = new Set<() => void>();

export function showCart(value: boolean) {
  open = value;
  drawerListeners.forEach((update) => update());
}

export const useCartOpen = () =>
  useSyncExternalStore(
    (update) => {
      drawerListeners.add(update);
      return () => drawerListeners.delete(update);
    },
    () => open,
    () => false,
  );
