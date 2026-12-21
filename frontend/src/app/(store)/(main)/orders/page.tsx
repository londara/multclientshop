import type { Metadata } from "next";
import { OrderHistory } from "@/components/store/order-history";

export const metadata: Metadata = { title: "ការកុម្ម៉ង់", robots: { index: false } };

export default function OrdersPage() {
  return (
    <div className="mx-auto flex max-w-3xl flex-col gap-6 px-4 py-6 sm:px-8 sm:py-10">
      <div>
        <h1 className="text-2xl font-bold sm:text-[28px]">ការកុម្ម៉ង់របស់ខ្ញុំ</h1>
        <p className="mt-1 text-muted-foreground">មើលស្ថានភាព និងប្រវត្តិនៃការកុម្ម៉ង់របស់អ្នក។</p>
      </div>
      <OrderHistory />
    </div>
  );
}
