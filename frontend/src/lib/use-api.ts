"use client";

import { useCallback, useEffect, useState, useSyncExternalStore } from "react";
import { refreshShop } from "./actions";
import { api } from "./client-api";
import { fieldErrors, messageFor } from "./messages";
import { notify } from "./notice";

type Loaded<T> = { path: string; data?: T; error?: unknown };

/**
 * Loads data in the browser, and again when the path changes.
 * keepOld shows the old rows of a list until the new ones arrive.
 * A different refreshKey loads the same path again, for example after a new order.
 */
export function useLoad<T>(path: string | null, keepOld = false, refreshKey = 0) {
  const [loaded, setLoaded] = useState<Loaded<T> | null>(null);
  const [version, setVersion] = useState(0);

  useEffect(() => {
    if (!path) return;
    let current = true;
    api<T>("GET", path).then(
      (data) => current && setLoaded({ path, data }),
      (error) => current && setLoaded({ path, error }),
    );
    return () => {
      current = false;
    };
  }, [path, version, refreshKey]);

  const isCurrent = loaded?.path === path;
  return {
    data: isCurrent || keepOld ? loaded?.data : undefined,
    error: isCurrent ? loaded?.error : undefined,
    loading: path !== null && !isCurrent,
    reload: useCallback(() => setVersion((v) => v + 1), []),
    /** Shows the answer of a change without a second request. */
    setData: useCallback((data: T) => path && setLoaded({ path, data }), [path]),
  };
}

/**
 * Runs a change: blocks a second click, shows the error in a toast, and keeps the field errors for the form.
 * quiet: no toast, because the component handles the error itself.
 */
export function useAction({ quiet = false } = {}) {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<unknown>(null);

  const run = useCallback(async (change: () => Promise<unknown>) => {
    setBusy(true);
    setError(null);
    try {
      await change();
      return true;
    } catch (e) {
      setError(e);
      if (!quiet) notify(messageFor(e), true);
      return false;
    } finally {
      setBusy(false);
    }
  }, [quiet]);

  return {
    busy,
    run,
    error,
    message: error ? messageFor(error) : "",
    fields: fieldErrors(error),
    clear: useCallback(() => setError(null), []),
  };
}

/** The change is already saved. If the refresh fails, the shop still updates after about a minute. */
export async function updateShop() {
  try {
    await refreshShop();
  } catch (e) {
    console.warn("The shop pages will update later", e);
  }
}

const never = () => () => {};

/** False on the server and during the first render, then true. */
export const useInBrowser = () => useSyncExternalStore(never, () => true, () => false);
