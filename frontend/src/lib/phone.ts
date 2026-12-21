/**
 * The same rule as PhoneNumber.java in the backend: a Cambodian number with 8 or 9 digits
 * after 0 or +855, such as "012 345 678" or "+855 12 345 678". Spaces, "-" and "( )" are allowed.
 */
export function isPhone(text: string) {
  const value = text.trim();
  if (!/^\+?[0-9\s\-()]+$/.test(value)) return false;
  let digits = value.replace(/\D/g, "");
  if (digits.startsWith("855")) digits = digits.slice(3);
  if (digits.startsWith("0")) digits = digits.slice(1);
  return digits.length >= 8 && digits.length <= 9;
}

export const PHONE_REQUIRED = "សូមបញ្ចូលលេខទូរស័ព្ទ";
export const PHONE_WRONG = "លេខទូរស័ព្ទមិនត្រឹមត្រូវ ឧ. 012 345 678";

/** The Khmer message for a phone field, or "" when it is good. */
export function phoneProblem(text: string) {
  if (!text.trim()) return PHONE_REQUIRED;
  return isPhone(text) ? "" : PHONE_WRONG;
}
