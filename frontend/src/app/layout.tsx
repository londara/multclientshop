import type { Metadata } from "next";
import { Kantumruy_Pro, Noto_Sans_Khmer } from "next/font/google";
import { Toaster } from "@/components/ui/sonner";
import "./globals.css";

const heading = Kantumruy_Pro({ subsets: ["khmer", "latin"], variable: "--font-kantumruy" });
const body = Noto_Sans_Khmer({ subsets: ["khmer", "latin"], variable: "--font-noto-khmer" });

export const metadata: Metadata = {
  title: { default: "សួនធម្មជាតិ", template: "%s | សួនធម្មជាតិ" },
  description: "ហាងលក់ដើមឈើ និងផ្កា ដឹកជញ្ជូនដល់ផ្ទះ",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="km" className={`${heading.variable} ${body.variable}`}>
      <body>
        {children}
        <Toaster position="top-center" />
      </body>
    </html>
  );
}
