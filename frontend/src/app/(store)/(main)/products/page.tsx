import type { Metadata } from "next";
import Link from "next/link";
import { Suspense } from "react";
import { ProductCard } from "@/components/store/product-card";
import { SortSelect } from "@/components/store/sort-select";
import { buttonVariants } from "@/components/ui/button";
import { Empty } from "@/components/shared/feedback";
import { Skeleton } from "@/components/ui/skeleton";
import { getCategories, getProducts } from "@/lib/store-api";

export const metadata: Metadata = { title: "ផលិតផល", description: "ដើមឈើ ផ្កា ផើង និងដីដាំ" };

const SORTS = ["newest", "price", "best-selling"];

type Search = Promise<Record<string, string | string[] | undefined>>;

export default function ProductsPage({ searchParams }: { searchParams: Search }) {
  return (
    <div className="mx-auto max-w-7xl px-4 py-6 sm:px-8 sm:py-10">
      <Suspense fallback={<ListSkeleton />}><ProductList searchParams={searchParams} /></Suspense>
    </div>
  );
}

async function ProductList({ searchParams }: { searchParams: Search }) {
  const values = await searchParams;
  const text = (name: string) => (typeof values[name] === "string" ? values[name].trim() : "");
  const number = (name: string) => (/^\d{1,9}$/.test(text(name)) ? Number(text(name)) : undefined);

  // Wrong words in the address are ignored
  const search = text("search").slice(0, 100);
  const categoryId = number("categoryId");
  const sort = SORTS.includes(text("sort")) ? text("sort") : "newest";
  // The address counts pages from 1, like the screen; the API counts them from 0
  const page = Math.max(1, number("page") ?? 1);

  const [categories, products] = await Promise.all([
    getCategories(),
    getProducts({ search, categoryId, sort, page: page - 1, size: 12 }),
  ]);

  const link = (change: Record<string, string | number | undefined>) => {
    const all = { search, categoryId, sort: sort === "newest" ? undefined : sort, page: undefined, ...change };
    const params = new URLSearchParams();
    for (const [name, value] of Object.entries(all)) if (value && !(name === "page" && value === 1)) params.set(name, String(value));
    return params.size ? `/products?${params}` : "/products";
  };
  const chip = (active: boolean) =>
    `inline-flex h-10 items-center rounded-full border px-5 text-sm font-semibold font-heading transition-colors ${
      active ? "border-forest bg-forest text-white" : "border-line bg-white hover:bg-leaf"
    }`;
  const category = categories.find((c) => c.id === categoryId);

  return (
    <div className="flex flex-col gap-6">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="mb-1 text-2xl font-bold sm:text-[28px]">{category?.name ?? "ផលិតផលទាំងអស់"}</h1>
          <p className="text-sm text-muted-foreground">
            {search && <>លទ្ធផលសម្រាប់ «{search}»: </>}{products.totalItems} មុខ
          </p>
        </div>
        <SortSelect value={sort} />
      </div>

      <nav aria-label="ប្រភេទ" className="flex flex-wrap gap-2">
        <Link href={link({ categoryId: undefined })} aria-current={categoryId ? undefined : "true"} className={chip(!categoryId)}>ទាំងអស់</Link>
        {categories.map((c) => (
          <Link key={c.id} href={link({ categoryId: c.id })} aria-current={c.id === categoryId ? "true" : undefined} className={chip(c.id === categoryId)}>
            {c.name}
          </Link>
        ))}
      </nav>

      {products.items.length === 0 ? (
        <Empty text="រកមិនឃើញផលិតផលទេ។">
          <Link href="/products" className={buttonVariants({ variant: "secondary" })}>មើលផលិតផលទាំងអស់</Link>
        </Empty>
      ) : (
        <ul className="grid grid-cols-2 gap-4 md:grid-cols-3 lg:grid-cols-4 lg:gap-7">
          {products.items.map((p, n) => <li key={p.id}><ProductCard product={p} first={n < 4} /></li>)}
        </ul>
      )}

      {products.totalPages > 1 && (
        <nav aria-label="ទំព័រ" className="flex items-center justify-center gap-4 pt-4">
          {page > 1 && <Link href={link({ page: page - 1 })} className={buttonVariants({ variant: "outline" })}>ទំព័រមុន</Link>}
          <span className="text-sm text-muted-foreground">ទំព័រ {page} នៃ {products.totalPages}</span>
          {page < products.totalPages && <Link href={link({ page: page + 1 })} className={buttonVariants({ variant: "outline" })}>ទំព័របន្ទាប់</Link>}
        </nav>
      )}
    </div>
  );
}

function ListSkeleton() {
  return (
    <div className="flex flex-col gap-6">
      <Skeleton className="h-12 w-64" />
      <div className="grid grid-cols-2 gap-4 md:grid-cols-3 lg:grid-cols-4 lg:gap-7">
        {[1, 2, 3, 4, 5, 6, 7, 8].map((n) => <Skeleton key={n} className="h-72" />)}
      </div>
    </div>
  );
}
