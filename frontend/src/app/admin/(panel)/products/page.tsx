import type { Metadata } from "next";
import { Products } from "@/components/admin/products";

export const metadata: Metadata = { title: "ផលិតផល និងស្តុក" };

// The panel shows a page only after the login check
export const instant = false;

export default function ProductsPage() {
  return <Products />;
}
