"use client";

import { Minus, Plus } from "lucide-react";
import { MAX_QUANTITY } from "@/lib/cart";

type Props = { value: number; onChange: (value: number) => void; name: string };

export function Quantity({ value, onChange, name }: Props) {
  const button = "inline-flex size-9 items-center justify-center rounded-full transition-colors hover:bg-sand pointer-coarse:size-11 disabled:opacity-30";
  return (
    <div role="group" aria-label={`ចំនួន ${name}`} className="inline-flex items-center rounded-full border bg-soft">
      <button type="button" aria-label="បន្ថយ" disabled={value <= 1} onClick={() => onChange(value - 1)} className={button}>
        <Minus className="size-4" aria-hidden />
      </button>
      <span aria-live="polite" className="min-w-8 text-center font-heading font-semibold tabular-nums">{value}</span>
      <button type="button" aria-label="បន្ថែម" disabled={value >= MAX_QUANTITY} onClick={() => onChange(value + 1)} className={button}>
        <Plus className="size-4" aria-hidden />
      </button>
    </div>
  );
}
