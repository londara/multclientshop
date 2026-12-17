import type { Metadata } from "next";
import Link from "next/link";
import { notFound } from "next/navigation";
import { Suspense } from "react";
import { CareCards } from "@/components/store/care-cards";
import { ProductView } from "@/components/store/product-view";
import { Skeleton } from "@/components/ui/skeleton";
import { getProduct, getShop } from "@/lib/store-api";

type Props = { params: Promise<{ id: string }> };

export async function generateMetadata({ params }: Props): Promise<Metadata> {
  const [product, shop] = await Promise.all([getProduct((await params).id), getShop()]);
  if (!product) return { title: "រកមិនឃើញផលិតផល", robots: { index: false } };
  return {
    title: { absolute: `${product.name} | ${shop.shopName}` },
    description: product.description?.slice(0, 160),
  };
}

export default function ProductPage({ params }: Props) {
  return (
    <div className="mx-auto max-w-7xl px-4 py-6 sm:px-8 sm:py-10">
      <Suspense fallback={<ProductSkeleton />}><ProductContent params={params} /></Suspense>
    </div>
  );
}

async function ProductContent({ params }: Props) {
  const product = await getProduct((await params).id);
  if (!product) notFound();

  return (
    <div className="flex flex-col gap-8 lg:gap-16">
      <nav aria-label="ផ្លូវទំព័រ" className="flex flex-wrap gap-2 text-sm text-muted-foreground">
        <Link href="/" className="hover:underline">ទំព័រដើម</Link> /
        <Link href={`/products?categoryId=${product.categoryId}`} className="hover:underline">{product.categoryName}</Link> /
        <span aria-current="page" className="font-semibold text-ink">{product.name}</span>
      </nav>

      <ProductView key={product.id} product={product} />

      <CareCards light={product.careLight} water={product.careWater} placement={product.carePlacement} />
    </div>
  );
}

function ProductSkeleton() {
  return (
    <div className="grid gap-8 lg:grid-cols-2 lg:gap-10">
      <Skeleton className="aspect-square" />
      <Skeleton className="h-96" />
    </div>
  );
}
