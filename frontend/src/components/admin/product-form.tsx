"use client";

import { Plus, Trash2 } from "lucide-react";
import { useState } from "react";
import { IconButton } from "@/components/shared/icon-button";
import { Button } from "@/components/ui/button";
import { FieldButton, SelectField, Toggle, TextArea, TextField } from "@/components/shared/fields";
import { ApiError } from "@/lib/client-api";
import { phoneText, toCents, toDollars } from "@/lib/format";
import { phoneProblem } from "@/lib/phone";
import type { AdminCategory, AdminProduct } from "@/lib/types";
import { useAction, useLoad } from "@/lib/use-api";
import { Card } from "./parts";

/** One row of the size list. The text stays text until it is saved. */
type Size = { key: number; id?: number; name: string; price: string; stock: string; low: string };

const newSize = (key: number): Size => ({ key, name: "", price: "", stock: "0", low: "3" });

type Props = {
  product?: AdminProduct; // empty for a new product
  readOnly?: boolean;
  photos?: React.ReactNode; // the photo box of a new product
  onSave: (body: object) => Promise<unknown>;
};

export function ProductForm({ product, readOnly = false, photos, onSave }: Props) {
  const categories = useLoad<AdminCategory[]>("/api/admin/categories", true);
  const { run, busy, fields } = useAction();
  const [visible, setVisible] = useState(product?.visible ?? true);
  const [categoryId, setCategoryId] = useState(String(product?.categoryId ?? ""));
  const [sizes, setSizes] = useState<Size[]>(() =>
    product
      ? product.variants.map((v) => ({ key: v.id, id: v.id, name: v.sizeName, price: toDollars(v.priceCents), stock: String(v.stockQty), low: String(v.lowStockLevel) }))
      : [newSize(-1)],
  );
  const [nextKey, setNextKey] = useState(-2); // real ids are above 0, so they never meet

  const edit = (key: number, change: Partial<Size>) => setSizes((all) => all.map((s) => (s.key === key ? { ...s, ...change } : s)));

  async function submit(event: React.SubmitEvent<HTMLFormElement>) {
    event.preventDefault();
    const formElement = event.currentTarget;
    const form = new FormData(formElement);
    await run(async () => {
      // The shop phone follows the same rule as the backend
      const phoneError = phoneProblem(String(form.get("shopPhone") ?? ""));
      if (phoneError) {
        formElement.querySelector<HTMLInputElement>("input[name=shopPhone]")?.focus();
        throw new ApiError(400, "INVALID_INPUT", phoneError, { shopPhone: phoneError });
      }
      const variants = sizes.map((s, n) => {
        const priceCents = toCents(s.price);
        if (priceCents === null)
          throw new ApiError(400, "INVALID_INPUT", "សូមពិនិត្យព័ត៌មានដែលបានបំពេញ", { [`variants[${n}].priceCents`]: "តម្លៃដូចជា 25.50" });
        const size = { sizeName: s.name, priceCents, lowStockLevel: Number(s.low) };
        return product ? { ...size, id: s.id ?? null } : { ...size, stockQty: Number(s.stock) };
      });
      await onSave({
        name: form.get("name"),
        shopName: form.get("shopName"),
        shopPhone: form.get("shopPhone"),
        categoryId: Number(categoryId),
        description: form.get("description"),
        unitLabel: form.get("unitLabel"),
        careLight: form.get("careLight"),
        careWater: form.get("careWater"),
        carePlacement: form.get("carePlacement"),
        visible,
        variants,
      });
    });
  }

  return (
    <form onSubmit={submit}>
      <fieldset disabled={readOnly} className="flex min-w-0 flex-col gap-6">
        <Card title="ព័ត៌មានផលិតផល">
          <div className="grid gap-4 md:grid-cols-2">
            <TextField label="ឈ្មោះផលិតផល" name="name" required maxLength={200} defaultValue={product?.name} error={fields.name} />
            <SelectField label="ប្រភេទ" required value={categoryId} onChange={(e) => setCategoryId(e.target.value)} error={fields.categoryId}>
              <option value="">{categories.data ? "សូមជ្រើសរើស" : "កំពុងផ្ទុក..."}</option>
              {categories.data?.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </SelectField>
            <TextField label="ឈ្មោះហាង" name="shopName" required maxLength={100} placeholder="ហាងផ្កា សុខា" defaultValue={product?.shopName ?? ""} error={fields.shopName} />
            <TextField
              label="លេខទូរស័ព្ទហាង"
              name="shopPhone"
              type="tel"
              inputMode="tel"
              required
              maxLength={30}
              placeholder="012 345 678"
              defaultValue={product?.shopPhone ? phoneText(product.shopPhone) : ""}
              error={fields.shopPhone}
            />
            <TextField label="ឯកតា" name="unitLabel" maxLength={50} placeholder="ដើម, បាច់, ផើង" defaultValue={product?.unitLabel ?? ""} error={fields.unitLabel} />
            <div className="flex items-end"><Toggle label="បង្ហាញក្នុងហាង" text="បង្ហាញក្នុងហាង" checked={visible} onChange={setVisible} disabled={readOnly} /></div>
            <TextArea label="ការពិពណ៌នា" name="description" rows={5} maxLength={5000} defaultValue={product?.description ?? ""} error={fields.description} className="md:col-span-2" />
          </div>
        </Card>

        {photos}

        <Card
          title="ទំហំ និងតម្លៃ"
          actions={!readOnly && sizes.length < 20 && (
            <Button variant="secondary" size="pill" onClick={() => { setSizes([...sizes, newSize(nextKey)]); setNextKey(nextKey - 1); }}>
              <Plus className="size-4" aria-hidden />បន្ថែមទំហំ
            </Button>
          )}
        >
          <ul className="flex flex-col gap-4">
            {sizes.map((s, n) => (
              <li key={s.key} className="grid grid-cols-2 items-start gap-3 border-b pb-4 last:border-0 last:pb-0 md:grid-cols-[2fr_1fr_1fr_1fr_auto]">
                <TextField label="ទំហំ" required maxLength={50} placeholder="មធ្យម" value={s.name} onChange={(e) => edit(s.key, { name: e.target.value })} error={fields[`variants[${n}].sizeName`]} className="max-md:col-span-2" />
                <TextField label="តម្លៃ ($)" required inputMode="decimal" placeholder="25.00" value={s.price} onChange={(e) => edit(s.key, { price: e.target.value })} error={fields[`variants[${n}].priceCents`]} />
                {product ? (
                  <TextField label="ស្តុក" readOnly disabled value={s.id ? product.variants.find((v) => v.id === s.id)?.stockQty ?? 0 : 0} />
                ) : (
                  <TextField label="ស្តុកដំបូង" type="number" required min={0} max={1000000} value={s.stock} onChange={(e) => edit(s.key, { stock: e.target.value })} error={fields[`variants[${n}].stockQty`]} />
                )}
                <TextField label="ជូនដំណឹងពេលសល់" type="number" required min={0} max={1000000} value={s.low} onChange={(e) => edit(s.key, { low: e.target.value })} error={fields[`variants[${n}].lowStockLevel`]} />
                {!readOnly && (
                  <FieldButton>
                    <IconButton label={`ដកចេញទំហំ ${s.name}`} disabled={sizes.length === 1} onClick={() => setSizes(sizes.filter((x) => x.key !== s.key))} className="text-destructive">
                      <Trash2 className="size-4" aria-hidden />
                    </IconButton>
                  </FieldButton>
                )}
              </li>
            ))}
          </ul>
          {product && <p className="mt-4 text-sm text-muted-foreground">ទំហំថ្មីចាប់ផ្តើមពីស្តុក 0។ បន្ទាប់ពីរក្សាទុក សូមបន្ថែមស្តុកនៅផ្នែក «ស្តុក»។</p>}
        </Card>

        <Card title="ការថែទាំ">
          <div className="grid gap-4 md:grid-cols-3">
            <TextArea label="ពន្លឺថ្ងៃ" name="careLight" maxLength={500} defaultValue={product?.careLight ?? ""} error={fields.careLight} />
            <TextArea label="ការស្រោចទឹក" name="careWater" maxLength={500} defaultValue={product?.careWater ?? ""} error={fields.careWater} />
            <TextArea label="ទីតាំងដាក់" name="carePlacement" maxLength={500} defaultValue={product?.carePlacement ?? ""} error={fields.carePlacement} />
          </div>
        </Card>

        {!readOnly && <Button type="submit" busy={busy} className="self-end px-10">រក្សាទុក</Button>}
      </fieldset>
    </form>
  );
}
