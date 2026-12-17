import { Badge } from "@/components/ui/badge";
import { STATUS_COLOR, STATUS_TEXT } from "@/lib/status";
import type { OrderStatus } from "@/lib/types";

export function StatusBadge({ status }: { status: OrderStatus }) {
  return <Badge className={STATUS_COLOR[status]}>{STATUS_TEXT[status]}</Badge>;
}
