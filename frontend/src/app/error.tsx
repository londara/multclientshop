"use client";

import { Button } from "@/components/ui/button";

export default function ErrorPage({ retry }: { error: unknown; retry: () => void }) {
  return (
    <main className="mx-auto flex min-h-[60vh] max-w-xl flex-col items-center justify-center gap-4 px-4 text-center">
      <h1 className="text-3xl">មានបញ្ហាកើតឡើង</h1>
      <p className="text-muted-foreground">ហាងមិនអាចបើកបានទេនៅពេលនេះ។ សូមរង់ចាំបន្តិច ហើយព្យាយាមម្តងទៀត។</p>
      <Button onClick={() => retry()}>ព្យាយាមម្តងទៀត</Button>
    </main>
  );
}
