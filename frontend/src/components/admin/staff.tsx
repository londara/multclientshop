"use client";

import { Plus, Users } from "lucide-react";
import { useLayoutEffect, useState } from "react";
import { Button } from "@/components/ui/button";
import { Empty, LoadError } from "@/components/shared/feedback";
import { Skeleton } from "@/components/ui/skeleton";
import { Toggle, TextField } from "@/components/shared/fields";
import { api } from "@/lib/client-api";
import { momentText } from "@/lib/format";
import { messageFor } from "@/lib/messages";
import { notify } from "@/lib/notice";
import type { Staff } from "@/lib/types";
import { useAction, useLoad } from "@/lib/use-api";
import { ActionDialog } from "./parts";
import { PanelPage } from "./shell";
import { Cell, ListBox, Row, Table } from "./table";

const HEADS = ["ឈ្មោះ", "អ៊ីមែល", "តួនាទី", "ចូលចុងក្រោយ", "អាចចូលបាន", "សកម្មភាព"];
const PATH = "/api/admin/staff";
const PASSWORD_HINT = "យ៉ាងតិច 12 តួអក្សរ";

type Open = { kind: "new" } | { kind: "edit" | "password"; person: Staff } | null;

export function StaffList() {
  const { data, error, reload } = useLoad<Staff[]>(PATH, true);
  const { run, busy } = useAction();
  const [open, setOpen] = useState<Open>(null);

  useLayoutEffect(() => () => setOpen(null), []);

  const close = () => setOpen(null);
  const saved = () => {
    notify("បានរក្សាទុក");
    reload();
  };
  const allow = (person: Staff, active: boolean) =>
    run(async () => {
      try {
        await api("PUT", `${PATH}/${person.id}`, { fullName: person.fullName, email: person.email, active });
        saved();
      } catch (e) {
        notify(messageFor(e), true);
        reload();
      }
    });

  return (
    <PanelPage title="បុគ្គលិក" actions={<Button onClick={() => setOpen({ kind: "new" })}><Plus className="size-4" aria-hidden />បុគ្គលិកថ្មី</Button>}>
      {error ? <LoadError error={error} onRetry={reload} /> : !data ? <Skeleton className="h-96" /> : (
        <ListBox>
          {data.length === 0 ? <Empty text="មិនទាន់មានបុគ្គលិកទេ។" Icon={Users} /> : <Table heads={HEADS}>
          {data.map((s) => (
            <Row key={s.id}>
              <Cell label={HEADS[0]} className="font-heading font-semibold">{s.fullName}</Cell>
              <Cell label={HEADS[1]} className="break-all">{s.email}</Cell>
              <Cell label={HEADS[2]}>{s.role === "ADMIN" ? "ម្ចាស់ហាង" : "បុគ្គលិក"}</Cell>
              <Cell label={HEADS[3]}>{s.lastLoginAt ? momentText(s.lastLoginAt) : "មិនទាន់"}</Cell>
              <Cell label={HEADS[4]}>{s.role === "STAFF" ? <Toggle label={`អនុញ្ញាត ${s.fullName}`} checked={s.active} disabled={busy} onChange={(v) => allow(s, v)} /> : "-"}</Cell>
              <Cell label={HEADS[5]}>
                {s.role === "STAFF" ? (
                  <span className="flex flex-wrap gap-2">
                    <Button variant="secondary" size="pill" onClick={() => setOpen({ kind: "edit", person: s })}>កែប្រែ</Button>
                    <Button variant="soft" size="pill" onClick={() => setOpen({ kind: "password", person: s })}>ពាក្យសម្ងាត់</Button>
                  </span>
                ) : "-"}
              </Cell>
            </Row>
          ))}
          </Table>}
        </ListBox>
      )}

      {open?.kind === "new" && (
        <ActionDialog
          title="បុគ្គលិកថ្មី"
          confirm="បង្កើត"
          onClose={close}
          onConfirm={async (form) => {
            await api("POST", PATH, { fullName: form.get("fullName"), email: form.get("email"), password: form.get("password") });
            saved();
          }}
        >
          {(fields) => (
            <>
              <TextField label="ឈ្មោះពេញ" name="fullName" required maxLength={100} autoComplete="off" error={fields.fullName} />
              <TextField label="អ៊ីមែល" name="email" type="email" required maxLength={200} autoComplete="off" error={fields.email} />
              <TextField label="ពាក្យសម្ងាត់" name="password" type="password" required minLength={12} maxLength={200} autoComplete="new-password" hint={PASSWORD_HINT} error={fields.password} />
              <p className="text-sm text-muted-foreground">បុគ្គលិកអាចគ្រប់គ្រងការកុម្ម៉ង់ និងស្តុក។ ពួកគេមិនអាចកែតម្លៃ ការកំណត់ ឬសងប្រាក់វិញបានទេ។</p>
            </>
          )}
        </ActionDialog>
      )}
      {open?.kind === "edit" && (
        <ActionDialog
          title="កែប្រែបុគ្គលិក"
          confirm="រក្សាទុក"
          onClose={close}
          onConfirm={async (form) => {
            await api("PUT", `${PATH}/${open.person.id}`, { fullName: form.get("fullName"), email: form.get("email"), active: open.person.active });
            saved();
          }}
        >
          {(fields) => (
            <>
              <TextField label="ឈ្មោះពេញ" name="fullName" required maxLength={100} autoComplete="off" defaultValue={open.person.fullName} error={fields.fullName} />
              <TextField label="អ៊ីមែល" name="email" type="email" required maxLength={200} autoComplete="off" defaultValue={open.person.email} error={fields.email} />
            </>
          )}
        </ActionDialog>
      )}
      {open?.kind === "password" && (
        <ActionDialog
          title={`ពាក្យសម្ងាត់ថ្មី៖ ${open.person.fullName}`}
          confirm="រក្សាទុក"
          onClose={close}
          onConfirm={async (form) => {
            await api("PUT", `${PATH}/${open.person.id}/password`, { newPassword: form.get("newPassword") });
            saved();
          }}
        >
          {(fields) => <TextField label="ពាក្យសម្ងាត់ថ្មី" name="newPassword" type="password" required minLength={12} maxLength={200} autoComplete="new-password" hint={PASSWORD_HINT} error={fields.newPassword} />}
        </ActionDialog>
      )}
    </PanelPage>
  );
}
