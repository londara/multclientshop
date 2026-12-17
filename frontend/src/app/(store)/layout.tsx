import { Suspense } from "react";
import { SmoothScroll } from "@/components/store/smooth-scroll";
import { getShop } from "@/lib/store-api";

export default function StoreLayout({ children }: { children: React.ReactNode }) {
  return (
    <SmoothScroll>
      <Suspense fallback={null}><ShopColors /></Suspense>
      <div className="store flex min-h-dvh flex-col">{children}</div>
    </SmoothScroll>
  );
}

/** The colors that the admin chose in the settings. They change only the shop, not the admin pages. */
async function ShopColors() {
  const shop = await getShop();
  const isColor = (text: string | null) => text !== null && /^#[0-9a-f]{6}$/i.test(text);
  let css = "";
  if (isColor(shop.themePrimary)) css += `--forest:${shop.themePrimary};`;
  if (isColor(shop.themeAccent)) css += `--terracotta:${shop.themeAccent};`;
  return css ? <style>{`html:has(.store){${css}}`}</style> : null;
}
