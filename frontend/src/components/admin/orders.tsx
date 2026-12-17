"use client";

import { X } from "lucide-react";
import { DateButton } from "@/components/shared/date-button";
import { LoadError } from "@/components/shared/feedback";
import { IconButton } from "@/components/shared/icon-button";
import { SearchForm } from "@/components/shared/search-form";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { dateFromNow } from "@/lib/format";
import { STATUSES, STATUS_TEXT } from "@/lib/status";
import type { OrderList } from "@/lib/types";
import { useLoad } from "@/lib/use-api";
import { useFilters } from "@/lib/use-filters";
import { OrderTable } from "./order-table";
import { PanelPage, usePanel } from "./shell";
import { ListBox, Pages } from "./table";

export function Orders() {
  const { newestOrderId } = usePanel();
  const filters = useFilters();
  // The list starts one year ago. Today needs no limit, so an order after midnight is never hidden
  const firstDay = filters.get("from") || dateFromNow(-365);
  const lastDay = filters.get("to") || dateFromNow(0);
  const changed = filters.get("from") !== "" || filters.get("to") !== "";
  const path = `/api/admin/orders?${filters.query(["status", "search", "to"], 10)}&from=${firstDay}`;
  const { data, error, loading, reload } = useLoad<OrderList>(path, true, newestOrderId);

  const all = data ? Object.values(data.statusCounts).reduce((sum, n) => sum + n, 0) : 0;
  const tabs = [{ status: "", text: "ទាំងអស់", count: all }, ...STATUSES.map((s) => ({ status: s as string, text: STATUS_TEXT[s], count: data?.statusCounts[s] ?? 0 }))];

  return (
    <PanelPage
      title="ការកុម្ម៉ង់"
      actions={<SearchForm value={filters.get("search")} placeholder="ស្វែងរកលេខកូដ ឬឈ្មោះអតិថិជន..." onSearch={(search) => filters.set({ search })} className="md:w-80" />}
    >
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div role="group" aria-label="ស្ថានភាព" className="flex flex-wrap gap-2">
          {tabs.map((t) => {
            const active = filters.get("status") === t.status;
            return (
              <Button key={t.status} variant={active ? "default" : "outline"} aria-pressed={active} onClick={() => filters.set({ status: t.status })} className="h-9 rounded-full px-4">
                {t.text} ({t.count})
              </Button>
            );
          })}
        </div>
        <div className="flex w-full items-center gap-2 text-sm text-muted-foreground sm:w-auto">
          <DateButton label="កុម្ម៉ង់ចាប់ពីថ្ងៃ" max={lastDay} value={firstDay} onChange={(from) => filters.set({ from })} className="flex-1" />
          ដល់
          <DateButton label="ដល់ថ្ងៃ" min={firstDay} value={lastDay} onChange={(to) => filters.set({ to })} className="flex-1" />
          {changed && <IconButton label="សម្អាតថ្ងៃ" onClick={() => filters.set({ from: "", to: "" })}><X aria-hidden /></IconButton>}
        </div>
      </div>

      {error ? <LoadError error={error} onRetry={reload} /> : !data ? <Skeleton className="h-96" /> : (
        <ListBox footer={<Pages page={data.orders} unit="ការកុម្ម៉ង់" onChange={(page) => filters.set({ page })} />}>
          <OrderTable orders={data.orders.items} busy={loading} onChanged={reload} />
        </ListBox>
      )}
    </PanelPage>
  );
}
