"use client";

import { useState } from "react";
import { TextArea, TextField } from "@/components/shared/fields";
import { ApiError } from "@/lib/client-api";
import { money, toCents, toDollars } from "@/lib/format";
import type { OrderDetail } from "@/lib/types";
import { ActionDialog } from "./parts";

export type OrderAction = "complete" | "cancel" | "refund" | "reopen";

type Props = {
  action: OrderAction;
  order: Pick<OrderDetail, "status" | "totalCents" | "cashReceivedCents">;
  change: (method: string, name: string, body: object) => Promise<void>;
  onClose: () => void;
};

/** An amount like 25.50. A wrong one is shown under its field, as an error from Spring Boot would be. */
export function readMoney(form: FormData, name: string, field = name) {
  const cents = toCents(String(form.get(name)));
  if (cents === null) throw new ApiError(400, "INVALID_INPUT", "សូមពិនិត្យព័ត៌មានដែលបានបំពេញ", { [field]: "សូមបញ្ចូលចំនួនទឹកប្រាក់ ដូចជា 25.50" });
  return cents;
}

export function OrderActionDialog({ action, order, change, onClose }: Props) {
  if (action === "complete") return <CompleteDialog order={order} change={change} onClose={onClose} />;

  if (action === "cancel")
    return (
      <ActionDialog
        title="បោះបង់ការកុម្ម៉ង់"
        confirm="បោះបង់ការកុម្ម៉ង់"
        danger
        onClose={onClose}
        onConfirm={(form) => change("POST", "cancel", {
          reason: form.get("reason"),
          returnStock: order.status !== "delivering" || form.get("returnStock") === "on",
        })}
      >
        {(fields) => (
          <>
            <TextArea label="មូលហេតុ" name="reason" required maxLength={500} error={fields.reason} />
            {order.status === "delivering" ? (
              <label className="flex min-h-11 items-center gap-3 text-sm">
                <input type="checkbox" name="returnStock" defaultChecked className="size-5 accent-forest" />
                ទំនិញបានត្រឡប់មកហាងវិញក្នុងសភាពល្អ (បន្ថែមទៅស្តុកវិញ)
              </label>
            ) : (
              <p className="text-sm text-muted-foreground">ទំនិញនឹងត្រូវបន្ថែមទៅស្តុកវិញ។</p>
            )}
          </>
        )}
      </ActionDialog>
    );

  if (action === "refund")
    return (
      <ActionDialog
        title="សងប្រាក់វិញ"
        confirm="កត់ត្រាការសងប្រាក់"
        danger
        onClose={onClose}
        onConfirm={async (form) => change("POST", "refund", { amountCents: readMoney(form, "amountCents"), reason: form.get("reason") })}
      >
        {(fields) => (
          <>
            <p className="text-sm text-muted-foreground">អាចសងបានតែម្តងគត់។ អ្នកបានទទួល {money(order.cashReceivedCents ?? 0)}។</p>
            <TextField label="ចំនួនទឹកប្រាក់ ($)" name="amountCents" inputMode="decimal" required defaultValue={toDollars(order.cashReceivedCents ?? 0)} error={fields.amountCents} />
            <TextArea label="មូលហេតុ" name="reason" required maxLength={500} error={fields.reason} />
          </>
        )}
      </ActionDialog>
    );

  return (
    <ActionDialog title="បើកការកុម្ម៉ង់ឡើងវិញ" confirm="បើកឡើងវិញ" onClose={onClose} onConfirm={(form) => change("POST", "reopen", { reason: form.get("reason") })}>
      {(fields) => (
        <>
          <p className="text-sm text-muted-foreground">សម្រាប់កែកំហុស។ ការកុម្ម៉ង់នឹងត្រឡប់ទៅស្ថានភាពមុនវិញ។</p>
          <TextArea label="មូលហេតុ" name="reason" required maxLength={500} error={fields.reason} />
        </>
      )}
    </ActionDialog>
  );
}

function CompleteDialog({ order, change, onClose }: Omit<Props, "action">) {
  const [amount, setAmount] = useState(toDollars(order.totalCents));
  const different = toCents(amount) !== order.totalCents;
  return (
    <ActionDialog
      title="ទទួលប្រាក់ និងបញ្ចប់"
      confirm="បញ្ចប់ការកុម្ម៉ង់"
      onClose={onClose}
      onConfirm={async (form) => change("POST", "complete", { cashReceivedCents: readMoney(form, "cashReceivedCents"), note: form.get("note") })}
    >
      {(fields) => (
        <>
          <p className="text-sm">សរុបត្រូវបង់៖ <strong>{money(order.totalCents)}</strong></p>
          <TextField
            label="សាច់ប្រាក់បានទទួល ($)"
            name="cashReceivedCents"
            inputMode="decimal"
            required
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            error={fields.cashReceivedCents}
          />
          <TextArea
            label={different ? "កំណត់ចំណាំ (ត្រូវបំពេញ)" : "កំណត់ចំណាំ"}
            name="note"
            required={different}
            maxLength={500}
            hint={different ? "ប្រាក់ដែលទទួលខុសពីចំនួនសរុប។ សូមប្រាប់មូលហេតុ។" : undefined}
            error={fields.note}
          />
        </>
      )}
    </ActionDialog>
  );
}
