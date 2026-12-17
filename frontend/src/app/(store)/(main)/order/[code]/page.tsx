import type { Metadata } from "next";
import { Suspense } from "react";
import { Tracking } from "@/components/store/tracking";
import { Skeleton } from "@/components/ui/skeleton";

export const metadata: Metadata = { title: "តាមដានការកុម្ម៉ង់", robots: { index: false } };

export default function OrderPage() {
  return (
    <div className="mx-auto max-w-3xl px-4 py-6 sm:px-8 sm:py-10">
      <Suspense fallback={<Skeleton className="h-96" />}><Tracking /></Suspense>
    </div>
  );
}
