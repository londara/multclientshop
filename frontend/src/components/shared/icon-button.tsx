import { Button } from "@/components/ui/button";

type Props = Omit<React.ComponentProps<typeof Button>, "size" | "aria-label" | "title"> & { label: string };

/** A round button with only an icon. The label is for screen readers. */
export function IconButton({ label, variant = "soft", ...rest }: Props) {
  return <Button variant={variant} size="icon" aria-label={label} title={label} {...rest} />;
}
