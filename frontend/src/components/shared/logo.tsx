import { Leaf } from "lucide-react";
import { Photo } from "./photo";

const looks = { light: "bg-white text-forest", dark: "bg-forest text-white" };

/** The logo from the settings, or a leaf. */
export function Logo({ src, look = "light", className = "size-10" }: { src?: string | null; look?: keyof typeof looks; className?: string }) {
  if (src) return <Photo src={src} alt="" first className={`shrink-0 rounded-full ${className}`} />;
  return (
    <span className={`inline-flex shrink-0 items-center justify-center rounded-full ${looks[look]} ${className}`}>
      <Leaf className="size-1/2" aria-hidden />
    </span>
  );
}
