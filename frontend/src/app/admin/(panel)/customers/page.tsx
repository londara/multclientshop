import type { Metadata } from "next";
import { Customers } from "@/components/admin/customers";

export const metadata: Metadata = { title: "អតិថិជន" };

// The panel shows a page only after the login check
export const instant = false;

export default function CustomersPage() {
  return <Customers />;
}
