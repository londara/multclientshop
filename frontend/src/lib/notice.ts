import { toast } from "sonner";

/** A small message in the corner, for a few seconds. */
export function notify(text: string, bad = false) {
  if (bad) toast.error(text, { duration: 7000 });
  else toast.success(text);
}
