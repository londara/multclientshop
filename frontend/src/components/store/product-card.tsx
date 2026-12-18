import Link from "next/link";
import { Photo } from "@/components/shared/photo";
import { Badge } from "@/components/ui/badge";
import { money } from "@/lib/format";
import type { ProductCard as Product } from "@/lib/types";
import { QuickAdd } from "./quick-add";

export function ProductCard({ product, first = false }: { product: Product; first?: boolean }) {
  return (
    <article className="group relative flex h-full flex-col overflow-hidden rounded-lg border bg-white shadow-xs transition-shadow duration-250 hover:shadow-md">
      <Photo
        src={product.imageUrl}
        alt=""
        first={first}
        className="aspect-square"
        imageClass="transition-transform duration-250 group-hover:scale-105"
      />
      {product.soldOut && <Badge className="absolute top-3 left-3 bg-white text-danger-ink shadow-xs">អស់ស្តុក</Badge>}
      <div className="flex flex-1 flex-col justify-between gap-4 p-3 sm:p-4">
        <div>
          <h3 className="text-base font-semibold">
            {/* The link covers the whole card */}
            <Link href={`/products/${product.id}`} className="after:absolute after:inset-0">{product.name}</Link>
          </h3>
          <p className="mt-1 font-heading text-sm font-semibold text-price tabular-nums">
            {product.priceFrom && <span className="font-normal">ចាប់ពី </span>}{money(product.priceCents)}
          </p>
        </div>
        <QuickAdd productId={product.id} name={product.name} soldOut={product.soldOut} />
      </div>
    </article>
  );
}
