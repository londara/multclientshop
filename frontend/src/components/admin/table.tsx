import { ChevronLeft, ChevronRight } from "lucide-react";
import { IconButton } from "@/components/shared/icon-button";
import { Button } from "@/components/ui/button";
import { Table as ShadTable, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import type { Page } from "@/lib/types";
import { cn } from "@/lib/utils";

type TableProps = { heads: string[]; children: React.ReactNode; busy?: boolean };

/** A table on a computer. On a phone each row becomes a card (see "cards" in globals.css). */
export function Table({ heads, children, busy = false }: TableProps) {
  return (
    <div className={cn("transition-opacity", busy && "opacity-60")}>
      <ShadTable aria-busy={busy} className="cards">
        <TableHeader>
          <TableRow className="bg-soft hover:bg-soft">
            {heads.map((h) => <TableHead key={h} scope="col" className="h-14 px-4 text-[15px] font-semibold text-foreground">{h}</TableHead>)}
          </TableRow>
        </TableHeader>
        <TableBody>{children}</TableBody>
      </ShadTable>
    </div>
  );
}

export const Row = TableRow;

export function Cell({ label, className, children }: { label: string; className?: string; children: React.ReactNode }) {
  return <TableCell data-label={label} className={cn("p-0 whitespace-normal xl:p-4", className)}>{children}</TableCell>;
}

/** The white box around a list, with an optional title above and the page numbers below. */
export function ListBox({ title, actions, footer, children }: { title?: string; actions?: React.ReactNode; footer?: React.ReactNode; children: React.ReactNode }) {
  return (
    <section className="overflow-hidden rounded-lg border bg-white shadow-xs">
      {title && (
        <div className="flex min-h-15 flex-wrap items-center justify-between gap-3 border-b px-5 py-3 sm:px-7">
          <h2 className="text-lg font-semibold">{title}</h2>
          {actions}
        </div>
      )}
      {children}
      {footer}
    </section>
  );
}

/** "Showing 1-10 of 48" and the page numbers: 1 2 3 ... 5 */
export function Pages({ page, unit, onChange }: { page: Page<unknown>; unit: string; onChange: (page: number) => void }) {
  if (page.totalItems === 0) return null;
  const first = page.page * page.size + 1;
  const last = page.totalPages - 1;
  const numbers = Array.from({ length: page.totalPages }, (_, n) => n).filter((n) => n === 0 || n === last || Math.abs(n - page.page) <= 1);

  return (
    <div className="flex flex-wrap items-center justify-between gap-4 border-t bg-cream px-5 py-4 text-sm text-muted-foreground sm:px-7">
      <p>{page.items.length > 0 && <>បង្ហាញ {first}-{first + page.items.length - 1} នៃ {page.totalItems} {unit}</>}</p>
      {page.totalPages > 1 && (
        <nav aria-label="ទំព័រ" className="flex items-center gap-1">
          <IconButton label="ទំព័រមុន" variant="outline" disabled={page.page === 0} onClick={() => onChange(page.page - 1)}><ChevronLeft aria-hidden /></IconButton>
          {numbers.map((n, i) => (
            <span key={n} className="flex items-center gap-1">
              {i > 0 && n - numbers[i - 1] > 1 && <span aria-hidden className="px-1">...</span>}
              <Button
                variant={n === page.page ? "default" : "outline"}
                size="icon"
                aria-label={`ទំព័រ ${n + 1}`}
                aria-current={n === page.page ? "page" : undefined}
                onClick={() => onChange(n)}
                className="text-xs"
              >
                {n + 1}
              </Button>
            </span>
          ))}
          <IconButton label="ទំព័របន្ទាប់" variant="outline" disabled={page.page >= last} onClick={() => onChange(page.page + 1)}><ChevronRight aria-hidden /></IconButton>
        </nav>
      )}
    </div>
  );
}
