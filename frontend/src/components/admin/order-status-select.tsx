"use client";

import { ChevronDown } from "lucide-react";
import { useLayoutEffect, useState } from "react";
import { StatusBadge } from "@/components/shared/status-badge";
import { api } from "@/lib/client-api";
import { orderNumber } from "@/lib/format";
import { codeOf, messageFor } from "@/lib/messages";
import { notify } from "@/lib/notice";
import { STATUS_COLOR, STATUS_TEXT } from "@/lib/status";
import type { OrderRow, OrderStatus } from "@/lib/types";
import { updateShop, useAction } from "@/lib/use-api";
import { cn } from "@/lib/utils";
import { OrderActionDialog } from "./order-actions";
import { usePanel } from "./shell";

/** The steps that Spring Boot allows from each status. */
const NEXT: Partial<Record<OrderStatus, OrderStatus[]>> = {
  pending: ["preparing", "cancelled"],
  preparing: ["delivering", "cancelled"],
  delivering: ["completed", "cancelled"],
};

/** Changes the status in the list. To complete or cancel, a window asks for the cash or the reason first. */
export function OrderStatusSelect({ order, onChanged }: { order: OrderRow; onChanged: () => void }) {
  const { recountOrders } = usePanel();
  const { run, busy } = useAction();
  const [action, setAction] = useState<"complete" | "cancel" | null>(null);
  useLayoutEffect(() => () => setAction(null), []); // close the window when the page is hidden

  const next = NEXT[order.status];
  if (!next) return <StatusBadge status={order.status} />;

  async function change(method: string, name: string, body: object) {
    try {
      await api(method, `/api/admin/orders/${order.id}/${name}`, body);
    } catch (e) {
      if (codeOf(e) === "INVALID_STATUS") onChanged(); // another person changed it first
      throw e;
    }
    notify(`${orderNumber(order.orderNumber)}៖ បានរក្សាទុក`);
    recountOrders();
    onChanged();
    if (name === "cancel") await updateShop(); // the stock changed
  }

  function choose(status: OrderStatus) {
    if (status === "completed") setAction("complete");
    else if (status === "cancelled") setAction("cancel");
    else
      void run(() =>
        change("PATCH", "status", { status }).catch((e) => notify(messageFor(e), true)),
      );
  }

  return (
    <>
      <span className={cn("relative inline-flex rounded-full border border-current/40 hover:border-current", STATUS_COLOR[order.status])}>
        <select
          aria-label={`ស្ថានភាព ${orderNumber(order.orderNumber)}`}
          value={order.status}
          disabled={busy}
          onChange={(e) => choose(e.target.value as OrderStatus)}
          className="h-7 appearance-none rounded-full bg-transparent pr-8 pl-4 font-heading text-xs font-semibold outline-none focus-visible:ring-3 focus-visible:ring-ring/30 disabled:opacity-50 pointer-coarse:h-10"
        >
          {[order.status, ...next].map((s) => <option key={s} value={s} className="bg-white text-ink">{STATUS_TEXT[s]}</option>)}
        </select>
        <ChevronDown className="pointer-events-none absolute top-1/2 right-2.5 size-3.5 -translate-y-1/2" aria-hidden />
      </span>
      {action && <OrderActionDialog action={action} order={order} change={change} onClose={() => setAction(null)} />}
    </>
  );
}
