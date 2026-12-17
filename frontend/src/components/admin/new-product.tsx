"use client";

import { ArrowLeft } from "lucide-react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { api } from "@/lib/client-api";
import { notify } from "@/lib/notice";
import type { AdminProduct } from "@/lib/types";
import { updateShop } from "@/lib/use-api";
import { ProductForm } from "./product-form";
import { NewPhotos, uploadPhotos, type NewPhoto } from "./product-photos";
import { PanelPage } from "./shell";

export function NewProduct() {
  const router = useRouter();
  const [saves, setSaves] = useState(0); // an empty form for the next product
  const [photos, setPhotos] = useState<NewPhoto[]>([]);

  return (
    <PanelPage title="បន្ថែមផលិតផលថ្មី">
      <Link href="/admin/products" className="inline-flex items-center gap-2 self-start text-sm font-semibold hover:underline"><ArrowLeft className="size-4" aria-hidden />ផលិតផលទាំងអស់</Link>
      <ProductForm
        key={saves}
        photos={<NewPhotos photos={photos} onChange={setPhotos} />}
        onSave={async (body) => {
          const product = await api<AdminProduct>("POST", "/api/admin/products", body);
          // The product is saved now. When a photo fails, the next page can add it again
          const problems = await uploadPhotos(product.id, photos.map((p) => p.file), product.name);
          if (problems.length > 0) notify(`បានបង្កើតផលិតផល តែរូបភាពខ្លះមិនបាន។ ${problems.join(" · ")}`, true);
          else notify("បានបង្កើតផលិតផល");
          await updateShop();
          photos.forEach((p) => URL.revokeObjectURL(p.src));
          setPhotos([]);
          setSaves((n) => n + 1);
          router.replace(`/admin/products/${product.id}`);
        }}
      />
    </PanelPage>
  );
}
