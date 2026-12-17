"use client";

import { ReactLenis } from "lenis/react";
import "lenis/dist/lenis.css";
import { MotionConfig } from "motion/react";

/** Only for the shop. Visitors who ask for less motion get normal scrolling. */
export function SmoothScroll({ children }: { children: React.ReactNode }) {
  return (
    <MotionConfig reducedMotion="user">
      {/* The page behind an open window does not scroll */}
      <ReactLenis root options={{ anchors: true, prevent: () => document.body.hasAttribute("data-scroll-locked") }} />
      {children}
    </MotionConfig>
  );
}
