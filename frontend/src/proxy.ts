import { NextResponse, type NextRequest } from "next/server";
import type { Me } from "@/lib/types";

const BACKEND = process.env.BACKEND_URL ?? "http://localhost:8080";
const COOKIE = "admin_token";
const LOGIN = "/admin/login";

/**
 * Checks the login before an admin page is shown.
 * Not logged in: any admin page opens the login page. Logged in: the login page opens the panel.
 * Spring Boot still checks every request for data, so this file is not the only protection.
 */
export async function proxy(request: NextRequest) {
  const { pathname, search } = request.nextUrl;
  // Links that load early and saves do not need this check
  if (request.method !== "GET" || request.headers.has("next-router-prefetch")) return NextResponse.next();

  const token = request.cookies.get(COOKIE)?.value;
  const login = token ? await check(token) : "none";
  if (login === "unknown") return NextResponse.next(); // the backend is off: the page shows "try again"

  if (pathname === LOGIN) {
    if (login !== "none") return redirect(request, login.role === "ADMIN" ? "/admin" : "/admin/orders");
    return forget(NextResponse.next(), token);
  }
  if (login === "none") return forget(redirect(request, `${LOGIN}?next=${encodeURIComponent(pathname + withoutRsc(search))}`), token);
  return NextResponse.next();
}

/** Asks Spring Boot, because only it knows if a login was ended or an account was switched off. */
async function check(token: string): Promise<Me | "none" | "unknown"> {
  try {
    const res = await fetch(`${BACKEND}/api/admin/me`, {
      headers: { Authorization: `Bearer ${token}` },
      cache: "no-store",
      signal: AbortSignal.timeout(5000),
    });
    if (res.status === 401) return "none";
    return res.ok ? ((await res.json()) as Me) : "unknown";
  } catch {
    return "unknown";
  }
}

const redirect = (request: NextRequest, path: string) => NextResponse.redirect(new URL(path, request.url));

/** Removes an old token that does not work any more. */
function forget(response: NextResponse, token: string | undefined) {
  if (token) response.cookies.set(COOKIE, "", { path: "/", maxAge: 0, httpOnly: true, sameSite: "strict" });
  return response;
}

/** Next.js adds "_rsc" to its own requests. It must not stay in the address. */
function withoutRsc(search: string) {
  const params = new URLSearchParams(search);
  params.delete("_rsc");
  return params.size > 0 ? `?${params}` : "";
}

export const config = { matcher: ["/admin", "/admin/:path*"] };
