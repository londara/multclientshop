import type { Metadata } from "next";
import { SettingsView } from "@/components/admin/settings";

export const metadata: Metadata = { title: "ការកំណត់" };

// The panel shows a page only after the login check
export const instant = false;

export default function SettingsPage() {
  return <SettingsView />;
}
