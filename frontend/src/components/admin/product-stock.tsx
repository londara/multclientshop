"use client";

import { useLayoutEffect, useState } from "react";
import { Button } from "@/components/ui/button";
import { Dialog } from "@/components/shared/dialog";
import { Empty, LoadError } from "@/components/shared/feedback";
import { Skeleton } from "@/components/ui/skeleton";
import { SelectField, TextField } from "@/components/shared/fields";
import { api } from "@/lib/client-api";
import { momentText, orderNumber } from "@/lib/format";
import { notify } from "@/lib/notice";
import type { AdminProduct, AdminSize, Page, Stock, StockMovement } from "@/lib/types";
import { updateShop, useLoad } from "@/lib/use-api";
import { ActionDialog, Card } from "./parts";
import { Pages } from "./table";

const REASONS: Record<StockMovement["reason"], string> = {
  order: "ការកុម្ម៉ង់",
  cancel: "បោះបង់ការកុម្ម៉ង់",
  restock: "នាំចូលស្តុក",
  correction: "កែតម្រូវ",
};

export function ProductStock({ product, onChange }: { product: AdminProduct; onChange: () => void }) {
  const [changing, setChanging] = useState<AdminSize | null>(null);
  const [showing, setShowing] = useState<AdminSize | null>(null);

  useLayoutEffect(() => () => {
    setChanging(null);
    setShowing(null);
  }, []);

  return (
    <Card title="ស្តុក">
      <ul className="divide-y divide-line">
        {product.variants.map((size) => (
          <li key={size.id} className="flex flex-wrap items-center justify-between gap-3 py-3">
            <div className="flex items-center gap-3">
              <span className="font-heading font-semibold">{size.sizeName}</span>
              <span className={`rounded-full px-3 py-1 text-xs font-semibold ${size.stockQty <= size.lowStockLevel ? "bg-danger-soft text-danger-ink" : "bg-leaf text-forest"}`}>សល់ {size.stockQty}</span>
            </div>
            <div className="flex gap-2">
              <Button variant="outline" onClick={() => setShowing(size)}>ប្រវត្តិ</Button>
              <Button variant="secondary" onClick={() => setChanging(size)}>ប្តូរស្តុក</Button>
            </div>
          </li>
        ))}
      </ul>

      {changing && (
        <ActionDialog
          title={`ប្តូរស្តុក៖ ${changing.sizeName}`}
          confirm="រក្សាទុក"
          onClose={() => setChanging(null)}
          onConfirm={async (form) => {
            const stock = await api<Stock>("POST", `/api/admin/variants/${changing.id}/stock`, {
              changeQty: Number(form.get("changeQty")),
              reason: form.get("reason"),
              note: form.get("note"),
            });
            notify(`ស្តុកថ្មី៖ ${stock.stockQty}`);
            onChange();
            await updateShop();
          }}
        >
          {(fields) => (
            <>
              <p className="text-sm text-muted-foreground">ស្តុកឥឡូវនេះ៖ {changing.stockQty}</p>
              <TextField label="ចំនួន" name="changeQty" type="number" required min={-1000000} max={1000000} placeholder="10" hint="10 ដើម្បីបន្ថែម, -2 ដើម្បីដកចេញ" error={fields.changeQty} />
              <SelectField label="មូលហេតុ" name="reason" error={fields.reason}>
                <option value="restock">{REASONS.restock}</option>
                <option value="correction">{REASONS.correction} (ខូច បាត់ ឬរាប់ខុស)</option>
              </SelectField>
              <TextField label="កំណត់ចំណាំ" name="note" maxLength={500} error={fields.note} />
            </>
          )}
        </ActionDialog>
      )}
      {showing && <StockHistory size={showing} onClose={() => setShowing(null)} />}
    </Card>
  );
}

function StockHistory({ size, onClose }: { size: AdminSize; onClose: () => void }) {
  const [page, setPage] = useState(0);
  const { data, error, reload } = useLoad<Page<StockMovement>>(`/api/admin/variants/${size.id}/stock-movements?page=${page}&size=10`, true);
  return (
    <Dialog open onClose={onClose} title={`ប្រវត្តិស្តុក៖ ${size.sizeName}`}>
      {error ? <LoadError error={error} onRetry={reload} /> : !data ? <Skeleton className="h-48" /> : data.items.length === 0 ? <Empty text="មិនទាន់មានការផ្លាស់ប្តូរទេ។" /> : (
        <>
          <ul className="mb-4 divide-y divide-line text-sm">
            {data.items.map((m) => (
              <li key={m.id} className="flex items-start justify-between gap-4 py-3">
                <div>
                  <p className="font-semibold">{REASONS[m.reason]}{m.orderNumber !== null && ` ${orderNumber(m.orderNumber)}`}</p>
                  <p className="text-muted-foreground">{momentText(m.createdAt)}{m.createdBy && ` · ${m.createdBy}`}</p>
                  {m.note && <p>{m.note}</p>}
                </div>
                <span className={`font-heading font-semibold tabular-nums ${m.changeQty < 0 ? "text-destructive" : "text-forest"}`}>{m.changeQty > 0 && "+"}{m.changeQty}</span>
              </li>
            ))}
          </ul>
          <Pages page={data} unit="" onChange={setPage} />
        </>
      )}
    </Dialog>
  );
}
