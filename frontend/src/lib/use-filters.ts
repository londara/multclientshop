"use client";

import { usePathname, useRouter, useSearchParams } from "next/navigation";

/**
 * The filters of a list are in the address, so Back and Refresh keep them.
 * The address counts pages from 1, like the screen; the API counts them from 0.
 */
export function useFilters() {
  const router = useRouter();
  const pathname = usePathname();
  const params = useSearchParams();
  const page = Math.max(0, (Number(params.get("page")) || 1) - 1);

  return {
    get: (name: string) => params.get(name) ?? "",
    /** Counted from 0, as the API wants. */
    page,
    /** Only the filters that have a value, plus the page size. */
    query: (names: string[], size: number) => {
      const query = new URLSearchParams({ size: String(size) });
      for (const name of names) {
        const value = params.get(name);
        if (value) query.set(name, value);
      }
      if (page > 0) query.set("page", String(page));
      return query.toString();
    },
    /** A new filter starts again at the first page. A page is counted from 0. */
    set: (change: Record<string, string | number>) => {
      const next = new URLSearchParams(params);
      next.delete("page");
      for (const [name, value] of Object.entries(change)) {
        if (name === "page") {
          if (Number(value) > 0) next.set("page", String(Number(value) + 1));
        } else if (value) next.set(name, String(value));
        else next.delete(name);
      }
      router.replace(next.size ? `${pathname}?${next}` : pathname, { scroll: false });
    },
  };
}
