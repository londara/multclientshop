"use client";

import { ArrowRight, ShoppingBag } from "lucide-react";
import Link from "next/link";
import { useLayoutEffect } from "react";
import { Button, buttonVariants } from "@/components/ui/button";
import { Dialog } from "@/components/shared/dialog";
import { Empty, LoadError } from "@/components/shared/feedback";
import { showCart, useCart, useCartOpen } from "@/lib/cart";
import { CartLines, Totals } from "./cart-lines";
import { useCartCheck } from "./use-cart-check";

export function CartDrawer() {
  const open = useCartOpen();
  const count = useCart().reduce((sum, i) => sum + i.quantity, 0);
  // Close it when the customer leaves the page. This must stay here and not in CartContent:
  // "npm run dev" runs the cleanup once when a component appears, so the cart would close at once
  useLayoutEffect(() => () => showCart(false), []);

  return (
    <Dialog open={open} onClose={() => showCart(false)} title={count > 0 ? `កន្ត្រកទំនិញ (${count})` : "កន្ត្រកទំនិញ"} side="right">
      <CartContent />
    </Dialog>
  );
}

function CartContent() {
  const items = useCart();
  const { result, error, isCurrent, recheck } = useCartCheck(items);

  if (items.length === 0)
    return (
      <div className="my-auto">
        <Empty text="កន្ត្រករបស់អ្នកនៅទទេ។" Icon={ShoppingBag}>
          <Link href="/products" onClick={() => showCart(false)} className={buttonVariants()}>មើលផលិតផល</Link>
        </Empty>
      </div>
    );

  return (
    <>
      <div className="-mx-5 -mt-5 min-h-0 flex-1 overflow-y-auto overscroll-contain px-5">
        {error ? <LoadError error={error} onRetry={recheck} /> : <CartLines items={items} result={result} />}
      </div>
      <div className="-mx-5 -mb-5 flex flex-col gap-3 border-t bg-cream p-5 pb-[max(1.25rem,env(safe-area-inset-bottom))]">
        {result && <Totals result={result} waiting={!isCurrent} />}
        <Link href="/checkout" onClick={() => showCart(false)} className={buttonVariants({ size: "lg" })}>បន្តទៅការកុម្ម៉ង់<ArrowRight aria-hidden /></Link>
        <Button variant="outline" onClick={() => showCart(false)}>ទិញបន្ថែម</Button>
      </div>
    </>
  );
}
