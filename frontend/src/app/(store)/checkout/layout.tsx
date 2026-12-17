import { Suspense } from "react";
import { CheckoutFooter } from "@/components/store/footer";
import { CheckoutHeader, HeaderFrame } from "@/components/store/header";

/** Checkout has a small header and footer, so nothing takes the customer away from the form. */
export default function CheckoutLayout({ children }: { children: React.ReactNode }) {
  return (
    <>
      <Suspense fallback={<HeaderFrame />}><CheckoutHeader /></Suspense>
      <main className="flex-1">{children}</main>
      <Suspense fallback={null}><CheckoutFooter /></Suspense>
    </>
  );
}
