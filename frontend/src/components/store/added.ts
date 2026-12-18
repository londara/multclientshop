import type { addToCart } from "@/lib/cart";
import { notify } from "@/lib/notice";

/** The toast after "add to cart". Returns true when the item was added. */
export function tellAdded(result: ReturnType<typeof addToCart>, name: string) {
  if (result === "added") notify(`បានដាក់ ${name} ក្នុងកន្ត្រក`);
  else if (result === "most") notify(`${name} មានក្នុងកន្ត្រកច្រើនបំផុតហើយ`, true);
  else notify("កន្ត្រកពេញហើយ សូមកុម្ម៉ង់ទំនិញដែលមានសិន", true);
  return result === "added";
}
