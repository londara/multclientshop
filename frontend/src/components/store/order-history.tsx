"use client";

import { ChevronRight, PackageSearch } from "lucide-react";
import Link from "next/link";
import { useState } from "react";
import { TextField } from "@/components/shared/fields";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { api } from "@/lib/client-api";
import { dateText, money, momentText, orderNumber } from "@/lib/format";
import { markOpenedFromList } from "@/lib/order-nav";
import { phoneProblem } from "@/lib/phone";
import { STATUS_COLOR, STATUS_TEXT } from "@/lib/status";
import type { CustomerOrder } from "@/lib/types";
import { useAction } from "@/lib/use-api";

/** "1004", "#ORD-1004" or "ord 1004" -> 1004. null when there is no number. */
function readOrderNumber(text: string) {
  const digits = text.replace(/\D/g, "");
  return digits && digits.length <= 9 ? Number(digits) : null;
}

type By = "phone" | "number";

/**
 * The customer's orders, without an account: search by phone (all its orders) or by order number (that one).
 * The phone stays in this page only: never in the URL or in the browser storage.
 */
export function OrderHistory() {
  const { run, busy, fields } = useAction();
  const [by, setBy] = useState<By>("phone");
  const [wrong, setWrong] = useState("");
  const [orders, setOrders] = useState<CustomerOrder[] | null>(null);

  async function submit(event: React.SubmitEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const text = String(form.get("search") ?? "");
    const number = readOrderNumber(text);
    const problem = by === "phone" ? phoneProblem(text) : number ? "" : "សូមបញ្ចូលលេខការកុម្ម៉ង់ ឧ. 1004";
    setWrong(problem);
    if (problem) return;
    const body = by === "phone" ? { phone: text } : { orderNumber: number };
    await run(async () => {
      setOrders(await api<CustomerOrder[]>("POST", "/api/store/order-history", body));
    });
  }

  if (orders)
    return (
      <div className="flex flex-col gap-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <p className="text-muted-foreground">មាន {orders.length} ការកុម្ម៉ង់ ពីថ្មីទៅចាស់</p>
          <Button variant="outline" onClick={() => setOrders(null)}>ស្វែងរកលេខផ្សេង</Button>
        </div>
        <ul className="flex flex-col gap-3">
          {orders.map((o) => (
            <li key={o.trackingCode}>
              <Link
                href={`/order/${o.trackingCode}?from=orders`}
                onClick={markOpenedFromList}
                className="group flex items-center gap-4 rounded-lg border bg-white p-4 transition-colors hover:border-sage sm:p-5"
              >
                <div className="flex min-w-0 flex-1 flex-col gap-1.5">
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="font-heading font-semibold">{orderNumber(o.orderNumber)}</span>
                    <Badge className={STATUS_COLOR[o.status]}>{STATUS_TEXT[o.status]}</Badge>
                  </div>
                  <p className="truncate text-sm">
                    {o.items.map((i) => `${i.name} (${i.size}) x ${i.quantity}`).join(", ")}
                  </p>
                  <p className="text-sm text-muted-foreground">
                    កុម្ម៉ង់នៅ {momentText(o.createdAt)} · ដឹកជញ្ជូន {dateText(o.deliveryDate)}, {o.deliveryTime}
                  </p>
                </div>
                <span className="font-heading font-bold text-price tabular-nums">{money(o.totalCents)}</span>
                <ChevronRight className="size-5 shrink-0 text-muted-foreground transition-transform group-hover:translate-x-0.5" aria-hidden />
              </Link>
            </li>
          ))}
        </ul>
      </div>
    );

  return (
    <form onSubmit={submit} noValidate className="flex flex-col gap-5 rounded-lg border bg-white p-5 shadow-xs sm:p-8">
      <div className="flex items-start gap-3">
        <span className="inline-flex size-10 shrink-0 items-center justify-center rounded-full bg-leaf text-forest">
          <PackageSearch className="size-5" aria-hidden />
        </span>
        <p className="text-sm text-muted-foreground">
          ស្វែងរកដោយលេខទូរស័ព្ទ ដើម្បីមើលការកុម្ម៉ង់ទាំងអស់ ឬដោយលេខការកុម្ម៉ង់ ដើម្បីមើលការកុម្ម៉ង់មួយនោះ។ មិនចាំបាច់ចូលគណនីទេ។
        </p>
      </div>
      <div role="group" aria-label="ស្វែងរកដោយ" className="grid grid-cols-2 gap-1 rounded-lg bg-soft p-1 sm:self-start">
        {([["phone", "លេខទូរស័ព្ទ"], ["number", "លេខការកុម្ម៉ង់"]] as const).map(([value, text]) => (
          <button
            key={value}
            type="button"
            aria-pressed={by === value}
            onClick={() => {
              setBy(value);
              setWrong("");
            }}
            className={`min-h-11 rounded-md px-4 font-heading text-sm font-semibold transition-colors ${by === value ? "bg-white text-forest shadow-xs" : "text-muted-foreground hover:text-forest"}`}
          >
            {text}
          </button>
        ))}
      </div>
      {by === "phone" ? (
        <TextField
          key="phone"
          label="លេខទូរស័ព្ទ"
          name="search"
          type="tel"
          inputMode="tel"
          maxLength={30}
          autoComplete="tel"
          placeholder="012 345 678"
          hint="លេខដែលអ្នកបានប្រើពេលកុម្ម៉ង់"
          error={wrong || fields.phone}
        />
      ) : (
        <TextField
          key="number"
          label="លេខការកុម្ម៉ង់"
          name="search"
          inputMode="numeric"
          maxLength={20}
          placeholder="ឧ. 1004 ឬ #ORD-1004"
          hint="លេខនេះបង្ហាញបន្ទាប់ពីការកុម្ម៉ង់ ដូចជា #ORD-1004"
          error={wrong || fields.orderNumber}
        />
      )}
      <Button type="submit" size="lg" busy={busy} className="self-start">មើលការកុម្ម៉ង់</Button>
    </form>
  );
}
