"use client";

import { useId } from "react";
import { Field, FieldDescription, FieldError, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { NativeSelect } from "@/components/ui/native-select";
import { Switch } from "@/components/ui/switch";
import { Textarea } from "@/components/ui/textarea";
import { DatePicker } from "./date-picker";

type Shared = { label: string; error?: string; hint?: string; className?: string; action?: React.ReactNode };

/** The label above, and the error or a hint below. */
function Frame({ id, label, error, hint, className, action, children }: Shared & { id: string; children: React.ReactNode }) {
  return (
    <Field data-invalid={Boolean(error)} className={className}>
      <div className="flex min-h-6 items-center justify-between gap-2">
        <FieldLabel htmlFor={id} className="text-foreground">{label}</FieldLabel>
        {action}
      </div>
      {children}
      {error ? <FieldError id={`${id}-note`}>{error}</FieldError> : hint && <FieldDescription id={`${id}-note`}>{hint}</FieldDescription>}
    </Field>
  );
}

/** A button in a row of fields. An empty label row and an input-high box keep it in the middle of the inputs. */
export function FieldButton({ children }: { children: React.ReactNode }) {
  return (
    <Field className="w-auto">
      <div className="flex min-h-6 items-center" aria-hidden>
        <FieldLabel className="invisible">&nbsp;</FieldLabel>
      </div>
      <div className="flex h-10 items-center justify-center pointer-coarse:h-11">{children}</div>
    </Field>
  );
}

const link = (id: string, { error, hint }: Shared) => ({
  id,
  "aria-invalid": error ? true : undefined,
  "aria-describedby": error || hint ? `${id}-note` : undefined,
});

export function TextField({ label, error, hint, className, action, ...rest }: Shared & React.ComponentProps<"input">) {
  const id = useId();
  const shared = { label, error, hint, className, action };
  return <Frame id={id} {...shared}><Input {...link(id, shared)} {...rest} /></Frame>;
}

export function TextArea({ label, error, hint, className, action, ...rest }: Shared & React.ComponentProps<"textarea">) {
  const id = useId();
  const shared = { label, error, hint, className, action };
  return <Frame id={id} {...shared}><Textarea {...link(id, shared)} {...rest} /></Frame>;
}

export function SelectField({ label, error, hint, className, action, ...rest }: Shared & Omit<React.ComponentProps<"select">, "size">) {
  const id = useId();
  const shared = { label, error, hint, className, action };
  return <Frame id={id} {...shared}><NativeSelect {...link(id, shared)} {...rest} /></Frame>;
}

type DateFieldProps = Shared & { value: string; onChange: (value: string) => void; min?: string; max?: string };

/** A date in a form: the shadcn Date Picker, with the label above and the error below. */
export function DateField({ label, error, hint, className, action, ...rest }: DateFieldProps) {
  const id = useId();
  const shared = { label, error, hint, className, action };
  return <Frame id={id} {...shared}><DatePicker look="field" {...link(id, shared)} {...rest} /></Frame>;
}

type ToggleProps = { label: string; text?: string; checked: boolean; onChange: (checked: boolean) => void; disabled?: boolean };

/** An on/off switch. "label" is for screen readers, "text" is shown beside it. */
export function Toggle({ label, text, checked, onChange, disabled }: ToggleProps) {
  return (
    <label className="inline-flex items-center gap-2 text-sm font-medium">
      <Switch aria-label={label} checked={checked} onCheckedChange={onChange} disabled={disabled} />
      {text}
    </label>
  );
}
