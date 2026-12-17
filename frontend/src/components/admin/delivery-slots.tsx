"use client";

import { Pencil, Plus } from "lucide-react";
import { useLayoutEffect, useState } from "react";
import { LoadError } from "@/components/shared/feedback";
import { TextField } from "@/components/shared/fields";
import { IconButton } from "@/components/shared/icon-button";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Skeleton } from "@/components/ui/skeleton";
import { api } from "@/lib/client-api";
import { shortTime } from "@/lib/format";
import { messageFor } from "@/lib/messages";
import { notify } from "@/lib/notice";
import type { AdminDeliveryTime } from "@/lib/types";
import { useAction, useLoad } from "@/lib/use-api";
import { ActionDialog } from "./parts";

const PATH = "/api/admin/delivery-slots";

/** The delivery times. Each change is saved at once. */
export function DeliverySlots() {
  const { data, error, reload } = useLoad<AdminDeliveryTime[]>(PATH, true);
  const { run, busy } = useAction();
  const [editing, setEditing] = useState<AdminDeliveryTime | "new" | null>(null);

  useLayoutEffect(() => () => setEditing(null), []);

  /** PUT replaces the whole row, so every field is sent. */
  const turn = ({ id, name, startTime, endTime, sortOrder }: AdminDeliveryTime, active: boolean) =>
    run(async () => {
      try {
        await api("PUT", `${PATH}/${id}`, { name, startTime, endTime, sortOrder, active });
      } catch (e) {
        notify(messageFor(e), true);
      }
      reload();
    });

  const slot = editing === "new" ? null : editing;

  return (
    <div className="flex flex-col gap-2">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <h3 className="text-sm font-semibold">ម៉ោងដឹកជញ្ជូនដែលអាចជ្រើសរើសបាន</h3>
        <Button variant="secondary" size="pill" onClick={() => setEditing("new")}><Plus aria-hidden />បន្ថែមម៉ោង</Button>
      </div>
      {error ? <LoadError error={error} onRetry={reload} /> : !data ? <Skeleton className="h-10" /> : data.length === 0 ? (
        <p className="rounded-lg bg-peach px-4 py-3 text-sm text-peach-ink">មិនទាន់មានម៉ោងទេ។ អតិថិជនមិនអាចកុម្ម៉ង់បានទេ រហូតដល់អ្នកបន្ថែមម៉ោង។</p>
      ) : (
        <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {data.map((s) => (
            <li key={s.id} className="flex items-center gap-1 rounded-lg border bg-soft pr-1 pl-4">
              <label className="flex min-h-10 flex-1 cursor-pointer items-center gap-2 font-sans text-sm">
                <Checkbox aria-label={`បើក ${s.name}`} checked={s.active} disabled={busy} onCheckedChange={(v) => turn(s, v === true)} />
                {s.name} ({shortTime(s.startTime)} - {shortTime(s.endTime)})
              </label>
              <IconButton label={`កែប្រែ ${s.name}`} variant="ghost" onClick={() => setEditing(s)} className="size-8"><Pencil aria-hidden /></IconButton>
            </li>
          ))}
        </ul>
      )}

      {editing && (
        <ActionDialog
          title={slot ? "កែប្រែម៉ោង" : "ម៉ោងថ្មី"}
          confirm="រក្សាទុក"
          onClose={() => setEditing(null)}
          onConfirm={async (form) => {
            const body = {
              name: form.get("name"),
              startTime: form.get("startTime"),
              endTime: form.get("endTime"),
              active: slot?.active ?? true,
              sortOrder: Number(form.get("sortOrder")),
            };
            await (slot ? api("PUT", `${PATH}/${slot.id}`, body) : api("POST", PATH, body));
            notify("បានរក្សាទុក");
            reload();
          }}
        >
          {(fields) => (
            <>
              <TextField label="ឈ្មោះ" name="name" required maxLength={50} placeholder="ព្រឹក" defaultValue={slot?.name} error={fields.name} />
              <div className="grid grid-cols-2 gap-4">
                <TextField label="ម៉ោងចាប់ផ្តើម" name="startTime" type="time" required defaultValue={slot ? shortTime(slot.startTime) : "08:00"} error={fields.startTime} />
                <TextField label="ម៉ោងបញ្ចប់" name="endTime" type="time" required defaultValue={slot ? shortTime(slot.endTime) : "12:00"} error={fields.endTime} />
              </div>
              <TextField label="លំដាប់" name="sortOrder" type="number" required defaultValue={slot?.sortOrder ?? data?.length ?? 0} hint="លេខតូចបង្ហាញមុន" error={fields.sortOrder} />
            </>
          )}
        </ActionDialog>
      )}
    </div>
  );
}
