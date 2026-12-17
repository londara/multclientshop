"use client";

import { useCallback, useEffect, useState } from "react";
import type { CartItem } from "@/lib/cart";
import { api } from "@/lib/client-api";
import type { CartResult } from "@/lib/types";

/** Asks Spring Boot for the current names, prices and stock each time the cart changes. */
export function useCartCheck(items: CartItem[]) {
  const key = JSON.stringify(items);
  const [checked, setChecked] = useState<{ key: string; result?: CartResult; error?: unknown } | null>(null);
  const [version, setVersion] = useState(0);

  useEffect(() => {
    if (key === "[]") return; // an empty list gives an error
    let current = true;
    // Wait a moment, because the customer can press + many times
    const timer = setTimeout(() => {
      api<CartResult>("POST", "/api/store/cart/check", { items: JSON.parse(key) }).then(
        (result) => current && setChecked({ key, result }),
        (error) => current && setChecked({ key, error }),
      );
    }, 200);
    return () => {
      current = false;
      clearTimeout(timer);
    };
  }, [key, version]);

  return {
    result: checked?.result, // the old answer stays visible while a new one is loading
    error: checked?.key === key ? checked.error : undefined,
    isCurrent: checked?.key === key && checked.result !== undefined,
    recheck: useCallback(() => {
      setChecked((old) => (old ? { ...old, key: "", error: undefined } : old));
      setVersion((v) => v + 1);
    }, []),
  };
}
