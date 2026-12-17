import { Suspense } from "react";
import { CartDrawer } from "@/components/store/cart-drawer";
import { Footer } from "@/components/store/footer";
import { Header, HeaderFrame } from "@/components/store/header";

export default function MainLayout({ children }: { children: React.ReactNode }) {
  return (
    <>
      <Suspense fallback={<HeaderFrame />}><Header /></Suspense>
      <main className="flex-1">{children}</main>
      <Suspense fallback={null}><Footer /></Suspense>
      <CartDrawer />
    </>
  );
}
