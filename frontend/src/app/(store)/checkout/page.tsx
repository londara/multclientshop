import type { Metadata } from "next";
import { Checkout } from "@/components/store/checkout";

export const metadata: Metadata = { title: "កន្ត្រក និងការកុម្ម៉ង់", robots: { index: false } };

export default function CheckoutPage() {
  return (
    <div className="mx-auto max-w-7xl px-4 py-6 sm:px-8 sm:py-10">
      <h1 className="mb-1 text-2xl font-bold sm:text-[28px]">ទំព័រកន្ត្រក និងការកុម្ម៉ង់</h1>
      <p className="mb-8 text-sm lg:mb-10 text-muted-foreground">សូមបំពេញព័ត៌មានដឹកជញ្ជូនខាងក្រោម។ អ្នកបង់ប្រាក់ពេលទទួលទំនិញ។</p>
      <Checkout />
    </div>
  );
}
