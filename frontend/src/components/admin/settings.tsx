"use client";

import Link from "next/link";
import { useId, useState } from "react";
import { FormError, LoadError } from "@/components/shared/feedback";
import { TextArea, TextField, Toggle } from "@/components/shared/fields";
import { Logo } from "@/components/shared/logo";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { api, upload } from "@/lib/client-api";
import { toDollars } from "@/lib/format";
import { notify } from "@/lib/notice";
import type { Settings, Shop } from "@/lib/types";
import { updateShop, useAction, useLoad } from "@/lib/use-api";
import { DeliverySlots } from "./delivery-slots";
import { ImageButton, ImageDrop } from "./image-button";
import { readMoney } from "./order-actions";
import { AuditNote, Card } from "./parts";
import { PanelPage, usePanel } from "./shell";

const PATH = "/api/admin/settings";
// The colors of the design, when the shop did not choose its own
const PRIMARY = "#283618";
const ACCENT = "#bc6c25";

const TABS = [
  { id: "general", text: "ទូទៅ" },
  { id: "delivery", text: "ការដឹកជញ្ជូន" },
  { id: "home", text: "ទំព័រដើម" },
  { id: "social", text: "បណ្តាញសង្គម" },
];

export function SettingsView() {
  const { reloadShop } = usePanel();
  const formId = useId();
  const { data, error, reload, setData } = useLoad<Settings>(PATH);
  const { run, busy, message, fields } = useAction();

  if (!data)
    return <PanelPage title="ការកំណត់">{error ? <LoadError error={error} onRetry={reload} /> : <Skeleton className="h-96" />}</PanelPage>;

  async function save(form: FormData, freeDeliveryOn: boolean) {
    await run(async () => {
      const text = (name: keyof Shop) => String(form.get(name));
      // PUT replaces everything, so all 15 fields are sent
      const saved = await api<Settings>("PUT", PATH, {
        shopName: text("shopName"),
        themePrimary: text("themePrimary"),
        themeAccent: text("themeAccent"),
        heroTitle: text("heroTitle"),
        heroText: text("heroText"),
        phone: text("phone"),
        email: text("email"),
        address: text("address"),
        openingHours: text("openingHours"),
        deliveryFeeCents: readMoney(form, "deliveryFeeCents"),
        freeDeliveryOn,
        freeDeliveryMinCents: readMoney(form, "freeDeliveryMinCents"),
        facebookUrl: text("facebookUrl"),
        tiktokUrl: text("tiktokUrl"),
        instagramUrl: text("instagramUrl"),
      });
      setData(saved);
      notify("បានរក្សាទុក");
      reloadShop();
      await updateShop();
    });
  }

  return (
    <PanelPage title="ការកំណត់" actions={<Button type="submit" form={formId} busy={busy}>រក្សាទុកការផ្លាស់ប្តូរ</Button>}>
      <div className="flex max-w-204 flex-col gap-7">
        <Tabs />
        <FormError text={message} />
        <SettingsCards formId={formId} shop={data.shop} fields={fields} onSave={save} onImage={() => { reload(); reloadShop(); }} />
        <AuditNote audit={data.audit} />
      </div>
    </PanelPage>
  );
}

/** Jumps to a part of the page. */
function Tabs() {
  const [active, setActive] = useState(TABS[0].id);
  return (
    <nav aria-label="ផ្នែកនៃការកំណត់" className="flex flex-wrap gap-2 border-b pb-4">
      {TABS.map((t) => (
        <Button
          key={t.id}
          variant={t.id === active ? "default" : "outline"}
          className="h-9 rounded-full px-4"
          onClick={() => {
            setActive(t.id);
            document.getElementById(t.id)?.scrollIntoView({ behavior: "smooth" });
          }}
        >
          {t.text}
        </Button>
      ))}
      <Button asChild variant="outline" className="h-9 rounded-full px-4"><Link href="/admin/account">គណនី Admin</Link></Button>
    </nav>
  );
}

type CardsProps = {
  formId: string;
  shop: Shop;
  fields: Record<string, string>;
  onSave: (form: FormData, freeDeliveryOn: boolean) => Promise<void>;
  onImage: () => void;
};

/**
 * The form is empty, and every field names it with form={formId}. The delivery times and photos are
 * between the fields but are saved alone, and a form cannot be inside another form.
 */
function SettingsCards({ formId, shop, fields, onSave, onImage }: CardsProps) {
  const [free, setFree] = useState(shop.freeDeliveryOn);
  const field = (name: keyof Shop) => ({ form: formId, name, defaultValue: String(shop[name] ?? ""), error: fields[name] });

  return (
    <>
      <form
        hidden
        id={formId}
        onSubmit={(e: React.SubmitEvent<HTMLFormElement>) => {
          e.preventDefault();
          void onSave(new FormData(e.currentTarget), free);
        }}
      />

      <Card id="general" title="ព័ត៌មានហាង">
        <LogoUpload src={shop.logoUrl} onChange={onImage} />
        <div className="grid gap-4 md:grid-cols-2">
          <TextField label="ឈ្មោះហាង" required maxLength={100} {...field("shopName")} />
          <TextField label="លេខទូរស័ព្ទទំនាក់ទំនង" type="tel" maxLength={50} placeholder="012 345 678" {...field("phone")} />
          <TextField label="អាសយដ្ឋានហាង" maxLength={500} placeholder="ផ្ទះលេខ ផ្លូវ សង្កាត់ ខណ្ឌ" {...field("address")} />
          <TextField label="ម៉ោងបើក-បិទ" maxLength={200} placeholder="8:00 ព្រឹក - 6:00 ល្ងាច" {...field("openingHours")} />
          <TextField label="អ៊ីមែល" type="email" maxLength={200} {...field("email")} />
        </div>
      </Card>

      <Card id="delivery" title="ការកំណត់ការដឹកជញ្ជូន">
        <div className="mb-7 grid gap-4 md:grid-cols-2">
          <TextField label="ថ្លៃដឹកជញ្ជូនស្តង់ដារ ($)" required inputMode="decimal" {...field("deliveryFeeCents")} defaultValue={toDollars(shop.deliveryFeeCents)} />
          <TextField
            label="ឥតគិតថ្លៃ ចាប់ពី ($)"
            required
            inputMode="decimal"
            {...field("freeDeliveryMinCents")}
            defaultValue={toDollars(shop.freeDeliveryMinCents)}
            action={<Toggle label="ដឹកជញ្ជូនឥតគិតថ្លៃ" checked={free} onChange={setFree} />}
          />
        </div>
        <DeliverySlots />
      </Card>

      <Card id="home" title="ទំព័រដើម និងពណ៌">
        <div className="grid gap-4 md:grid-cols-2">
          <TextField label="ចំណងជើងធំ" maxLength={200} placeholder="នាំយកធម្មជាតិស្រស់បំព្រងចូលក្នុងផ្ទះអ្នក" {...field("heroTitle")} className="md:col-span-2" />
          <TextArea label="អត្ថបទខាងក្រោម" maxLength={500} {...field("heroText")} className="md:col-span-2" />
          <TextField label="ពណ៌ចម្បង" type="color" {...field("themePrimary")} defaultValue={shop.themePrimary ?? PRIMARY} hint="ត្រូវតែងងឹត ព្រោះអក្សរលើវាពណ៌ស" />
          <TextField label="ពណ៌តម្លៃ" type="color" {...field("themeAccent")} defaultValue={shop.themeAccent ?? ACCENT} />
          <HeroUpload src={shop.heroImageUrl} onChange={onImage} />
        </div>
      </Card>

      <Card id="social" title="បណ្តាញសង្គម">
        <div className="grid gap-4 md:grid-cols-3">
          <TextField label="តំណភ្ជាប់ Facebook" type="url" maxLength={300} placeholder="https://facebook.com/..." {...field("facebookUrl")} />
          <TextField label="តំណភ្ជាប់ Instagram" type="url" maxLength={300} placeholder="https://instagram.com/..." {...field("instagramUrl")} />
          <TextField label="តំណភ្ជាប់ TikTok" type="url" maxLength={300} placeholder="https://tiktok.com/@..." {...field("tiktokUrl")} />
        </div>
      </Card>
    </>
  );
}

/** A photo is saved at once, not with the form. */
function useImageUpload(type: "logo" | "hero", onChange: () => void) {
  const { run, busy, message } = useAction();
  const [wrong, setWrong] = useState("");
  const onChoose = ([file]: File[]) => {
    setWrong("");
    void run(async () => {
      await upload(`${PATH}/images/${type}`, file);
      notify("បានប្តូររូបភាព");
      onChange();
      await updateShop();
    });
  };
  return { busy, text: wrong || message, onChoose, onWrong: setWrong };
}

type ImageProps = { src: string | null; onChange: () => void };

function LogoUpload({ src, onChange }: ImageProps) {
  const { text, ...image } = useImageUpload("logo", onChange);
  return (
    <div className="mb-7 flex flex-wrap items-center gap-x-7 gap-y-3">
      <Logo src={src} look="dark" className="size-16" />
      <div className="flex flex-col items-start gap-1">
        <ImageButton text="ផ្លាស់ប្តូររូបសញ្ញា" {...image} />
        <p className="text-sm text-muted-foreground">ទំហំដែលណែនាំ: 200x200px (PNG, JPG)</p>
      </div>
      <FormError text={text} />
    </div>
  );
}

function HeroUpload({ src, onChange }: ImageProps) {
  const { text, ...image } = useImageUpload("hero", onChange);
  return (
    <div className="flex flex-col gap-2 md:col-span-2">
      <span className="font-heading text-sm font-semibold">រូបភាពធំ (រូបផ្តេក យ៉ាងតិច 1200 px)</span>
      <ImageDrop text={src ? "ប្តូររូបភាព" : "បញ្ចូលរូបភាពទំព័រដើម"} preview={src} {...image} />
      <FormError text={text} />
    </div>
  );
}
