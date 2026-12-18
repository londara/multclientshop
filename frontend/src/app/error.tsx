"use client";

import { Button } from "@/components/ui/button";

// Only the error "digest" is shown, so staff can find the same line in the website log.
// Never the error text, which may hold private details.
export default function ErrorPage({ error, retry }: { error: unknown; retry: () => void }) {
  const digest = typeof error === "object" && error !== null && "digest" in error ? String(error.digest) : "";
  return (
    <main className="mx-auto flex min-h-[60vh] max-w-xl flex-col items-center justify-center gap-4 px-4 text-center">
      <h1 className="text-3xl">មានបញ្ហាកើតឡើង</h1>
      <p className="text-muted-foreground">ហាងមិនអាចបើកបានទេនៅពេលនេះ។ សូមរង់ចាំបន្តិច ហើយព្យាយាមម្តងទៀត។</p>
      {digest && <p className="text-sm text-muted-foreground">លេខកូដ {digest}</p>}
      <Button onClick={() => retry()}>ព្យាយាមម្តងទៀត</Button>
    </main>
  );
}
