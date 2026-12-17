"use client";

import { Dialog as Root, DialogContent, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Sheet, SheetContent, SheetHeader, SheetTitle } from "@/components/ui/sheet";

type Props = { open: boolean; onClose: () => void; title: string; side?: "left" | "right"; children: React.ReactNode };

/** A window in the middle, or with "side" a panel at the edge of the screen. */
export function Dialog({ open, onClose, title, side, children }: Props) {
  const change = (isOpen: boolean) => {
    if (!isOpen) onClose();
  };

  if (side)
    return (
      <Sheet open={open} onOpenChange={change}>
        <SheetContent side={side} aria-describedby={undefined} data-lenis-prevent className="gap-0">
          <SheetHeader className="h-16 justify-center border-b px-5 py-0"><SheetTitle className="text-lg font-semibold">{title}</SheetTitle></SheetHeader>
          <div className="flex min-h-0 flex-1 flex-col p-5">{children}</div>
        </SheetContent>
      </Sheet>
    );

  return (
    <Root open={open} onOpenChange={change}>
      <DialogContent aria-describedby={undefined} data-lenis-prevent className="max-h-[90dvh] gap-5 overflow-y-auto p-6 sm:max-w-lg sm:p-7">
        <DialogHeader className="border-b pb-4"><DialogTitle className="pr-10 text-lg leading-snug font-semibold">{title}</DialogTitle></DialogHeader>
        <div>{children}</div>
      </DialogContent>
    </Root>
  );
}
