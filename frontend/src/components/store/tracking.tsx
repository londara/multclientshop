"use client";

import { ArrowLeft, Check, CircleCheck } from "lucide-react";
import Link from "next/link";
import { useParams, useRouter, useSearchParams } from "next/navigation";
import { buttonVariants } from "@/components/ui/button";
import { Empty, LoadError } from "@/components/shared/feedback";
import { Skeleton } from "@/components/ui/skeleton";
import { dateText, money, momentText, orderNumber } from "@/lib/format";
import { codeOf } from "@/lib/messages";
import { takeOpenedFromList } from "@/lib/order-nav";
import { STATUS_TEXT } from "@/lib/status";
import type { OrderStatus, Tracking as Order } from "@/lib/types";
import { useLoad } from "@/lib/use-api";

const STEPS: OrderStatus[] = ["pending", "preparing", "delivering", "completed"];

export function Tracking() {
  const { code } = useParams<{ code: string }>();
  const search = useSearchParams();
  const isNew = search.get("new") === "1";
  const fromList = search.get("from") === "orders";
  const router = useRouter();
  const { data: order, error, reload } = useLoad<Order>(`/api/store/orders/${code}`);

  if (codeOf(error) === "NOT_FOUND")
    return (
      <Empty text="រកមិនឃើញការកុម្ម៉ង់នេះទេ។ សូមពិនិត្យតំណភ្ជាប់ម្តងទៀត។">
        <Link href="/" className={buttonVariants({ variant: "secondary" })}>ត្រឡប់ទៅទំព័រដើម</Link>
      </Empty>
    );
  if (error) return <LoadError error={error} onRetry={reload} />;
  if (!order) return <Skeleton className="h-96" />;

  const now = STEPS.indexOf(order.status);

  const back = "inline-flex min-h-11 items-center gap-2 self-start text-sm font-semibold hover:underline";

  return (
    <div className="flex flex-col gap-6">
      {/* From the list: go back to it, so the search result is still there. Otherwise open the list */}
      {fromList ? (
        <button
          type="button"
          className={back}
          onClick={() => (takeOpenedFromList() ? router.back() : router.push("/orders"))}
        >
          <ArrowLeft className="size-4" aria-hidden />ត្រឡប់ទៅការកុម្ម៉ង់
        </button>
      ) : (
        <Link href="/orders" className={back}><ArrowLeft className="size-4" aria-hidden />ការកុម្ម៉ង់របស់ខ្ញុំ</Link>
      )}
      {isNew && order.status === "pending" && (
        <div className="flex flex-col items-center gap-2 text-center">
          <CircleCheck className="size-14 text-sage" strokeWidth={1.5} aria-hidden />
          <h1 className="text-2xl sm:text-3xl">អរគុណសម្រាប់ការកុម្ម៉ង់!</h1>
          <p className="text-muted-foreground">សូមរក្សាទុកតំណភ្ជាប់នៃទំព័រនេះ ដើម្បីតាមដានការកុម្ម៉ង់របស់អ្នក។</p>
        </div>
      )}

      <section className="rounded-lg border bg-white p-5 sm:p-8">
        <h2 className="text-xl">ការកុម្ម៉ង់ {orderNumber(order.orderNumber)}</h2>
        <p className="text-sm text-muted-foreground">កុម្ម៉ង់នៅ {momentText(order.createdAt)}</p>

        {order.status === "cancelled" ? (
          <p className="mt-6 rounded-lg bg-danger-soft px-4 py-3 text-danger-ink">ការកុម្ម៉ង់នេះត្រូវបានបោះបង់។ សូមទាក់ទងហាង ប្រសិនបើអ្នកមានសំណួរ។</p>
        ) : (
          <ol className="mt-8 grid grid-cols-4">
            {STEPS.map((step, n) => (
              <li key={step} aria-current={n === now ? "step" : undefined} className="relative flex flex-col items-center gap-2 text-center">
                {n > 0 && <span aria-hidden className={`absolute top-4 right-1/2 h-0.5 w-full ${n <= now ? "bg-forest" : "bg-line"}`} />}
                <span className={`z-10 inline-flex size-8 items-center justify-center rounded-full font-heading text-sm font-semibold ${n <= now ? "bg-forest text-white" : "bg-sand text-muted-foreground"}`}>
                  {n < now || order.status === "completed" ? <Check className="size-4" aria-hidden /> : n + 1}
                </span>
                <span className={`text-xs sm:text-sm ${n === now ? "font-semibold" : "text-muted-foreground"}`}>{STATUS_TEXT[step]}</span>
              </li>
            ))}
          </ol>
        )}

        <p className="mt-8 rounded-lg bg-soft px-4 py-3 text-sm">
          ដឹកជញ្ជូននៅ <strong>{dateText(order.deliveryDate)}</strong>, {order.deliveryTime}
        </p>
      </section>

      <section className="rounded-lg border bg-white p-5 sm:p-8">
        <h2 className="border-b pb-4 text-xl">ទំនិញ</h2>
        <ul className="divide-y divide-line">
          {order.items.map((i) => (
            <li key={`${i.name} ${i.size}`} className="flex justify-between gap-4 py-4">
              <div>
                <p className="font-heading font-semibold">{i.name}</p>
                <p className="text-sm text-muted-foreground">{i.size} x {i.quantity}</p>
              </div>
              <span className="tabular-nums">{money(i.lineTotalCents)}</span>
            </li>
          ))}
        </ul>
        <dl className="flex flex-col gap-2 border-t pt-4 text-sm">
          <div className="flex justify-between"><dt className="text-muted-foreground">តម្លៃសរុបរង</dt><dd className="tabular-nums">{money(order.subtotalCents)}</dd></div>
          <div className="flex justify-between"><dt className="text-muted-foreground">ថ្លៃដឹកជញ្ជូន</dt><dd className="tabular-nums">{money(order.deliveryFeeCents)}</dd></div>
          <div className="flex items-center justify-between pt-2">
            <dt className="font-heading text-base font-semibold">សាច់ប្រាក់ត្រូវបង់ពេលទទួល</dt>
            <dd className="font-heading text-xl font-bold text-price tabular-nums">{money(order.totalCents)}</dd>
          </div>
        </dl>
      </section>

      <Link href="/products" className={buttonVariants({ variant: "outline", className: "self-center" })}>ទិញបន្ថែម</Link>
    </div>
  );
}
