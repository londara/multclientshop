import type { Metadata } from "next";
import { StaffList } from "@/components/admin/staff";

export const metadata: Metadata = { title: "បុគ្គលិក" };

// The panel shows a page only after the login check
export const instant = false;

export default function StaffPage() {
  return <StaffList />;
}
