import { CircleAlert, CloudOff, Flower2, type LucideIcon } from "lucide-react";
import { Alert, AlertDescription } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Empty as EmptyBox, EmptyContent, EmptyDescription, EmptyHeader, EmptyMedia } from "@/components/ui/empty";
import { messageFor } from "@/lib/messages";

/** An error above the button of a form. */
export function FormError({ text }: { text: string }) {
  if (!text) return null;
  return (
    <Alert variant="destructive" className="border-transparent bg-danger-soft px-4 py-3 text-danger-ink">
      <CircleAlert aria-hidden />
      <AlertDescription className="text-danger-ink!">{text}</AlertDescription>
    </Alert>
  );
}

type EmptyProps = { text: string; Icon?: LucideIcon; children?: React.ReactNode };

export function Empty({ text, Icon = Flower2, children }: EmptyProps) {
  return (
    <EmptyBox className="px-6 py-14">
      <EmptyHeader>
        <EmptyMedia variant="icon" className="size-14 rounded-full bg-leaf text-forest"><Icon className="size-6" aria-hidden /></EmptyMedia>
        <EmptyDescription className="text-base">{text}</EmptyDescription>
      </EmptyHeader>
      {children && <EmptyContent>{children}</EmptyContent>}
    </EmptyBox>
  );
}

/** When a whole page or list could not be loaded. */
export function LoadError({ error, onRetry }: { error: unknown; onRetry: () => void }) {
  return (
    <div role="alert" className="rounded-lg border bg-white">
      <Empty text={messageFor(error)} Icon={CloudOff}>
        <Button variant="secondary" onClick={onRetry}>ព្យាយាមម្តងទៀត</Button>
      </Empty>
    </div>
  );
}
