"use client"

import { CircleCheckIcon, OctagonXIcon } from "lucide-react"
import { Toaster as Sonner, type ToasterProps } from "sonner"

function Toaster(props: ToasterProps) {
  return (
    <Sonner
      theme="light"
      icons={{
        success: <CircleCheckIcon className="size-5 text-sage" />,
        error: <OctagonXIcon className="size-5 text-danger-ink" />,
      }}
      style={
        {
          "--normal-bg": "var(--popover)",
          "--normal-text": "var(--popover-foreground)",
          "--normal-border": "var(--border)",
          "--border-radius": "var(--radius)",
          // Sonner sets a system font of its own. Use the shop font, so Khmer looks the same as on the page
          fontFamily: "var(--font-sans)",
        } as React.CSSProperties
      }
      toastOptions={{
        style: { fontFamily: "var(--font-sans)", fontSize: "14px" },
        classNames: {
          toast: "w-[min(380px,calc(100vw-2rem))] shadow-lg",
          title: "text-pretty leading-relaxed",
          error: "!bg-danger-soft !text-danger-ink !border-danger-ink/20",
        },
      }}
      {...props}
    />
  )
}

export { Toaster }
