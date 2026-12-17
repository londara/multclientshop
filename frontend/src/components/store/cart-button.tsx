"use client";

import { ShoppingBag } from "lucide-react";
import { showCart, useCart } from "@/lib/cart";

export function CartButton() {
  const count = useCart().reduce((sum, i) => sum + i.quantity, 0);
  return (
    <button
      type="button"
      aria-label={`កន្ត្រកទំនិញ ${count}`}
      onClick={() => showCart(true)}
      className="relative inline-flex size-11 items-center justify-center rounded-full bg-forest-dark transition-colors hover:bg-sage"
    >
      <ShoppingBag className="size-5" aria-hidden />
      {count > 0 && (
        <span className="absolute -top-1 -right-1 min-w-5 rounded-full bg-peach px-1 text-center font-heading text-xs leading-5 font-semibold text-peach-ink">
          {count}
        </span>
      )}
    </button>
  );
}
