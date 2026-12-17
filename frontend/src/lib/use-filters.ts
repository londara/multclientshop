"use client";

import { usePathname, useRouter, useSearchParams } from "next/navigation";

/** The filters of a list are in the address, so Back and Refresh keep them. */
export function useFilters() {
  const router = useRouter();
  const pathname = usePathname();
  const params = useSearchParams();

  return {
    get: (name: string) => params.get(name) ?? "",
    page: Number(params.get("page")) || 0,
    /** Only the filters that have a value, plus the page size. */
    query: (names: string[], size: number) => {
      const query = new URLSearchParams({ size: String(size) });
      for (const name of [...names, "page"]) {
        const value = params.get(name);
        if (value) query.set(name, value);
      }
      return query.toString();
    },
    /** A new filter starts again at the first page. */
    set: (change: Record<string, string | number>) => {
      const next = new URLSearchParams(params);
      next.delete("page");
      for (const [name, value] of Object.entries(change)) {
        if (value) next.set(name, String(value));
        else next.delete(name);
      }
      router.replace(next.size ? `${pathname}?${next}` : pathname, { scroll: false });
    },
  };
}
