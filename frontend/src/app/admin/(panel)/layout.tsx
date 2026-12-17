import { Suspense } from "react";
import { Shell } from "@/components/admin/shell";
import { Skeleton } from "@/components/ui/skeleton";

export default function PanelLayout({ children }: { children: React.ReactNode }) {
  return (
    <Suspense fallback={<Skeleton className="h-dvh" />}>
      <Shell>{children}</Shell>
    </Suspense>
  );
}
