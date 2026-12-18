"use client";

import { useRouter } from "next/navigation";
import { Button } from "@/components/ui/button";
import { addToCart, showCart } from "@/lib/cart";
import { tellAdded } from "./added";
import { api } from "@/lib/client-api";
import type { ProductDetail } from "@/lib/types";
import { useAction } from "@/lib/use-api";

/** One size: adds it now. More sizes: the customer chooses on the product page. */
export function QuickAdd({ productId, name, soldOut }: { productId: number; name: string; soldOut: boolean }) {
  const router = useRouter();
  const { run, busy } = useAction({ quiet: true }); // a problem opens the product page instead

  async function add() {
    const worked = await run(async () => {
      const { variants } = await api<ProductDetail>("GET", `/api/store/products/${productId}`);
      if (variants.length === 1 && !variants[0].soldOut) {
        if (tellAdded(addToCart(variants[0].variantId), name)) showCart(true);
      } else router.push(`/products/${productId}`);
    });
    if (!worked) router.push(`/products/${productId}`);
  }

  return (
    <Button variant="secondary" busy={busy} disabled={soldOut} onClick={add} className="relative h-9 w-full px-2 text-xs pointer-coarse:h-11">
      {soldOut ? "អស់ស្តុក" : "ដាក់ក្នុងកន្ត្រក"}
    </Button>
  );
}
