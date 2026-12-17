import type { Metadata } from "next";

export const metadata: Metadata = {
  title: { default: "ផ្ទាំងគ្រប់គ្រង", template: "%s | ផ្ទាំងគ្រប់គ្រង" },
  robots: { index: false, follow: false },
};

export default function AdminLayout({ children }: { children: React.ReactNode }) {
  return <div className="min-h-dvh bg-soft">{children}</div>;
}
