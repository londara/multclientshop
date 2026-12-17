"use client"

import { CircleCheckIcon, OctagonXIcon } from "lucide-react"
import { Toaster as Sonner, type ToasterProps } from "sonner"

function Toaster(props: ToasterProps) {
  return (
    <Sonner
      theme="light"
      icons={{
        success: <CircleCheckIcon className="size-5 text-sage" />,
        error: <OctagonXIcon className="size-5 text-destructive" />,
      }}
      style={
        {
          "--normal-bg": "var(--popover)",
          "--normal-text": "var(--popover-foreground)",
          "--normal-border": "var(--border)",
          "--border-radius": "var(--radius)",
        } as React.CSSProperties
      }
      toastOptions={{ style: { fontFamily: "inherit", fontSize: "14px" } }}
      {...props}
    />
  )
}

export { Toaster }
