import { ArrowRight } from "lucide-react";
import type { Metadata } from "next";
import Link from "next/link";
import { Suspense } from "react";
import { ProductCard } from "@/components/store/product-card";
import { Reveal } from "@/components/store/reveal";
import { Empty } from "@/components/shared/feedback";
import { Photo } from "@/components/shared/photo";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { getCategories, getProducts, getShop } from "@/lib/store-api";

export async function generateMetadata(): Promise<Metadata> {
  const shop = await getShop();
  return { title: { absolute: shop.shopName }, description: shop.heroText ?? undefined };
}

export default function HomePage() {
  return (
    <div className="mx-auto flex max-w-7xl flex-col gap-12 px-4 py-6 sm:px-8 sm:py-10 lg:gap-16">
      <Suspense fallback={<HomeSkeleton />}><HomeContent /></Suspense>
    </div>
  );
}

async function HomeContent() {
  const [shop, categories, products] = await Promise.all([
    getShop(),
    getCategories(),
    getProducts({ sort: "best-selling", size: 8 }),
  ]);

  return (
    <>
      <section className="grid items-center overflow-hidden rounded-lg border bg-soft shadow-xs lg:grid-cols-2">
        <div className="flex flex-col items-start gap-7 p-6 sm:p-10 lg:p-16">
          <h1 className="text-[32px] font-bold tracking-tight lg:text-5xl lg:leading-[64px]">
            {shop.heroTitle ?? "នាំយកធម្មជាតិស្រស់បំព្រងចូលក្នុងផ្ទះអ្នក"}
          </h1>
          <p className="max-w-prose text-muted-foreground">
            {shop.heroText ?? "ដើមឈើលម្អក្នុងផ្ទះ ផ្កាស្រស់ និងការណែនាំអំពីការថែទាំ ដឹកជញ្ជូនដល់មុខផ្ទះ។"}
          </p>
          <Button asChild size="lg" className="px-10"><Link href="/products">ទិញឥឡូវនេះ <ArrowRight aria-hidden /></Link></Button>
        </div>
        <div className="h-full p-4 pt-0 lg:p-7">
          <Photo src={shop.heroImageUrl ?? "/hero.svg"} alt="ដើមឈើលម្អក្នុងផ្ទះ" first className="h-full min-h-64 rounded-lg bg-leaf sm:min-h-80" />
        </div>
      </section>

      {categories.length > 0 && (
        <Reveal>
          <section className="flex flex-col gap-7">
            <h2 className="text-2xl font-bold sm:text-[28px]">ប្រភេទផលិតផល</h2>
            <ul className="grid grid-cols-2 gap-4 lg:grid-cols-4 lg:gap-7">
              {categories.map((c) => (
                <li key={c.id}>
                  <Link
                    href={`/products?categoryId=${c.id}`}
                    className="group flex h-full flex-col gap-4 rounded-lg border bg-white p-3 text-center shadow-xs transition-colors hover:bg-leaf sm:p-4"
                  >
                    <Photo src={c.imageUrl} alt="" className="aspect-[4/3] rounded-md" imageClass="transition-transform duration-250 group-hover:scale-105" />
                    <h3 className="py-1 text-base font-semibold">{c.name}</h3>
                  </Link>
                </li>
              ))}
            </ul>
          </section>
        </Reveal>
      )}

      <Reveal>
        <section className="flex flex-col gap-7">
          <div className="flex items-center justify-between gap-4">
            <h2 className="text-2xl font-bold sm:text-[28px]">ផលិតផលលក់ដាច់</h2>
            {products.items.length > 0 && <Button asChild variant="link" className="px-0"><Link href="/products">មើលទាំងអស់ <ArrowRight aria-hidden /></Link></Button>}
          </div>
          {products.items.length === 0 ? (
            <div className="rounded-lg border bg-white shadow-xs"><Empty text="ផលិតផលថ្មីៗនឹងមកដល់ឆាប់ៗនេះ!" /></div>
          ) : (
            <ul className="grid grid-cols-2 gap-4 md:grid-cols-3 lg:grid-cols-4 lg:gap-7">
              {products.items.map((p) => <li key={p.id}><ProductCard product={p} /></li>)}
            </ul>
          )}
        </section>
      </Reveal>
    </>
  );
}

function HomeSkeleton() {
  return (
    <>
      <Skeleton className="h-96" />
      <div className="grid grid-cols-2 gap-4 lg:grid-cols-4 lg:gap-7">
        {[1, 2, 3, 4].map((n) => <Skeleton key={n} className="h-64" />)}
      </div>
    </>
  );
}
