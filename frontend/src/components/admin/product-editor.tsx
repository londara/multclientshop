"use client";

import { ArrowLeft } from "lucide-react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { useState } from "react";
import { LoadError } from "@/components/shared/feedback";
import { Skeleton } from "@/components/ui/skeleton";
import { api } from "@/lib/client-api";
import { notify } from "@/lib/notice";
import type { AdminProduct } from "@/lib/types";
import { updateShop, useLoad } from "@/lib/use-api";
import { AuditNote } from "./parts";
import { ProductForm } from "./product-form";
import { ProductPhotos } from "./product-photos";
import { ProductStock } from "./product-stock";
import { PanelPage, usePanel } from "./shell";

export function ProductEditor() {
  const { id } = useParams<{ id: string }>();
  const path = `/api/admin/products/${id}`;
  const { isAdmin } = usePanel();
  const { data: product, error, reload, setData } = useLoad<AdminProduct>(path);
  const [saves, setSaves] = useState(0);

  if (!product)
    return <PanelPage title="ផលិតផល">{error ? <LoadError error={error} onRetry={reload} /> : <Skeleton className="h-96" />}</PanelPage>;

  return (
    <PanelPage title={product.name}>
      <Link href="/admin/products" className="inline-flex items-center gap-2 self-start text-sm font-semibold hover:underline"><ArrowLeft className="size-4" aria-hidden />ផលិតផលទាំងអស់</Link>

      <ProductStock product={product} onChange={reload} />
      {isAdmin && <ProductPhotos product={product} onChange={reload} />}

      {/* The key starts the form again only after a save, so stock and photo changes keep unsaved text */}
      <ProductForm
        key={`${product.id}-${saves}`}
        product={product}
        readOnly={!isAdmin}
        onSave={async (body) => {
          setData(await api<AdminProduct>("PUT", path, body));
          setSaves((n) => n + 1);
          notify("បានរក្សាទុក");
          await updateShop();
        }}
      />
      <AuditNote audit={product.audit} />
    </PanelPage>
  );
}
