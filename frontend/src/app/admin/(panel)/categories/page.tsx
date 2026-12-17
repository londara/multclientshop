import type { Metadata } from "next";
import { Categories } from "@/components/admin/categories";

export const metadata: Metadata = { title: "ប្រភេទផលិតផល" };

// The panel shows a page only after the login check
export const instant = false;

export default function CategoriesPage() {
  return <Categories />;
}
