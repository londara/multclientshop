"use client";

import type { LucideIcon } from "lucide-react";
import { Dialog } from "@/components/shared/dialog";
import { FormError } from "@/components/shared/feedback";
import { Button } from "@/components/ui/button";
import { momentText } from "@/lib/format";
import type { Audit } from "@/lib/types";
import { useAction } from "@/lib/use-api";
import { cn } from "@/lib/utils";

type CardProps = { id?: string; title?: string; actions?: React.ReactNode; className?: string; children: React.ReactNode };

/** A white box with a title and a line below it. */
export function Card({ id, title, actions, className, children }: CardProps) {
  return (
    <section id={id} className={cn("scroll-mt-24 rounded-lg border bg-white p-5 shadow-xs sm:p-7", className)}>
      {title && (
        <div className="mb-6 flex min-h-10 flex-wrap items-center justify-between gap-3 border-b pb-4">
          <h2 className="text-lg font-semibold">{title}</h2>
          {actions}
        </div>
      )}
      {children}
    </section>
  );
}

type StatProps = { label: string; value: string | number; Icon: LucideIcon; warn?: boolean };

export function StatCard({ label, value, Icon, warn = false }: StatProps) {
  return (
    <div className="flex h-full items-center justify-between gap-4 rounded-lg border bg-white p-4 shadow-xs transition-shadow in-[a]:hover:shadow-md sm:p-7">
      <div>
        <p className="text-sm text-muted-foreground">{label}</p>
        <p className={cn("font-heading text-2xl leading-10 font-bold sm:text-[28px] tabular-nums", warn && "text-terracotta")}>{value}</p>
      </div>
      <span className={cn("hidden size-11 shrink-0 sm:inline-flex items-center justify-center rounded-full bg-leaf text-forest", warn && "bg-peach text-peach-ink")}>
        <Icon className="size-5" aria-hidden />
      </span>
    </div>
  );
}

type ActionProps = {
  title: string;
  confirm: string;
  danger?: boolean;
  onClose: () => void;
  /** Closes the window when it works, and shows the error when it does not. */
  onConfirm: (form: FormData) => Promise<unknown>;
  children: React.ReactNode | ((fields: Record<string, string>) => React.ReactNode);
};

/** A question or a small form in a window. Show it only while it is needed. */
export function ActionDialog({ title, confirm, danger = false, onClose, onConfirm, children }: ActionProps) {
  const { run, busy, message, fields } = useAction();

  async function submit(event: React.SubmitEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    if (await run(() => onConfirm(form))) onClose();
  }

  return (
    <Dialog open onClose={onClose} title={title}>
      <form onSubmit={submit} className="flex flex-col gap-5">
        {typeof children === "function" ? children(fields) : children}
        <FormError text={message} />
        <div className="flex justify-end gap-3">
          <Button variant="outline" onClick={onClose}>ត្រឡប់ក្រោយ</Button>
          <Button type="submit" variant={danger ? "destructive" : "default"} busy={busy}>{confirm}</Button>
        </div>
      </form>
    </Dialog>
  );
}

export function AuditNote({ audit }: { audit: Audit }) {
  return (
    <p className="text-xs text-muted-foreground">
      បង្កើតនៅ {momentText(audit.createdAt)}{audit.createdBy && ` ដោយ ${audit.createdBy}`}
      {" · "}កែចុងក្រោយនៅ {momentText(audit.updatedAt)}{audit.updatedBy && ` ដោយ ${audit.updatedBy}`}
    </p>
  );
}
