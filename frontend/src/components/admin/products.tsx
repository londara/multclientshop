"use client";

import { Pencil, Plus, Trash2 } from "lucide-react";
import Link from "next/link";
import { useLayoutEffect, useState } from "react";
import { Empty, LoadError } from "@/components/shared/feedback";
import { Toggle } from "@/components/shared/fields";
import { IconButton } from "@/components/shared/icon-button";
import { Photo } from "@/components/shared/photo";
import { SearchForm } from "@/components/shared/search-form";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { NativeSelect } from "@/components/ui/native-select";
import { Skeleton } from "@/components/ui/skeleton";
import { api } from "@/lib/client-api";
import { shortMoney } from "@/lib/format";
import { notify } from "@/lib/notice";
import type { AdminCategory, Page, ProductRow } from "@/lib/types";
import { updateShop, useAction, useLoad } from "@/lib/use-api";
import { useFilters } from "@/lib/use-filters";
import { ActionDialog } from "./parts";
import { PanelPage, usePanel } from "./shell";
import { Cell, ListBox, Pages, Row, Table } from "./table";

const HEADS = ["រូបភាព", "ឈ្មោះផលិតផល", "ប្រភេទ", "តម្លៃ", "ស្តុកសល់", "ស្ថានភាព", "សកម្មភាព"];

export function Products() {
  const { isAdmin } = usePanel();
  const filters = useFilters();
  const { data, error, loading, reload } = useLoad<Page<ProductRow>>(`/api/admin/products?${filters.query(["search", "categoryId", "stock", "shop"], 10)}`, true);
  const categories = useLoad<AdminCategory[]>("/api/admin/categories", true);
  const shops = useLoad<string[]>("/api/admin/products/shops", true);
  const { run, busy } = useAction();
  const [deleting, setDeleting] = useState<ProductRow | null>(null);

  useLayoutEffect(() => () => setDeleting(null), []);

  const show = (product: ProductRow, visible: boolean) =>
    run(async () => {
      try {
        await api("PATCH", `/api/admin/products/${product.id}/visibility`, { visible });
        notify(visible ? `បានបង្ហាញ ${product.name} ក្នុងហាង` : `បានលាក់ ${product.name} ពីហាង`);
        await updateShop();
      } finally {
        reload();
      }
    });

  return (
    <PanelPage title="ផលិតផល និងស្តុក" actions={isAdmin && <Button asChild><Link href="/admin/products/new"><Plus aria-hidden />បន្ថែមផលិតផលថ្មី</Link></Button>}>
      <div className="flex flex-wrap items-center gap-4 rounded-lg border bg-white p-4 shadow-xs">
        <SearchForm value={filters.get("search")} placeholder="ស្វែងរកឈ្មោះផ្កា ឬដើមឈើ..." onSearch={(search) => filters.set({ search })} className="min-w-60 flex-1" />
        <NativeSelect aria-label="ប្រភេទ" value={filters.get("categoryId")} onChange={(e) => filters.set({ categoryId: e.target.value })} className="w-full sm:w-auto [&_select]:rounded-full">
          <option value="">ប្រភេទ: ទាំងអស់</option>
          {categories.data?.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
        </NativeSelect>
        <NativeSelect aria-label="ស្ថានភាពស្តុក" value={filters.get("stock")} onChange={(e) => filters.set({ stock: e.target.value })} className="w-full sm:w-auto [&_select]:rounded-full">
          <option value="">ស្ថានភាពស្តុក: ទាំងអស់</option>
          <option value="low">ជិតអស់ស្តុក</option>
          <option value="out">អស់ស្តុក</option>
        </NativeSelect>
        <NativeSelect aria-label="ហាង" value={filters.get("shop")} onChange={(e) => filters.set({ shop: e.target.value })} className="w-full sm:w-auto sm:max-w-60 [&_select]:rounded-full">
          <option value="">ហាង: ទាំងអស់</option>
          {shops.data?.map((name) => <option key={name} value={name}>{name}</option>)}
        </NativeSelect>
      </div>

      {error ? <LoadError error={error} onRetry={reload} /> : !data ? <Skeleton className="h-96" /> : (
        <ListBox footer={<Pages page={data} unit="ផលិតផល" onChange={(page) => filters.set({ page })} />}>
          {data.items.length === 0 ? <Empty text="រកមិនឃើញផលិតផលទេ។" /> : (
            <Table heads={HEADS} busy={loading}>
              {data.items.map((p) => (
                <Row key={p.id}>
                  <Cell label={HEADS[0]}><Photo src={p.imageUrl} alt="" className="size-12 rounded-lg border" /></Cell>
                  <Cell label={HEADS[1]}>
                    <Link href={`/admin/products/${p.id}`} className="font-heading text-base font-semibold hover:underline">{p.name}</Link>
                    {p.shopName && <p className="text-sm text-muted-foreground">ហាង៖ {p.shopName}</p>}
                  </Cell>
                  <Cell label={HEADS[2]} className="text-muted-foreground">{p.categoryName}</Cell>
                  <Cell label={HEADS[3]} className="whitespace-nowrap tabular-nums">
                    {shortMoney(p.minPriceCents)}{p.maxPriceCents !== p.minPriceCents && ` - ${shortMoney(p.maxPriceCents)}`}
                  </Cell>
                  <Cell label={HEADS[4]}>
                    {p.totalStock === 0 || p.lowStock ? (
                      <Badge className="bg-danger-soft text-danger-ink">{p.totalStock === 0 ? "អស់ស្តុក" : `ជិតអស់: ${p.totalStock}`}</Badge>
                    ) : (
                      <span className="font-heading text-xs font-semibold">{p.totalStock}</span>
                    )}
                  </Cell>
                  <Cell label={HEADS[5]}>
                    <Toggle label={`បង្ហាញ ${p.name}`} text={p.visible ? "បង្ហាញ" : "លាក់"} checked={p.visible} disabled={!isAdmin || busy} onChange={(v) => show(p, v)} />
                  </Cell>
                  <Cell label={HEADS[6]}>
                    <span className="flex gap-1">
                      <Button asChild variant="soft" size="icon"><Link href={`/admin/products/${p.id}`} aria-label={`កែប្រែ ${p.name}`} title="កែប្រែ"><Pencil aria-hidden /></Link></Button>
                      {isAdmin && <IconButton label={`លុប ${p.name}`} onClick={() => setDeleting(p)} className="text-muted-foreground hover:text-destructive"><Trash2 aria-hidden /></IconButton>}
                    </span>
                  </Cell>
                </Row>
              ))}
            </Table>
          )}
        </ListBox>
      )}

      {deleting && (
        <ActionDialog
          title="លុបផលិតផល"
          confirm="លុប"
          danger
          onClose={() => setDeleting(null)}
          onConfirm={async () => {
            await api("DELETE", `/api/admin/products/${deleting.id}`);
            notify("បានលុប");
            // The last row of the last page: go one page back
            if (data?.items.length === 1 && filters.page > 0) filters.set({ page: filters.page - 1 });
            else reload();
            await updateShop();
          }}
        >
          <p>លុប «{deleting.name}» មែនទេ? វានឹងបាត់ពីហាង។ ការកុម្ម៉ង់ចាស់ៗនៅរក្សាព័ត៌មានដដែល។</p>
        </ActionDialog>
      )}
    </PanelPage>
  );
}
