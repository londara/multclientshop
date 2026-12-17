import { Droplet, House, Sun } from "lucide-react";

type Props = { light: string | null; water: string | null; placement: string | null };

export function CareCards({ light, water, placement }: Props) {
  const cards = [
    { Icon: Sun, title: "ពន្លឺថ្ងៃ", text: light },
    { Icon: Droplet, title: "ការស្រោចទឹក", text: water },
    { Icon: House, title: "ទីតាំងដាក់", text: placement },
  ].filter((c) => c.text);
  if (cards.length === 0) return null;

  return (
    <section className="rounded-lg border bg-white p-6 shadow-xs sm:p-10">
      <h2 className="mb-7 text-[22px] font-semibold">ការណែនាំអំពីការថែទាំ</h2>
      <ul className="grid gap-4 md:grid-cols-3 md:gap-7">
        {cards.map(({ Icon, title, text }) => (
          <li key={title} className="flex items-start gap-4 rounded-lg bg-soft p-6 sm:p-7">
            <span className="inline-flex size-12 shrink-0 items-center justify-center rounded-full bg-leaf text-forest"><Icon className="size-5" aria-hidden /></span>
            <div>
              <h3 className="text-base font-semibold">{title}</h3>
              <p className="text-sm text-muted-foreground text-lines">{text}</p>
            </div>
          </li>
        ))}
      </ul>
    </section>
  );
}
