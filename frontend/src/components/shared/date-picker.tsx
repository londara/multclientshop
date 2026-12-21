"use client";

import { CalendarDays } from "lucide-react";
import { useState } from "react";
import { km } from "react-day-picker/locale";
import { Calendar } from "@/components/ui/calendar";
import { Popover, PopoverContent, PopoverTrigger } from "@/components/ui/popover";
import { dateText, MONTHS } from "@/lib/format";
import { cn } from "@/lib/utils";

/** Sunday first, as in Cambodia. */
const DAYS = ["អា", "ច", "អ", "ពុ", "ព្រ", "សុ", "ស"];

/** "2026-12-18" <-> a Date at midnight on this computer, so the calendar shows the same day. */
const toDate = (value: string) => {
  const [year, month, day] = value.split("-").map(Number);
  return new Date(year, month - 1, day);
};
const toValue = (date: Date) =>
  `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}-${String(date.getDate()).padStart(2, "0")}`;

type Props = {
  value: string;
  onChange: (value: string) => void;
  min?: string;
  max?: string;
  /** Read by screen readers. Give it when no FieldLabel points at the button. */
  label?: string;
  id?: string;
  /** "pill" for filters in a toolbar, "field" for a form (looks like the other inputs). */
  look?: "pill" | "field";
  className?: string;
  "aria-invalid"?: boolean;
  "aria-describedby"?: string;
};

/**
 * The shadcn Date Picker: a button with the date in Khmer (17 ធ្នូ 2026) opens a calendar.
 * The value is always a date such as "2026-12-17", never empty.
 */
export function DatePicker({ value, onChange, min, max, label, id, look = "pill", className, ...aria }: Props) {
  const [open, setOpen] = useState(false);
  const selected = value ? toDate(value) : undefined;
  const disabled = [...(min ? [{ before: toDate(min) }] : []), ...(max ? [{ after: toDate(max) }] : [])];

  return (
    <Popover open={open} onOpenChange={setOpen}>
      <PopoverTrigger asChild>
        <button
          type="button"
          id={id}
          aria-label={label ? `${label}: ${value ? dateText(value) : ""}` : undefined}
          title={label}
          {...aria}
          className={cn(
            "inline-flex items-center justify-between gap-2 text-sm whitespace-nowrap text-foreground transition-colors outline-none",
            look === "pill"
              ? "h-9 rounded-full border border-[#b9ab94] bg-white px-4 hover:border-forest focus-visible:border-ring focus-visible:ring-3 focus-visible:ring-ring/15 data-[state=open]:border-ring pointer-coarse:h-11"
              : "h-10 w-full rounded-lg border border-input bg-muted px-4 hover:border-[#cfc3af] focus-visible:border-ring focus-visible:bg-white focus-visible:ring-3 focus-visible:ring-ring/15 aria-invalid:border-destructive aria-invalid:ring-3 aria-invalid:ring-destructive/20 data-[state=open]:border-ring data-[state=open]:bg-white pointer-coarse:h-11",
            className,
          )}
        >
          {value ? dateText(value) : "ជ្រើសរើសថ្ងៃ"}
          <CalendarDays className="size-4 shrink-0 text-muted-foreground" aria-hidden />
        </button>
      </PopoverTrigger>
      <PopoverContent className="w-auto p-0" align="start">
        <Calendar
          mode="single"
          required // no "clear": there is always a date
          locale={km}
          selected={selected}
          defaultMonth={selected}
          disabled={disabled}
          startMonth={min ? toDate(min) : undefined}
          endMonth={max ? toDate(max) : undefined}
          formatters={{
            formatCaption: (month) => `${MONTHS[month.getMonth()]} ${month.getFullYear()}`,
            formatWeekdayName: (day) => DAYS[day.getDay()],
            formatDay: (day) => String(day.getDate()),
          }}
          labels={{
            labelPrevious: () => "ខែមុន",
            labelNext: () => "ខែបន្ទាប់",
            labelDayButton: (day, modifiers) =>
              `${dateText(toValue(day))}${modifiers.selected ? " (បានជ្រើសរើស)" : ""}${modifiers.today ? " (ថ្ងៃនេះ)" : ""}`,
          }}
          onSelect={(day) => {
            if (!day) return;
            onChange(toValue(day));
            setOpen(false);
          }}
          // A chosen day is always a full circle, also in the first and last column
          className="[--cell-size:--spacing(9)] **:data-[selected-single=true]:rounded-full!"
        />
      </PopoverContent>
    </Popover>
  );
}
