import { toast } from "sonner";

/** A toast at the top of the page. It closes by itself. */
export function notify(text: string, bad = false) {
  if (bad) toast.error(text, { duration: 7000 });
  else toast.success(text, { duration: 4000 });
}
