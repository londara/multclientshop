import type { Instrumentation } from "next";

// Runs on the website server when a page, an action or the proxy fails.
// Next.js already prints the full error to the server log. This adds one short line with the
// "digest" (the code the visitor sees), and, if ALERT_WEBHOOK_URL is set, a chat message.
//
// Safe by design:
// - Only https webhook addresses are used.
// - The message holds the time, the page, the kind and the digest. Never the error text,
//   the headers or cookies (the login cookie is in them), or the query string.
// - At most one message in 10 minutes. The errors in between are counted and told in the next one.

const GAP_MS = 10 * 60 * 1000;
let lastSent = 0;
let skipped = 0;

function webhook() {
  const url = process.env.ALERT_WEBHOOK_URL?.trim();
  if (!url) return null;
  try {
    const parsed = new URL(url);
    return parsed.protocol === "https:" ? parsed : null;
  } catch {
    return null;
  }
}

export const onRequestError: Instrumentation.onRequestError = async (error, request, context) => {
  const digest = typeof error === "object" && error !== null && "digest" in error ? String(error.digest) : "-";
  const page = request.path.split("?")[0];
  console.error(`[error] ${request.method} ${page} kind=${context.routeType} digest=${digest}`);

  const url = webhook();
  if (!url) return;
  const now = Date.now();
  if (now - lastSent < GAP_MS) {
    skipped += 1;
    return;
  }
  lastSent = now;
  const before = skipped;
  skipped = 0;

  const text = [
    "Flower shop website: ERROR",
    `Time: ${new Date(now).toLocaleString("en-GB", { timeZone: "Asia/Phnom_Penh" })}`,
    `Page: ${request.method} ${page}`,
    `Kind: ${context.routeType}`,
    `Digest: ${digest}`,
    ...(before > 0 ? [`Also ${before} more error(s) since the last message`] : []),
    "Look in the website log for the details.",
  ].join("\n");

  try {
    const res = await fetch(url, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ text, content: text }),
      signal: AbortSignal.timeout(5000),
    });
    if (!res.ok) console.warn(`[error] the alert was refused: HTTP ${res.status}`);
  } catch {
    console.warn("[error] the alert could not be sent");
  }
};
