import { Flower2 } from "lucide-react";
import Image from "next/image";
import { cn } from "@/lib/utils";

type Props = { src: string | null; alt: string; className?: string; imageClass?: string; first?: boolean };

/** Fills its box. Shows a flower when there is no photo. "first" is for the biggest photo of a page. */
export function Photo({ src, alt, className, imageClass, first = false }: Props) {
  return (
    <div className={cn("relative overflow-hidden bg-soft", className)}>
      {src ? (
        <Image
          src={src}
          alt={alt}
          fill
          loading={first ? "eager" : "lazy"}
          fetchPriority={first ? "high" : undefined}
          className={cn("object-cover", imageClass)}
        />
      ) : (
        <span role="img" aria-label={alt} className="absolute inset-0 flex items-center justify-center text-sage/40">
          <Flower2 className="h-1/3 w-1/3" strokeWidth={1.25} aria-hidden />
        </span>
      )}
    </div>
  );
}
