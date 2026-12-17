import type { Metadata } from "next";
import { Orders } from "@/components/admin/orders";

export const metadata: Metadata = { title: "ការកុម្ម៉ង់" };

// The panel shows a page only after the login check
export const instant = false;

export default function OrdersPage() {
  return <Orders />;
}
