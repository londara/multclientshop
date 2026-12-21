"use client";

import { ArrowLeft, ExternalLink, Phone } from "lucide-react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { useLayoutEffect, useState } from "react";
import { Button, buttonVariants } from "@/components/ui/button";
import { LoadError } from "@/components/shared/feedback";
import { Skeleton } from "@/components/ui/skeleton";
import { StatusBadge } from "@/components/shared/status-badge";
import { api } from "@/lib/client-api";
import { dateText, money, momentText, orderNumber, phoneText } from "@/lib/format";
import { codeOf } from "@/lib/messages";
import { notify } from "@/lib/notice";
import { STATUS_TEXT } from "@/lib/status";
import type { OrderDetail, OrderStatus } from "@/lib/types";
import { updateShop, useAction, useLoad } from "@/lib/use-api";
import { OrderActionDialog, type OrderAction } from "./order-actions";
import { Card } from "./parts";
import { PanelPage, usePanel } from "./shell";

export function OrderView() {
  const { id } = useParams<{ id: string }>();
  const path = `/api/admin/orders/${id}`;
  const { isAdmin, recountOrders } = usePanel();
  const { data: order, error, reload, setData } = useLoad<OrderDetail>(path);
  const { run, busy } = useAction();
  const [action, setAction] = useState<OrderAction | null>(null);

  useLayoutEffect(() => () => setAction(null), []); // close the window when the page is hidden

  if (!order)
    return <PanelPage title="ការកុម្ម៉ង់">{error ? <LoadError error={error} onRetry={reload} /> : <Skeleton className="h-96" />}</PanelPage>;

  /** Every change answers with the full order, so the page shows it at once. */
  async function change(method: string, name: string, body: object) {
    try {
      setData(await api<OrderDetail>(method, `${path}/${name}`, body));
    } catch (e) {
      if (codeOf(e) === "INVALID_STATUS") reload(); // another person changed it first
      throw e;
    }
    notify("បានរក្សាទុក");
    recountOrders();
    if (name === "cancel" || name === "reopen") await updateShop(); // the stock changed
  }

  const next: OrderStatus | null = order.status === "pending" ? "preparing" : order.status === "preparing" ? "delivering" : null;
  const goNext = () =>
    run(() => change("PATCH", "status", { status: next }));

  const open = ["pending", "preparing", "delivering"].includes(order.status);
  const refunded = order.refundCents !== null;

  return (
    <PanelPage title={`ការកុម្ម៉ង់ ${orderNumber(order.orderNumber)}`}>
      <Link href="/admin/orders" className="inline-flex items-center gap-2 self-start text-sm font-semibold hover:underline"><ArrowLeft className="size-4" aria-hidden />ការកុម្ម៉ង់ទាំងអស់</Link>

      <Card>
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div className="flex flex-wrap items-center gap-3">
            <StatusBadge status={order.status} />
            <span className="text-sm text-muted-foreground">កុម្ម៉ង់នៅ {momentText(order.createdAt)}</span>
          </div>
          <div className="flex flex-wrap gap-2">
            {open && <Button variant="outline" onClick={() => setAction("cancel")}>បោះបង់ការកុម្ម៉ង់</Button>}
            {next && <Button busy={busy} onClick={goNext}>ប្តូរទៅ «{STATUS_TEXT[next]}»</Button>}
            {order.status === "delivering" && <Button onClick={() => setAction("complete")}>ទទួលប្រាក់ និងបញ្ចប់</Button>}
            {isAdmin && !open && !refunded && <Button variant="outline" onClick={() => setAction("reopen")}>បើកឡើងវិញ</Button>}
            {isAdmin && order.status === "completed" && !refunded && Boolean(order.cashReceivedCents) && <Button variant="outline" onClick={() => setAction("refund")}>សងប្រាក់វិញ</Button>}
          </div>
        </div>
        {order.cancelReason && <p className="mt-4 rounded-lg bg-danger-soft px-4 py-3 text-sm text-danger-ink">មូលហេតុបោះបង់៖ {order.cancelReason}</p>}
      </Card>

      <div className="grid items-start gap-6 xl:grid-cols-[2fr_1fr]">
        <div className="flex flex-col gap-6">
          <Card title="ទំនិញ">
            <ul className="divide-y divide-line">
              {order.items.map((i) => (
                <li key={`${i.name} ${i.size} ${i.shopName}`} className="flex justify-between gap-4 py-3">
                  <div>
                    <p className="font-heading font-semibold">{i.name}</p>
                    {i.shopName && <p className="text-sm text-muted-foreground">ហាង៖ {i.shopName}</p>}
                    <p className="text-sm text-muted-foreground">{i.size} · {money(i.unitPriceCents)} x {i.quantity}</p>
                  </div>
                  <span className="font-semibold tabular-nums">{money(i.lineTotalCents)}</span>
                </li>
              ))}
            </ul>
            <dl className="flex flex-col gap-2 border-t pt-4 text-sm">
              <Row name="តម្លៃសរុបរង">{money(order.subtotalCents)}</Row>
              <Row name="ថ្លៃដឹកជញ្ជូន">{money(order.deliveryFeeCents)}</Row>
              <Row name="សរុបត្រូវបង់"><strong className="text-lg text-price">{money(order.totalCents)}</strong></Row>
              {order.cashReceivedCents !== null && (
                <Row name="សាច់ប្រាក់បានទទួល">{money(order.cashReceivedCents)}{order.cashReceivedAt && <span className="block text-xs text-muted-foreground">{momentText(order.cashReceivedAt)}</span>}</Row>
              )}
              {order.cashNote && <Row name="កំណត់ចំណាំ">{order.cashNote}</Row>}
              {order.refundCents !== null && (
                <Row name="បានសងវិញ"><span className="text-destructive">{money(order.refundCents)}</span><span className="block text-xs text-muted-foreground">{order.refundReason}</span></Row>
              )}
            </dl>
          </Card>

          <Card title="ប្រវត្តិ">
            <ol className="flex flex-col gap-4 border-l-2 border-line pl-5">
              {order.history.map((h, n) => (
                <li key={n} className="relative text-sm">
                  <span aria-hidden className="absolute top-1 -left-[27px] size-3 rounded-full bg-sage" />
                  <p className="font-semibold">{h.from ? `${STATUS_TEXT[h.from]} → ${STATUS_TEXT[h.to]}` : "បានទទួលការកុម្ម៉ង់"}</p>
                  <p className="text-muted-foreground">{momentText(h.at)}{h.by && ` · ${h.by}`}</p>
                  {h.note && <p>{h.note}</p>}
                </li>
              ))}
            </ol>
          </Card>
        </div>

        <Card title="ព័ត៌មានដឹកជញ្ជូន">
          <dl className="flex flex-col gap-4 text-sm">
            <Info name="ឈ្មោះអតិថិជន"><Link href={`/admin/customers/${order.customerId}`} className="font-semibold underline underline-offset-4">{order.contactName}</Link></Info>
            <Info name="លេខទូរស័ព្ទ"><a href={`tel:${order.contactPhone}`} className="inline-flex items-center gap-2 font-semibold underline underline-offset-4"><Phone className="size-4" aria-hidden />{phoneText(order.contactPhone)}</a></Info>
            <Info name="អាសយដ្ឋាន"><span className="text-lines">{order.deliveryAddress}</span></Info>
            <Info name="ថ្ងៃ និងម៉ោង">{dateText(order.deliveryDate)}, {order.deliveryTime}</Info>
          </dl>
          <a href={`/order/${order.trackingCode}`} target="_blank" className={buttonVariants({ variant: "outline", className: "mt-6 w-full" })}><ExternalLink className="size-4" aria-hidden />ទំព័រតាមដានរបស់អតិថិជន</a>
        </Card>
      </div>

      {action && <OrderActionDialog action={action} order={order} change={change} onClose={() => setAction(null)} />}
    </PanelPage>
  );
}

function Row({ name, children }: { name: string; children: React.ReactNode }) {
  return <div className="flex justify-between gap-4"><dt className="text-muted-foreground">{name}</dt><dd className="text-right tabular-nums">{children}</dd></div>;
}

function Info({ name, children }: { name: string; children: React.ReactNode }) {
  return <div><dt className="text-muted-foreground">{name}</dt><dd>{children}</dd></div>;
}
