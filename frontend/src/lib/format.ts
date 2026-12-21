const ZONE = "Asia/Phnom_Penh";
const usd = new Intl.NumberFormat("en-US", { style: "currency", currency: "USD" });
const day = new Intl.DateTimeFormat("en-CA", { timeZone: ZONE }); // 2026-12-31
const clock = new Intl.DateTimeFormat("en-GB", { timeZone: ZONE, hour: "2-digit", minute: "2-digit" });
export const MONTHS = ["មករា", "កុម្ភៈ", "មីនា", "មេសា", "ឧសភា", "មិថុនា", "កក្កដា", "សីហា", "កញ្ញា", "តុលា", "វិច្ឆិកា", "ធ្នូ"];

export const money = (cents: number) => usd.format(cents / 100); // 2500 -> $25.00
export const shortMoney = (cents: number) => money(cents).replace(/\.00$/, ""); // 2500 -> $25
export const orderNumber = (n: number) => `#ORD-${n}`; // 1042 -> #ORD-1042
export const shortTime = (time: string) => time.slice(0, 5); // 08:00:00 -> 08:00

/** "2026-12-18" or a moment in UTC -> 18 ធ្នូ 2026, in Phnom Penh time */
export function dateText(value: string) {
  const [year, month, date] = (value.length > 10 ? day.format(new Date(value)) : value).split("-");
  return `${Number(date)} ${MONTHS[Number(month) - 1]} ${year}`;
}

export const momentText = (value: string) => `${dateText(value)} ម៉ោង ${clock.format(new Date(value))}`;

/** The date in Phnom Penh, some days from now: 2026-12-18 */
export const dateFromNow = (days: number) => day.format(new Date(Date.now() + days * 86_400_000));

/** +85512345678 -> 012 345 678 */
export function phoneText(phone: string) {
  const digits = phone.replace(/^\+855/, "0");
  return digits.replace(/^(\d{3})(\d{3})(\d+)$/, "$1 $2 $3");
}

/** "25" or "25.50" -> 2500 or 2550. Returns null if it is not an amount. */
export function toCents(text: string) {
  return /^\d{1,7}(\.\d{1,2})?$/.test(text.trim()) ? Math.round(Number(text) * 100) : null;
}

export const toDollars = (cents: number) => (cents / 100).toFixed(2);
