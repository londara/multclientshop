import type { Metadata } from "next";
import { NewProduct } from "@/components/admin/new-product";

export const metadata: Metadata = { title: "ផលិតផលថ្មី" };

// The panel shows a page only after the login check
export const instant = false;

export default function NewProductPage() {
  return <NewProduct />;
}
