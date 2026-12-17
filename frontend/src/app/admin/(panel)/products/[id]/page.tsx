import type { Metadata } from "next";
import { ProductEditor } from "@/components/admin/product-editor";

export const metadata: Metadata = { title: "កែប្រែផលិតផល" };

// The panel shows a page only after the login check
export const instant = false;

export default function ProductPage() {
  return <ProductEditor />;
}
