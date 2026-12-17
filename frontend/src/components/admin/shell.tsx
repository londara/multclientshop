"use client";

import { LayoutDashboard, Menu, Settings, Shapes, ShoppingBag, Sprout, Store, UserCog, Users } from "lucide-react";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { createContext, useContext, useEffect, useState } from "react";
import { Dialog } from "@/components/shared/dialog";
import { Empty, LoadError } from "@/components/shared/feedback";
import { IconButton } from "@/components/shared/icon-button";
import { Logo } from "@/components/shared/logo";
import { Photo } from "@/components/shared/photo";
import { Skeleton } from "@/components/ui/skeleton";
import { Toaster } from "@/components/ui/sonner";
import { notify } from "@/lib/notice";
import type { Me, Shop } from "@/lib/types";
import { useLoad } from "@/lib/use-api";
import { cn } from "@/lib/utils";
import { usePendingOrders } from "./use-pending-orders";

const MENU = [
  { href: "/admin", text: "ផ្ទាំងគ្រប់គ្រង", Icon: LayoutDashboard, adminOnly: true },
  { href: "/admin/orders", text: "ការកុម្ម៉ង់", Icon: ShoppingBag },
  { href: "/admin/products", text: "ផលិតផល និងស្តុក", Icon: Sprout },
  { href: "/admin/categories", text: "ប្រភេទផលិតផល", Icon: Shapes },
  { href: "/admin/customers", text: "អតិថិជន", Icon: Users },
  { href: "/admin/staff", text: "បុគ្គលិក", Icon: UserCog, adminOnly: true },
  { href: "/admin/settings", text: "ការកំណត់", Icon: Settings, adminOnly: true },
];
const ADMIN_PAGES = ["/admin", "/admin/products/new", "/admin/staff", "/admin/settings"];

type Panel = {
  me: Me;
  isAdmin: boolean;
  reloadMe: () => void;
  reloadShop: () => void;
  newestOrderId: number;
  recountOrders: () => void;
  openMenu: () => void;
};
const PanelContext = createContext<Panel | null>(null);

export function usePanel() {
  const panel = useContext(PanelContext);
  if (!panel) throw new Error("usePanel() works only inside the admin panel");
  return panel;
}

/** The frame of every admin page. Spring Boot checks each request again, so this only guides the user. */
export function Shell({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();
  const router = useRouter();
  const [menuOpen, setMenuOpen] = useState(false);
  const { data: me, error, reload } = useLoad<Me>("/api/admin/me", true);
  const shop = useLoad<Shop>("/api/store/shop", true);
  const orders = usePendingOrders(me !== undefined, (count) => notify(`មានការកុម្ម៉ង់ថ្មី! កំពុងរង់ចាំ ${count}`));

  const isAdmin = me?.role === "ADMIN";
  const staffOnDashboard = me !== undefined && !isAdmin && pathname === "/admin";
  useEffect(() => {
    if (staffOnDashboard) router.replace("/admin/orders");
  }, [staffOnDashboard, router]);

  // After a logout, the Back button can show an old copy of the page. Load it again, so the login is checked
  useEffect(() => {
    const check = (e: PageTransitionEvent) => e.persisted && window.location.reload();
    window.addEventListener("pageshow", check);
    return () => window.removeEventListener("pageshow", check);
  }, []);

  if (!me) return error ? <div className="p-8"><LoadError error={error} onRetry={reload} /></div> : <Skeleton className="h-dvh rounded-none" />;

  const allowed = isAdmin || !ADMIN_PAGES.includes(pathname);
  const menu = { shop: shop.data, pathname, isAdmin, pending: orders.pending, onChoose: () => setMenuOpen(false) };
  const panel = {
    me,
    isAdmin,
    reloadMe: reload,
    reloadShop: shop.reload,
    newestOrderId: orders.newestOrderId,
    recountOrders: orders.recount,
    openMenu: () => setMenuOpen(true),
  };

  return (
    <PanelContext value={panel}>
      <div className="lg:pl-64">
        <aside className="fixed inset-y-0 left-0 z-20 hidden w-64 overflow-y-auto bg-forest text-white lg:block"><SideMenu {...menu} /></aside>
        <Dialog open={menuOpen} onClose={() => setMenuOpen(false)} title="ម៉ឺនុយ" side="left">
          <div className="-m-5 flex-1 overflow-y-auto bg-forest text-white"><SideMenu {...menu} /></div>
        </Dialog>
        {allowed ? children : !staffOnDashboard && <main className="p-8"><Empty text="អ្នកមិនមានសិទ្ធិបើកទំព័រនេះទេ។" /></main>}
      </div>
      <Toaster position="top-center" />
    </PanelContext>
  );
}

type MenuProps = { shop?: Shop; pathname: string; isAdmin: boolean; pending: number; onChoose: () => void };

function SideMenu({ shop, pathname, isAdmin, pending, onChoose }: MenuProps) {
  return (
    <div className="flex min-h-full flex-col p-7">
      <p className="flex min-h-9 items-center gap-2 px-2">
        <Logo src={shop?.logoUrl} className="size-9" />
        <span className="truncate font-heading text-lg font-semibold">{shop?.shopName}</span>
      </p>
      <nav aria-label="ម៉ឺនុយគ្រប់គ្រង" className="mt-10 mb-7 flex flex-1 flex-col gap-1">
        {MENU.filter((m) => isAdmin || !m.adminOnly).map(({ href, text, Icon }) => {
          const active = href === "/admin" ? pathname === href : pathname.startsWith(href);
          return (
            <Link
              key={href}
              href={href}
              onClick={onChoose}
              aria-current={active ? "page" : undefined}
              className={cn(
                "flex h-10 items-center gap-4 rounded-lg px-4 font-heading text-sm font-semibold text-mist transition-colors hover:bg-forest-dark hover:text-white pointer-coarse:h-12",
                active && "bg-white text-forest hover:bg-white hover:text-forest",
              )}
            >
              <Icon className="size-4.5 shrink-0" aria-hidden />
              <span className="flex-1">{text}</span>
              {href === "/admin/orders" && pending > 0 && (
                <span aria-label={`${pending} កំពុងរង់ចាំ`} className="min-w-5 rounded-full bg-peach px-1.5 text-center text-xs leading-5 text-peach-ink">{pending}</span>
              )}
            </Link>
          );
        })}
      </nav>
      <div className="border-t border-forest-dark pt-7">
        <a href="/" target="_blank" className="flex h-10 items-center gap-2 rounded-lg bg-forest-dark px-4 font-heading text-xs font-semibold transition-colors hover:bg-sage pointer-coarse:h-12">
          <Store className="size-4.5" aria-hidden />មើលហាងអនឡាញ
        </a>
      </div>
    </div>
  );
}

/** The white bar with the title, and the content below it. */
export function PanelPage({ title, actions, children }: { title: string; actions?: React.ReactNode; children: React.ReactNode }) {
  const { me, isAdmin, openMenu } = usePanel();
  return (
    <>
      <header className="sticky top-0 z-10 flex min-h-18 flex-wrap items-center gap-x-5 gap-y-3 border-b bg-white px-4 py-3 sm:px-8 lg:px-10">
        <IconButton label="ម៉ឺនុយ" onClick={openMenu} className="lg:hidden"><Menu aria-hidden /></IconButton>
        <h1 className="min-w-0 flex-1 truncate text-lg font-semibold sm:text-[22px]">{title}</h1>
        {actions && <div className="order-last flex w-full flex-wrap gap-2 md:order-none md:w-auto">{actions}</div>}
        <Link href="/admin/account" className="flex items-center gap-4 transition-opacity hover:opacity-80">
          <span className="hidden text-right leading-tight sm:block">
            <span className="block font-heading text-sm font-semibold">{me.fullName}</span>
            <span className="text-xs text-muted-foreground">{isAdmin ? "ម្ចាស់ហាង" : "បុគ្គលិក"}</span>
          </span>
          {me.avatarUrl ? (
            <Photo src={me.avatarUrl} alt="គណនីរបស់ខ្ញុំ" className="size-10 rounded-full border" />
          ) : (
            <Initial name={me.fullName} label="គណនីរបស់ខ្ញុំ" className="size-10" />
          )}
        </Link>
      </header>
      <main className="flex flex-col gap-7 p-4 sm:p-8 lg:p-10">{children}</main>
    </>
  );
}

/** The first letter of a name in a circle. */
export function Initial({ name, label, className = "size-9" }: { name: string; label?: string; className?: string }) {
  return (
    <span
      role={label ? "img" : undefined}
      aria-label={label}
      aria-hidden={label ? undefined : true}
      className={cn("inline-flex shrink-0 items-center justify-center rounded-full bg-leaf font-heading text-sm font-semibold text-forest", className)}
    >
      {Array.from(name.trim())[0]}
    </span>
  );
}
