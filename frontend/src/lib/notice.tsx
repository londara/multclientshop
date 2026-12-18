"use client";

import { CircleAlert, CircleCheck, X } from "lucide-react";
import { toast } from "sonner";
import { Alert, AlertAction, AlertDescription, AlertTitle } from "@/components/ui/alert";

/** A shadcn Alert that shows at the top for a few seconds, then closes by itself. */
export function notify(text: string, bad = false) {
  toast.custom(
    (id) => (
      <Alert
        variant={bad ? "destructive" : "default"}
        role={bad ? "alert" : "status"}
        className={`w-[min(380px,calc(100vw-2rem))] px-4 py-3 shadow-lg ${bad ? "border-danger-ink/20 bg-danger-soft" : "border-sage/30 bg-white"}`}
      >
        {bad ? <CircleAlert className="text-danger-ink!" aria-hidden /> : <CircleCheck className="text-sage!" aria-hidden />}
        <AlertTitle className={bad ? "text-danger-ink" : "text-foreground"}>{bad ? "មានបញ្ហា" : "ជោគជ័យ"}</AlertTitle>
        <AlertDescription className={bad ? "text-pretty text-danger-ink!" : "text-pretty"}>{text}</AlertDescription>
        <AlertAction>
          <button type="button" aria-label="បិទ" onClick={() => toast.dismiss(id)} className="rounded-md p-1 opacity-60 hover:opacity-100">
            <X className="size-4" aria-hidden />
          </button>
        </AlertAction>
      </Alert>
    ),
    { duration: bad ? 7000 : 4000 },
  );
}
