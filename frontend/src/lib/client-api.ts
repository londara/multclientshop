export class ApiError extends Error {
  constructor(
    public status: number,
    public code: string,
    public detail: string | null = null, // Khmer message from Spring Boot
    public fields: Record<string, string> = {}, // Khmer message for each wrong field
  ) {
    super(code);
  }
}

/** Sends a request from the browser. The browser adds the login cookie by itself. */
export async function api<T = void>(method: string, path: string, body?: unknown): Promise<T> {
  const headers: Record<string, string> = {};
  let payload: BodyInit | undefined;
  if (body instanceof FormData) {
    payload = body; // image upload
  } else if (body !== undefined) {
    headers["Content-Type"] = "application/json";
    payload = JSON.stringify(body);
  }

  let res: Response;
  try {
    res = await fetch(path, { method, headers, body: payload, cache: "no-store" });
  } catch {
    throw new ApiError(0, "NETWORK"); // no internet
  }
  const text = await res.text();

  if (!res.ok) {
    let problem: { code?: string; detail?: string; fields?: Record<string, string> } = {};
    try {
      problem = JSON.parse(text);
    } catch {
      /* the answer was not JSON */
    }
    // A missing or old login gives 401 with an empty answer
    const code = problem.code ?? (res.status === 401 ? "LOGIN_REQUIRED" : "UNKNOWN");
    if (code === "LOGIN_REQUIRED") openLoginPage(true);
    throw new ApiError(res.status, code, problem.code ? problem.detail : null, problem.fields);
  }
  return (text ? JSON.parse(text) : undefined) as T;
}

/** A full page load, so private data from the old login is removed from the browser memory. */
export function openLoginPage(comeBack = false) {
  const { pathname, search } = window.location;
  if (pathname !== "/admin/login") window.location.replace(comeBack ? `/admin/login?next=${encodeURIComponent(pathname + search)}` : "/admin/login");
}

/** Uploads one photo in the field "file". */
export function upload<T>(path: string, file: File, altText?: string) {
  const form = new FormData();
  form.set("file", file);
  if (altText) form.set("altText", altText);
  return api<T>("POST", path, form);
}
