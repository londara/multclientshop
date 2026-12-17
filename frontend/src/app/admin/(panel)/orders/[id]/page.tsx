import type { Metadata } from "next";
import { OrderView } from "@/components/admin/order-view";

export const metadata: Metadata = { title: "ព័ត៌មានការកុម្ម៉ង់" };

// The panel shows a page only after the login check
export const instant = false;

export default function OrderPage() {
  return <OrderView />;
}
