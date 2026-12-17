import type { Metadata } from "next";
import { CustomerView } from "@/components/admin/customer-view";

export const metadata: Metadata = { title: "ប្រវត្តិទិញ" };

// The panel shows a page only after the login check
export const instant = false;

export default function CustomerPage() {
  return <CustomerView />;
}
