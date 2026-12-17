import type { Metadata } from "next";
import { Account } from "@/components/admin/account";

export const metadata: Metadata = { title: "គណនីរបស់ខ្ញុំ" };

// The panel shows a page only after the login check
export const instant = false;

export default function AccountPage() {
  return <Account />;
}
