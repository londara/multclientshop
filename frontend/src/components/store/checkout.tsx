"use client";

import { Banknote, CircleCheck, Wallet, Truck } from "lucide-react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useLayoutEffect, useState } from "react";
import { Button, buttonVariants } from "@/components/ui/button";
import { Empty, LoadError } from "@/components/shared/feedback";
import { RadioGroup, RadioGroupItem } from "@/components/ui/radio-group";
import { Skeleton } from "@/components/ui/skeleton";
import { SelectField, TextField } from "@/components/shared/fields";
import { clearCart, useCart } from "@/lib/cart";
import { api } from "@/lib/client-api";
import { dateFromNow, orderNumber, shortTime } from "@/lib/format";
import { notify } from "@/lib/notice";
import { codeOf } from "@/lib/messages";
import { phoneProblem } from "@/lib/phone";
import type { DeliveryTime, OrderPlaced } from "@/lib/types";
import { useAction, useInBrowser, useLoad } from "@/lib/use-api";
import { CartLines, Totals } from "./cart-lines";
import { useCartCheck } from "./use-cart-check";

const KEY = "checkoutKey";

/** The same key is sent again after a network problem, so only one order is created. */
function getCheckoutKey() {
  const saved = sessionStorage.getItem(KEY);
  if (saved) return saved;
  const key = newId();
  sessionStorage.setItem(KEY, key);
  return key;
}

/** crypto.randomUUID() needs HTTPS or localhost. This also works on a phone in the same Wi-Fi. */
function newId() {
  const b = crypto.getRandomValues(new Uint8Array(16));
  b[6] = (b[6] & 0x0f) | 0x40;
  b[8] = (b[8] & 0x3f) | 0x80;
  const hex = Array.from(b, (n) => n.toString(16).padStart(2, "0")).join("");
  return hex.replace(/^(.{8})(.{4})(.{4})(.{4})(.{12})$/, "$1-$2-$3-$4-$5");
}

export function Checkout() {
  const inBrowser = useInBrowser(); // the cart is only in the browser
  return inBrowser ? <CheckoutForm /> : <Skeleton className="h-96" />;
}

function CheckoutForm() {
  const router = useRouter();
  const items = useCart();
  const cart = useCartCheck(items);
  const { run, busy, fields } = useAction();
  const [done, setDone] = useState(false);
  const [phoneError, setPhoneError] = useState("");
  const [date, setDate] = useState(() => dateFromNow(1));
  const [slotId, setSlotId] = useState("");
  const slots = useLoad<DeliveryTime[]>(date ? `/api/store/delivery-slots?date=${date}` : null);

  // Next.js keeps this page in memory. Start fresh when the customer comes back
  useLayoutEffect(() => () => setDone(false), []);

  if (done) return <Skeleton className="h-96" />;
  if (items.length === 0)
    return (
      <div className="rounded-lg border bg-white">
        <Empty text="កន្ត្រករបស់អ្នកនៅទទេ។">
          <Link href="/products" className={buttonVariants()}>មើលផលិតផល</Link>
        </Empty>
      </div>
    );

  const allAvailable = cart.result?.items.every((i) => i.available) ?? false;
  const slot = slots.data?.find((s) => String(s.id) === slotId);

  async function submit(event: React.SubmitEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!cart.result || !cart.isCurrent || !slot) return;
    const form = new FormData(event.currentTarget);
    // No phone number, no order: the shop calls the customer before delivery
    const problem = phoneProblem(String(form.get("phone") ?? ""));
    setPhoneError(problem);
    if (problem) {
      event.currentTarget.querySelector<HTMLInputElement>("input[name=phone]")?.focus();
      notify(problem, true);
      return;
    }
    const expectedTotalCents = cart.result.totalCents; // the total that the customer sees
    await run(async () => {
      try {
        const order = await api<OrderPlaced>("POST", "/api/store/orders", {
          checkoutKey: getCheckoutKey(),
          name: form.get("name"),
          phone: form.get("phone"),
          address: form.get("address"),
          deliveryDate: date,
          deliverySlotId: slot.id,
          items,
          expectedTotalCents,
        });
        sessionStorage.removeItem(KEY);
        setDone(true);
        clearCart();
        notify(`បានកុម្ម៉ង់ ${orderNumber(order.orderNumber)} ដោយជោគជ័យ`);
        router.push(`/order/${order.trackingCode}?new=1`);
      } catch (e) {
        // Show the new prices, stock or times. The customer then confirms again
        if (["TOTAL_CHANGED", "OUT_OF_STOCK", "ITEM_UNAVAILABLE"].includes(codeOf(e))) cart.recheck();
        if (["SLOT_UNAVAILABLE", "DATE_IN_PAST"].includes(codeOf(e))) slots.reload();
        throw e;
      }
    });
  }

  const title = "mb-7 flex items-center gap-2 text-[22px] font-semibold";
  const icon = "inline-flex size-9 items-center justify-center rounded-full bg-leaf text-forest";
  const card = "rounded-lg border bg-white p-5 shadow-xs sm:p-10";

  return (
    <form onSubmit={submit} className="grid grid-cols-1 items-start gap-7 lg:grid-cols-[7fr_5fr] lg:gap-10">
      <div className="flex min-w-0 flex-col gap-7">
        <section className={card}>
          <h2 className={title}><span className={icon}><Truck className="size-4" aria-hidden /></span>ព័ត៌មានដឹកជញ្ជូន</h2>
          <div className="grid gap-4 sm:grid-cols-2">
            <TextField label="ឈ្មោះពេញ" name="name" required maxLength={100} autoComplete="name" placeholder="សុខ ដារ៉ា" error={fields.name} />
            <TextField
              label="លេខទូរស័ព្ទ"
              name="phone"
              type="tel"
              inputMode="tel"
              required
              maxLength={30}
              autoComplete="tel"
              placeholder="012 345 678"
              error={phoneError || fields.phone}
              onChange={() => phoneError && setPhoneError("")}
            />
            <TextField
              label="អាសយដ្ឋានដឹកជញ្ជូន"
              name="address"
              required
              maxLength={500}
              autoComplete="street-address"
              placeholder="ផ្ទះលេខ ១២, ផ្លូវ ២៧១, សង្កាត់ទឹកថ្លា, រាជធានីភ្នំពេញ"
              error={fields.address}
              className="sm:col-span-2"
            />
            <TextField
              label="ថ្ងៃដឹកជញ្ជូន"
              type="date"
              required
              min={dateFromNow(0)}
              value={date}
              onChange={(e) => setDate(e.target.value)}
              error={fields.deliveryDate}
            />
            <SelectField
              label="ម៉ោងដឹកជញ្ជូន"
              required
              value={slot ? slotId : ""}
              onChange={(e) => setSlotId(e.target.value)}
              disabled={!slots.data?.length}
              error={fields.deliverySlotId ?? (slots.data?.length === 0 ? "គ្មានម៉ោងទំនេរទេ សូមជ្រើសរើសថ្ងៃផ្សេង" : undefined)}
            >
              <option value="">{slots.loading ? "កំពុងផ្ទុក..." : "សូមជ្រើសរើសម៉ោង"}</option>
              {slots.data?.map((s) => (
                <option key={s.id} value={s.id}>{s.name} ({shortTime(s.startTime)} - {shortTime(s.endTime)})</option>
              ))}
            </SelectField>
          </div>
          {Boolean(slots.error) && <div className="mt-4"><LoadError error={slots.error} onRetry={slots.reload} /></div>}
        </section>

        <section className={card}>
          <h2 className={title}><span className={icon}><Wallet className="size-4" aria-hidden /></span>មធ្យោបាយទូទាត់</h2>
          <RadioGroup defaultValue="cod" aria-label="មធ្យោបាយទូទាត់">
            <label className="flex items-center gap-4 rounded-lg border-2 border-forest bg-leaf/40 p-4 font-semibold">
              <RadioGroupItem value="cod" className="size-5" />
              <Banknote className="size-5 text-forest" aria-hidden />
              បង់ប្រាក់ពេលទទួលទំនិញ (COD)
            </label>
          </RadioGroup>
        </section>
      </div>

      <section className={`${card} lg:sticky lg:top-24`}>
        <h2 className="border-b pb-4 text-[22px] font-semibold">សង្ខេបការកុម្ម៉ង់</h2>
        {cart.error ? <div className="py-4"><LoadError error={cart.error} onRetry={cart.recheck} /></div> : <CartLines items={items} result={cart.result} />}
        {cart.result && <div className="border-t pt-4"><Totals result={cart.result} waiting={!cart.isCurrent} /></div>}
        <div className="mt-6 flex flex-col gap-4">
          <Button type="submit" busy={busy} disabled={!cart.isCurrent || !allAvailable} size="lg" className="w-full">
            {!busy && <CircleCheck className="size-5" aria-hidden />}
            {busy ? "កំពុងផ្ញើ..." : "បញ្ជាក់ការកុម្ម៉ង់"}
          </Button>
        </div>
      </section>
    </form>
  );
}
