"use client";

import { Trash2 } from "lucide-react";
import Link from "next/link";
import { IconButton } from "@/components/shared/icon-button";
import { Photo } from "@/components/shared/photo";
import { setQuantity, showCart, type CartItem } from "@/lib/cart";
import { money } from "@/lib/format";
import { notify } from "@/lib/notice";
import type { CartLine, CartResult } from "@/lib/types";
import { Quantity } from "./quantity";

/** The order and the numbers come from the cart, and the details from Spring Boot. */
export function CartLines({ items, result }: { items: CartItem[]; result?: CartResult }) {
  return (
    <ul className="divide-y divide-line">
      {items.map((item) => (
        <Line key={item.variantId} item={item} line={result?.items.find((l) => l.variantId === item.variantId)} />
      ))}
    </ul>
  );
}

function Line({ item, line }: { item: CartItem; line?: CartLine }) {
  const name = line?.name ?? (line ? "ទំនិញនេះឈប់លក់ហើយ" : "កំពុងផ្ទុក...");
  return (
    <li className="flex gap-4 py-4">
      <Photo src={line?.imageUrl ?? null} alt="" className="size-20 shrink-0 rounded-lg border" />
      <div className="min-w-0 flex-1">
        <div className="flex items-start justify-between gap-2">
          <div className="min-w-0">
            <p className="font-heading font-semibold">
              {line?.productId && line.available ? (
                <Link href={`/products/${line.productId}`} onClick={() => showCart(false)} className="hover:underline">{name}</Link>
              ) : name}
            </p>
            {line?.size && <p className="text-sm text-muted-foreground">ទំហំ: {line.size}</p>}
          </div>
          <IconButton label={`ដកចេញ ${name}`} onClick={() => { setQuantity(item.variantId, 0); notify(line?.name ? `បានដក ${line.name} ចេញពីកន្ត្រក` : "បានដកចេញពីកន្ត្រក"); }}>
            <Trash2 className="size-4" aria-hidden />
          </IconButton>
        </div>
        {line && !line.available && (
          <p className="text-sm text-destructive">
            {line.name ? "អស់ស្តុក ឬមិនគ្រប់ចំនួន។ សូមបន្ថយចំនួន ឬដកចេញ។" : "សូមដកចេញពីកន្ត្រក។"}
          </p>
        )}
        {line?.name !== null && (
          <div className="mt-2 flex items-center justify-between gap-2">
            <Quantity value={item.quantity} onChange={(n) => setQuantity(item.variantId, n)} name={name} />
            {line && <span className="font-heading font-semibold tabular-nums">{money(line.unitPriceCents * item.quantity)}</span>}
          </div>
        )}
      </div>
    </li>
  );
}

export function Totals({ result, waiting }: { result: CartResult; waiting: boolean }) {
  return (
    <dl className={`flex flex-col gap-2 text-sm transition-opacity ${waiting ? "opacity-40" : ""}`}>
      <div className="flex justify-between"><dt className="text-muted-foreground">តម្លៃសរុបរង</dt><dd className="tabular-nums">{money(result.subtotalCents)}</dd></div>
      <div className="flex justify-between">
        <dt className="text-muted-foreground">ថ្លៃដឹកជញ្ជូន</dt>
        <dd className="tabular-nums">{result.deliveryFeeCents === 0 && result.subtotalCents > 0 ? "ឥតគិតថ្លៃ" : money(result.deliveryFeeCents)}</dd>
      </div>
      <div className="mt-2 flex items-center justify-between border-t pt-4">
        <dt className="font-heading text-base font-semibold">សរុបត្រូវបង់</dt>
        <dd className="font-heading text-[22px] font-bold text-price tabular-nums">{money(result.totalCents)}</dd>
      </div>
    </dl>
  );
}
