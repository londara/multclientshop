import { ArrowLeft, UserRound } from "lucide-react";
import Link from "next/link";
import { Suspense } from "react";
import { Logo } from "@/components/shared/logo";
import { getCategories, getShop } from "@/lib/store-api";
import type { Shop } from "@/lib/types";
import { CartButton } from "./cart-button";
import { MobileMenu, NavLinks, SearchBox, type NavItem } from "./nav";

export async function Header() {
  const [shop, categories] = await Promise.all([getShop(), getCategories()]);
  const links: NavItem[] = [
    { href: "/", text: "ទំព័រដើម" },
    // A new shop without categories still has a way to the products
    ...(categories.length > 0
      ? categories.slice(0, 3).map((c) => ({ href: `/products?categoryId=${c.id}`, text: c.name }))
      : [{ href: "/products", text: "ផលិតផល" }]),
    { href: "/care", text: "វិធីថែទាំ" },
    { href: "/orders", text: "ការកុម្ម៉ង់" },
  ];
  return (
    <HeaderFrame shop={shop}>
      <Suspense fallback={null}><NavLinks links={links} /></Suspense>
      <div className="flex shrink-0 items-center gap-2 sm:gap-4">
        <div className="hidden w-64 md:block lg:w-52 xl:w-72"><SearchBox /></div>
        {/* Always a new check in proxy.ts: the panel if logged in, the login page if not. Phones have it in the menu */}
        <Link
          href="/admin"
          prefetch={false}
          aria-label="ទៅផ្ទាំងគ្រប់គ្រង"
          title="ទៅផ្ទាំងគ្រប់គ្រង"
          className="hidden size-11 items-center justify-center rounded-full bg-forest-dark transition-colors hover:bg-sage sm:inline-flex"
        >
          <UserRound className="size-5" aria-hidden />
        </Link>
        <CartButton />
        <MobileMenu links={links} />
      </div>
    </HeaderFrame>
  );
}

export async function CheckoutHeader() {
  return (
    <HeaderFrame shop={await getShop()}>
      <Link
        href="/"
        className="inline-flex h-10 items-center gap-1.5 rounded-full border border-sage bg-forest-dark px-4 font-heading text-sm font-semibold transition-colors hover:bg-sage"
      >
        <ArrowLeft className="size-4" aria-hidden />
        <span className="max-sm:hidden">ត្រឡប់ទៅទំព័រដើម</span><span className="sm:hidden">ទំព័រដើម</span>
      </Link>
    </HeaderFrame>
  );
}

/** Also shown while the shop details are loading. */
export function HeaderFrame({ shop, children }: { shop?: Shop; children?: React.ReactNode }) {
  return (
    <header className="sticky top-0 z-30 border-b border-forest-dark bg-forest text-white shadow-sm">
      <div className="mx-auto flex min-h-19 max-w-7xl items-center justify-between gap-4 px-4 py-3 sm:px-8 lg:gap-7">
        <Link href="/" className="inline-flex min-w-0 items-center gap-2">
          <Logo src={shop?.logoUrl} />
          <span className="truncate font-heading text-lg font-semibold">{shop?.shopName}</span>
        </Link>
        {children}
      </div>
    </header>
  );
}
