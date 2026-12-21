"use client";

import { Menu, UserRound } from "lucide-react";
import Link from "next/link";
import { usePathname, useRouter, useSearchParams } from "next/navigation";
import { useLayoutEffect, useState } from "react";
import { Dialog } from "@/components/shared/dialog";
import { SearchForm } from "@/components/shared/search-form";
import { Button } from "@/components/ui/button";
import { cn } from "@/lib/utils";

export type NavItem = { href: string; text: string };

export function NavLinks({ links }: { links: NavItem[] }) {
  const pathname = usePathname();
  const categoryId = useSearchParams().get("categoryId");
  const here = pathname === "/products" && categoryId ? `/products?categoryId=${categoryId}` : pathname;
  return (
    <nav aria-label="ម៉ឺនុយចម្បង" className="hidden items-center gap-5 lg:flex xl:gap-7">
      {links.map((l) => (
        <Link
          key={l.href}
          href={l.href}
          aria-current={l.href === here ? "page" : undefined}
          className={cn(
            "border-b-2 border-transparent pb-1 font-heading text-sm font-semibold whitespace-nowrap text-mist transition-colors hover:text-white",
            l.href === here && "border-peach text-white",
          )}
        >
          {l.text}
        </Link>
      ))}
    </nav>
  );
}

export function SearchBox({ onDone }: { onDone?: () => void }) {
  const router = useRouter();
  return (
    <SearchForm
      placeholder="ស្វែងរកផ្កា ឬដើមឈើ..."
      className="text-ink"
      onSearch={(words) => {
        router.push(words ? `/products?search=${encodeURIComponent(words)}` : "/products");
        onDone?.();
      }}
    />
  );
}

export function MobileMenu({ links }: { links: NavItem[] }) {
  const [open, setOpen] = useState(false);
  const close = () => setOpen(false);
  useLayoutEffect(() => () => setOpen(false), []); // close it when the page is hidden

  return (
    <div className="lg:hidden">
      <button
        type="button"
        aria-label="ម៉ឺនុយ"
        onClick={() => setOpen(true)}
        className="inline-flex size-11 items-center justify-center rounded-full bg-forest-dark transition-colors hover:bg-sage"
      >
        <Menu className="size-5" aria-hidden />
      </button>
      <Dialog open={open} onClose={close} title="ម៉ឺនុយ" side="right">
        <SearchBox onDone={close} />
        <nav aria-label="ម៉ឺនុយ" className="mt-4 flex flex-col">
          {links.map((l) => (
            <Link key={l.href} href={l.href} onClick={close} className="border-b py-4 font-heading text-base font-semibold">{l.text}</Link>
          ))}
        </nav>
        <Button asChild variant="secondary" className="mt-6">
          <Link href="/admin" prefetch={false} onClick={close}><UserRound aria-hidden />ទៅផ្ទាំងគ្រប់គ្រង</Link>
        </Button>
      </Dialog>
    </div>
  );
}
