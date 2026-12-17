"use client";

import { Archive, Banknote, Hourglass, ShoppingCart } from "lucide-react";
import Link from "next/link";
import { LoadError } from "@/components/shared/feedback";
import { Skeleton } from "@/components/ui/skeleton";
import { money } from "@/lib/format";
import type { Dashboard as Data } from "@/lib/types";
import { useLoad } from "@/lib/use-api";
import { OrderTable } from "./order-table";
import { StatCard } from "./parts";
import { PanelPage, usePanel } from "./shell";
import { ListBox } from "./table";

export function Dashboard() {
  const { newestOrderId } = usePanel();
  const { data, error, reload } = useLoad<Data>("/api/admin/dashboard", false, newestOrderId);

  return (
    <PanelPage title="ទិដ្ឋភាពទូទៅ">
      {error ? <LoadError error={error} onRetry={reload} /> : !data ? <Skeleton className="h-96" /> : (
        <>
          <div className="mb-3 grid grid-cols-2 gap-3 sm:gap-4 xl:grid-cols-4 xl:gap-7">
            <Link href="/admin/orders"><StatCard label="ការកុម្ម៉ង់ថ្ងៃនេះ" value={data.ordersToday} Icon={ShoppingCart} /></Link>
            <Link href="/admin/orders?status=pending"><StatCard label="រង់ចាំពិនិត្យ" value={data.waiting} Icon={Hourglass} /></Link>
            <StatCard label="ចំណូលប្រចាំខែ" value={money(data.revenueThisMonthCents)} Icon={Banknote} />
            <Link href="/admin/products?stock=low"><StatCard label="ទំនិញជិតអស់ស្តុក" value={data.lowStockCount} Icon={Archive} warn={data.lowStockCount > 0} /></Link>
          </div>
          <ListBox
            title="ការកុម្ម៉ង់ថ្មីៗ"
            actions={<Link href="/admin/orders" className="font-heading text-xs font-semibold text-muted-foreground hover:text-forest hover:underline">មើលទាំងអស់</Link>}
          >
            <OrderTable orders={data.latestOrders} />
          </ListBox>
        </>
      )}
    </PanelPage>
  );
}
