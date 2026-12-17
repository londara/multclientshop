"use client";

import Link from "next/link";
import { Empty } from "@/components/shared/feedback";
import { StatusBadge } from "@/components/shared/status-badge";
import { Button } from "@/components/ui/button";
import { dateText, money, orderNumber, phoneText } from "@/lib/format";
import type { OrderRow } from "@/lib/types";
import { OrderStatusSelect } from "./order-status-select";
import { Cell, Row, Table } from "./table";

const HEADS = ["លេខកូដ", "ឈ្មោះអតិថិជន", "លេខទូរស័ព្ទ", "ថ្ងៃដឹកជញ្ជូន", "ការទូទាត់", "សរុប", "ស្ថានភាព", "សកម្មភាព"];

type Props = { orders: OrderRow[]; busy?: boolean; onChanged?: () => void };

/** Used on the dashboard, the order list and the page of one customer. With onChanged, the status can be changed. */
export function OrderTable({ orders, busy, onChanged }: Props) {
  if (orders.length === 0) return <Empty text="មិនមានការកុម្ម៉ង់ទេ។" />;
  return (
    <Table heads={HEADS} busy={busy}>
      {orders.map((o) => (
        <Row key={o.id}>
          <Cell label={HEADS[0]} className="font-heading font-semibold whitespace-nowrap">{orderNumber(o.orderNumber)}</Cell>
          <Cell label={HEADS[1]}>{o.contactName}</Cell>
          <Cell label={HEADS[2]} className="whitespace-nowrap text-muted-foreground tabular-nums">{phoneText(o.contactPhone)}</Cell>
          <Cell label={HEADS[3]} className="whitespace-nowrap text-muted-foreground">
            <span>{dateText(o.deliveryDate)}<span className="block text-xs">{o.deliveryTime}</span></span>
          </Cell>
          <Cell label={HEADS[4]}>COD</Cell>
          <Cell label={HEADS[5]} className="font-heading font-semibold tabular-nums">
            <span>{money(o.totalCents)}{o.refundCents !== null && <span className="block text-xs font-normal text-destructive">សងវិញ {money(o.refundCents)}</span>}</span>
          </Cell>
          <Cell label={HEADS[6]}>{onChanged ? <OrderStatusSelect order={o} onChanged={onChanged} /> : <StatusBadge status={o.status} />}</Cell>
          <Cell label={HEADS[7]}>
            <Button asChild variant="secondary" size="pill">
              <Link href={`/admin/orders/${o.id}`} aria-label={`មើលលម្អិត ${orderNumber(o.orderNumber)}`}>មើលលម្អិត</Link>
            </Button>
          </Cell>
        </Row>
      ))}
    </Table>
  );
}
