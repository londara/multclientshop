"use client";

import { useCallback, useEffect, useEffectEvent, useState } from "react";
import { api } from "@/lib/client-api";
import type { PendingCount } from "@/lib/types";

/** Looks for new orders every 30 seconds. It stops while the browser tab is hidden. */
export function usePendingOrders(on: boolean, onNew: (count: number) => void) {
  const [orders, setOrders] = useState<PendingCount>({ pending: 0, newestOrderId: 0 });
  const [version, setVersion] = useState(0);

  const check = useEffectEvent(async () => {
    if (document.hidden) return;
    try {
      const now = await api<PendingCount>("GET", "/api/admin/orders/pending-count");
      // 0 is the first answer after opening the panel, not a new order
      if (orders.newestOrderId > 0 && now.newestOrderId > orders.newestOrderId) onNew(now.pending);
      setOrders(now);
    } catch {
      /* the next check tries again */
    }
  });

  useEffect(() => {
    if (!on) return;
    const run = () => void check();
    run();
    const timer = setInterval(run, 30_000);
    document.addEventListener("visibilitychange", run);
    return () => {
      clearInterval(timer);
      document.removeEventListener("visibilitychange", run);
    };
  }, [on, version]);

  return { ...orders, recount: useCallback(() => setVersion((v) => v + 1), []) };
}
