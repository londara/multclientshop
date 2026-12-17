import { Mail, MapPin, Phone } from "lucide-react";
import { Logo } from "@/components/shared/logo";
import { getShop } from "@/lib/store-api";
import type { Shop } from "@/lib/types";

export async function Footer() {
  const shop = await getShop();
  const contacts = [
    { Icon: Phone, text: shop.phone, href: `tel:${shop.phone?.replace(/[^\d+]/g, "")}` },
    { Icon: Mail, text: shop.email, href: `mailto:${shop.email}` },
    { Icon: MapPin, text: shop.address },
  ].filter((c) => c.text);
  const social = [
    { name: "ហ្វេសប៊ុក", url: shop.facebookUrl },
    { name: "អ៊ីនស្តាក្រាម", url: shop.instagramUrl },
    { name: "ធីកតុក", url: shop.tiktokUrl },
  ].filter((s) => s.url);
  const soon = <p className="text-sm text-muted-foreground">នឹងមានឆាប់ៗនេះ</p>; // the settings are still empty

  return (
    <footer className="mt-6 border-t bg-soft lg:mt-16">
      <div className="mx-auto max-w-7xl px-4 py-10 sm:px-8 lg:py-16">
        <div className="grid gap-10 md:grid-cols-3">
          <div className="flex flex-col gap-2">
            <p className="inline-flex items-center gap-2">
              <Logo src={shop.logoUrl} look="dark" className="size-8" />
              <span className="font-heading font-semibold text-forest">{shop.shopName}</span>
            </p>
            <Hours shop={shop} />
          </div>

          <div className="flex flex-col gap-2">
            <h2 className="text-base font-semibold">ទំនាក់ទំនង</h2>
            {contacts.length === 0 ? soon : (
              <ul className="flex flex-col gap-1 text-sm text-muted-foreground">
                {contacts.map(({ Icon, text, href }) => (
                  <li key={text} className="flex items-start gap-2">
                    <Icon className="mt-1 size-4 shrink-0 text-forest" aria-hidden />
                    {href ? <a href={href} className="hover:text-forest hover:underline">{text}</a> : <span className="text-lines">{text}</span>}
                  </li>
                ))}
              </ul>
            )}
          </div>

          <div className="flex flex-col gap-2">
            <h2 className="text-base font-semibold">បណ្តាញសង្គម</h2>
            {social.length === 0 ? soon : (
              <ul className="flex flex-wrap gap-2 sm:gap-4">
                {social.map((s) => (
                  <li key={s.name}>
                    <a
                      href={s.url!}
                      target="_blank"
                      rel="noreferrer"
                      className="inline-flex h-8 items-center rounded-full border bg-white px-4 font-heading text-sm font-semibold transition-colors hover:bg-leaf hover:text-forest pointer-coarse:h-11"
                    >
                      {s.name}
                    </a>
                  </li>
                ))}
              </ul>
            )}
          </div>
        </div>
        <div className="mt-10 border-t pt-7"><Copyright shop={shop} /></div>
      </div>
    </footer>
  );
}

export async function CheckoutFooter() {
  const shop = await getShop();
  return (
    <footer className="mt-6 border-t bg-soft lg:mt-16">
      <div className="mx-auto flex max-w-7xl flex-col items-center justify-between gap-2 px-4 py-7 sm:flex-row sm:px-8">
        <Copyright shop={shop} />
        <Hours shop={shop} />
      </div>
    </footer>
  );
}

function Hours({ shop }: { shop: Shop }) {
  return shop.openingHours && <p className="text-sm text-muted-foreground">ម៉ោងដឹកជញ្ជូន: {shop.openingHours}</p>;
}

function Copyright({ shop }: { shop: Shop }) {
  // getShop() already waited for a visitor, so this is the year of the visit
  const year = new Intl.NumberFormat("km-u-nu-khmr", { useGrouping: false }).format(new Date().getFullYear());
  return <p className="text-sm text-muted-foreground">© {year} {shop.shopName}។ រក្សាសិទ្ធិគ្រប់យ៉ាង។</p>;
}
