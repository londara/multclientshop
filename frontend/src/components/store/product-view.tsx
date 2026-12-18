"use client";

import { CircleCheck, ShoppingCart } from "lucide-react";
import { useState } from "react";
import { Photo } from "@/components/shared/photo";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { addToCart, showCart } from "@/lib/cart";
import { tellAdded } from "./added";
import { money, shortMoney } from "@/lib/format";
import type { ProductDetail } from "@/lib/types";
import { cn } from "@/lib/utils";
import { Quantity } from "./quantity";

export function ProductView({ product }: { product: ProductDetail }) {
  const firstSize = product.variants.find((v) => !v.soldOut) ?? product.variants[0];
  const [sizeId, setSizeId] = useState(firstSize.variantId);
  const [quantity, setQuantity] = useState(1);
  const [photo, setPhoto] = useState(0);

  // The sizes can change after a refresh, so always look in the newest list
  const size = product.variants.find((v) => v.variantId === sizeId) ?? firstSize;
  const image = product.images[photo] ?? product.images[0];

  function add() {
    if (!tellAdded(addToCart(size.variantId, quantity), `${product.name} (${size.sizeName})`)) return;
    setQuantity(1);
    showCart(true);
  }

  return (
    <div className="grid items-start gap-8 lg:grid-cols-2 lg:gap-10">
      <div className="flex flex-col gap-4">
        <Photo src={image?.imageUrl ?? null} alt={image?.altText ?? product.name} first className="aspect-square rounded-lg border" />
        {product.images.length > 1 && (
          <ul className="grid grid-cols-3 gap-4">
            {product.images.map((i, n) => (
              <li key={i.imageUrl}>
                <button
                  type="button"
                  aria-label={`រូបភាពទី ${n + 1}`}
                  aria-pressed={i === image}
                  onClick={() => setPhoto(n)}
                  className={cn("block w-full overflow-hidden rounded-lg border transition-colors hover:border-sage", i === image && "border-forest ring-1 ring-forest")}
                >
                  <Photo src={i.smallImageUrl} alt="" className="aspect-square" />
                </button>
              </li>
            ))}
          </ul>
        )}
      </div>

      <div className="flex flex-col gap-7 rounded-lg border bg-white p-6 shadow-xs sm:p-10">
        <div className="flex flex-col items-start gap-2">
          <Badge className={size.soldOut ? "bg-danger-soft text-danger-ink" : "bg-peach text-peach-ink"}>
            {size.soldOut ? "អស់ស្តុក" : <><CircleCheck aria-hidden /> មានក្នុងស្តុក</>}
          </Badge>
          <h1 className="text-[28px] font-bold sm:text-4xl">{product.name}</h1>
          <p className="font-heading text-2xl font-bold text-price tabular-nums sm:text-[28px]">
            {money(size.priceCents)}
            {product.unitLabel && <span className="text-base font-normal text-muted-foreground"> / {product.unitLabel}</span>}
          </p>
        </div>

        {product.description && <p className="text-muted-foreground text-lines">{product.description}</p>}

        <fieldset>
          <legend className="mb-2 text-sm font-semibold">ជ្រើសរើសទំហំ</legend>
          <div className="flex flex-wrap gap-2">
            {product.variants.map((v) => (
              <button
                key={v.variantId}
                type="button"
                aria-pressed={v === size}
                disabled={v.soldOut}
                onClick={() => setSizeId(v.variantId)}
                className={cn(
                  "h-10 rounded-full border bg-soft px-7 font-heading text-sm font-semibold transition-colors hover:bg-sand disabled:line-through disabled:opacity-50 pointer-coarse:h-11",
                  v === size && "border-forest bg-forest text-white hover:bg-forest",
                )}
              >
                {v.sizeName} ({shortMoney(v.priceCents)})
              </button>
            ))}
          </div>
        </fieldset>

        <div className="flex items-center gap-4">
          <span className="font-heading text-sm font-semibold">ចំនួន</span>
          <Quantity value={quantity} onChange={setQuantity} name={product.name} />
        </div>

        {/* Stays visible at the bottom of a phone */}
        <div className="sticky bottom-3 z-10 -mt-3">
          <Button size="lg" onClick={add} disabled={size.soldOut} className="w-full max-sm:shadow-lg">
            <ShoppingCart aria-hidden />{size.soldOut ? "អស់ស្តុក" : "ដាក់ក្នុងកន្ត្រក"}
          </Button>
        </div>
      </div>
    </div>
  );
}
