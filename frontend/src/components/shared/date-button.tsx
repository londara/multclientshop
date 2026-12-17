"use client";

import { CalendarDays } from "lucide-react";
import { dateText } from "@/lib/format";
import { cn } from "@/lib/utils";

type Props = { label: string; value: string; min?: string; max?: string; onChange: (value: string) => void; className?: string };

/**
 * Shows a date in Khmer, such as 17 ធ្នូ 2026. A click opens the calendar of the browser.
 * The real date field is on top but invisible, because its own text (mm/dd/yyyy) cannot be changed.
 */
export function DateButton({ label, value, min, max, onChange, className }: Props) {
  return (
    <span
      className={cn(
        "relative inline-flex h-9 items-center justify-between gap-2 rounded-full border border-[#b9ab94] bg-white px-4 text-sm whitespace-nowrap text-foreground transition-colors focus-within:border-ring focus-within:ring-3 focus-within:ring-ring/15 hover:border-forest pointer-coarse:h-11",
        className,
      )}
    >
      {dateText(value)}
      <CalendarDays className="size-4 text-muted-foreground" aria-hidden />
      <input
        type="date"
        required // no "clear" button: there is always a date
        aria-label={label}
        title={label}
        value={value}
        min={min}
        max={max}
        onClick={(e) => e.currentTarget.showPicker?.()}
        onChange={(e) => e.target.value && onChange(e.target.value)}
        className="absolute inset-0 size-full cursor-pointer opacity-0"
      />
    </span>
  );
}
