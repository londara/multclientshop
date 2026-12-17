"use server";

import { updateTag } from "next/cache";
import { cookies } from "next/headers";

const BACKEND = process.env.BACKEND_URL ?? "http://localhost:8080";

/** Shows an admin change in the shop now. Checks the login, because anyone could call this. */
export async function refreshShop() {
  const token = (await cookies()).get("admin_token")?.value;
  if (!token) return;
  const res = await fetch(`${BACKEND}/api/admin/me`, {
    headers: { Authorization: `Bearer ${token}` },
    cache: "no-store",
  });
  if (res.ok) updateTag("shop");
}
